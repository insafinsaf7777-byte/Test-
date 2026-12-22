package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CableCalcInput
import com.example.data.model.ConductorMaterial
import com.example.data.model.ExamCatalog
import com.example.data.model.InstallationMethod
import com.example.data.model.SystemVoltage
import com.example.ui.AcademyUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadgeCard
import com.example.ui.theme.AmberOrange
import com.example.ui.theme.CrimsonWrong
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldCorrect
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.urduBodyStyle

@Composable
fun CableCalculatorScreen(
    state: AcademyUiState,
    onUpdateInput: ((CableCalcInput) -> CableCalcInput) -> Unit
) {
    val input = state.cableInput
    val result = state.cableResult

    var loadText by rememberSaveable { mutableStateOf(input.loadPowerKw.toInt().toString()) }
    var ampsText by rememberSaveable { mutableStateOf(input.directCurrentAmps.toInt().toString()) }
    var lengthText by rememberSaveable { mutableStateOf(input.lengthMeters.toInt().toString()) }
    var pfText by rememberSaveable { mutableStateOf(input.powerFactor.toString()) }
    var maxVdText by rememberSaveable { mutableStateOf(input.maxVoltageDropPercent.toString()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.Cable, contentDescription = null, tint = AmberOrange, modifier = Modifier.size(30.dp))
                Column {
                    Text("Cable Size & Load Calculator", style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                    Text("الیکٹریکل کیبل سائز، لوڈ اور وولٹیج ڈراپ کیلکولیٹر", style = urduBodyStyle(LocalFontScale.current, 14f), color = AmberOrange)
                }
            }
        }

        // Live Result Card
        item {
            val statusColor = if (result.meetsVoltageDrop) EmeraldCorrect else AmberOrange
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = NavyCardElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, statusColor.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                    .testTag("cable_result_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Recommended Size", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(
                                text = "${result.recommendedSpec.sizeMm2.toInt()} mm² (${result.recommendedSpec.mcmEquivalent})",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ElectricBlue,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${input.material.label} • ${result.recommendedSpec.awgApprox}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = if (result.meetsVoltageDrop) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatBadgeCard("${"%.1f".format(result.designCurrentAmps)} A", "Load Current", ElectricBlue, Modifier.weight(1f))
                        StatBadgeCard(
                            "${"%.2f".format(result.voltageDropPercent)}%",
                            "Volt Drop",
                            if (result.meetsVoltageDrop) EmeraldCorrect else CrimsonWrong,
                            Modifier.weight(1f)
                        )
                        StatBadgeCard("${"%.1f".format(result.shortCircuit1sKa)} kA", "1s Isc*", AmberOrange, Modifier.weight(1f))
                    }

                    Text(
                        text = "Req. Base Ampacity: ${"%.0f".format(result.requiredBaseAmpacity)} A (Derating ×${"%.2f".format(result.combinedDeratingFactor)}) • Power Loss: ${"%.2f".format(result.powerLossKw)} kW",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )

                    result.warnings.forEach { warn ->
                        Text(
                            text = "• $warn",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberOrange
                        )
                    }
                }
            }
        }

        // Inputs
        item {
            SectionHeader(titleEn = "System Voltage", titleUr = "وولٹیج سسٹم")
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SystemVoltage.entries.forEach { v ->
                    FilterChip(
                        selected = input.voltage == v,
                        onClick = { onUpdateInput { it.copy(voltage = v) } },
                        label = { Text(v.label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue, selectedLabelColor = NavyDeepest)
                    )
                }
            }
        }

        item {
            SectionHeader(titleEn = "Conductor Material", titleUr = "کنڈکٹر دھات")
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConductorMaterial.entries.forEach { m ->
                    FilterChip(
                        selected = input.material == m,
                        onClick = { onUpdateInput { it.copy(material = m) } },
                        label = { Text(m.label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberOrange, selectedLabelColor = NavyDeepest)
                    )
                }
            }
        }

        item {
            SectionHeader(titleEn = "Installation Method", titleUr = "کیبل بچھانے کا طریقہ")
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InstallationMethod.entries.forEach { m ->
                    FilterChip(
                        selected = input.installation == m,
                        onClick = { onUpdateInput { it.copy(installation = m) } },
                        label = { Text("${m.label} (×${m.ratingFactor})") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldCorrect, selectedLabelColor = NavyDeepest)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Enter Current (A) directly instead of Power (kW)", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Switch(
                    checked = input.useDirectCurrentInput,
                    onCheckedChange = { checked -> onUpdateInput { it.copy(useDirectCurrentInput = checked) } }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (input.useDirectCurrentInput) {
                    OutlinedTextField(
                        value = ampsText,
                        onValueChange = {
                            ampsText = it
                            it.toDoubleOrNull()?.let { v -> onUpdateInput { inp -> inp.copy(directCurrentAmps = v) } }
                        },
                        label = { Text("Load Current (A)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("cable_amps_input")
                    )
                } else {
                    OutlinedTextField(
                        value = loadText,
                        onValueChange = {
                            loadText = it
                            it.toDoubleOrNull()?.let { v -> onUpdateInput { inp -> inp.copy(loadPowerKw = v) } }
                        },
                        label = { Text("Load Power (kW)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("cable_kw_input")
                    )
                }
                OutlinedTextField(
                    value = lengthText,
                    onValueChange = {
                        lengthText = it
                        it.toDoubleOrNull()?.let { v -> onUpdateInput { inp -> inp.copy(lengthMeters = v) } }
                    },
                    label = { Text("Length (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("cable_length_input")
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pfText,
                    onValueChange = {
                        pfText = it
                        it.toDoubleOrNull()?.let { v -> onUpdateInput { inp -> inp.copy(powerFactor = v) } }
                    },
                    label = { Text("Power Factor") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = maxVdText,
                    onValueChange = {
                        maxVdText = it
                        it.toDoubleOrNull()?.let { v -> onUpdateInput { inp -> inp.copy(maxVoltageDropPercent = v) } }
                    },
                    label = { Text("Max VD %") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionHeader(titleEn = "Ambient Temperature Derating", titleUr = "درجہ حرارت")
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 35, 40, 45, 50).forEach { temp ->
                    FilterChip(
                        selected = input.ambientTempC == temp,
                        onClick = { onUpdateInput { it.copy(ambientTempC = temp) } },
                        label = { Text("${temp}°C") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue, selectedLabelColor = NavyDeepest)
                    )
                }
            }
        }

        // Reference Chart (mm², MCM/kcmil, AWG, Cu/Al indicative ampacity)
        item {
            SectionHeader(
                titleEn = "Conductor Size Reference (XLPE 90°C Air 30°C)*",
                titleUr = "کیبل سائز ریفرنس چارٹ (mm² / MCM / AWG)"
            )
            Text(
                text = "*Illustrative reference only — never assume a single universal capacity without checking manufacturer datasheet & site derating.",
                style = MaterialTheme.typography.labelSmall,
                color = AmberOrange
            )
        }
        items(ExamCatalog.cableSpecs) { spec ->
            Surface(
                color = if (spec.sizeMm2 == result.recommendedSpec.sizeMm2) ElectricBlue.copy(alpha = 0.16f) else NavyCard,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (spec.sizeMm2 == result.recommendedSpec.sizeMm2) ElectricBlue else NavyOutline,
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${spec.sizeMm2.toInt()} mm²  •  ${spec.mcmEquivalent}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text("${spec.awgApprox} • ${spec.typicalUse}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Cu: ${spec.baseAmpacityCu} A", style = MaterialTheme.typography.labelMedium, color = EmeraldCorrect, fontWeight = FontWeight.Bold)
                        Text("Al: ${spec.baseAmpacityAl} A", style = MaterialTheme.typography.labelMedium, color = AmberOrange, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
