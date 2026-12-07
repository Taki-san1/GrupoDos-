package com.example.dogapp.di

import android.content.Context
import androidx.room.Room
import com.example.dogapp.data.CitaDao
import com.example.dogapp.data.DogAppDB
import com.example.dogapp.utils.Constants
import com.example.dogapp.webservice.ApiService
import com.example.dogapp.webservice.ApiUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDogAppDB(@ApplicationContext context: Context): DogAppDB =
        Room.databaseBuilder(context, DogAppDB::class.java, Constants.NAME_BD).build()

    @Provides
    fun provideCitaDao(database: DogAppDB): CitaDao = database.citaDao()

    @Provides
    @Singleton
    fun provideApiService(): ApiService = ApiUtils.getApiService()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
}
