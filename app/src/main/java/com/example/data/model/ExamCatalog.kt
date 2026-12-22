package com.example.data.model

import com.example.ui.theme.AmberOrange
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldCorrect
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PurpleAccent

object ExamCatalog {

    val examCategories: List<ExamCategory> = listOf(
        // Testing Agencies
        ExamCategory("NTS", "NTS Tests", "این ٹی ایس ٹیسٹ", "NTS", ExamGroup.TESTING_AGENCY, ElectricBlue, "NAT/GAT & recruitment pattern: Analytical, Verbal, Quant & Technical"),
        ExamCategory("OTS", "OTS Tests", "او ٹی ایس ٹیسٹ", "OTS", ExamGroup.TESTING_AGENCY, CyanAccent, "Open Testing Service recruitment pattern: GK, English, Math & Subject"),
        ExamCategory("PPSC", "PPSC Tests", "پی پی ایس سی ٹیسٹ", "PPSC", ExamGroup.TESTING_AGENCY, EmeraldCorrect, "100 MCQs pattern: Pak Studies, GK, Current Affairs, Islamiyat, Urdu, Math"),
        ExamCategory("PCS", "PCS / PMS Tests", "پی سی ایس ٹیسٹ", "PCS", ExamGroup.TESTING_AGENCY, GoldAccent, "Provincial Civil Service screening: GK, Constitution, History, Science, English"),
        ExamCategory("FPSC", "FPSC Tests", "ایف پی ایس سی ٹیسٹ", "FPSC", ExamGroup.TESTING_AGENCY, PurpleAccent, "Federal recruitment pattern: English, Math, GK, Pak Affairs & Professional"),
        // WAPDA & DISCOs
        ExamCategory("WAPDA", "WAPDA Tests", "واپڈا ٹیسٹ", "WAPDA", ExamGroup.POWER_UTILITY, AmberOrange, "Power sector recruitment: Electrical core, Grid safety, GK, Math, English"),
        ExamCategory("MEPCO", "MEPCO Tests", "میپکو ٹیسٹ", "MEPCO", ExamGroup.POWER_UTILITY, AmberOrange, "Multan Electric Power Co.: 11/132 kV distribution, metering & safety"),
        ExamCategory("LESCO", "LESCO Tests", "لیسکو ٹیسٹ", "LESCO", ExamGroup.POWER_UTILITY, ElectricBlue, "Lahore Electric Supply Co.: Substations, feeders, transformers & protection"),
        ExamCategory("FESCO", "FESCO Tests", "فیسکو ٹیسٹ", "FESCO", ExamGroup.POWER_UTILITY, CyanAccent, "Faisalabad Electric Supply Co.: Distribution lines, relays & testing"),
        ExamCategory("GEPCO", "GEPCO Tests", "گیپکو ٹیسٹ", "GEPCO", ExamGroup.POWER_UTILITY, EmeraldCorrect, "Gujranwala Electric Power Co.: Grid ops, cables & electrical machines"),
        ExamCategory("IESCO", "IESCO Tests", "آئیسکو ٹیسٹ", "IESCO", ExamGroup.POWER_UTILITY, ElectricBlue, "Islamabad Electric Supply Co.: Switchgear, transformers & power factor"),
        ExamCategory("HESCO", "HESCO Tests", "حیسکو ٹیسٹ", "HESCO", ExamGroup.POWER_UTILITY, AmberOrange, "Hyderabad Electric Supply Co.: Distribution, earthing & maintenance"),
        ExamCategory("QESCO", "QESCO Tests", "کیسکو ٹیسٹ", "QESCO", ExamGroup.POWER_UTILITY, GoldAccent, "Quetta Electric Supply Co.: Long feeders, voltage drop & grid protection"),
        ExamCategory("NTDC", "NTDC Tests", "این ٹی ڈی سی ٹیسٹ", "NTDC", ExamGroup.POWER_UTILITY, CyanAccent, "132/220/500 kV transmission, distance relays, CVT, SF6 & SCADA"),
        // Govt & Energy
        ExamCategory("GOVT", "Pakistan Govt Dept Jobs", "سرکاری محکموں کی نوکریاں", "GOVT", ExamGroup.GOVT_ENERGY, EmeraldCorrect, "Federal & provincial ministries: GK, Pak Studies, Urdu, English & Computer"),
        ExamCategory("PUNJAB_ENERGY", "Punjab Energy Dept", "پنجاب انرجی ڈیپارٹمنٹ", "ENERGY", ExamGroup.GOVT_ENERGY, GoldAccent, "Energy policy, electrical safety, renewable power & substation fundamentals"),
        ExamCategory("SUB_INSPECTOR", "Electric Sub Inspector BS-14", "الیکٹرک سب انسپکٹر BS-14", "BS-14", ExamGroup.GOVT_ENERGY, AmberOrange, "Electrical wiring rules, testing, earthing, metering & inspection"),
        // DAE & Technical Roles
        ExamCategory("DAE", "DAE Electrical Diploma", "ڈی اے ای الیکٹریکل ڈپلومہ", "DAE", ExamGroup.ELECTRICAL_ROLES, ElectricBlue, "3-Year PBTE/TEVTA aligned subjects, numericals & theory"),
        ExamCategory("TECHNICAL_ASST", "Technical Assistant", "ٹیکنیکل اسسٹنٹ", "TA", ExamGroup.ELECTRICAL_ROLES, CyanAccent, "Applied electrical engineering, instruments, installation & maintenance"),
        ExamCategory("JE", "Junior Engineer (JE)", "جونیئر انجینئر (JE)", "JE", ExamGroup.ELECTRICAL_ROLES, PurpleAccent, "Power system analysis, machines, protection, switchgear & control"),
        ExamCategory("SSO", "Substation Operator (SSO)", "سب اسٹیشن آپریٹر", "SSO", ExamGroup.ELECTRICAL_ROLES, AmberOrange, "11/33 kV switching, breakers, battery banks & daily log operations"),
        ExamCategory("GSO", "Grid Station Operator (GSO)", "گرڈ اسٹیشن آپریٹر", "GSO", ExamGroup.ELECTRICAL_ROLES, ElectricBlue, "132 kV grid ops, OLTC, Buchholz, differential & earth fault relays"),
        ExamCategory("SGO", "Senior Grid Operator (SGO)", "سینئر گرڈ آپریٹر", "SGO", ExamGroup.ELECTRICAL_ROLES, EmeraldCorrect, "220/500 kV switching, SCADA, fault restoration & PTW safety"),
        ExamCategory("TECH", "Electrical Technician", "الیکٹریکل ٹیکنیشن", "TECH", ExamGroup.ELECTRICAL_ROLES, GoldAccent, "Wiring, cables, motors, multimeters, megatests & workshop safety")
    )

