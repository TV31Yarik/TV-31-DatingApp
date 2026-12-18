package com.example.datingapp.core.photos

import android.util.Base64
import com.example.datingapp.core.Collections
import com.example.datingapp.core.Limits
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class PhotoTooLargeException : Exception("Фото завелике. Оберіть інше або зменшіть його.")

class PhotoRepository(private val db: FirebaseFirestore) {

    private fun doc(uid: String, index: Int): DocumentReference = db
        .collection(Collections.USERS)
        .document(uid)
        .collection(Collections.PHOTOS)
        .document(index.toString())

    suspend fun savePhoto(uid: String, index: Int, bytes: ByteArray) {
        if (bytes.size > Limits.MAX_PHOTO_BYTES) throw PhotoTooLargeException()
        doc(uid, index).set(
            mapOf(
                "data" to Base64.encodeToString(bytes, Base64.NO_WRAP),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun loadPhoto(uid: String, index: Int): ByteArray? {
        val data = doc(uid, index).get().await().getString("data") ?: return null
        return Base64.decode(data, Base64.DEFAULT)
    }

    suspend fun deletePhoto(uid: String, index: Int) {
        doc(uid, index).delete().await()
    }
}
