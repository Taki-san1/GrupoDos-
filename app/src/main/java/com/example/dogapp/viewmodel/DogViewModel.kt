package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.DogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class DogViewModel @Inject constructor(
    private val repository: DogRepository
) : ViewModel() {

    val citas: LiveData<List<Cita>> = repository.citas
    val cargandoCitas: LiveData<Boolean> = repository.cargandoCitas
    val errorObservacionCitas: LiveData<String?> = repository.errorObservacionCitas
    private val _razas = MutableLiveData<List<String>>()
    val razas: LiveData<List<String>> = _razas
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    private val _operacionCompletada = MutableLiveData(false)
    val operacionCompletada: LiveData<Boolean> = _operacionCompletada

    fun cargarRazas() = ejecutarOperacion {
        _razas.value = repository.obtenerRazas()
    }

    fun obtenerCita(firestoreId: String, alObtener: (Cita?) -> Unit) = ejecutarOperacion {
        alObtener(repository.obtenerCita(firestoreId))
    }

    fun guardarCita(cita: Cita) = ejecutarOperacion {
        repository.guardarCita(cita)
        _operacionCompletada.value = true
    }

    fun actualizarCita(cita: Cita) = ejecutarOperacion {
        repository.actualizarCita(cita)
        _operacionCompletada.value = true
    }

    fun eliminarCita(cita: Cita) = ejecutarOperacion {
        repository.eliminarCita(cita)
        _operacionCompletada.value = true
    }

    fun limpiarEstadoOperacion() {
        _operacionCompletada.value = false
        _error.value = null
    }

    private fun ejecutarOperacion(operacion: suspend () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                operacion()
            } catch (exception: Exception) {
                _error.value = exception.message ?: "Ocurrió un error inesperado."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
