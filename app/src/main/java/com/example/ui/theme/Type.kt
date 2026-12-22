package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.R

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

// Proper Pakistani Urdu Nastaliq script for questions & explanations
val UrduNastaliq = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold)
)

// Crisp high-legibility Urdu/Arabic sans for compact options, chips & headings
val UrduSans = FontFamily(
    Font(R.font.noto_sans_arabic, FontWeight.Normal),
    Font(R.font.noto_sans_arabic, FontWeight.Medium),
    Font(R.font.noto_sans_arabic, FontWeight.Bold)
)

fun buildAcademyTypography(scale: Float = 1.0f): Typography {
    fun s(v: Float): TextUnit = (v * scale).sp
    return Typography(
        displaySmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.ExtraBold,
            fontSize = s(28f),
            lineHeight = s(34f),
            letterSpacing = (-0.4).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = s(22f),
            lineHeight = s(28f),
            letterSpacing = (-0.2).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = s(19f),
            lineHeight = s(26f)
        ),
        titleLarge = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = s(18f),
            lineHeight = s(24f)
        ),
        titleMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(16f),
            lineHeight = s(22f)
        ),
        titleSmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(14f),
            lineHeight = s(20f)
        ),
        bodyLarge = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Medium,
            fontSize = s(16f),
            lineHeight = s(24f)
        ),
        bodyMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Normal,
            fontSize = s(14f),
            lineHeight = s(21f)
        ),
        bodySmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Normal,
            fontSize = s(12.5f),
            lineHeight = s(18f)
        ),
        labelLarge = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = s(14f),
            lineHeight = s(20f)
        ),
        labelMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(12f),
            lineHeight = s(16f)
        ),
        labelSmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Medium,
            fontSize = s(11f),
            lineHeight = s(15f)
        )
    )
}

val Typography = buildAcademyTypography(1.0f)

/**
 * TextStyle helper for bold, super clear Pakistani Urdu question text using Nastaliq script.
 */
fun urduQuestionStyle(scale: Float = 1.0f, fontSize: Float = 20f): TextStyle = TextStyle(
    fontFamily = UrduNastaliq,
    fontWeight = FontWeight.Bold,
    fontSize = (fontSize * scale).sp,
    lineHeight = (fontSize * scale * 2.15f).sp,
    textDirection = TextDirection.Rtl
)

/**
 * TextStyle helper for compact, crisp Pakistani Urdu options, badges, and buttons.
 */
fun urduBodyStyle(
    scale: Float = 1.0f,
    fontSize: Float = 16f,
    weight: FontWeight = FontWeight.SemiBold
): TextStyle = TextStyle(
    fontFamily = UrduSans,
    fontWeight = weight,
    fontSize = (fontSize * scale).sp,
    lineHeight = (fontSize * scale * 1.65f).sp,
    textDirection = TextDirection.Rtl
)
