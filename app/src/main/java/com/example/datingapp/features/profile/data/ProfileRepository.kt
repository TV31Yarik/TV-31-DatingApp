package com.example.datingapp.features.profile.data

import com.example.datingapp.core.Collections
import com.example.datingapp.core.utils.snapshots
import com.example.datingapp.features.profile.domain.UserProfile
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ProfileRepository(private val db: FirebaseFirestore) {

    private val users: CollectionReference get() = db.collection(Collections.USERS)

    suspend fun getProfile(uid: String): UserProfile? {
        val snapshot = users.document(uid).get().await()
        val data = snapshot.data ?: return null
        return UserProfile.fromMap(uid, data)
    }

    fun watchProfile(uid: String): Flow<UserProfile?> =
        users.document(uid).snapshots().map { snapshot ->
            snapshot.data?.let { UserProfile.fromMap(snapshot.id, it) }
        }

    suspend fun saveProfile(profile: UserProfile) {
        users.document(profile.uid).set(profile.toMap(), SetOptions.merge()).await()
    }
}
