package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutGoogle
import com.example.data.ImePrefsStore
import com.example.data.TinyKeysRepository
import com.example.ui.TinyKeysViewModel
import com.example.ui.UiState
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateTemplateScreen
import com.example.ui.screens.FontsScreen
import com.example.ui.screens.KeyboardSetupScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.TinyKeysTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class StudioTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    TEMPLATES(R.string.nav_templates, Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_templates"),
    FONTS(R.string.nav_fonts, Icons.Rounded.TextFields, Icons.Outlined.TextFields, "nav_fonts"),
    CREATE(R.string.nav_create, Icons.Rounded.AddBox, Icons.Outlined.AddBox, "nav_create"),
    KEYBOARD(R.string.nav_keyboard, Icons.Rounded.Keyboard, Icons.Outlined.Keyboard, "nav_keyboard")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TinyKeysTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedStudio(
                userId = user.uid,
                userEmail = user.email,
                userDisplayName = user.displayName
            )
        }
    }
}

@Composable
private fun AuthenticatedStudio(
    userId: String,
    userEmail: String?,
    userDisplayName: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: TinyKeysViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                TinyKeysViewModel(
                    repository = TinyKeysRepository(db),
                    currentUserId = userId,
                    displayName = userDisplayName
                )
            }
        }
    )

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableStateOf(StudioTab.TEMPLATES) }

    BackHandler(enabled = currentTab != StudioTab.TEMPLATES) {
        currentTab = StudioTab.TEMPLATES
    }

    LaunchedEffect(toastMsg) {
        val message = toastMsg
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            vm.clearToast()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        StudioTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0))
                    ) {
                        StudioTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val state = uiState) {
                        UiState.Loading -> {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        }

                        is UiState.Error -> {
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                            )
                        }

                        is UiState.Success -> {
                            val data = state.data
                            Crossfade(targetState = currentTab, label = "tab_fade") { tab ->
                                when (tab) {
                                    StudioTab.TEMPLATES -> TemplatesScreen(
                                        data = data,
                                        onApplyTemplate = { tpl, fontOverride ->
                                            vm.applyTemplate(context, tpl, fontOverride)
                                        },
                                        onToggleFavorite = { id, fav -> vm.toggleFavorite(id, fav) },
                                        onDeleteCustom = { id -> vm.deleteCustomTemplate(id) },
                                        onNavigateToFonts = { currentTab = StudioTab.FONTS },
                                        onNavigateToCreate = { currentTab = StudioTab.CREATE }
                                    )

                                    StudioTab.FONTS -> FontsScreen(
                                        data = data,
                                        onApplyFont = { fontId -> vm.applyFont(context, fontId) },
                                        onSaveSnippet = { text, fontId -> vm.saveSnippet(text, fontId) },
                                        onDeleteSnippet = { id -> vm.deleteSnippet(id) }
                                    )

                                    StudioTab.CREATE -> CreateTemplateScreen(
                                        initialFontId = data.config.activeFontId,
                                        initialNumberRow = data.config.showNumberRow,
                                        onSaveAndApply = { name, bg, key, spec, ink, acc, brd, rad, borderOn, fId ->
                                            vm.saveAndApplyCustomTemplate(
                                                context = context,
                                                name = name,
                                                bgColorHex = bg,
                                                keyColorHex = key,
                                                specialKeyColorHex = spec,
                                                textColorHex = ink,
                                                accentColorHex = acc,
                                                borderColorHex = brd,
                                                cornerRadiusDp = rad,
                                                borderEnabled = borderOn,
                                                fontStyleId = fId,
                                                onSuccess = { currentTab = StudioTab.TEMPLATES }
                                            )
                                        }
                                    )

                                    StudioTab.KEYBOARD -> KeyboardSetupScreen(
                                        data = data,
                                        userEmail = userEmail,
                                        userDisplayName = userDisplayName,
                                        onUpdatePrefs = { numRow, haptics, sound, height, borders ->
                                            vm.updatePreferences(
                                                context = context,
                                                showNumberRow = numRow,
                                                hapticsEnabled = haptics,
                                                soundEnabled = sound,
                                                keyHeightScale = height,
                                                showBorders = borders
                                            )
                                        },
                                        onSignOut = {
                                            ImePrefsStore.clear(context)
                                            signOutGoogle(credentialManager, scope)
                                        },
                                        onDeleteAllData = {
                                            vm.deleteAllData(context) {
                                                val user = Firebase.auth.currentUser
                                                if (user != null) {
                                                    user.delete().addOnCompleteListener {
                                                        signOutGoogle(credentialManager, scope)
                                                    }
                                                } else {
                                                    signOutGoogle(credentialManager, scope)
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
