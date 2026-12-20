package com.example.data.remote

import com.example.data.local.AnalysisHistoryEntity
import com.example.data.model.CompatibilityStatus
import com.example.data.model.FirestoreAnalysisRecord
import com.example.data.model.FirestoreCompatibilityNote
import com.example.data.model.FirestoreDatasheetBookmark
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

/**
 * Handles user-isolated cloud synchronization via Firebase Firestore using the provisioned
 * named database ID injected at construction time.
 */
class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "item_${System.currentTimeMillis()}" }

    fun observeAnalyses(userId: String): Flow<List<FirestoreAnalysisRecord>> = flow {
        val path = "users/$userId/analyses"
        emitAll(
            db.collection("users").document(userId).collection("analyses")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreAnalysisRecord::class.java,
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

    fun observeBookmarks(userId: String): Flow<List<FirestoreDatasheetBookmark>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreDatasheetBookmark::class.java,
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

    fun observeCompatibilityNotes(userId: String): Flow<List<FirestoreCompatibilityNote>> = flow {
        val path = "users/$userId/compatibility_notes"
        emitAll(
            db.collection("users").document(userId).collection("compatibility_notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreCompatibilityNote::class.java,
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

    suspend fun uploadAnalysis(entity: AnalysisHistoryEntity): Result<Unit> {
        val docId = sanitizeDocId(entity.id)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/analyses/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("analyses").document(docId)
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "fileName" to entity.fileName.take(255),
                "fileType" to entity.fileType,
                "fileSizeBytes" to entity.fileSizeBytes.coerceAtLeast(0L),
                "sha256Checksum" to entity.sha256Checksum.take(128).ifBlank { "unknown" },
                "mimeType" to entity.mimeType.take(128),
                "headerHexPreview" to entity.headerHexPreview.take(1024),
                "detectedSignature" to entity.detectedSignature.take(512),
                "parserStatus" to entity.parserStatus,
                "compatibilityStatus" to CompatibilityStatus.fromRaw(entity.compatibilityStatus).name,
                "notes" to entity.notes.take(2000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAnalysisNotes(analysisId: String, notes: String): Result<Unit> {
        val docId = sanitizeDocId(analysisId)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/analyses/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("analyses").document(docId)
            path = ref.path
            ref.update(
                mapOf(
                    "notes" to notes.take(2000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnalysis(analysisId: String): Result<Unit> {
        val docId = sanitizeDocId(analysisId)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/analyses/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("analyses").document(docId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun setBookmark(
        datasheetId: String,
        partNumber: String,
        category: String,
        bookmarked: Boolean,
        note: String = ""
    ): Result<Unit> {
        val docId = sanitizeDocId(datasheetId)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("bookmarks").document(docId)
            path = ref.path
            if (bookmarked) {
                val payload = mapOf(
                    "userId" to uid,
                    "datasheetId" to datasheetId.take(128),
                    "partNumber" to partNumber.take(128),
                    "category" to category,
                    "note" to note.take(1000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addCompatibilityNote(
        recordId: String,
        targetIcPart: String,
        deviceModel: String,
        status: CompatibilityStatus,
        evidenceSummary: String
    ): Result<Unit> {
        val noteId = sanitizeDocId("note_${recordId}_${System.currentTimeMillis()}")
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/compatibility_notes/$noteId"
        return try {
            val uid = requireUserId()
            require(evidenceSummary.isNotBlank()) { "Evidence summary cannot be blank." }
            val ref = db.collection("users").document(uid).collection("compatibility_notes").document(noteId)
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "recordId" to recordId.take(128),
                "targetIcPart" to targetIcPart.take(128),
                "deviceModel" to deviceModel.take(128),
                "status" to status.name,
                "evidenceSummary" to evidenceSummary.take(2000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
