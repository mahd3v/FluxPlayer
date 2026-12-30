package com.cdm.player.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdm.player.data.SubtitleBackgroundColors
import com.cdm.player.data.SubtitleStyle
import com.cdm.player.data.SubtitleTextColors
import com.cdm.player.engine.OnlineSubtitle
import com.cdm.player.ui.theme.CdmColors
import com.cdm.player.ui.theme.LocalAccent
import com.cdm.player.ui.theme.Vazirmatn

private val SubPanelBg = Color(0xFF0B0D11)
private val SubPreviewBg = Color(0xFF16181D)

/** متن زیرنویس با همان رنگ/حاشیه/سایه/پس‌زمینه‌ای که در پنل انتخاب شده است. */
@Composable
fun StyledSubtitleText(text: String, style: SubtitleStyle, modifier: Modifier = Modifier) {
    var shown by remember(text) { mutableStateOf(!style.softFade) }
    LaunchedEffect(text, style.softFade) { shown = true }
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(if (style.softFade) 220 else 0), label = "subtitleFade")
    val fontSize = style.effectiveTextSize.sp
    val lineHeight = (style.effectiveTextSize * 1.35f).sp
    val weight = if (style.bold) FontWeight.Bold else FontWeight.Normal
    Box(
        modifier.graphicsLayer { this.alpha = alpha }
            .clip(RoundedCornerShape(8.dp))
            .background(if (style.backgroundEnabled) style.backgroundColor else Color.Transparent)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (style.outline && style.outlineWidth > 0f) {
            Text(
                text, color = Color.Black, fontFamily = Vazirmatn, fontWeight = weight,
                fontSize = fontSize, lineHeight = lineHeight, textAlign = TextAlign.Center,
                style = TextStyle(drawStyle = Stroke(
                    width = style.outlineWidth, join = StrokeJoin.Round)),
            )
        }
        Text(
            text, color = style.textColor, fontFamily = Vazirmatn, fontWeight = weight,
            fontSize = fontSize, lineHeight = lineHeight, textAlign = TextAlign.Center,
            style = TextStyle(shadow = if (style.shadow)
                Shadow(Color.Black.copy(alpha = 0.9f), Offset(2f, 2f), 4f) else null),
        )
    }
}

data class SubtitleTrackOption(
    val label: String, val selected: Boolean, val onClick: () -> Unit,
)

@Composable
private fun SubSliderRow(
    label: String, value: Float, range: ClosedFloatingPointRange<Float>,
    valueText: String, onChange: (Float) -> Unit,
) {
    val accent = LocalAccent.current
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontFamily = Vazirmatn, fontSize = 15.sp,
            modifier = Modifier.width(150.dp))
        Slider(value = value, onValueChange = onChange, valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent.primary, activeTrackColor = accent.primary,
                inactiveTrackColor = Color(0xFF34343A)),
            modifier = Modifier.weight(1f))
        Text(valueText, color = Color.White, fontFamily = Vazirmatn, fontSize = 14.sp,
            textAlign = TextAlign.End, modifier = Modifier.width(64.dp))
    }
}

