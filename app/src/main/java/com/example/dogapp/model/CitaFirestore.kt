package com.example.dogapp.model

/** Modelo plano que Firestore serializa; el campo id conserva el turno generado por Room. */
data class CitaFirestore(
    val id: Int = 0,
    val nombreMascota: String = "",
    val raza: String = "",
    val nombrePropietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    val imagenUrl: String = ""
) {
    fun toCita(firestoreId: String): Cita = Cita(
        id = id,
        nombreMascota = nombreMascota,
        raza = raza,
        nombrePropietario = nombrePropietario,
        telefono = telefono,
        sintoma = sintoma,
        imagenUrl = imagenUrl
    ).apply {
        this.firestoreId = firestoreId
    }

    companion object {
        fun from(cita: Cita): CitaFirestore = CitaFirestore(
            id = cita.id,
            nombreMascota = cita.nombreMascota,
            raza = cita.raza,
            nombrePropietario = cita.nombrePropietario,
            telefono = cita.telefono,
            sintoma = cita.sintoma,
            imagenUrl = cita.imagenUrl
        )
    }
}
