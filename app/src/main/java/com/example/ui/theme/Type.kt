package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.R

val PoppinsFontFamily = FontFamily(
    Font(R.font.poppins, FontWeight.Normal),
    Font(R.font.poppins, FontWeight.Medium),
    Font(R.font.poppins, FontWeight.SemiBold),
    Font(R.font.poppins, FontWeight.Bold)
)

val HindSiliguriFontFamily = FontFamily(
    Font(R.font.hind_siliguri, FontWeight.Normal),
    Font(R.font.hind_siliguri, FontWeight.Medium),
    Font(R.font.hind_siliguri, FontWeight.SemiBold),
    Font(R.font.hind_siliguri, FontWeight.Bold)
)

val NotoNaskhArabicFontFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Medium),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold)
)

val NotoNastaliqUrduFontFamily = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold)
)

enum class AppLanguage(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val shortBadge: String,
    val isRtl: Boolean
) {
    BANGLA("bn", "Bangla", "বাংলা", "বাং", false),
    ENGLISH("en", "English", "English", "EN", false),
    ARABIC("ar", "Arabic", "العربية", "عر", true),
    URDU("ur", "Urdu", "اردو", "ار", true);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

fun fontFamilyForLanguage(language: AppLanguage): FontFamily = when (language) {
    AppLanguage.BANGLA -> HindSiliguriFontFamily
    AppLanguage.ENGLISH -> PoppinsFontFamily
    AppLanguage.ARABIC -> NotoNaskhArabicFontFamily
    AppLanguage.URDU -> NotoNastaliqUrduFontFamily
}

fun detectTextLanguage(text: String, fallback: AppLanguage = AppLanguage.ENGLISH): AppLanguage {
    for (ch in text) {
        val code = ch.code
        // Bengali block: U+0980..U+09FF
        if (code in 0x0980..0x09FF) return AppLanguage.BANGLA
        // Urdu-specific Arabic extensions (ٹ ڈ ڑ ں ہ ے گ چ پ ژ ک ی)
        if (ch in charArrayOf('ٹ', 'ڈ', 'ڑ', 'ں', 'ہ', 'ے', 'گ', 'چ', 'پ', 'ژ', 'ک', 'ی', 'ھ')) {
            return AppLanguage.URDU
        }
    }
    for (ch in text) {
        val code = ch.code
        if (code in 0x0600..0x06FF || code in 0x0750..0x077F || code in 0xFB50..0xFDFF || code in 0xFE70..0xFEFF) {
            return if (fallback == AppLanguage.URDU) AppLanguage.URDU else AppLanguage.ARABIC
        }
    }
    return fallback
}

fun multilingualTextStyle(
    language: AppLanguage,
    fontSize: TextUnit = 16.sp,
    fontWeight: FontWeight = FontWeight.Normal
): TextStyle {
    val lineHeight = when (language) {
        AppLanguage.URDU -> fontSize * 1.9f // Nastaliq requires extra vertical breathing room
        AppLanguage.ARABIC -> fontSize * 1.6f
        AppLanguage.BANGLA -> fontSize * 1.5f
        AppLanguage.ENGLISH -> fontSize * 1.4f
    }
    return TextStyle(
        fontFamily = fontFamilyForLanguage(language),
        fontWeight = fontWeight,
        fontSize = fontSize,
        lineHeight = lineHeight
    )
}

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.4.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)
