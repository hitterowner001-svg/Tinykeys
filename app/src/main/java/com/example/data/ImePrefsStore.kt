package com.example.data

import android.content.Context
import androidx.core.content.edit

/**
 * Lightweight local mirror of the active keyboard configuration so the real Android
 * InputMethodService (TinyKeysImeService) applies theme & tiny-character changes
 * instantaneously with zero network dependency.
 */
data class ActiveImeTheme(
    val templateId: String = "obsidian_studio",
    val fontId: String = "small_caps",
    val bgColorHex: String = "#11131B",
    val keyColorHex: String = "#222636",
    val specialKeyColorHex: String = "#191D2A",
    val textColorHex: String = "#F7F3EF",
    val accentColorHex: String = "#FF7A66",
    val borderColorHex: String = "#343B52",
    val cornerRadiusDp: Int = 9,
    val borderEnabled: Boolean = true,
    val showNumberRow: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val keyHeightScale: Int = 100,
    val keyOverlayAlpha: Float = 1f,
    val isBackdropSakura: Boolean = false,
    val isBackdropAurora: Boolean = false,
    val isBackdropSunset: Boolean = false
)

object ImePrefsStore {
    private const val PREFS_NAME = "tinykeys_ime_prefs"

    fun save(
        context: Context,
        template: KeyboardTemplate,
        fontId: String,
        cornerRadiusDp: Int,
        borderEnabled: Boolean,
        showNumberRow: Boolean,
        hapticsEnabled: Boolean,
        soundEnabled: Boolean,
        keyHeightScale: Int
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putString("templateId", template.id)
            putString("fontId", fontId)
            putString("bgColorHex", template.bgColorHex)
            putString("keyColorHex", template.keyColorHex)
            putString("specialKeyColorHex", template.specialKeyColorHex)
            putString("textColorHex", template.textColorHex)
            putString("accentColorHex", template.accentColorHex)
            putString("borderColorHex", template.borderColorHex)
            putInt("cornerRadiusDp", cornerRadiusDp.coerceIn(2, 20))
            putBoolean("borderEnabled", borderEnabled)
            putBoolean("showNumberRow", showNumberRow)
            putBoolean("hapticsEnabled", hapticsEnabled)
            putBoolean("soundEnabled", soundEnabled)
            putInt("keyHeightScale", keyHeightScale.coerceIn(85, 120))
            putFloat("keyOverlayAlpha", template.keyOverlayAlpha)
            putBoolean("isBackdropSakura", template.id == "sakura_mist")
            putBoolean("isBackdropAurora", template.id == "aurora_silk")
            putBoolean("isBackdropSunset", template.id == "dune_sunset")
        }
    }

    fun load(context: Context): ActiveImeTheme {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return ActiveImeTheme(
            templateId = prefs.getString("templateId", "obsidian_studio") ?: "obsidian_studio",
            fontId = prefs.getString("fontId", "small_caps") ?: "small_caps",
            bgColorHex = prefs.getString("bgColorHex", "#11131B") ?: "#11131B",
            keyColorHex = prefs.getString("keyColorHex", "#222636") ?: "#222636",
            specialKeyColorHex = prefs.getString("specialKeyColorHex", "#191D2A") ?: "#191D2A",
            textColorHex = prefs.getString("textColorHex", "#F7F3EF") ?: "#F7F3EF",
            accentColorHex = prefs.getString("accentColorHex", "#FF7A66") ?: "#FF7A66",
            borderColorHex = prefs.getString("borderColorHex", "#343B52") ?: "#343B52",
            cornerRadiusDp = prefs.getInt("cornerRadiusDp", 9),
            borderEnabled = prefs.getBoolean("borderEnabled", true),
            showNumberRow = prefs.getBoolean("showNumberRow", false),
            hapticsEnabled = prefs.getBoolean("hapticsEnabled", true),
            soundEnabled = prefs.getBoolean("soundEnabled", false),
            keyHeightScale = prefs.getInt("keyHeightScale", 100),
            keyOverlayAlpha = prefs.getFloat("keyOverlayAlpha", 1f),
            isBackdropSakura = prefs.getBoolean("isBackdropSakura", false),
            isBackdropAurora = prefs.getBoolean("isBackdropAurora", false),
            isBackdropSunset = prefs.getBoolean("isBackdropSunset", false)
        )
    }

    fun saveFontId(context: Context, fontId: String) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString("fontId", fontId)
        }
    }

    fun clear(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            clear()
        }
    }
}
