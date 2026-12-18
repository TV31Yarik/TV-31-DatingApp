package com.example.datingapp.app

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DISCOVERY = "discovery"
    const val MATCHES = "matches"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit-profile"
    const val CHAT = "chat/{matchId}"
    const val MATCH_ID_ARG = "matchId"

    fun chat(matchId: String) = "chat/$matchId"
}
