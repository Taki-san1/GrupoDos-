package com.example.dogapp.model

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import java.io.Serializable

/** Modelo de cita. Room genera el turno local; Firestore conserva su propio ID de documento. */
@Entity(tableName = "citas")
data class Cita(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombreMascota: String,
    val raza: String,
    val nombrePropietario: String,
    val telefono: String,
    val sintoma: String,
    val imagenUrl: String = ""
) : Serializable {
    @Ignore
    var firestoreId: String = ""
}
