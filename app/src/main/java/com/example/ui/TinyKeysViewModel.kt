package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BuiltInTemplates
import com.example.data.CustomTemplateDoc
import com.example.data.ImePrefsStore
import com.example.data.KeyboardTemplate
import com.example.data.SavedSnippetDoc
import com.example.data.TinyKeysRepository
import com.example.data.UserKeyboardConfig
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class TinyKeysDashboardData(
    val config: UserKeyboardConfig,
    val customTemplates: List<KeyboardTemplate>,
    val favoriteIds: Set<String>,
    val snippets: List<SavedSnippetDoc>,
    val allTemplates: List<KeyboardTemplate>,
    val activeTemplate: KeyboardTemplate
)

class TinyKeysViewModel(
    private val repository: TinyKeysRepository,
    private val currentUserId: String,
    private val displayName: String?
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val uiState: StateFlow<UiState<TinyKeysDashboardData>> = combine(
        repository.observeUserConfig(currentUserId),
        repository.observeCustomTemplates(currentUserId),
        repository.observeFavorites(currentUserId),
        repository.observeSnippets(currentUserId)
    ) { configOrNull, customDocs, favorites, snippets ->
        val config = configOrNull ?: UserKeyboardConfig(
            userId = currentUserId,
            activeTemplateId = "obsidian_studio",
            activeFontId = "small_caps",
            keyCornerRadius = 9L,
            showBorders = true,
            showNumberRow = false,
            hapticsEnabled = true,
            soundEnabled = false,
            keyHeightScale = 100L,
            displayName = displayName
        )
        val customTemplates = customDocs.map { it.toKeyboardTemplate() }
        val allTemplates = customTemplates + BuiltInTemplates.all
        val activeTemplate = allTemplates.firstOrNull { it.id == config.activeTemplateId }
            ?: BuiltInTemplates.byId(config.activeTemplateId)

        UiState.Success(
            TinyKeysDashboardData(
                config = config,
                customTemplates = customTemplates,
                favoriteIds = favorites,
                snippets = snippets,
                allTemplates = allTemplates,
                activeTemplate = activeTemplate
            )
        ) as UiState<TinyKeysDashboardData>
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Failed observing TinyKeys state", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Couldn't sync your keyboard studio."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    fun clearToast() {
        _toastMessage.value = null
    }

    fun applyTemplate(
        context: Context,
        template: KeyboardTemplate,
        fontIdOverride: String? = null
    ) {
        val current = (uiState.value as? UiState.Success)?.data?.config
        val targetFont = fontIdOverride ?: current?.activeFontId ?: template.defaultFontId
        val showNumberRow = current?.showNumberRow ?: false
        val haptics = current?.hapticsEnabled ?: true
        val sound = current?.soundEnabled ?: false
        val heightScale = (current?.keyHeightScale ?: 100L).toInt()

        // Immediately sync local IME cache so the real Android keyboard updates instantaneously
        ImePrefsStore.save(
            context = context,
            template = template,
            fontId = targetFont,
            cornerRadiusDp = template.cornerRadiusDp,
            borderEnabled = template.borderEnabled,
            showNumberRow = showNumberRow,
            hapticsEnabled = haptics,
            soundEnabled = sound,
            keyHeightScale = heightScale
        )

        viewModelScope.launch {
            val result = repository.saveUserConfig(
                userId = currentUserId,
                activeTemplateId = template.id,
                activeFontId = targetFont,
                keyCornerRadius = template.cornerRadiusDp,
                showBorders = template.borderEnabled,
                showNumberRow = showNumberRow,
                hapticsEnabled = haptics,
                soundEnabled = sound,
                keyHeightScale = heightScale,
                displayName = displayName
            )
            _toastMessage.value = if (result.isSuccess) {
                "${template.name} applied!"
            } else {
                "Saved locally · Cloud sync paused"
            }
        }
    }

    fun applyFont(context: Context, fontId: String) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val cfg = data.config
        ImePrefsStore.saveFontId(context, fontId)

        viewModelScope.launch {
            val result = repository.saveUserConfig(
                userId = currentUserId,
                activeTemplateId = cfg.activeTemplateId,
                activeFontId = fontId,
                keyCornerRadius = cfg.keyCornerRadius.toInt(),
                showBorders = cfg.showBorders,
                showNumberRow = cfg.showNumberRow,
                hapticsEnabled = cfg.hapticsEnabled,
                soundEnabled = cfg.soundEnabled,
                keyHeightScale = cfg.keyHeightScale.toInt(),
                displayName = displayName
            )
            _toastMessage.value = if (result.isSuccess) {
                "Tiny font activated on keyboard!"
            } else {
                "Font updated locally"
            }
        }
    }

    fun updatePreferences(
        context: Context,
        showNumberRow: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        soundEnabled: Boolean? = null,
        keyHeightScale: Int? = null,
        showBorders: Boolean? = null,
        keyCornerRadius: Int? = null
    ) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val cfg = data.config
        val nextNumberRow = showNumberRow ?: cfg.showNumberRow
        val nextHaptics = hapticsEnabled ?: cfg.hapticsEnabled
        val nextSound = soundEnabled ?: cfg.soundEnabled
        val nextHeight = (keyHeightScale ?: cfg.keyHeightScale.toInt()).coerceIn(85, 120)
        val nextBorders = showBorders ?: cfg.showBorders
        val nextRadius = (keyCornerRadius ?: cfg.keyCornerRadius.toInt()).coerceIn(2, 20)

        ImePrefsStore.save(
            context = context,
            template = data.activeTemplate,
            fontId = cfg.activeFontId,
            cornerRadiusDp = nextRadius,
            borderEnabled = nextBorders,
            showNumberRow = nextNumberRow,
            hapticsEnabled = nextHaptics,
            soundEnabled = nextSound,
            keyHeightScale = nextHeight
        )

        viewModelScope.launch {
            repository.saveUserConfig(
                userId = currentUserId,
                activeTemplateId = cfg.activeTemplateId,
                activeFontId = cfg.activeFontId,
                keyCornerRadius = nextRadius,
                showBorders = nextBorders,
                showNumberRow = nextNumberRow,
                hapticsEnabled = nextHaptics,
                soundEnabled = nextSound,
                keyHeightScale = nextHeight,
                displayName = displayName
            )
        }
    }

    fun toggleFavorite(templateId: String, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleFavorite(currentUserId, templateId, currentlyFavorite)
            if (result.isFailure) {
                _toastMessage.value = "Couldn't update favorite right now."
            }
        }
    }

    fun saveAndApplyCustomTemplate(
        context: Context,
        name: String,
        bgColorHex: String,
        keyColorHex: String,
        specialKeyColorHex: String,
        textColorHex: String,
        accentColorHex: String,
        borderColorHex: String,
        cornerRadiusDp: Int,
        borderEnabled: Boolean,
        fontStyleId: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val createResult = repository.saveCustomTemplate(
                userId = currentUserId,
                name = name,
                bgColorHex = bgColorHex,
                keyColorHex = keyColorHex,
                specialKeyColorHex = specialKeyColorHex,
                textColorHex = textColorHex,
                accentColorHex = accentColorHex,
                borderColorHex = borderColorHex,
                cornerRadiusDp = cornerRadiusDp,
                borderEnabled = borderEnabled,
                fontStyleId = fontStyleId
            )
            createResult.onSuccess { newId ->
                val newTemplate = KeyboardTemplate(
                    id = newId,
                    name = name.trim(),
                    subtitle = "Custom",
                    category = com.example.data.TemplateCategory.CUSTOM,
                    bgColorHex = bgColorHex,
                    keyColorHex = keyColorHex,
                    specialKeyColorHex = specialKeyColorHex,
                    textColorHex = textColorHex,
                    accentColorHex = accentColorHex,
                    borderColorHex = borderColorHex,
                    cornerRadiusDp = cornerRadiusDp,
                    borderEnabled = borderEnabled,
                    defaultFontId = fontStyleId,
                    isCustom = true
                )
                applyTemplate(context, newTemplate, fontStyleId)
                onSuccess()
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Couldn't save template."
            }
        }
    }

    fun deleteCustomTemplate(templateId: String) {
        viewModelScope.launch {
            val result = repository.deleteCustomTemplate(currentUserId, templateId)
            _toastMessage.value = if (result.isSuccess) "Template removed" else "Couldn't delete template"
        }
    }

    fun saveSnippet(text: String, fontId: String) {
        viewModelScope.launch {
            val result = repository.saveSnippet(currentUserId, text, fontId)
            _toastMessage.value = if (result.isSuccess) "Saved to your Gmail library!" else "Couldn't save snippet"
        }
    }

    fun deleteSnippet(snippetId: String) {
        viewModelScope.launch {
            val result = repository.deleteSnippet(currentUserId, snippetId)
            if (result.isSuccess) {
                _toastMessage.value = "Snippet deleted"
            }
        }
    }

    fun deleteAllData(context: Context, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteAllUserData(currentUserId)
            ImePrefsStore.clear(context)
            onComplete(result.isSuccess)
        }
    }

    private companion object {
        const val TAG = "TinyKeysVM"
    }
}
