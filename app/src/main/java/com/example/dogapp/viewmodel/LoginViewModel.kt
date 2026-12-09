package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogapp.repository.LoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** HU 1.0: estado de la ventana Login y Registro. */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: LoginRepository
) : ViewModel() {

    /** Criterios 8, 9, 12 y 13: true cuando Email y Password están llenos. */
    private val _camposLlenos = MutableLiveData(false)
    val camposLlenos: LiveData<Boolean> = _camposLlenos

    /** Criterios 10 y 11: true = login exitoso, false = "Login incorrecto", null = sin resultado. */
    private val _resultadoLogin = MutableLiveData<Boolean?>()
    val resultadoLogin: LiveData<Boolean?> = _resultadoLogin

    /** Criterios 14 y 15: true = registro exitoso, false = "Error en el registro", null = sin resultado. */
    private val _resultadoRegistro = MutableLiveData<Boolean?>()
    val resultadoRegistro: LiveData<Boolean?> = _resultadoRegistro

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun validarCampos(email: String, password: String) {
        _camposLlenos.value = email.isNotBlank() && password.isNotBlank()
    }

    fun iniciarSesion(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _resultadoLogin.value = repository.iniciarSesion(email.trim(), password)
            _isLoading.value = false
        }
    }

    fun registrarUsuario(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _resultadoRegistro.value = repository.registrarUsuario(email.trim(), password)
            _isLoading.value = false
        }
    }

    /** Se llama después de mostrar un resultado para que no se repita al volver a la pantalla. */
    fun limpiarResultados() {
        _resultadoLogin.value = null
        _resultadoRegistro.value = null
    }
}