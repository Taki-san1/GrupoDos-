package com.example.dogapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.dogapp.model.Cita

@Database(entities = [Cita::class], version = 1, exportSchema = false)
abstract class DogAppDB : RoomDatabase() {
    abstract fun citaDao(): CitaDao
}
