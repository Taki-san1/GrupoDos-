package com.example.dogapp.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.dogapp.data.CitaDao
import com.example.dogapp.model.BreedsResponse
import com.example.dogapp.model.Cita
import com.example.dogapp.model.CitaFirestore
import com.example.dogapp.model.DogImageResponse
import com.example.dogapp.webservice.ApiService
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Coordina las citas de Firestore, el turno local de Room y la API Dog CEO. */
class DogRepository @Inject constructor(
    private val citaDao: CitaDao,
    private val apiService: ApiService,
    private val firestore: FirebaseFirestore
) {
    private val coleccionCitas = firestore.collection("citas")

    private val citasFirestore = FirestoreCitasLiveData(coleccionCitas)
    val citas: LiveData<List<Cita>> = citasFirestore
    val cargandoCitas: LiveData<Boolean> = citasFirestore.cargando
    val errorObservacionCitas: LiveData<String?> = citasFirestore.error

    suspend fun obtenerCita(firestoreId: String): Cita? = withContext(Dispatchers.IO) {
        require(firestoreId.isNotBlank()) { "No se recibió el identificador de Firestore." }
        val documento = coleccionCitas.document(firestoreId).get().await()
        documento.toObject(CitaFirestore::class.java)?.toCita(documento.id)
    }

    suspend fun obtenerRazas(): List<String> = withContext(Dispatchers.IO) {
        val response = apiService.obtenerRazas()
        val data: BreedsResponse = response.body()
            ?.takeIf { response.isSuccessful && it.estado == "success" }
            ?: error("No fue posible consultar las razas (${response.code()}).")

        data.razas.flatMap { (raza, subrazas) ->
            listOf(raza) + subrazas.map { subraza -> "$subraza $raza" }
        }.sorted()
    }

    suspend fun guardarCita(cita: Cita): Cita = withContext(Dispatchers.IO) {
        val citaConImagen = cita.copy(imagenUrl = consultarImagen(cita.raza))
        val id = citaDao.insertar(citaConImagen)
        val citaConTurno = citaConImagen.copy(id = id.toInt())
        val documento = coleccionCitas.document()
        try {
            documento.set(CitaFirestore.from(citaConTurno)).await()
            citaConTurno.apply { firestoreId = documento.id }
        } catch (exception: Exception) {
            citaDao.eliminar(citaConTurno)
            throw exception
        }
    }

    suspend fun actualizarCita(cita: Cita): Cita = withContext(Dispatchers.IO) {
        val citaConImagen = cita.copy(imagenUrl = consultarImagen(cita.raza)).apply {
            firestoreId = cita.firestoreId
        }
        val firestoreId = cita.firestoreId.takeIf { it.isNotBlank() }
            ?: error("La cita no tiene identificador de Firestore.")
        coleccionCitas.document(firestoreId)
            .set(CitaFirestore.from(citaConImagen))
            .await()
        citaDao.actualizar(citaConImagen)
        citaConImagen
    }

    suspend fun eliminarCita(cita: Cita) = withContext(Dispatchers.IO) {
        val firestoreId = cita.firestoreId.takeIf { it.isNotBlank() }
            ?: error("La cita no tiene identificador de Firestore.")
        coleccionCitas.document(firestoreId).delete().await()
        citaDao.eliminar(cita)
    }

    private suspend fun consultarImagen(nombreRaza: String): String {
        val razas = cargarRazas().razas
        val seleccion = nombreRaza.trim().lowercase()
        val subrazaYraza = razas.entries
            .asSequence()
            .flatMap { (raza, subrazas) -> subrazas.asSequence().map { it to raza } }
            .firstOrNull { (subraza, raza) -> "$subraza $raza" == seleccion }

        val response = if (subrazaYraza != null) {
            apiService.obtenerImagenSubraza(subrazaYraza.second, subrazaYraza.first)
        } else {
            val raza = razas.keys.firstOrNull { it.equals(seleccion, ignoreCase = true) }
                ?: error("Selecciona una raza de la lista.")
            apiService.obtenerImagenRaza(raza)
        }

        val data: DogImageResponse = response.body()
            ?.takeIf { response.isSuccessful && it.estado == "success" }
            ?: error("No fue posible cargar la imagen de la raza (${response.code()}).")
        return data.imagenUrl
    }

    private suspend fun cargarRazas(): BreedsResponse {
        val response = apiService.obtenerRazas()
        return response.body()
            ?.takeIf { response.isSuccessful && it.estado == "success" }
            ?: error("No fue posible consultar las razas (${response.code()}).")
    }
}

/** Observa Firestore mientras haya pantallas activas y entrega sus cambios como LiveData. */
private class FirestoreCitasLiveData(
    private val coleccionCitas: CollectionReference
) : LiveData<List<Cita>>() {
    private val _cargando = MutableLiveData(true)
    val cargando: LiveData<Boolean> = _cargando
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    private var listener: ListenerRegistration? = null

    override fun onActive() {
        super.onActive()
        if (listener != null) return
        _cargando.value = true

        listener = coleccionCitas
            .orderBy("id", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    _cargando.postValue(false)
                    _error.postValue(
                        exception.message ?: "No fue posible observar las citas en Firestore."
                    )
                    return@addSnapshotListener
                }

                _cargando.postValue(false)
                _error.postValue(null)
                val lista = snapshot?.documents.orEmpty().mapNotNull { documento ->
                    documento.toObject(CitaFirestore::class.java)?.toCita(documento.id)
                }
                postValue(lista)
            }
    }

    override fun onInactive() {
        listener?.remove()
        listener = null
        super.onInactive()
    }
}
