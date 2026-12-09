package com.example.dogapp.utils

object Constants {
    const val BASE_URL = "https://dog.ceo/api/"
    const val NAME_BD = "dogapp_db"
    const val CLAVE_CITA = "cita"
    const val CLAVE_CITA_FIRESTORE_ID = "citaFirestoreId"

    /** HU 0.1 criterio 4: tiempo que se muestra el Splash (5 segundos). */
    const val DURACION_SPLASH = 5000L

    val SINTOMAS = listOf(
        "Solo duerme",
        "No come",
        "Fractura extremidad",
        "Tiene pulgas",
        "Tiene garrapatas",
        "Bota demasiado pelo"
    )
}