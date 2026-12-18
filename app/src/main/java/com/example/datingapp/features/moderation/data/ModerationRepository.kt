package com.example.datingapp.features.moderation.data

import com.example.datingapp.core.Collections
import com.example.datingapp.core.utils.snapshots
import com.example.datingapp.features.moderation.domain.Report
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ModerationRepository(private val db: FirebaseFirestore) {

    private fun blocked(myUid: String): CollectionReference = db
        .collection(Collections.USERS)
        .document(myUid)
        .collection(Collections.BLOCKED)

    suspend fun report(report: Report) {
        db.collection(Collections.REPORTS).add(report.toMap()).await()
    }

    suspend fun block(myUid: String, targetUid: String) {
        blocked(myUid).document(targetUid).set(mapOf("createdAt" to FieldValue.serverTimestamp())).await()
    }

    suspend fun unblock(myUid: String, targetUid: String) {
        blocked(myUid).document(targetUid).delete().await()
    }

    suspend fun blockedIds(myUid: String): Set<String> =
        blocked(myUid).get().await().documents.map { it.id }.toSet()

    fun watchBlocked(myUid: String): Flow<Set<String>> =
        blocked(myUid).snapshots().map { snapshot -> snapshot.documents.map { it.id }.toSet() }
}
