package com.example.datingapp.features.moderation.domain

import com.google.firebase.firestore.FieldValue

data class Report(
    val reporterId: String,
    val targetId: String,
    val reason: String,
) {
    fun toMap(): Map<String, Any> = mapOf(
        "reporterId" to reporterId,
        "targetId" to targetId,
        "reason" to reason,
        "createdAt" to FieldValue.serverTimestamp(),
    )

    companion object {
        val reasons = listOf(
            "Фейковий профіль",
            "Образи або погрози",
            "Спам або реклама",
            "Неприйнятні фото",
            "Інше",
        )
    }
}
