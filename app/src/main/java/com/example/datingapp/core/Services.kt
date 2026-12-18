package com.example.datingapp.core

import com.example.datingapp.core.photos.PhotoRepository
import com.example.datingapp.features.auth.data.AuthRepository
import com.example.datingapp.features.chat.data.ChatRepository
import com.example.datingapp.features.discovery.data.DiscoveryRepository
import com.example.datingapp.features.matches.data.MatchesRepository
import com.example.datingapp.features.moderation.data.ModerationRepository
import com.example.datingapp.features.profile.data.ProfileEditor
import com.example.datingapp.features.profile.data.ProfileRepository
import com.example.datingapp.features.profile.data.TestDataSeeder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object Services {
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    val authRepository by lazy { AuthRepository(auth) }
    val photoRepository by lazy { PhotoRepository(db) }
    val profileRepository by lazy { ProfileRepository(db) }
    val profileEditor by lazy { ProfileEditor(profileRepository, photoRepository) }
    val discoveryRepository by lazy { DiscoveryRepository(db) }
    val matchesRepository by lazy { MatchesRepository(db) }
    val chatRepository by lazy { ChatRepository(db) }
    val moderationRepository by lazy { ModerationRepository(db) }
    val testDataSeeder by lazy { TestDataSeeder() }

    val currentUid: String? get() = auth.currentUser?.uid
}
