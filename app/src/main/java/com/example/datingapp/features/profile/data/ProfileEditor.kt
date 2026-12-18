package com.example.datingapp.features.profile.data

import com.example.datingapp.core.photos.PhotoRepository
import com.example.datingapp.features.profile.domain.UserProfile

class ProfileEditor(
    private val profiles: ProfileRepository,
    private val photos: PhotoRepository,
) {
    suspend fun save(profile: UserProfile, photoBytes: List<ByteArray>, previousPhotoCount: Int) {
        photoBytes.forEachIndexed { i, bytes ->
            photos.savePhoto(profile.uid, i, bytes)
        }
        for (i in photoBytes.size until previousPhotoCount) {
            photos.deletePhoto(profile.uid, i)
        }
        profiles.saveProfile(profile.copy(photoCount = photoBytes.size))
    }
}
