package com.example.datingapp.core.utils

fun matchIdFor(uidA: String, uidB: String): String =
    if (uidA < uidB) "${uidA}_$uidB" else "${uidB}_$uidA"
