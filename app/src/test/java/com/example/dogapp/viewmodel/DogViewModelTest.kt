package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.DogRepository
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
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class DogViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: DogRepository
    private lateinit var viewModel: DogViewModel

    @Before
    fun setUp() {
        repository = mock()
        whenever(repository.citas).thenReturn(MutableLiveData(emptyList()))
        whenever(repository.cargandoCitas).thenReturn(MutableLiveData(false))
        whenever(repository.errorObservacionCitas).thenReturn(MutableLiveData<String?>(null))
        viewModel = DogViewModel(repository)
    }

    @Test
    fun cargarRazas_publicaLaListaRecibidaDelRepositorio() =
        runTest(mainDispatcherRule.dispatcher) {
            val razas = listOf("beagle", "labrador")
            whenever(repository.obtenerRazas()).thenReturn(razas)

            viewModel.cargarRazas()
            advanceUntilIdle()

            assertEquals(razas, viewModel.razas.value)
            assertFalse(viewModel.isLoading.value ?: true)
            assertNull(viewModel.error.value)
        }

    @Test
    fun cargarRazas_siRepositorioFalla_publicaErrorYDetieneLaCarga() =
        runTest(mainDispatcherRule.dispatcher) {
            whenever(repository.obtenerRazas()).thenThrow(IllegalStateException("Sin conexión"))

            viewModel.cargarRazas()
            advanceUntilIdle()

            assertEquals("Sin conexión", viewModel.error.value)
            assertFalse(viewModel.isLoading.value ?: true)
        }

    @Test
    fun guardarCita_marcaLaOperacionComoCompletada() =
        runTest(mainDispatcherRule.dispatcher) {
            val cita = citaDePrueba()
            whenever(repository.guardarCita(cita)).thenReturn(cita)

            viewModel.guardarCita(cita)
            advanceUntilIdle()

            assertTrue(viewModel.operacionCompletada.value == true)
            assertNull(viewModel.error.value)
        }

    @Test
    fun actualizarCita_marcaLaOperacionComoCompletada() =
        runTest(mainDispatcherRule.dispatcher) {
            val cita = citaDePrueba()
            whenever(repository.actualizarCita(cita)).thenReturn(cita)

            viewModel.actualizarCita(cita)
            advanceUntilIdle()

            assertTrue(viewModel.operacionCompletada.value == true)
            assertNull(viewModel.error.value)
        }

    @Test
    fun eliminarCita_marcaLaOperacionComoCompletada() =
        runTest(mainDispatcherRule.dispatcher) {
            val cita = citaDePrueba()
            whenever(repository.eliminarCita(cita)).thenReturn(Unit)

            viewModel.eliminarCita(cita)
            advanceUntilIdle()

            assertTrue(viewModel.operacionCompletada.value == true)
            assertNull(viewModel.error.value)
        }

    @Test
    fun obtenerCita_entregaLaCitaAlCallback() = runTest(mainDispatcherRule.dispatcher) {
        val cita = citaDePrueba()
        whenever(repository.obtenerCita(cita.firestoreId)).thenReturn(cita)
        var resultado: Cita? = null

        viewModel.obtenerCita(cita.firestoreId) { resultado = it }
        advanceUntilIdle()

        assertEquals(cita, resultado)
    }

    @Test
    fun limpiarEstadoOperacion_borraElErrorYElIndicadorDeCompletado() =
        runTest(mainDispatcherRule.dispatcher) {
            whenever(repository.obtenerRazas()).thenThrow(IllegalStateException("Sin conexión"))
            viewModel.cargarRazas()
            advanceUntilIdle()
            assertEquals("Sin conexión", viewModel.error.value)

            viewModel.limpiarEstadoOperacion()

            assertNull(viewModel.error.value)
            assertFalse(viewModel.operacionCompletada.value ?: true)
        }

    private fun citaDePrueba() = Cita(
        id = 1,
        nombreMascota = "Luna",
        raza = "beagle",
        nombrePropietario = "Santiago",
        telefono = "3001234567",
        sintoma = "Control general"
    ).apply {
        firestoreId = "cita-documento-1"
    }
}
