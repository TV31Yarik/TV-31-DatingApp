package com.example.datingapp.features.profile.domain

import com.example.datingapp.core.Limits
import com.example.datingapp.core.utils.ageFromBirthDate
import com.example.datingapp.core.utils.toLocalDate
import com.example.datingapp.core.utils.toTimestamp
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import java.time.LocalDate

enum class Gender(val key: String, val label: String) {
    MALE("male", "Чоловік"),
    FEMALE("female", "Жінка"),
    OTHER("other", "Інше");

    companion object {
        fun fromKey(key: Any?): Gender = entries.firstOrNull { it.key == key } ?: OTHER
    }
}

enum class InterestedIn(val key: String, val label: String) {
    MALE("male", "Чоловіків"),
    FEMALE("female", "Жінок"),
    ANY("any", "Усіх");

    companion object {
        fun fromKey(key: Any?): InterestedIn = entries.firstOrNull { it.key == key } ?: ANY
    }
}

data class UserProfile(
    val uid: String,
    val name: String,
    val birthDate: LocalDate,
    val gender: Gender,
    val interestedIn: InterestedIn,
    val city: String,
    val bio: String = "",
    val interests: List<String> = emptyList(),
    val photoCount: Int = 0,
    val ageMin: Int = Limits.MIN_AGE,
    val ageMax: Int = Limits.MAX_AGE,
    val createdAt: Timestamp? = null,
) {
    val age: Int get() = ageFromBirthDate(birthDate)

    val hasPhotos: Boolean get() = photoCount > 0

    fun toMap(): Map<String, Any?> = mapOf(
        "name" to name,
        "birthDate" to birthDate.toTimestamp(),
        "gender" to gender.key,
        "interestedIn" to interestedIn.key,
        "city" to city,
        "bio" to bio,
        "interests" to interests,
        "photoCount" to photoCount,
        "ageMin" to ageMin,
        "ageMax" to ageMax,
        "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
    )

    companion object {
        fun fromMap(uid: String, map: Map<String, Any?>): UserProfile = UserProfile(
            uid = uid,
            name = map["name"] as? String ?: "",
            birthDate = (map["birthDate"] as? Timestamp)?.toLocalDate() ?: LocalDate.of(2000, 1, 1),
            gender = Gender.fromKey(map["gender"]),
            interestedIn = InterestedIn.fromKey(map["interestedIn"]),
            city = map["city"] as? String ?: "",
            bio = map["bio"] as? String ?: "",
            interests = (map["interests"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            photoCount = (map["photoCount"] as? Number)?.toInt() ?: 0,
            ageMin = (map["ageMin"] as? Number)?.toInt() ?: Limits.MIN_AGE,
            ageMax = (map["ageMax"] as? Number)?.toInt() ?: Limits.MAX_AGE,
            createdAt = map["createdAt"] as? Timestamp,
        )
    }
}
