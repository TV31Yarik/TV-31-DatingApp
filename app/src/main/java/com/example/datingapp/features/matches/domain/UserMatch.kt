package com.example.datingapp.features.matches.domain

import com.google.firebase.Timestamp

data class UserMatch(
    val id: String,
    val users: List<String>,
    val createdAt: Timestamp? = null,
    val lastMessage: String? = null,
    val lastMessageAt: Timestamp? = null,
) {
    fun otherUserId(myUid: String): String = users.firstOrNull { it != myUid } ?: myUid

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): UserMatch = UserMatch(
            id = id,
            users = (map["users"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            createdAt = map["createdAt"] as? Timestamp,
            lastMessage = map["lastMessage"] as? String,
            lastMessageAt = map["lastMessageAt"] as? Timestamp,
        )

        fun fromId(matchId: String): UserMatch = UserMatch(id = matchId, users = matchId.split("_"))
    }
}
