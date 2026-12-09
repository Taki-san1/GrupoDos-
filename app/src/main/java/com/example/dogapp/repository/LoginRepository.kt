package com.example.dogapp.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * HU 1.0: Login y Registro con Firebase Authentication.
 * Hilt inyecta el FirebaseAuth que provee AppModule.
 */
class LoginRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {

    /** Criterios 10 y 11: true si Firebase encuentra el usuario con ese Email y Password. */
    suspend fun iniciarSesion(email: String, password: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                firebaseAuth.signInWithEmailAndPassword(email, password).await()
                true
            } catch (exception: Exception) {
                false
            }
        }

    /** Criterios 14 y 15: true si Firebase crea el usuario; false si ya existe o es inválido. */
    suspend fun registrarUsuario(email: String, password: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                firebaseAuth.createUserWithEmailAndPassword(email, password).await()
                true
            } catch (exception: Exception) {
                false
            }
        }
}