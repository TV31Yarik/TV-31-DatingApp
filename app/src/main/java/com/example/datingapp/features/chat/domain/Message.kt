package com.example.datingapp.features.chat.domain

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue

data class Message(
    val id: String,
    val senderId: String,
    val text: String,
    val createdAt: Timestamp? = null,
) {
    fun isMine(myUid: String): Boolean = senderId == myUid

    fun toMap(): Map<String, Any> = mapOf(
        "senderId" to senderId,
        "text" to text,
        "createdAt" to FieldValue.serverTimestamp(),
    )

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): Message = Message(
            id = id,
            senderId = map["senderId"] as? String ?: "",
            text = map["text"] as? String ?: "",
            createdAt = map["createdAt"] as? Timestamp,
        )
    }
}