    val subjects: List<SubjectMeta> = listOf(
        SubjectMeta("GRID", "Power Grid Station", "پاور گرڈ اسٹیشن", AmberOrange, "bolt", "11–500 kV systems, transformers, relays, SCADA & switching"),
        SubjectMeta("ELECTRICAL", "DAE Electrical Core", "ڈی اے ای الیکٹریکل", ElectricBlue, "memory", "Circuits, machines, electronics, switchgear & estimation"),
        SubjectMeta("CABLE", "Cable Size & Load", "کیبل سائز اور لوڈ", CyanAccent, "cable", "11/33/132 kV cables, MCM, mm², ampacity & voltage drop"),
        SubjectMeta("GK", "Pakistan GK & Current Affairs", "پاکستان جنرل نالج", EmeraldCorrect, "public", "History, Constitution, geography, rivers, dams & world GK"),
        SubjectMeta("MATH", "Mathematics", "ریاضی", PurpleAccent, "calculate", "Arithmetic, algebra, ratio, interest, time-work & numericals"),
        SubjectMeta("ENGLISH", "English Language", "انگریزی", ElectricBlue, "translate", "12 tenses, voice, narration, grammar, synonyms & prepositions"),
        SubjectMeta("URDU", "Urdu Language", "اردو", GoldAccent, "menu_book", "قواعد، واحد جمع، مذکر مؤنث، مترادف، متضاد، محاورے اور ادب"),
        SubjectMeta("PHYSICS", "Physics", "فزکس", CyanAccent, "science", "Electricity, magnetism, motion, force, energy, heat & light"),
        SubjectMeta("CHEMISTRY", "Chemistry", "کیمسٹری", AmberOrange, "biotech", "Atoms, compounds, acids/bases, metals & electrochemistry"),
        SubjectMeta("COMPUTER", "Computer Fundamentals", "کمپیوٹر سائنس", PurpleAccent, "computer", "Hardware, OS, MS Office, networking & cyber fundamentals")
    )

    // Standard reference table for cable cross-reference (illustrative XLPE 90°C in air at 30°C — verify datasheet)
    val cableSpecs: List<CableSpec> = listOf(
        CableSpec(16.0, "~31.6 kcmil", "AWG 6", 100, 77, "LV service / auxiliary control"),
        CableSpec(25.0, "~49.3 kcmil", "AWG 4", 129, 100, "LV feeder / small distribution"),
        CableSpec(35.0, "~69.1 kcmil", "AWG 2", 158, 122, "LV sub-main / street lighting"),
        CableSpec(50.0, "~98.7 kcmil", "AWG 1", 192, 148, "11 kV light / LV main feeder"),
        CableSpec(70.0, "~138 kcmil", "AWG 2/0", 240, 185, "LV industrial / 11 kV branch"),
        CableSpec(95.0, "~187 kcmil", "AWG 3/0", 292, 226, "11 kV rural / LV main panel"),
        CableSpec(120.0, "~237 kcmil", "AWG 4/0", 336, 260, "11 kV standard feeder"),
        CableSpec(150.0, "~296 kcmil", "300 MCM*", 382, 296, "11 kV urban feeder / 33 kV light"),
        CableSpec(185.0, "~365 kcmil", "350 MCM*", 438, 340, "11 kV heavy / 33 kV feeder"),
        CableSpec(240.0, "~474 kcmil", "500 MCM*", 515, 400, "11/33 kV main outgoing feeder"),
        CableSpec(300.0, "~592 kcmil", "600 MCM*", 585, 455, "33 kV substation feeder"),
        CableSpec(400.0, "~789 kcmil", "750 MCM*", 670, 525, "33/132 kV heavy cable"),
        CableSpec(500.0, "~987 kcmil", "1000 MCM*", 760, 595, "132 kV underground power cable")
    )

    fun getExamById(id: String): ExamCategory? = examCategories.find { it.id == id }
    fun getSubjectById(id: String): SubjectMeta? = subjects.find { it.id == id }
}
