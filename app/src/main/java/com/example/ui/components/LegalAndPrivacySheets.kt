package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class LegalDocument {
    PRIVACY_POLICY,
    TERMS_OF_SERVICE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocumentSheet(
    document: LegalDocument,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (document == LegalDocument.PRIVACY_POLICY) {
                        Icons.Rounded.Shield
                    } else {
                        Icons.Rounded.Description
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (document == LegalDocument.PRIVACY_POLICY) {
                            "Privacy Policy"
                        } else {
                            "Terms & Conditions"
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "TinyKeys · Effective December 2026",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (document == LegalDocument.PRIVACY_POLICY) {
                LegalSection(
                    title = "1. Zero Keylogging Guarantee",
                    body = "TinyKeys never reads, records, logs, stores, or transmits anything you type on the keyboard. All keystrokes go directly from your touch to the active app on your phone."
                )
                LegalSection(
                    title = "2. Automatic Password Protection",
                    body = "When you tap any password, PIN, or security input field, TinyKeys automatically switches to plain standard characters and locks tiny Unicode styling off until you leave that field."
                )
                LegalSection(
                    title = "3. What Data We Store",
                    body = "Only the customization data you intentionally choose to save is synced privately to your Gmail account: your active keyboard template, tiny font preference, layout toggles, bookmarked favorites, custom themes you create, and snippets you explicitly tap Save on."
                )
                LegalSection(
                    title = "4. Gmail Sign-In Only",
                    body = "Authentication uses Google Sign-In exclusively via Android Credential Manager. TinyKeys never sees or stores your Google password."
                )
                LegalSection(
                    title = "5. Private Cloud Isolation",
                    body = "Your saved keyboard preferences and custom templates are isolated strictly to your own account ID. Other users cannot view, list, edit, or delete your data."
                )
                LegalSection(
                    title = "6. Permissions & No Tracking",
                    body = "TinyKeys requests only Internet (for cloud theme sync and Google Sign-In) and Vibrate (for optional haptic taps). It never requests Contacts, Camera, Microphone, Location, SMS, or Storage permissions, and includes no ads or third-party trackers."
                )
                LegalSection(
                    title = "7. Device Backups Disabled",
                    body = "Automatic cloud backups and device transfers are disabled so app preferences stay confined to your device and your signed-in account."
                )
                LegalSection(
                    title = "8. One-Tap Data Deletion",
                    body = "You can permanently delete all your saved themes, favorites, snippets, and account preferences at any time from the Keyboard tab using 'Delete Account & Data'. Signing out also wipes local keyboard theme cache immediately."
                )
            } else {
                LegalSection(
                    title = "1. Acceptance of Terms",
                    body = "By signing in with Gmail and using TinyKeys, you agree to these Terms & Conditions. If you do not agree, please do not sign in or use the app."
                )
                LegalSection(
                    title = "2. Use of the Keyboard & Fonts",
                    body = "TinyKeys provides customizable keyboard themes and Unicode character styles for personal communication. Unicode styled letters are rendered by each receiving app and device font."
                )
                LegalSection(
                    title = "3. Your Custom Themes & Content",
                    body = "You remain responsible for any custom template names or text snippets you choose to save to your account. Please do not store passwords, payment numbers, or sensitive secrets inside saved snippets."
                )
                LegalSection(
                    title = "4. Account & Security",
                    body = "TinyKeys uses Google Sign-In only. Keep your Google account secure, as access to your TinyKeys cloud library is tied to your Gmail identity."
                )
                LegalSection(
                    title = "5. Availability & Warranty",
                    body = "TinyKeys is provided \"as is\" without warranties of uninterrupted availability. You may stop using the app, switch back to your default Android keyboard, or delete your account data at any time."
                )
                LegalSection(
                    title = "6. Updates to These Terms",
                    body = "These terms and the privacy policy may be updated periodically to reflect new features or safety improvements. Continued use of TinyKeys after updates indicates acceptance."
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Close")
            }
        }
    }
}

@Composable
private fun LegalSection(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DeleteAccountConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Delete account & all data?") },
        text = {
            Text(
                "This permanently removes all your custom keyboard templates, favorites, saved snippets, and preferences from the cloud and clears local keyboard cache. This cannot be undone."
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Delete Everything")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
