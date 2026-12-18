package com.example.datingapp.features.discovery.data

import com.example.datingapp.core.Collections
import com.example.datingapp.core.utils.matchIdFor
import com.example.datingapp.features.profile.domain.InterestedIn
import com.example.datingapp.features.profile.domain.UserProfile
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class DiscoveryRepository(private val db: FirebaseFirestore) {

    private val users: CollectionReference get() = db.collection(Collections.USERS)

    suspend fun swipedUserIds(myUid: String): Set<String> =
        users.document(myUid).collection(Collections.SWIPES).get().await().documents.map { it.id }.toSet()

    suspend fun fetchCandidates(
        me: UserProfile,
        excludeIds: Set<String>,
        sameCityOnly: Boolean,
    ): List<UserProfile> {
        var query: Query = users
        if (me.interestedIn != InterestedIn.ANY) {
            query = query.whereEqualTo("gender", me.interestedIn.key)
        }
        if (sameCityOnly) {
            query = query.whereEqualTo("city", me.city)
        }
        val snapshot = query.limit(200).get().await()
        return snapshot.documents
            .mapNotNull { doc -> doc.data?.let { UserProfile.fromMap(doc.id, it) } }
            .filter { it.uid != me.uid }
            .filter { it.uid !in excludeIds }
            .filter { it.hasPhotos }
            .filter { it.age in me.ageMin..me.ageMax }
            .filter { it.interestedIn == InterestedIn.ANY || it.interestedIn.key == me.gender.key }
            .shuffled()
    }

    suspend fun resetSwipes(myUid: String) {
        val snapshot = users.document(myUid).collection(Collections.SWIPES).get().await()
        val batch = db.batch()
        snapshot.documents.forEach { batch.delete(it.reference) }
        batch.commit().await()
    }

    suspend fun swipe(myUid: String, targetUid: String, liked: Boolean): String? {
        if (myUid == targetUid) return null
        users.document(myUid)
            .collection(Collections.SWIPES)
            .document(targetUid)
            .set(mapOf("liked" to liked, "createdAt" to FieldValue.serverTimestamp()))
            .await()
        if (!liked) return null

        val theirSwipe = users.document(targetUid)
            .collection(Collections.SWIPES)
            .document(myUid)
            .get()
            .await()
        if (theirSwipe.getBoolean("liked") != true) return null

        val matchId = matchIdFor(myUid, targetUid)
        db.collection(Collections.MATCHES).document(matchId).set(
            mapOf(
                "users" to listOf(myUid, targetUid),
                "createdAt" to FieldValue.serverTimestamp(),
            ),
            SetOptions.merge(),
        ).await()
        return matchId
    }
}
