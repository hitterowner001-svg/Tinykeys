package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KeyboardTemplate
import com.example.data.TemplateCategory
import com.example.data.TinyFontEngine
import com.example.data.parseHexColor
import com.example.ui.components.InteractiveKeyboardPreview
import kotlin.math.roundToInt

private val bgPalette = listOf("#11131B", "#1A1525", "#0E1D1C", "#2A1816", "#F4EFE8", "#EAE3F7", "#DCE8DC", "#E1EDF5")
private val keyPalette = listOf("#222636", "#312742", "#1B3330", "#452925", "#FFFFFF", "#FBF8FF", "#F3F8F2", "#121620")
private val inkPalette = listOf("#F7F3EF", "#E6FFF8", "#FFE8EE", "#FCECE4", "#181A22", "#2E2046", "#213827", "#153245")
private val accentPalette = listOf("#FF7A66", "#5EE3B9", "#FF7BA9", "#F0A85B", "#7A52C7", "#27E1FF", "#3E8458", "#D94A38")

@Composable
fun CreateTemplateScreen(
    initialFontId: String,
    initialNumberRow: Boolean,
    onSaveAndApply: (
        name: String,
        bgColorHex: String,
        keyColorHex: String,
        specialKeyColorHex: String,
        textColorHex: String,
        accentColorHex: String,
        borderColorHex: String,
        cornerRadiusDp: Int,
        borderEnabled: Boolean,
        fontStyleId: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var templateName by remember { mutableStateOf("My Studio Keys") }
    var bgHex by remember { mutableStateOf("#1A1525") }
    var keyHex by remember { mutableStateOf("#312742") }
    var textHex by remember { mutableStateOf("#F7F3EF") }
    var accentHex by remember { mutableStateOf("#FF7BA9") }
    var cornerRadius by remember { mutableFloatStateOf(12f) }
    var borderEnabled by remember { mutableStateOf(true) }
    var previewNumberRow by remember { mutableStateOf(initialNumberRow) }
    var fontId by remember { mutableStateOf(initialFontId) }
    var sandboxText by remember { mutableStateOf("") }

    val specialHex = remember(bgHex, keyHex) { blendHex(bgHex, keyHex, 0.35f) }
    val borderHex = remember(keyHex, textHex) { blendHex(keyHex, textHex, 0.22f) }

    val draftTemplate = remember(bgHex, keyHex, specialHex, textHex, accentHex, borderHex, cornerRadius, borderEnabled, fontId, templateName) {
        KeyboardTemplate(
            id = "draft_preview",
            name = templateName.ifBlank { "Custom Draft" },
            subtitle = "Live Studio Preview",
            category = TemplateCategory.CUSTOM,
            bgColorHex = bgHex,
            keyColorHex = keyHex,
            specialKeyColorHex = specialHex,
            textColorHex = textHex,
            accentColorHex = accentHex,
            borderColorHex = borderHex,
            cornerRadiusDp = cornerRadius.roundToInt(),
            borderEnabled = borderEnabled,
            defaultFontId = fontId,
            isCustom = true
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.create_title),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = stringResource(R.string.create_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Live Keyboard Preview
        InteractiveKeyboardPreview(
            template = draftTemplate,
            fontId = fontId,
            showNumberRow = previewNumberRow,
            cornerRadiusDp = cornerRadius.roundToInt(),
            borderEnabled = borderEnabled,
            onKeyText = { sandboxText += it },
            onBackspace = {
                if (sandboxText.isNotEmpty()) {
                    val cp = sandboxText.codePointBefore(sandboxText.length)
                    sandboxText = sandboxText.dropLast(Character.charCount(cp))
                }
            },
            onEnter = { sandboxText = "" }
        )

        if (sandboxText.isNotEmpty()) {
            Text(
                text = "Preview: $sandboxText",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = templateName,
                    onValueChange = { if (it.length <= 40) templateName = it },
                    label = { Text(stringResource(R.string.create_name_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_template_name_input")
                )

                ColorSwatchRow("Background", bgPalette, bgHex) { bgHex = it }
                ColorSwatchRow("Keycap fill", keyPalette, keyHex) { keyHex = it }
                ColorSwatchRow("Legend ink", inkPalette, textHex) { textHex = it }
                ColorSwatchRow("Accent key", accentPalette, accentHex) { accentHex = it }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Key roundness", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${cornerRadius.roundToInt()} dp",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = cornerRadius,
                        onValueChange = { cornerRadius = it },
                        valueRange = 2f..20f
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Keycap borders", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = borderEnabled, onCheckedChange = { borderEnabled = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Preview number row", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = previewNumberRow, onCheckedChange = { previewNumberRow = it })
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Default tiny font", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TinyFontEngine.styles, key = { it.id }) { style ->
                            FilterChip(
                                selected = fontId == style.id,
                                onClick = { fontId = style.id },
                                label = { Text(style.samplePreview, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                onSaveAndApply(
                    templateName.trim().ifBlank { "My Studio Keys" },
                    bgHex,
                    keyHex,
                    specialHex,
                    textHex,
                    accentHex,
                    borderHex,
                    cornerRadius.roundToInt(),
                    borderEnabled,
                    fontId
                )
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("save_apply_custom_template_button")
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.create_save_apply),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun ColorSwatchRow(
    label: String,
    swatches: List<String>,
    selectedHex: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(swatches) { hex ->
                val color = remember(hex) { parseHexColor(hex) }
                val selected = selectedHex.equals(hex, ignoreCase = true)
                val checkTint = if (color.luminance() > 0.55f) Color(0xFF141620) else Color.White
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(hex) }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            )
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = checkTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun blendHex(hexA: String, hexB: String, ratio: Float): String {
    return try {
        val c1 = android.graphics.Color.parseColor(hexA)
        val c2 = android.graphics.Color.parseColor(hexB)
        val inv = 1f - ratio
        val r = (android.graphics.Color.red(c1) * inv + android.graphics.Color.red(c2) * ratio).toInt().coerceIn(0, 255)
        val g = (android.graphics.Color.green(c1) * inv + android.graphics.Color.green(c2) * ratio).toInt().coerceIn(0, 255)
        val b = (android.graphics.Color.blue(c1) * inv + android.graphics.Color.blue(c2) * ratio).toInt().coerceIn(0, 255)
        String.format("#%02X%02X%02X", r, g, b)
    } catch (_: IllegalArgumentException) {
        hexA
    }
}
