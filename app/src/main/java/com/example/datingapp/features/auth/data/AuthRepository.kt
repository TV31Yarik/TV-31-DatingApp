package com.example.datingapp.features.auth.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

class AuthRepository(private val auth: FirebaseAuth) {

    fun uidChanges(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    fun signOut() = auth.signOut()
}

fun authErrorMessage(e: Exception): String = when (e) {
    is FirebaseAuthWeakPasswordException -> "Занадто простий пароль"
    is FirebaseAuthUserCollisionException -> "Акаунт з таким email вже існує"
    is FirebaseAuthInvalidUserException -> "Невірний email або пароль"
    is FirebaseAuthInvalidCredentialsException ->
        if (e.errorCode == "ERROR_INVALID_EMAIL") "Некоректний email" else "Невірний email або пароль"
    is FirebaseTooManyRequestsException -> "Забагато спроб. Спробуйте пізніше"
    is FirebaseNetworkException -> "Немає зʼєднання з інтернетом"
    else -> "Помилка: ${e.message ?: e.javaClass.simpleName}"
}
