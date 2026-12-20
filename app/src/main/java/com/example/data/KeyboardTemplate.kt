package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class TemplateCategory(val label: String) {
    ALL("All"),
    FAVORITES("Favorites"),
    PHOTO("Photo"),
    DARK("Dark"),
    PASTEL("Pastel"),
    MINIMAL("Minimal"),
    CUSTOM("Custom")
}

data class KeyboardTemplate(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: TemplateCategory,
    val bgColorHex: String,
    val keyColorHex: String,
    val specialKeyColorHex: String,
    val textColorHex: String,
    val accentColorHex: String,
    val borderColorHex: String,
    val cornerRadiusDp: Int = 10,
    val borderEnabled: Boolean = true,
    val defaultFontId: String = "small_caps",
    @DrawableRes val backdropRes: Int? = null,
    val keyOverlayAlpha: Float = 1f,
    val isCustom: Boolean = false
) {
    val bgColor: Color get() = parseHexColor(bgColorHex, Color(0xFF141722))
    val keyColor: Color get() = parseHexColor(keyColorHex, Color(0xFF232838)).copy(alpha = keyOverlayAlpha)
    val specialKeyColor: Color get() = parseHexColor(specialKeyColorHex, Color(0xFF1B1F2D)).copy(alpha = (keyOverlayAlpha + 0.08f).coerceAtMost(1f))
    val textColor: Color get() = parseHexColor(textColorHex, Color(0xFFF6F2EE))
    val accentColor: Color get() = parseHexColor(accentColorHex, Color(0xFFFF7A66))
    val borderColor: Color get() = parseHexColor(borderColorHex, Color(0xFF353D54))
}

fun parseHexColor(hex: String, fallback: Color = Color.DarkGray): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: IllegalArgumentException) {
        fallback
    }
}

