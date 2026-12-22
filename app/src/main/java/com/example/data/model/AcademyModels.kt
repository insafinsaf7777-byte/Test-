package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberOrange
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldCorrect
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PurpleAccent

enum class LanguageMode(val code: String, val labelEn: String, val labelUr: String) {
    BILINGUAL("BI", "EN+UR", "دونوں"),
    ENGLISH("EN", "English", "انگریزی"),
    URDU("UR", "اردو", "اردو")
}

enum class FontScaleLevel(val label: String, val scale: Float) {
    NORMAL("Normal", 1.0f),
    LARGE("Large", 1.15f),
    XLARGE("X-Large", 1.30f),
    HUGE("Huge", 1.45f)
}

enum class ExamMode(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val descriptionEn: String,
    val instantFeedback: Boolean,
    val hasTimer: Boolean,
    val passPercent: Int = 50
) {
    PRACTICE(
        "PRACTICE", "Practice Mode", "پریکٹس موڈ",
        "Instant green/red feedback with full Urdu & English explanations",
        instantFeedback = true, hasTimer = false
    ),
    REAL_TEST(
        "REAL_TEST", "Real Test Mode", "حقیقی ٹیسٹ موڈ",
        "No answers shown until you submit the test",
        instantFeedback = false, hasTimer = false
    ),
    TIMED_TEST(
        "TIMED_TEST", "Timed Test Mode", "ٹائمڈ ٹیسٹ موڈ",
        "Countdown timer with automatic submission",
        instantFeedback = false, hasTimer = true
    ),
    DAILY_TEST(
        "DAILY_TEST", "Daily Test", "روزانہ کا ٹیسٹ",
        "Daily mixed set across Electrical, GK, Math, English & Urdu",
        instantFeedback = true, hasTimer = true
    ),
    FULL_MOCK(
        "FULL_MOCK", "Full Mock Test", "مکمل ماک ٹیسٹ",
        "Balanced full-syllabus exam simulation",
        instantFeedback = false, hasTimer = true, passPercent = 50
    ),
    TOPIC_WISE(
        "TOPIC_WISE", "Topic-wise Test", "موضوع کے مطابق ٹیسٹ",
        "Focus on a single subject or DAE technical topic",
        instantFeedback = true, hasTimer = false
    ),
    RANDOM(
        "RANDOM", "Random MCQ Test", "بے ترتیب ایم سی کیوز",
        "Shuffled mix from your entire offline question bank",
        instantFeedback = true, hasTimer = false
    ),
    WEAK_TOPICS(
        "WEAK_TOPICS", "Weak Topics Test", "کمزور موضوعات ٹیسٹ",
        "Targets questions you missed or subjects with lower accuracy",
        instantFeedback = true, hasTimer = false
    ),
    PAST_PATTERN(
        "PAST_PATTERN", "Previous Paper Practice", "سابقہ پیپر طرز پریکٹس",
        "Exam-pattern practice set (not official previous papers)",
        instantFeedback = false, hasTimer = true
    ),
    FINAL_EXAM(
        "FINAL_EXAM", "Final Examination", "فائنل امتحان",
        "Strict timed examination with 60% passing score",
        instantFeedback = false, hasTimer = true, passPercent = 60
    )
}

enum class ExamGroup(val labelEn: String, val labelUr: String) {
    TESTING_AGENCY("Testing Agencies", "ٹیسٹنگ ایجنسیاں"),
    POWER_UTILITY("WAPDA / DISCOs", "واپڈا / ڈسکوز"),
    GOVT_ENERGY("Govt & Energy", "سرکاری اور انرجی"),
    ELECTRICAL_ROLES("DAE & Technical Roles", "ڈی اے ای اور ٹیکنیکل")
}

data class ExamCategory(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val shortBadge: String,
    val group: ExamGroup,
    val accentColor: Color,
    val patternSummary: String
)

data class SubjectMeta(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val accentColor: Color,
    val iconKey: String,
    val descriptionEn: String
)

data class TestConfig(
    val mode: ExamMode = ExamMode.PRACTICE,
    val categoryId: String? = null,
    val subjectId: String? = null,
    val title: String = "Practice Session",
    val questionCount: Int = 20,
    val durationMinutes: Int = 30
)

data class SubjectStat(
    val subjectId: String,
    val titleEn: String,
    val titleUr: String,
    val attempted: Int,
    val correct: Int,
    val accuracyPercent: Int
)

data class SavedAnswerEntry(
    val mcqId: String,
    val selectedIndex: Int?,
    val correctIndex: Int,
    val markedForReview: Boolean = false
)

// Cable calculator data models
enum class ConductorMaterial(val label: String, val kFactorShortCircuit: Double, val resistivityOhmMm2PerKm: Double) {
    COPPER("Copper (Cu)", 143.0, 22.5),      // XLPE 90°C approx at operating temp
    ALUMINIUM("Aluminium (Al)", 94.0, 36.0),
    ACSR("ACSR (Overhead)", 86.0, 36.5)
}

enum class SystemVoltage(val label: String, val volts: Double, val isThreePhase: Boolean, val reactanceOhmPerKm: Double) {
    LV_230("230 V (1-Phase)", 230.0, false, 0.08),
    LV_400("400 V (3-Phase)", 400.0, true, 0.08),
    MV_11KV("11 kV Feeder (3-Phase)", 11000.0, true, 0.11),
    MV_33KV("33 kV Cable (3-Phase)", 33000.0, true, 0.12),
    HV_132KV("132 kV Transmission (3-Phase)", 132000.0, true, 0.38)
}

enum class InstallationMethod(val label: String, val ratingFactor: Double) {
    IN_AIR("Free Air / Cable Tray", 1.0),
    DIRECT_BURIED("Direct Buried in Soil", 0.88),
    IN_DUCT("Underground Conduit / Duct", 0.78)
}

data class CableSpec(
    val sizeMm2: Double,
    val mcmEquivalent: String,
    val awgApprox: String,
    val baseAmpacityCu: Int,   // XLPE reference in air 30°C (illustrative, verify datasheet)
    val baseAmpacityAl: Int,
    val typicalUse: String
)

data class CableCalcInput(
    val voltage: SystemVoltage = SystemVoltage.MV_11KV,
    val material: ConductorMaterial = ConductorMaterial.ALUMINIUM,
    val installation: InstallationMethod = InstallationMethod.DIRECT_BURIED,
    val loadPowerKw: Double = 2500.0,
    val useDirectCurrentInput: Boolean = false,
    val directCurrentAmps: Double = 150.0,
    val powerFactor: Double = 0.85,
    val lengthMeters: Double = 1200.0,
    val ambientTempC: Int = 40,
    val groupingFactor: Double = 0.85,
    val maxVoltageDropPercent: Double = 5.0
)

data class CableCalcResult(
    val designCurrentAmps: Double,
    val tempDeratingFactor: Double,
    val combinedDeratingFactor: Double,
    val requiredBaseAmpacity: Double,
    val recommendedSpec: CableSpec,
    val voltageDropVolts: Double,
    val voltageDropPercent: Double,
    val powerLossKw: Double,
    val shortCircuit1sKa: Double,
    val meetsVoltageDrop: Boolean,
    val warnings: List<String>
)
