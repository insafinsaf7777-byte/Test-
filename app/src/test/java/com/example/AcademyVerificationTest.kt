package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CableCalcInput
import com.example.data.model.ConductorMaterial
import com.example.data.model.ExamCatalog
import com.example.data.model.InstallationMethod
import com.example.data.model.SystemVoltage
import com.example.data.seed.SeedElectricalCableMcqs
import com.example.data.seed.SeedEnglishUrduMcqs
import com.example.data.seed.SeedGkMathScienceMcqs
import com.example.data.seed.SeedGridMcqs
import com.example.data.seed.SeedLessons
import com.example.domain.CableCalculatorEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AcademyVerificationTest {

    @Test
    fun app_name_matches_expected_title() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = context.getString(R.string.app_name)
        assertEquals("Pak Test Academy Pro", name)
    }

    @Test
    fun all_24_exam_categories_are_present() {
        assertEquals(24, ExamCatalog.examCategories.size)
        val ids = ExamCatalog.examCategories.map { it.id }.toSet()
        assertTrue("NTS" in ids)
        assertTrue("OTS" in ids)
        assertTrue("PPSC" in ids)
        assertTrue("PCS" in ids)
        assertTrue("WAPDA" in ids)
        assertTrue("MEPCO" in ids)
        assertTrue("NTDC" in ids)
        assertTrue("SUB_INSPECTOR" in ids)
        assertTrue("DAE" in ids)
        assertTrue("GSO" in ids)
        assertTrue("SGO" in ids)
    }

    @Test
    fun all_seeded_mcqs_have_valid_answers_unique_ids_and_urdu() {
        val all = SeedGridMcqs.list +
            SeedElectricalCableMcqs.list +
            SeedGkMathScienceMcqs.list +
            SeedEnglishUrduMcqs.list

        val uniqueIds = all.map { it.id }.toSet()
        assertEquals("Duplicate MCQ IDs detected!", all.size, uniqueIds.size)

        all.forEach { mcq ->
            assertTrue("Invalid correctIndex for ${mcq.id}", mcq.correctIndex in 0..3)
            assertTrue("Empty English question for ${mcq.id}", mcq.questionEn.isNotBlank())
            assertTrue("Empty Urdu question for ${mcq.id}", mcq.questionUr.isNotBlank())
            assertTrue("Empty English explanation for ${mcq.id}", mcq.explanationEn.isNotBlank())
            assertTrue("Empty Urdu explanation for ${mcq.id}", mcq.explanationUr.isNotBlank())
        }
    }

    @Test
    fun cable_calculator_11kv_feeder_math_is_accurate() {
        val input = CableCalcInput(
            voltage = SystemVoltage.MV_11KV,
            material = ConductorMaterial.ALUMINIUM,
            installation = InstallationMethod.DIRECT_BURIED,
            loadPowerKw = 2500.0,
            powerFactor = 0.85,
            lengthMeters = 1200.0,
            ambientTempC = 40,
            groupingFactor = 0.85,
            maxVoltageDropPercent = 5.0
        )
        val result = CableCalculatorEngine.calculate(input)
        // I = 2,500,000 / (sqrt(3) * 11000 * 0.85) ≈ 154.37 A
        assertEquals(154.4, result.designCurrentAmps, 0.5)
        assertTrue(result.recommendedSpec.sizeMm2 >= 120.0)
        assertTrue(result.voltageDropPercent > 0.0)
        assertTrue(result.shortCircuit1sKa > 0.0)
    }

    @Test
    fun dae_library_covers_all_three_years() {
        val years = SeedLessons.allLessons.filter { it.libraryType == "DAE_ELECTRICAL" }.map { it.year }.toSet()
        assertEquals(setOf(1, 2, 3), years)
    }
}
