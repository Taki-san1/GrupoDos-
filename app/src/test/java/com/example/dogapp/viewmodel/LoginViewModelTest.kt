package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.repository.LoginRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/** Pruebas de la HU 1.0: Login y Registro. */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: LoginRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        repository = mock()
        viewModel = LoginViewModel(repository)
    }

    @Test
    fun validarCampos_conEmailYPasswordLlenos_habilitaLosBotones() {
        viewModel.validarCampos("sebastian@gmail.com", "123456")

        assertTrue(viewModel.camposLlenos.value == true)
    }

    @Test
    fun validarCampos_sinEmail_dejaLosBotonesInactivos() {
        viewModel.validarCampos("", "123456")

        assertFalse(viewModel.camposLlenos.value ?: true)
    }

    @Test
    fun validarCampos_sinPassword_dejaLosBotonesInactivos() {
        viewModel.validarCampos("sebastian@gmail.com", "")

        assertFalse(viewModel.camposLlenos.value ?: true)
    }

    @Test
    fun iniciarSesion_conUsuarioRegistrado_publicaLoginExitoso() =
        runTest(mainDispatcherRule.dispatcher) {
            whenever(repository.iniciarSesion("sebastian@gmail.com", "123456")).thenReturn(true)

            viewModel.iniciarSesion("sebastian@gmail.com", "123456")
            advanceUntilIdle()

            assertEquals(true, viewModel.resultadoLogin.value)
            assertFalse(viewModel.isLoading.value ?: true)
        }

    @Test
    fun iniciarSesion_sinRegistroPrevio_publicaLoginIncorrecto() =
        runTest(mainDispatcherRule.dispatcher) {
            whenever(repository.iniciarSesion("nadie@gmail.com", "111111")).thenReturn(false)

            viewModel.iniciarSesion("nadie@gmail.com", "111111")
            advanceUntilIdle()

            assertEquals(false, viewModel.resultadoLogin.value)
            assertFalse(viewModel.isLoading.value ?: true)
        }

    @Test
    fun iniciarSesion_quitaLosEspaciosDelEmailAntesDeValidar() =
        runTest(mainDispatcherRule.dispatcher) {
            whenever(repository.iniciarSesion("sebastian@gmail.com", "123456")).thenReturn(true)

            viewModel.iniciarSesion("  sebastian@gmail.com ", "123456")
            advanceUntilIdle()

            verify(repository).iniciarSesion("sebastian@gmail.com", "123456")
        }

    @Test
    fun registrarUsuario_nuevo_publicaRegistroExitoso() =
        runTest(mainDispatcherRule.dispatcher) {
            whenever(repository.registrarUsuario("nuevo@gmail.com", "654321")).thenReturn(true)

            viewModel.registrarUsuario("nuevo@gmail.com", "654321")
            advanceUntilIdle()

            assertEquals(true, viewModel.resultadoRegistro.value)
            assertFalse(viewModel.isLoading.value ?: true)
        }

    @Test
    fun registrarUsuario_existente_publicaErrorEnElRegistro() =
        runTest(mainDispatcherRule.dispatcher) {
            whenever(repository.registrarUsuario("sebastian@gmail.com", "123456")).thenReturn(false)

            viewModel.registrarUsuario("sebastian@gmail.com", "123456")
            advanceUntilIdle()

            assertEquals(false, viewModel.resultadoRegistro.value)
        }

    @Test
    fun limpiarResultados_borraLosResultadosDeLoginYRegistro() =
        runTest(mainDispatcherRule.dispatcher) {
            whenever(repository.iniciarSesion("a@gmail.com", "123456")).thenReturn(false)
            whenever(repository.registrarUsuario("a@gmail.com", "123456")).thenReturn(false)
            viewModel.iniciarSesion("a@gmail.com", "123456")
            viewModel.registrarUsuario("a@gmail.com", "123456")
            advanceUntilIdle()

            viewModel.limpiarResultados()

            assertNull(viewModel.resultadoLogin.value)
            assertNull(viewModel.resultadoRegistro.value)
        }
}