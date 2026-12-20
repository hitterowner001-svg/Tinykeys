package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserKeyboardConfig(
    @DocumentId val id: String = "",
    val userId: String = "",
    val activeTemplateId: String = "obsidian_studio",
    val activeFontId: String = "small_caps",
    val keyCornerRadius: Long = 9L,
    val showBorders: Boolean = true,
    val showNumberRow: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val keyHeightScale: Long = 100L,
    val displayName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomTemplateDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: String = "Custom",
    val bgColorHex: String = "#141722",
    val keyColorHex: String = "#232838",
    val specialKeyColorHex: String = "#1B1F2D",
    val textColorHex: String = "#F6F2EE",
    val accentColorHex: String = "#FF7A66",
    val borderColorHex: String = "#353D54",
    val cornerRadiusDp: Long = 10L,
    val borderEnabled: Boolean = true,
    val fontStyleId: String = "small_caps",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toKeyboardTemplate(): KeyboardTemplate = KeyboardTemplate(
        id = id,
        name = name.ifBlank { "My Theme" },
        subtitle = "Custom · ${TinyFontEngine.byId(fontStyleId).name}",
        category = TemplateCategory.CUSTOM,
        bgColorHex = bgColorHex,
        keyColorHex = keyColorHex,
        specialKeyColorHex = specialKeyColorHex,
        textColorHex = textColorHex,
        accentColorHex = accentColorHex,
        borderColorHex = borderColorHex,
        cornerRadiusDp = cornerRadiusDp.toInt().coerceIn(2, 20),
        borderEnabled = borderEnabled,
        defaultFontId = fontStyleId,
        isCustom = true
    )
}

@Keep
@IgnoreExtraProperties
data class FavoriteDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val templateId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedSnippetDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val text: String = "",
    val fontId: String = "small_caps",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
