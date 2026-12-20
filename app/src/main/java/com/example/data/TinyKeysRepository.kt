package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TinyKeysRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Gmail before syncing changes.")

    private fun userDocRef(uid: String) = db.collection("users").document(uid)

    fun observeUserConfig(userId: String): Flow<UserKeyboardConfig?> = flow {
        val path = "users/$userId"
        emitAll(
            userDocRef(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserKeyboardConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeCustomTemplates(userId: String): Flow<List<CustomTemplateDoc>> = flow {
        val path = "users/$userId/custom_templates"
        emitAll(
            userDocRef(userId)
                .collection("custom_templates")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomTemplateDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/favorites"
        emitAll(
            userDocRef(userId)
                .collection("favorites")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FavoriteDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.templateId.ifBlank { it.id } }.filter { it.isNotBlank() }.toSet()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSnippets(userId: String): Flow<List<SavedSnippetDoc>> = flow {
        val path = "users/$userId/saved_snippets"
        emitAll(
            userDocRef(userId)
                .collection("saved_snippets")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedSnippetDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveUserConfig(
        userId: String,
        activeTemplateId: String,
        activeFontId: String,
        keyCornerRadius: Int,
        showBorders: Boolean,
        showNumberRow: Boolean,
        hapticsEnabled: Boolean,
        soundEnabled: Boolean,
        keyHeightScale: Int,
        displayName: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val docRef = userDocRef(uid)
            val safeRadius = keyCornerRadius.coerceIn(2, 20).toLong()
            val safeHeight = keyHeightScale.coerceIn(85, 120).toLong()
            val safeName = displayName?.take(80)
            val exists = docRef.get().await().exists()
            if (exists) {
                val updateMap = mutableMapOf<String, Any>(
                    "activeTemplateId" to activeTemplateId.take(128),
                    "activeFontId" to activeFontId.take(40),
                    "keyCornerRadius" to safeRadius,
                    "showBorders" to showBorders,
                    "showNumberRow" to showNumberRow,
                    "hapticsEnabled" to hapticsEnabled,
                    "soundEnabled" to soundEnabled,
                    "keyHeightScale" to safeHeight,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeName != null) {
                    updateMap["displayName"] = safeName
                }
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "activeTemplateId" to activeTemplateId.take(128),
                    "activeFontId" to activeFontId.take(40),
                    "keyCornerRadius" to safeRadius,
                    "showBorders" to showBorders,
                    "showNumberRow" to showNumberRow,
                    "hapticsEnabled" to hapticsEnabled,
                    "soundEnabled" to soundEnabled,
                    "keyHeightScale" to safeHeight,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeName != null) {
                    createMap["displayName"] = safeName
                }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCustomTemplate(
        userId: String,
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
    ): Result<String> {
        var docPath = "users/$userId/custom_templates"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val trimmedName = name.trim().take(40)
            require(trimmedName.isNotEmpty()) { "Please enter a template name." }
            val docRef = userDocRef(uid).collection("custom_templates").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "name" to trimmedName,
                "category" to "Custom",
                "bgColorHex" to bgColorHex,
                "keyColorHex" to keyColorHex,
                "specialKeyColorHex" to specialKeyColorHex,
                "textColorHex" to textColorHex,
                "accentColorHex" to accentColorHex,
                "borderColorHex" to borderColorHex,
                "cornerRadiusDp" to cornerRadiusDp.coerceIn(2, 20).toLong(),
                "borderEnabled" to borderEnabled,
                "fontStyleId" to fontStyleId.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomTemplate(userId: String, templateId: String): Result<Unit> {
        val path = "users/$userId/custom_templates/$templateId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(templateId.isNotBlank()) { "Template ID must not be blank" }
            userDocRef(uid).collection("custom_templates").document(templateId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(userId: String, templateId: String, currentlyFavorite: Boolean): Result<Unit> {
        val safeId = templateId.trim()
        val path = "users/$userId/favorites/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(safeId.isNotBlank() && safeId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
                "Invalid template ID"
            }
            val docRef = userDocRef(uid).collection("favorites").document(safeId)
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "templateId" to safeId,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSnippet(userId: String, text: String, fontId: String): Result<Unit> {
        var docPath = "users/$userId/saved_snippets"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val trimmed = text.trim().take(500)
            require(trimmed.isNotEmpty()) { "Snippet cannot be empty." }
            val docRef = userDocRef(uid).collection("saved_snippets").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "text" to trimmed,
                    "fontId" to fontId.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSnippet(userId: String, snippetId: String): Result<Unit> {
        val path = "users/$userId/saved_snippets/$snippetId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(snippetId.isNotBlank()) { "Snippet ID must not be blank" }
            userDocRef(uid).collection("saved_snippets").document(snippetId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = userDocRef(uid)
            val subCollections = listOf("custom_templates", "favorites", "saved_snippets")
            subCollections.forEach { name ->
                val docs = userRef.collection(name).get().await()
                docs.documents.forEach { doc ->
                    doc.reference.delete().await()
                }
            }
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
