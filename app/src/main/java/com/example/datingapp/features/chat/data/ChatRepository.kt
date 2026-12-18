package com.example.datingapp.features.chat.data

import com.example.datingapp.core.Collections
import com.example.datingapp.core.utils.snapshots
import com.example.datingapp.features.chat.domain.Message
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ChatRepository(private val db: FirebaseFirestore) {

    private fun match(matchId: String): DocumentReference =
        db.collection(Collections.MATCHES).document(matchId)

    fun watchMessages(matchId: String): Flow<List<Message>> =
        match(matchId)
            .collection(Collections.MESSAGES)
            .orderBy("createdAt")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.let { Message.fromMap(doc.id, it) }
                }
            }

    suspend fun sendMessage(matchId: String, senderId: String, text: String) {
        val matchRef = match(matchId)
        val batch = db.batch()
        batch.set(
            matchRef.collection(Collections.MESSAGES).document(),
            Message(id = "", senderId = senderId, text = text).toMap(),
        )
        batch.update(
            matchRef,
            mapOf(
                "lastMessage" to text,
                "lastMessageAt" to FieldValue.serverTimestamp(),
            ),
        )
        batch.commit().await()
    }
}
