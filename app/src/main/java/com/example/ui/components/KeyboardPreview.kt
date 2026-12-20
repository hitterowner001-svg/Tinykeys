package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyboardTemplate
import com.example.data.TinyFontEngine
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun KeyboardMiniPreview(
    template: KeyboardTemplate,
    fontId: String,
    modifier: Modifier = Modifier
) {
    val font = remember(fontId) { TinyFontEngine.byId(fontId) }
    val corner = (template.cornerRadiusDp * 0.45f).coerceIn(2f, 8f).dp
    val rows = remember {
        listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            listOf("z", "x", "c", "v", "b", "n", "m")
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(template.bgColor)
    ) {
        if (template.backdropRes != null) {
            Image(
                painter = painterResource(id = template.backdropRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(3.5.dp, Alignment.CenterVertically)
        ) {
            rows.forEachIndexed { idx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (idx == 1) 6.dp else 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (idx == 2) {
                        MiniKeycap(
                            label = "⇧",
                            bg = template.specialKeyColor,
                            fg = template.textColor,
                            border = if (template.borderEnabled) template.borderColor else Color.Transparent,
                            corner = corner,
                            modifier = Modifier
                                .weight(1.35f)
                                .height(16.dp)
                        )
                    }
                    row.forEach { ch ->
                        MiniKeycap(
                            label = font.transform(ch),
                            bg = template.keyColor,
                            fg = template.textColor,
                            border = if (template.borderEnabled) template.borderColor else Color.Transparent,
                            corner = corner,
                            modifier = Modifier
                                .weight(1f)
                                .height(16.dp)
                        )
                    }
                    if (idx == 2) {
                        MiniKeycap(
                            label = "⌫",
                            bg = template.specialKeyColor,
                            fg = template.textColor,
                            border = if (template.borderEnabled) template.borderColor else Color.Transparent,
                            corner = corner,
                            modifier = Modifier
                                .weight(1.35f)
                                .height(16.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniKeycap(
                    label = "?12",
                    bg = template.specialKeyColor,
                    fg = template.textColor,
                    border = if (template.borderEnabled) template.borderColor else Color.Transparent,
                    corner = corner,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(16.dp)
                )
                MiniKeycap(
                    label = font.transform("tiny"),
                    bg = template.keyColor,
                    fg = template.textColor.copy(alpha = 0.72f),
                    border = if (template.borderEnabled) template.borderColor else Color.Transparent,
                    corner = corner,
                    modifier = Modifier
                        .weight(4.5f)
                        .height(16.dp)
                )
                val accentText = if (template.accentColor.luminance() > 0.55f) Color(0xFF141620) else Color.White
                MiniKeycap(
                    label = "↵",
                    bg = template.accentColor,
                    fg = accentText,
                    border = Color.Transparent,
                    corner = corner,
                    modifier = Modifier
                        .weight(1.7f)
                        .height(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniKeycap(
    label: String,
    bg: Color,
    fg: Color,
    border: Color,
    corner: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(bg)
            .then(
                if (border != Color.Transparent) {
                    Modifier.border(0.6.dp, border, RoundedCornerShape(corner))
                } else Modifier
            )
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 7.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun InteractiveKeyboardPreview(
    template: KeyboardTemplate,
    fontId: String,
    showNumberRow: Boolean,
    cornerRadiusDp: Int = template.cornerRadiusDp,
    borderEnabled: Boolean = template.borderEnabled,
    hapticsEnabled: Boolean = true,
    onKeyText: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var shifted by remember { mutableStateOf(false) }
    var useTinyFont by remember { mutableStateOf(true) }
    val activeFont = remember(fontId, useTinyFont) {
        if (useTinyFont) TinyFontEngine.byId(fontId) else TinyFontEngine.byId("classic")
    }
    val corner = cornerRadiusDp.coerceIn(2, 20).dp
    val accentFg = remember(template.accentColor) {
        if (template.accentColor.luminance() > 0.55f) Color(0xFF141620) else Color.White
    }

    val numRow = remember { listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0") }
    val row1 = remember { listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p") }
    val row2 = remember { listOf("a", "s", "d", "f", "g", "h", "j", "k", "l") }
    val row3 = remember { listOf("z", "x", "c", "v", "b", "n", "m") }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(template.bgColor)
    ) {
        if (template.backdropRes != null) {
            Image(
                painter = painterResource(id = template.backdropRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Top mini utility bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (useTinyFont) template.accentColor else template.specialKeyColor)
                        .clickable {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            useTinyFont = !useTinyFont
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (useTinyFont) TinyFontEngine.byId(fontId).samplePreview else "Standard",
                        color = if (useTinyFont) accentFg else template.textColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TinyFontEngine.miniSymbols.take(5).forEach { sym ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onKeyText(sym)
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = sym,
                            color = template.textColor,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            if (showNumberRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    numRow.forEach { digit ->
                        val out = activeFont.transform(digit)
                        LiveKeycap(
                            label = out,
                            bg = template.keyColor,
                            fg = template.textColor,
                            border = if (borderEnabled) template.borderColor else Color.Transparent,
                            corner = corner,
                            height = 34.dp,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onKeyText(out)
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row1.forEach { ch ->
                    val raw = if (shifted) ch.uppercase() else ch
                    val out = activeFont.transform(raw)
                    LiveKeycap(
                        label = out,
                        bg = template.keyColor,
                        fg = template.textColor,
                        border = if (borderEnabled) template.borderColor else Color.Transparent,
                        corner = corner,
                        height = 40.dp,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onKeyText(out)
                            if (shifted) shifted = false
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row2.forEach { ch ->
                    val raw = if (shifted) ch.uppercase() else ch
                    val out = activeFont.transform(raw)
                    LiveKeycap(
                        label = out,
                        bg = template.keyColor,
                        fg = template.textColor,
                        border = if (borderEnabled) template.borderColor else Color.Transparent,
                        corner = corner,
                        height = 40.dp,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onKeyText(out)
                            if (shifted) shifted = false
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiveKeycap(
                    bg = if (shifted) template.accentColor else template.specialKeyColor,
                    fg = if (shifted) accentFg else template.textColor,
                    border = if (borderEnabled && !shifted) template.borderColor else Color.Transparent,
                    corner = corner,
                    height = 40.dp,
                    modifier = Modifier.weight(1.45f),
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        shifted = !shifted
                    },
                    content = {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardCapslock,
                            contentDescription = "Shift",
                            tint = if (shifted) accentFg else template.textColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                row3.forEach { ch ->
                    val raw = if (shifted) ch.uppercase() else ch
                    val out = activeFont.transform(raw)
                    LiveKeycap(
                        label = out,
                        bg = template.keyColor,
                        fg = template.textColor,
                        border = if (borderEnabled) template.borderColor else Color.Transparent,
                        corner = corner,
                        height = 40.dp,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onKeyText(out)
                            if (shifted) shifted = false
                        }
                    )
                }
                LiveKeycap(
                    bg = template.specialKeyColor,
                    fg = template.textColor,
                    border = if (borderEnabled) template.borderColor else Color.Transparent,
                    corner = corner,
                    height = 40.dp,
                    modifier = Modifier.weight(1.45f),
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBackspace()
                    },
                    content = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "Backspace",
                            tint = template.textColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiveKeycap(
                    label = "♡",
                    bg = template.specialKeyColor,
                    fg = template.textColor,
                    border = if (borderEnabled) template.borderColor else Color.Transparent,
                    corner = corner,
                    height = 40.dp,
                    modifier = Modifier.weight(1.4f),
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onKeyText("♡")
                    }
                )
                LiveKeycap(
                    bg = template.keyColor,
                    fg = template.textColor.copy(alpha = 0.72f),
                    border = if (borderEnabled) template.borderColor else Color.Transparent,
                    corner = corner,
                    height = 40.dp,
                    modifier = Modifier.weight(4.4f),
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onKeyText(" ")
                    },
                    content = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SpaceBar,
                                contentDescription = "Space",
                                tint = template.textColor.copy(alpha = 0.65f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = activeFont.name,
                                color = template.textColor.copy(alpha = 0.72f),
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                )
                LiveKeycap(
                    label = ".",
                    bg = template.specialKeyColor,
                    fg = template.textColor,
                    border = if (borderEnabled) template.borderColor else Color.Transparent,
                    corner = corner,
                    height = 40.dp,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onKeyText(".")
                    }
                )
                LiveKeycap(
                    bg = template.accentColor,
                    fg = accentFg,
                    border = Color.Transparent,
                    corner = corner,
                    height = 40.dp,
                    modifier = Modifier.weight(1.7f),
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onEnter()
                    },
                    content = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                            contentDescription = "Enter",
                            tint = accentFg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun LiveKeycap(
    label: String = "",
    bg: Color,
    fg: Color,
    border: Color,
    corner: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "key_scale"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .height(height)
            .clip(RoundedCornerShape(corner))
            .background(if (pressed) bg.copy(alpha = (bg.alpha * 0.72f).coerceAtLeast(0.45f)) else bg)
            .then(
                if (border != Color.Transparent) {
                    Modifier.border(0.9.dp, border, RoundedCornerShape(corner))
                } else Modifier
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        if (content != null) {
            content()
        } else {
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
