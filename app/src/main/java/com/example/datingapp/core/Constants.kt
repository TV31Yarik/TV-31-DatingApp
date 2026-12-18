package com.example.datingapp.core

import com.example.datingapp.BuildConfig

object Collections {
    const val USERS = "users"
    const val PHOTOS = "photos"
    const val SWIPES = "swipes"
    const val BLOCKED = "blocked"
    const val MATCHES = "matches"
    const val MESSAGES = "messages"
    const val REPORTS = "reports"
}

object Limits {
    const val MIN_AGE = 18
    const val MAX_AGE = 99
    const val MAX_PHOTOS = 6
    const val BIO_MAX_LENGTH = 500
    const val MESSAGE_MAX_LENGTH = 2000
    const val MAX_PHOTO_BYTES = 700 * 1024
    const val PHOTO_MAX_WIDTH = 1080
    const val PHOTO_QUALITY = 70
}

val showDemoTools: Boolean = BuildConfig.DEMO_TOOLS
