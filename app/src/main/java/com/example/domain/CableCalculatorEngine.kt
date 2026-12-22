package com.example.domain

import com.example.data.model.CableCalcInput
import com.example.data.model.CableCalcResult
import com.example.data.model.ConductorMaterial
import com.example.data.model.ExamCatalog
import kotlin.math.acos
import kotlin.math.sin
import kotlin.math.sqrt

object CableCalculatorEngine {

    fun tempDeratingFactor(ambientTempC: Int): Double = when {
        ambientTempC <= 30 -> 1.00
        ambientTempC <= 35 -> 0.96
        ambientTempC <= 40 -> 0.91
        ambientTempC <= 45 -> 0.87
        ambientTempC <= 50 -> 0.82
        else -> 0.76
    }

    fun calculate(input: CableCalcInput): CableCalcResult {
        val pf = input.powerFactor.coerceIn(0.5, 1.0)
        val designCurrent = if (input.useDirectCurrentInput) {
            input.directCurrentAmps.coerceAtLeast(1.0)
        } else {
            val powerWatts = input.loadPowerKw.coerceAtLeast(0.1) * 1000.0
            if (input.voltage.isThreePhase) {
                powerWatts / (sqrt(3.0) * input.voltage.volts * pf)
            } else {
                powerWatts / (input.voltage.volts * pf)
            }
        }

        val cTemp = tempDeratingFactor(input.ambientTempC)
        val cGroup = input.groupingFactor.coerceIn(0.4, 1.0)
        val cInstall = input.installation.ratingFactor
        val combinedDerating = (cTemp * cGroup * cInstall).coerceAtLeast(0.25)
        val requiredBaseAmpacity = designCurrent / combinedDerating

        val lengthKm = input.lengthMeters.coerceAtLeast(1.0) / 1000.0
        val sinPhi = sin(acos(pf))
        val phaseFactor = if (input.voltage.isThreePhase) sqrt(3.0) else 2.0

        val specs = ExamCatalog.cableSpecs
        fun baseAmp(size: com.example.data.model.CableSpec): Int =
            if (input.material == ConductorMaterial.COPPER) size.baseAmpacityCu else size.baseAmpacityAl

        fun voltageDropFor(sizeMm2: Double): Double {
            val rPerKm = input.material.resistivityOhmMm2PerKm / sizeMm2
            val xPerKm = input.voltage.reactanceOhmPerKm
            return phaseFactor * designCurrent * lengthKm * (rPerKm * pf + xPerKm * sinPhi)
        }

        // Choose smallest cable satisfying ampacity AND (if possible) voltage drop limit
        val ampacityCandidates = specs.filter { baseAmp(it) >= requiredBaseAmpacity }
        val chosen = ampacityCandidates.firstOrNull { spec ->
            (voltageDropFor(spec.sizeMm2) / input.voltage.volts) * 100.0 <= input.maxVoltageDropPercent
        } ?: ampacityCandidates.lastOrNull() ?: specs.last()

        val vDropVolts = voltageDropFor(chosen.sizeMm2)
        val vDropPercent = (vDropVolts / input.voltage.volts) * 100.0
        val rPerKm = input.material.resistivityOhmMm2PerKm / chosen.sizeMm2
        val conductorCount = if (input.voltage.isThreePhase) 3.0 else 2.0
        val powerLossKw = (conductorCount * designCurrent * designCurrent * rPerKm * lengthKm) / 1000.0
        val shortCircuit1sKa = (input.material.kFactorShortCircuit * chosen.sizeMm2) / 1000.0

        val warnings = mutableListOf<String>()
        if (requiredBaseAmpacity > baseAmp(specs.last())) {
            warnings.add("Load exceeds single 500 mm² cable rating — consider parallel runs (e.g., 2× or 3× cables per phase) or higher system voltage.")
        }
        val meetsVd = vDropPercent <= input.maxVoltageDropPercent
        if (!meetsVd) {
            warnings.add("Voltage drop (${"%.2f".format(vDropPercent)}%) exceeds ${input.maxVoltageDropPercent}% limit — upsize conductor or shorten feeder.")
        }
        warnings.add("Advisory estimate only: verify exact ampacity, soil thermal resistivity, burial depth, and protection curves with manufacturer datasheet & IEC 60502 / 60364.")

        return CableCalcResult(
            designCurrentAmps = designCurrent,
            tempDeratingFactor = cTemp,
            combinedDeratingFactor = combinedDerating,
            requiredBaseAmpacity = requiredBaseAmpacity,
            recommendedSpec = chosen,
            voltageDropVolts = vDropVolts,
            voltageDropPercent = vDropPercent,
            powerLossKw = powerLossKw,
            shortCircuit1sKa = shortCircuit1sKa,
            meetsVoltageDrop = meetsVd,
            warnings = warnings
        )
    }
}