@Composable
private fun SubColorRow(
    label: String, colors: List<Color>, selected: Int, onPick: (Int) -> Unit,
) {
    val accent = LocalAccent.current
    Text(label, color = Color.White, fontFamily = Vazirmatn, fontSize = 15.sp,
        modifier = Modifier.padding(top = 10.dp, bottom = 8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())) {
        colors.forEachIndexed { index, color ->
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(color)
                    .border(if (index == selected) 3.dp else 1.dp,
                        if (index == selected) accent.primary else Color(0xFF55565C), CircleShape)
                    .clickable { onPick(index) },
                contentAlignment = Alignment.Center,
            ) {
                if (index == selected) Icon(Icons.Filled.Check, null,
                    tint = if (color == Color.White || color == Color(0xFFFFD84D))
                        Color.Black else Color.White,
                    modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SubCheck(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val accent = LocalAccent.current
    Row(verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clip(RoundedCornerShape(10.dp))
            .clickable { onChange(!checked) }.padding(horizontal = 4.dp, vertical = 4.dp)) {
        Checkbox(checked = checked, onCheckedChange = onChange,
            colors = CheckboxDefaults.colors(
                checkedColor = accent.primary, checkmarkColor = accent.onPrimary,
                uncheckedColor = Color(0xFF777780)))
        Text(label, color = Color.White, fontFamily = Vazirmatn, fontSize = 14.sp, maxLines = 1)
    }
}

@Composable
private fun SubChoice(label: String, selected: Boolean, modifier: Modifier = Modifier,
                      onClick: () -> Unit) {
    val accent = LocalAccent.current
    Row(
        modifier.height(48.dp).clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.primary else Color(0xFF11141A))
            .border(1.dp, if (selected) accent.primary else CdmColors.CardBorder,
                RoundedCornerShape(12.dp))
            .clickable { onClick() }.padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (selected) {
            Icon(Icons.Filled.Check, null, tint = accent.onPrimary,
                modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(label, color = if (selected) accent.onPrimary else Color.White,
            fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 14.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private fun delayText(ms: Long): String {
    val sec = ms / 1000f
    return if (ms == 0L) "0.0s" else "%+.1fs".format(sec)
}

@Composable
private fun DelayControl(
    label: String, valueMs: Long, onChange: (Long) -> Unit,
) {
    val accent = LocalAccent.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontFamily = Vazirmatn,
            fontWeight = FontWeight.Bold, fontSize = 16.sp,
            modifier = Modifier.weight(1f))
        Text(delayText(valueMs), color = accent.primary, fontFamily = Vazirmatn,
            fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
    Slider(
        value = valueMs / 1000f,
        onValueChange = { v ->
            onChange((kotlin.math.round(v * 10f).toLong() * 100L).coerceIn(-5000L, 5000L))
        },
        valueRange = -5f..5f,
        steps = 99,
        colors = SliderDefaults.colors(
            thumbColor = Color.White, activeTrackColor = accent.primary,
            inactiveTrackColor = Color(0xFF34343A)),
        modifier = Modifier.fillMaxWidth(),
    )
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        // در چیدمان راست‌به‌چپ، دکمه اول سمت راست طرح است: ‎-۰٫۱
        Box(
            Modifier.width(86.dp).height(38.dp).clip(RoundedCornerShape(50))
                .background(Color(0xFF1B2029))
                .border(1.dp, CdmColors.CardBorder, RoundedCornerShape(50))
                .clickable {
                    onChange((valueMs - 100L).coerceIn(-5000L, 5000L))
                },
            contentAlignment = Alignment.Center,
        ) {
            Text("-۰٫۱", color = Color.White, fontFamily = Vazirmatn,
                fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Text("ثانیه", color = CdmColors.TextSecondary, fontFamily = Vazirmatn, fontSize = 13.sp,
            textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Box(
            Modifier.width(86.dp).height(38.dp).clip(RoundedCornerShape(50))
                .background(Color(0xFF1B2029))
                .border(1.dp, CdmColors.CardBorder, RoundedCornerShape(50))
                .clickable {
                    onChange((valueMs + 100L).coerceIn(-5000L, 5000L))
                },
            contentAlignment = Alignment.Center,
        ) {
            Text("+۰٫۱", color = Color.White, fontFamily = Vazirmatn,
                fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
private fun SubtitlePreview(style: SubtitleStyle, compact: Boolean = false) {
    Box(
        Modifier.fillMaxWidth().height(if (compact) 92.dp else 150.dp)
            .clip(RoundedCornerShape(14.dp)).background(SubPreviewBg)
            .border(1.dp, CdmColors.CardBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        val primaryTop = style.primaryAtTop
        val secondaryTop = style.secondaryAtTop
        if (!compact) {
            Box(Modifier.fillMaxSize()
                .padding(top = if (secondaryTop && style.positionMode == 2) 42.dp else 0.dp,
                    bottom = if (!secondaryTop && style.positionMode == 1) 42.dp else 0.dp),
                contentAlignment = if (secondaryTop) Alignment.TopCenter else Alignment.BottomCenter) {
                StyledSubtitleText("Secondary Subtitle Sample", style)
            }
        }
        Box(Modifier.fillMaxSize(),
            contentAlignment = if (primaryTop) Alignment.TopCenter else Alignment.BottomCenter) {
            StyledSubtitleText("نمونه زیرنویس اول (فارسی)", style)
        }
    }
}

@Composable
private fun BackgroundControls(style: SubtitleStyle, onStyle: (SubtitleStyle) -> Unit) {
    val accent = LocalAccent.current
    Row(verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 12.dp)) {
        Checkbox(checked = style.backgroundEnabled,
            onCheckedChange = { onStyle(style.copy(backgroundEnabled = it)) },
            colors = CheckboxDefaults.colors(
                checkedColor = accent.primary, checkmarkColor = accent.onPrimary,
                uncheckedColor = Color(0xFF777780)))
        Text("پس‌زمینه زیرنویس", color = Color.White, fontFamily = Vazirmatn, fontSize = 15.sp)
    }
    SubColorRow("رنگ پس‌زمینه زیرنویس", SubtitleBackgroundColors,
        style.backgroundColorIndex) { onStyle(style.copy(backgroundColorIndex = it)) }
    SubSliderRow("شفافیت پس‌زمینه", style.backgroundTransparency, 0f..100f,
        "${style.backgroundTransparency.toInt()}%") {
        onStyle(style.copy(backgroundTransparency = it))
    }
}

@Composable
private fun SubtitleResultRow(
    sub: OnlineSubtitle, selectedPrimary: Boolean, selectedSecondary: Boolean,
    downloadingKey: String?, onPick: (OnlineSubtitle, Boolean) -> Unit,
) {
    val accent = LocalAccent.current
    val lang = when (sub.language) { "fa" -> "فارسی"; "en" -> "انگلیسی"; else -> sub.language }
    Column(
        Modifier.fillMaxWidth().padding(vertical = 5.dp)
            .clip(RoundedCornerShape(14.dp)).background(Color(0xFF11141A))
            .border(1.dp, if (selectedPrimary || selectedSecondary) accent.primary
                else CdmColors.CardBorder, RoundedCornerShape(14.dp)).padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(lang, color = accent.primary, fontFamily = Vazirmatn,
                fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.weight(1f))
            Text("${faNum(sub.downloads)} دانلود", color = CdmColors.TextSecondary,
                fontFamily = Vazirmatn, fontSize = 12.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(sub.fileName, color = Color.White, fontFamily = Vazirmatn,
            fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 5.dp))
        Row(Modifier.padding(top = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val primaryBusy = downloadingKey == "${sub.downloadUrl}:primary"
            val secondaryBusy = downloadingKey == "${sub.downloadUrl}:secondary"
            Button(
                onClick = { onPick(sub, false) }, enabled = downloadingKey == null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedPrimary) accent.primary else Color(0xFF1B2029),
                    contentColor = if (selectedPrimary) accent.onPrimary else Color.White),
                shape = RoundedCornerShape(10.dp),
            ) {
                if (primaryBusy) CircularProgressIndicator(
                    color = accent.primary, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                else Text(if (selectedPrimary) "زیرنویس اصلی ✓" else "زیرنویس اصلی",
                    fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = { onPick(sub, true) }, enabled = downloadingKey == null,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (selectedSecondary) accent.primary else Color.White),
                border = BorderStroke(
                    1.dp, if (selectedSecondary) accent.primary else CdmColors.CardBorder),
                shape = RoundedCornerShape(10.dp),
            ) {
                if (secondaryBusy) CircularProgressIndicator(
                    color = accent.primary, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                else Text(if (selectedSecondary) "زیرنویس دوم ✓" else "زیرنویس دوم",
                    fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

/**
 * پنل تنظیمات پلیر و زیرنویس (همان پنل فریم):
 * «زیرنویس»، «تأخیر»، «کادر و تصویر» و «جست‌وجوی زیرنویس».
 */
@Composable
fun SubtitleSettingsPanel(
    style: SubtitleStyle,
    onStyleChange: (SubtitleStyle) -> Unit,
    aspectLabels: List<String>,
    aspectIdx: Int,
    onAspectChange: (Int) -> Unit,
    trackOptions: List<SubtitleTrackOption>,
    secondaryLabel: String,
    onClearSecondary: () -> Unit,
    onPickExternalFile: () -> Unit,
    smartInfo: String,
    smartResults: List<OnlineSubtitle>,
    smartLoading: Boolean,
    smartError: String,
    onSmartSearch: () -> Unit,
    manualInitialQuery: String,
    manualResults: List<OnlineSubtitle>,
    manualLoading: Boolean,
    manualError: String,
    onManualSearch: (String, String) -> Unit,
    selectedPrimaryKey: String,
    selectedSecondaryKey: String,
    downloadingKey: String?,
    message: String?,
    onPickSubtitle: (OnlineSubtitle, Boolean) -> Unit,
    initialTab: Int = 0,
    onClose: () -> Unit,
) {
    val accent = LocalAccent.current
    var tab by remember { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    var searchMode by remember { mutableIntStateOf(0) } // ۰ هوشمند، ۱ دستی
    var manualQuery by remember(manualInitialQuery) { mutableStateOf(manualInitialQuery) }
    var manualLanguages by remember { mutableStateOf("fa,en") }
    // تأخیرها پیش‌نویس‌اند و با «اعمال تنظیم» روی پخش می‌نشینند تا حرکت
    // اسلایدر وسط فیلم صدا را چند بار جلو/عقب نبرد.
    var draftSubtitleDelay by remember(style.subtitleDelayMs) {
        mutableLongStateOf(style.subtitleDelayMs) }
    var draftAudioDelay by remember(style.audioDelayMs) {
        mutableLongStateOf(style.audioDelayMs) }

    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
        .clickable { onClose() }, contentAlignment = Alignment.Center) {
        Column(
            Modifier.fillMaxWidth(0.94f).widthIn(max = 920.dp)
                .fillMaxHeight(0.92f).heightIn(max = 560.dp)
                .clip(RoundedCornerShape(18.dp)).background(SubPanelBg)
                .border(1.dp, CdmColors.CardBorder, RoundedCornerShape(18.dp))
                .clickable(interactionSource = remember { MutableInteractionSource() },
                    indication = null) {}
                .padding(horizontal = 22.dp, vertical = 16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Settings, null, tint = accent.primary,
                    modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text("تنظیمات پلیر و زیرنویس", color = Color.White, fontFamily = Vazirmatn,
                    fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, "بستن", tint = Color.White)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .border(1.dp, CdmColors.CardBorder, RoundedCornerShape(14.dp)).padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                listOf("زیرنویس", "تأخیر", "کادر و تصویر", "جست‌وجوی زیرنویس")
                    .forEachIndexed { index, label ->
                    Box(
                        Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(11.dp))
                            .background(if (tab == index) accent.primary else Color.Transparent)
                            .clickable { tab = index },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label,
                            color = if (tab == index) accent.onPrimary else Color(0xFFB8B8BE),
                            fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            HorizontalDivider(color = CdmColors.CardBorder,
                modifier = Modifier.padding(vertical = 14.dp))

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                when (tab) {
                    0 -> {
                        SubtitlePreview(style)
                        Spacer(Modifier.height(10.dp))
                        SubSliderRow("اندازه متن", style.textSize, 12f..34f,
                            style.textSize.toInt().toString()) {
                            onStyleChange(style.copy(textSize = it))
                        }
                        SubSliderRow("مقیاس", style.scalePercent, 60f..160f,
                            "${style.scalePercent.toInt()}%") {
                            onStyleChange(style.copy(scalePercent = it))
                        }
                        SubColorRow("رنگ متن", SubtitleTextColors, style.textColorIndex) {
                            onStyleChange(style.copy(textColorIndex = it))
                        }
                        BackgroundControls(style, onStyleChange)
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp)
                            .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            SubCheck("ضخیم (Bold)", style.bold) {
                                onStyleChange(style.copy(bold = it)) }
                            SubCheck("حاشیه دور متن", style.outline) {
                                onStyleChange(style.copy(outline = it)) }
                            SubCheck("سایه", style.shadow) {
                                onStyleChange(style.copy(shadow = it)) }
                            SubCheck("محو شدن نرم", style.softFade) {
                                onStyleChange(style.copy(softFade = it)) }
                        }
                        SubSliderRow("ضخامت حاشیه", style.outlineWidth, 0f..6f,
                            "%.1fpx".format(style.outlineWidth)) {
                            onStyleChange(style.copy(outlineWidth = it))
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                onStyleChange(SubtitleStyle(
                                    subtitleDelayMs = style.subtitleDelayMs,
                                    audioDelayMs = style.audioDelayMs))
                                onAspectChange(0)
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = accent.primary),
                            border = BorderStroke(1.dp, accent.primary),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("بازگشت تنظیمات پیش‌فرض", fontFamily = Vazirmatn,
                                fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                    1 -> {
                        Text("هماهنگی زیرنویس و صدا", color = Color.White,
                            fontFamily = Vazirmatn, fontWeight = FontWeight.Bold,
                            fontSize = 18.sp)
                        Text("اگر زیرنویس جلو یا عقب است، اینجا دقیق تنظیمش کن",
                            color = CdmColors.TextSecondary, fontFamily = Vazirmatn,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 3.dp, bottom = 12.dp))
                        DelayControl("تأخیر زیرنویس", draftSubtitleDelay) {
                            draftSubtitleDelay = it
                        }
                        Spacer(Modifier.height(16.dp))
                        DelayControl("تأخیر صدا", draftAudioDelay) {
                            draftAudioDelay = it
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    onStyleChange(style.copy(
                                        subtitleDelayMs = draftSubtitleDelay,
                                        audioDelayMs = draftAudioDelay))
                                    onClose()
                                },
                                modifier = Modifier.weight(1.25f).height(52.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent.primary,
                                    contentColor = accent.onPrimary),
                                shape = RoundedCornerShape(50),
                            ) {
                                Icon(Icons.Filled.Check, null,
                                    modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(7.dp))
                                Text("اعمال تنظیم", fontFamily = Vazirmatn,
                                    fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Button(
                                onClick = {
                                    draftSubtitleDelay = 0L
                                    draftAudioDelay = 0L
                                },
                                modifier = Modifier.weight(1f).height(52.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF1B2029),
                                    contentColor = Color.White),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text("بازگشت پیش‌فرض", fontFamily = Vazirmatn,
                                    fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                    2 -> {
                        SubtitlePreview(style, compact = true)
                        Text("مکان نمایش زیرنویس (تکی / دوتایی)", color = Color.White,
                            fontFamily = Vazirmatn, fontSize = 15.sp,
                            modifier = Modifier.padding(top = 14.dp, bottom = 9.dp))
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("اولی پایین، دومی بالا", "هر دو پایین",
                                "هر دو بالا", "اولی بالا، دومی پایین")
                                .forEachIndexed { index, label ->
                                    SubChoice(label, style.positionMode == index) {
                                        onStyleChange(style.copy(positionMode = index))
                                    }
                                }
                        }
                        BackgroundControls(style, onStyleChange)
                        SubSliderRow("فاصله از پایین", style.bottomDistance, 0f..120f,
                            style.bottomDistance.toInt().toString()) {
                            onStyleChange(style.copy(bottomDistance = it))
                        }
                        SubSliderRow("فاصله از بالا", style.topDistance, 0f..120f,
                            style.topDistance.toInt().toString()) {
                            onStyleChange(style.copy(topDistance = it))
                        }
                        Text("نسبت تصویر ویدیو", color = Color.White, fontFamily = Vazirmatn,
                            fontSize = 15.sp, modifier = Modifier.padding(top = 12.dp, bottom = 9.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            aspectLabels.forEachIndexed { index, label ->
                                SubChoice(label, aspectIdx == index, Modifier.weight(1f)) {
                                    onAspectChange(index)
                                }
                            }
                        }
                    }
                    else -> {
                        Text("زیرنویس فعلی", color = Color.White, fontFamily = Vazirmatn,
                            fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            trackOptions.forEach { option ->
                                SubChoice(option.label, option.selected) { option.onClick() }
                            }
                            SubChoice("افزودن فایل خارجی…", false) { onPickExternalFile() }
                            if (secondaryLabel.isNotBlank())
                                SubChoice("حذف زیرنویس دوم", false) { onClearSecondary() }
                        }
                        if (secondaryLabel.isNotBlank())
                            Text("زیرنویس دوم: $secondaryLabel",
                                color = CdmColors.TextSecondary,
                                fontFamily = Vazirmatn, fontSize = 13.sp,
                                modifier = Modifier.padding(top = 7.dp))
                        Spacer(Modifier.height(16.dp))
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp))
                                .border(1.dp, CdmColors.CardBorder, RoundedCornerShape(13.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            listOf("جست‌وجوی هوشمند", "جست‌وجوی دستی")
                                .forEachIndexed { index, label ->
                                    Box(
                                        Modifier.weight(1f).height(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (searchMode == index) accent.primary
                                                else Color.Transparent)
                                            .clickable { searchMode = index },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(label,
                                            color = if (searchMode == index) accent.onPrimary
                                                else Color(0xFFB8B8BE),
                                            fontFamily = Vazirmatn, fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp)
                                    }
                                }
                        }
                        Spacer(Modifier.height(12.dp))
                        message?.let {
                            Text(it, color = CdmColors.Warning, fontFamily = Vazirmatn,
                                fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
                        }
                        if (searchMode == 0) {
                            Text(smartInfo, color = CdmColors.TextSecondary,
                                fontFamily = Vazirmatn, fontSize = 14.sp)
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = onSmartSearch, enabled = !smartLoading,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent.primary,
                                    contentColor = accent.onPrimary),
                                shape = RoundedCornerShape(11.dp),
                            ) {
                                if (smartLoading) CircularProgressIndicator(
                                    color = accent.onPrimary, modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp)
                                else Icon(Icons.Filled.Search, null, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(7.dp))
                                Text(if (smartLoading) "در حال جست‌وجو…" else "جست‌وجوی هوشمند دوباره",
                                    fontFamily = Vazirmatn, fontWeight = FontWeight.Bold)
                            }
                            if (smartError.isNotBlank())
                                Text(smartError, color = CdmColors.Danger,
                                    fontFamily = Vazirmatn,
                                    modifier = Modifier.padding(top = 10.dp))
                            if (!smartLoading && smartResults.isEmpty() && smartError.isBlank())
                                Text("برای این عنوان زیرنویسی پیدا نشد؛ جست‌وجوی دستی را امتحان کن.",
                                    color = Color.Gray, fontFamily = Vazirmatn,
                                    modifier = Modifier.padding(top = 12.dp))
                            smartResults.forEach { sub ->
                                SubtitleResultRow(sub, sub.downloadUrl == selectedPrimaryKey,
                                    sub.downloadUrl == selectedSecondaryKey,
                                    downloadingKey, onPickSubtitle)
                            }
                        } else {
                            OutlinedTextField(
                                value = manualQuery, onValueChange = { manualQuery = it },
                                label = { Text("نام فیلم یا سریال", fontFamily = Vazirmatn) },
                                placeholder = { Text("مثلاً Off Campus S01E01",
                                    fontFamily = Vazirmatn) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    onManualSearch(manualQuery, manualLanguages)
                                }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accent.primary,
                                    unfocusedBorderColor = CdmColors.CardBorder,
                                    focusedLabelColor = accent.primary,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    cursorColor = accent.primary),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                listOf("fa" to "فارسی", "en" to "انگلیسی", "fa,en" to "هر دو")
                                    .forEach { (value, label) ->
                                        SubChoice(label, manualLanguages == value) {
                                            manualLanguages = value
                                        }
                                    }
                                Spacer(Modifier.weight(1f))
                                Button(
                                    onClick = { onManualSearch(manualQuery, manualLanguages) },
                                    enabled = !manualLoading && manualQuery.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accent.primary,
                                        contentColor = accent.onPrimary),
                                    shape = RoundedCornerShape(11.dp),
                                ) {
                                    if (manualLoading) CircularProgressIndicator(
                                        color = accent.onPrimary, modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp)
                                    else Icon(Icons.Filled.Search, null,
                                        modifier = Modifier.size(19.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text("جست‌وجو", fontFamily = Vazirmatn,
                                        fontWeight = FontWeight.Bold)
                                }
                            }
                            if (manualError.isNotBlank())
                                Text(manualError, color = CdmColors.Danger,
                                    fontFamily = Vazirmatn,
                                    modifier = Modifier.padding(top = 10.dp))
                            if (!manualLoading && manualResults.isEmpty() && manualError.isBlank())
                                Text("عبارت را بنویس و جست‌وجو کن؛ نتیجه موردنظرت را به‌عنوان زیرنویس اصلی یا دوم انتخاب کن.",
                                    color = Color.Gray, fontFamily = Vazirmatn,
                                    modifier = Modifier.padding(top = 12.dp))
                            manualResults.forEach { sub ->
                                SubtitleResultRow(sub, sub.downloadUrl == selectedPrimaryKey,
                                    sub.downloadUrl == selectedSecondaryKey,
                                    downloadingKey, onPickSubtitle)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
