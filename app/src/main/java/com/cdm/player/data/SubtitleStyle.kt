package com.cdm.player.data

import androidx.compose.ui.graphics.Color

// ترتیب نمایش در چیدمان راست‌به‌چپ، عین پنل فریم: سفید سمت راست است.
val SubtitleTextColors = listOf(
    Color.White, Color(0xFFFFD84D), Color(0xFF55B7F5),
    Color(0xFF62E6A8), Color(0xFFFF4B33),
)
val SubtitleBackgroundColors = listOf(
    Color.Black, Color(0xFF354052), Color(0xFF55565A), Color(0xFF6E2B35),
    Color(0xFF245C43), Color(0xFF2F3DB8), Color(0xFFE50914), Color.White,
)

/**
 * همه تنظیم‌های حرفه‌ای زیرنویس (همان پنل فریم)؛ روی گوشی ذخیره می‌شوند
 * و در پخش بعدی هم می‌مانند.
 */
data class SubtitleStyle(
    val textSize: Float = 20f,
    val scalePercent: Float = 100f,
    val textColorIndex: Int = 0,
    val backgroundEnabled: Boolean = false,
    val backgroundColorIndex: Int = 0,
    val backgroundTransparency: Float = 0f,
    val bold: Boolean = true,
    val outline: Boolean = true,
    val shadow: Boolean = true,
    val softFade: Boolean = true,
    val outlineWidth: Float = 2.4f,
    // ۰ اولی پایین/دومی بالا، ۱ هر دو پایین، ۲ هر دو بالا، ۳ اولی بالا/دومی پایین
    val positionMode: Int = 0,
    val bottomDistance: Float = 28f,
    val topDistance: Float = 22f,
    // تأخیر هماهنگی بر حسب میلی‌ثانیه؛ مثبت یعنی دیرتر، منفی یعنی زودتر
    val subtitleDelayMs: Long = 0L,
    val audioDelayMs: Long = 0L,
) {
    val effectiveTextSize: Float get() = textSize * scalePercent / 100f
    val textColor: Color
        get() = SubtitleTextColors[textColorIndex.coerceIn(SubtitleTextColors.indices)]
    val backgroundColor: Color
        get() = SubtitleBackgroundColors[backgroundColorIndex.coerceIn(SubtitleBackgroundColors.indices)]
            .copy(alpha = ((100f - backgroundTransparency) / 100f).coerceIn(0f, 1f))
    val primaryAtTop: Boolean get() = positionMode == 2 || positionMode == 3
    val secondaryAtTop: Boolean get() = positionMode == 0 || positionMode == 2

    /** مقادیر را داخل بازه‌های مجاز پنل نگه می‌دارد. */
    fun sanitized(): SubtitleStyle = copy(
        textSize = textSize.coerceIn(12f, 34f),
        scalePercent = scalePercent.coerceIn(60f, 160f),
        textColorIndex = textColorIndex.coerceIn(SubtitleTextColors.indices),
        backgroundColorIndex = backgroundColorIndex.coerceIn(SubtitleBackgroundColors.indices),
        backgroundTransparency = backgroundTransparency.coerceIn(0f, 100f),
        outlineWidth = outlineWidth.coerceIn(0f, 6f),
        positionMode = positionMode.coerceIn(0, 3),
        bottomDistance = bottomDistance.coerceIn(0f, 120f),
        topDistance = topDistance.coerceIn(0f, 120f),
        subtitleDelayMs = subtitleDelayMs.coerceIn(-5000L, 5000L),
        audioDelayMs = audioDelayMs.coerceIn(-5000L, 5000L),
    )
}