object BuiltInTemplates {
    val all: List<KeyboardTemplate> = listOf(
        KeyboardTemplate(
            id = "obsidian_studio",
            name = "Obsidian Studio",
            subtitle = "Matte mechanical · Coral return",
            category = TemplateCategory.DARK,
            bgColorHex = "#11131B",
            keyColorHex = "#222636",
            specialKeyColorHex = "#191D2A",
            textColorHex = "#F7F3EF",
            accentColorHex = "#FF7A66",
            borderColorHex = "#343B52",
            cornerRadiusDp = 9,
            borderEnabled = true,
            defaultFontId = "small_caps"
        ),
        KeyboardTemplate(
            id = "sakura_mist",
            name = "Sakura Mist",
            subtitle = "Watercolor petals · Frosted keys",
            category = TemplateCategory.PHOTO,
            bgColorHex = "#F8E5EB",
            keyColorHex = "#FFFFFF",
            specialKeyColorHex = "#F3D3DE",
            textColorHex = "#4A2A35",
            accentColorHex = "#D95F83",
            borderColorHex = "#EBC3D1",
            cornerRadiusDp = 12,
            borderEnabled = true,
            defaultFontId = "script",
            backdropRes = R.drawable.img_tpl_sakura_1797746816011,
            keyOverlayAlpha = 0.78f
        ),
        KeyboardTemplate(
            id = "aurora_silk",
            name = "Aurora Silk",
            subtitle = "Night ribbons · Mint glass",
            category = TemplateCategory.PHOTO,
            bgColorHex = "#0B1628",
            keyColorHex = "#12263D",
            specialKeyColorHex = "#0D1B2D",
            textColorHex = "#E8FFF7",
            accentColorHex = "#5EE3B9",
            borderColorHex = "#356B7A",
            cornerRadiusDp = 11,
            borderEnabled = true,
            defaultFontId = "mini_mono",
            backdropRes = R.drawable.img_tpl_aurora_1797746816154,
            keyOverlayAlpha = 0.74f
        ),
        KeyboardTemplate(
            id = "dune_sunset",
            name = "Dune Sunset",
            subtitle = "Golden horizon · Warm glass",
            category = TemplateCategory.PHOTO,
            bgColorHex = "#3A2229",
            keyColorHex = "#563237",
            specialKeyColorHex = "#40242A",
            textColorHex = "#FFF3E8",
            accentColorHex = "#FFA166",
            borderColorHex = "#8C5852",
            cornerRadiusDp = 13,
            borderEnabled = true,
            defaultFontId = "superscript",
            backdropRes = R.drawable.img_tpl_sunset_1797746816020,
            keyOverlayAlpha = 0.72f
        ),
        KeyboardTemplate(
            id = "cream_linen",
            name = "Cream Linen",
            subtitle = "Editorial paper · Terracotta",
            category = TemplateCategory.MINIMAL,
            bgColorHex = "#F4EFE8",
            keyColorHex = "#FFFDFA",
            specialKeyColorHex = "#E7DFD3",
            textColorHex = "#24211E",
            accentColorHex = "#D9573B",
            borderColorHex = "#DDD3C5",
            cornerRadiusDp = 8,
            borderEnabled = true,
            defaultFontId = "italic_serif"
        ),
        KeyboardTemplate(
            id = "matcha_calm",
            name = "Matcha Calm",
            subtitle = "Soft sage · Forest ink",
            category = TemplateCategory.PASTEL,
            bgColorHex = "#DCE8DC",
            keyColorHex = "#F3F8F2",
            specialKeyColorHex = "#C2D8C4",
            textColorHex = "#213827",
            accentColorHex = "#3E8458",
            borderColorHex = "#B7CEB9",
            cornerRadiusDp = 14,
            borderEnabled = true,
            defaultFontId = "small_caps"
        ),
        KeyboardTemplate(
            id = "lavender_haze",
            name = "Lavender Haze",
            subtitle = "Dreamy lilac · Plum accent",
            category = TemplateCategory.PASTEL,
            bgColorHex = "#EAE3F7",
            keyColorHex = "#FBF8FF",
            specialKeyColorHex = "#D8CCEE",
            textColorHex = "#2E2046",
            accentColorHex = "#7A52C7",
            borderColorHex = "#CEC0E8",
            cornerRadiusDp = 16,
            borderEnabled = true,
            defaultFontId = "bubble"
        ),
        KeyboardTemplate(
            id = "midnight_neon",
            name = "Midnight Neon",
            subtitle = "AMOLED black · Cyan rim",
            category = TemplateCategory.DARK,
            bgColorHex = "#06080D",
            keyColorHex = "#111622",
            specialKeyColorHex = "#0B0E17",
            textColorHex = "#DDFBFF",
            accentColorHex = "#27E1FF",
            borderColorHex = "#1F5669",
            cornerRadiusDp = 8,
            borderEnabled = true,
            defaultFontId = "mini_mono"
        ),
        KeyboardTemplate(
            id = "peach_sorbet",
            name = "Peach Sorbet",
            subtitle = "Pill caps · Apricot blush",
            category = TemplateCategory.PASTEL,
            bgColorHex = "#FCE5DA",
            keyColorHex = "#FFF8F4",
            specialKeyColorHex = "#F6CFC0",
            textColorHex = "#4A271D",
            accentColorHex = "#EE6A4B",
            borderColorHex = "#F1C4B2",
            cornerRadiusDp = 18,
            borderEnabled = false,
            defaultFontId = "superscript"
        ),
        KeyboardTemplate(
            id = "espresso_brass",
            name = "Espresso Brass",
            subtitle = "Dark roast · Antique gold",
            category = TemplateCategory.DARK,
            bgColorHex = "#1D1512",
            keyColorHex = "#30231E",
            specialKeyColorHex = "#251B17",
            textColorHex = "#F7EBD9",
            accentColorHex = "#D9A45B",
            borderColorHex = "#4E3A2F",
            cornerRadiusDp = 7,
            borderEnabled = true,
            defaultFontId = "italic_serif"
        ),
        KeyboardTemplate(
            id = "arctic_glass",
            name = "Arctic Glass",
            subtitle = "Crisp sky · Frosted white",
            category = TemplateCategory.MINIMAL,
            bgColorHex = "#E1EDF5",
            keyColorHex = "#FFFFFF",
            specialKeyColorHex = "#C8DFEE",
            textColorHex = "#153245",
            accentColorHex = "#2081B8",
            borderColorHex = "#B7D2E3",
            cornerRadiusDp = 10,
            borderEnabled = true,
            defaultFontId = "dot_tiny"
        ),
        KeyboardTemplate(
            id = "terracotta_clay",
            name = "Terracotta Clay",
            subtitle = "Earthy warmth · Sand keys",
            category = TemplateCategory.PASTEL,
            bgColorHex = "#4B2B23",
            keyColorHex = "#6E4237",
            specialKeyColorHex = "#5A342B",
            textColorHex = "#FCECE4",
            accentColorHex = "#F09B72",
            borderColorHex = "#8A5649",
            cornerRadiusDp = 12,
            borderEnabled = true,
            defaultFontId = "small_caps"
        ),
        KeyboardTemplate(
            id = "cyber_coral",
            name = "Cyber Coral",
            subtitle = "Deep indigo · Electric coral",
            category = TemplateCategory.DARK,
            bgColorHex = "#151328",
            keyColorHex = "#262247",
            specialKeyColorHex = "#1D1938",
            textColorHex = "#FAF2FF",
            accentColorHex = "#FF4F8B",
            borderColorHex = "#3E3670",
            cornerRadiusDp = 10,
            borderEnabled = true,
            defaultFontId = "dark_bubble"
        ),
        KeyboardTemplate(
            id = "monolith_ink",
            name = "Monolith Ink",
            subtitle = "Stark flat · Borderless",
            category = TemplateCategory.MINIMAL,
            bgColorHex = "#121212",
            keyColorHex = "#262626",
            specialKeyColorHex = "#1C1C1C",
            textColorHex = "#FFFFFF",
            accentColorHex = "#FFFFFF",
            borderColorHex = "#333333",
            cornerRadiusDp = 4,
            borderEnabled = false,
            defaultFontId = "sans_bold"
        )
    )

    fun byId(id: String): KeyboardTemplate =
        all.firstOrNull { it.id == id } ?: all.first()
}
