package com.example.data.remote

/**
 * Abstraction for Firebase Storage PDF datasheet resolution.
 *
 * Firebase Storage is not auto-provisioned inside the AI Studio sandbox; once enabled
 * in Firebase Console for bucket `eternal-trainer-373816.firebasestorage.app`, plug
 * FirebaseStorage.getInstance().reference.child(path).downloadUrl here.
 */
interface DatasheetStorageSource {
    val bucketName: String
    val storageConfigured: Boolean
    fun buildStorageUri(storageBucketPath: String): String
}

class PendingFirebaseStorageSource(
    override val bucketName: String = "eternal-trainer-373816.firebasestorage.app"
) : DatasheetStorageSource {
    override val storageConfigured: Boolean = false

    override fun buildStorageUri(storageBucketPath: String): String =
        "gs://$bucketName/${storageBucketPath.trimStart('/')}"
}
