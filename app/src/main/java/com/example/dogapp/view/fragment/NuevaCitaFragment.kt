package com.example.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentNuevaCitaBinding
import com.example.dogapp.model.Cita
import com.example.dogapp.utils.Constants
import com.example.dogapp.viewmodel.DogViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NuevaCitaFragment : Fragment() {

    private var _binding: FragmentNuevaCitaBinding? = null
    private val binding get() = _binding!!

    private val dogViewModel: DogViewModel by viewModels()

    private var listaRazas: List<String> = emptyList()
    private var cargandoRazas = false
    private var cargandoOperacion = false
    private var nombreVisitado = false
    private var razaVisitada = false
    private var propietarioVisitado = false
    private var telefonoVisitado = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNuevaCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurarBotonVolver()
        configurarCampoNombre()
        configurarCampoRaza()
        configurarCampoPropietario()
        configurarCampoTelefono()
        configurarListaSintomas()
        configurarBotonGuardar()

        observarRazas()
        observarCarga()
        observarErrores()
        observarGuardado()

        solicitarRazas()
    }

    private fun configurarBotonVolver() {
        binding.btnVolver.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun configurarCampoNombre() {
        binding.etNombreMascota.setOnFocusChangeListener { _, tieneFoco ->
            if (!tieneFoco) nombreVisitado = true
            actualizarErrorNombre()
        }

        binding.etNombreMascota.addTextChangedListener {
            if (binding.etNombreMascota.hasFocus()) nombreVisitado = true
            actualizarErrorNombre()
            validarFormulario()
        }
    }

    private fun configurarCampoRaza() {
        binding.actvRaza.threshold = 2
        binding.actvRaza.setOnFocusChangeListener { _, tieneFoco ->
            if (!tieneFoco) razaVisitada = true
            actualizarErrorRaza()
        }

        binding.actvRaza.addTextChangedListener { texto ->
            if (binding.actvRaza.hasFocus()) razaVisitada = true
            val consulta = texto?.toString()?.trim().orEmpty()

            if (consulta.length >= 2 && listaRazas.isEmpty()) {
                solicitarRazas()
            }

            if (consulta.length >= 2 && listaRazas.isNotEmpty()) {
                binding.actvRaza.post {
                    if (binding.actvRaza.hasFocus() && binding.actvRaza.text.length >= 2) {
                        binding.actvRaza.showDropDown()
                    }
                }
            }

            actualizarErrorRaza()
            validarFormulario()
        }

        binding.actvRaza.setOnItemClickListener { _, _, _, _ ->
            razaVisitada = true
            actualizarErrorRaza()
            validarFormulario()
        }
    }

    private fun observarRazas() {
        dogViewModel.razas.observe(viewLifecycleOwner) { razas ->
            if (!razas.isNullOrEmpty()) {
                cargandoRazas = false
                listaRazas = razas

                val adaptador = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    listaRazas
                )
                binding.actvRaza.setAdapter(adaptador)

                if (binding.actvRaza.hasFocus() && binding.actvRaza.text.length >= 2) {
                    binding.actvRaza.post {
                        if (binding.actvRaza.hasFocus()) {
                            binding.actvRaza.showDropDown()
                        }
                    }
                }
            }

            actualizarErrorRaza()
            validarFormulario()
        }
    }

    private fun solicitarRazas() {
        if (cargandoRazas || listaRazas.isNotEmpty()) return
        cargandoRazas = true
        dogViewModel.cargarRazas()
    }

    private fun configurarCampoPropietario() {
        binding.etPropietario.setOnFocusChangeListener { _, tieneFoco ->
            if (!tieneFoco) propietarioVisitado = true
            actualizarErrorPropietario()
        }

        binding.etPropietario.addTextChangedListener {
            if (binding.etPropietario.hasFocus()) propietarioVisitado = true
            actualizarErrorPropietario()
            validarFormulario()
        }
    }

    private fun configurarCampoTelefono() {
        binding.etTelefono.setOnFocusChangeListener { _, tieneFoco ->
            if (!tieneFoco) telefonoVisitado = true
            actualizarErrorTelefono()
        }

        binding.etTelefono.addTextChangedListener {
            if (binding.etTelefono.hasFocus()) telefonoVisitado = true
            actualizarErrorTelefono()
            validarFormulario()
        }
    }

    private fun actualizarErrorNombre() {
        val nombre = binding.etNombreMascota.text?.toString()?.trim().orEmpty()
        binding.tilNombreMascota.error =
            if (nombreVisitado && nombre.isEmpty()) "Ingresa el nombre de la mascota." else null
    }

    private fun actualizarErrorRaza() {
        val raza = binding.actvRaza.text?.toString()?.trim().orEmpty()
        val razaValida = listaRazas.any { it.equals(raza, ignoreCase = true) }
        binding.tilRaza.error = when {
            !razaVisitada -> null
            raza.isEmpty() -> "Ingresa o selecciona una raza."
            listaRazas.isNotEmpty() && !razaValida -> "Selecciona una raza de las sugerencias."
            else -> null
        }
    }

    private fun actualizarErrorPropietario() {
        val propietario = binding.etPropietario.text?.toString()?.trim().orEmpty()
        binding.tilPropietario.error =
            if (propietarioVisitado && propietario.isEmpty()) "Ingresa el nombre del propietario." else null
    }

    private fun actualizarErrorTelefono() {
        val telefono = binding.etTelefono.text?.toString()?.trim().orEmpty()
        binding.tilTelefono.error =
            if (telefonoVisitado && telefono.isEmpty()) "Ingresa el teléfono de contacto." else null
    }

    private fun mostrarErroresFormulario() {
        nombreVisitado = true
        razaVisitada = true
        propietarioVisitado = true
        telefonoVisitado = true
        actualizarErrorNombre()
        actualizarErrorRaza()
        actualizarErrorPropietario()
        actualizarErrorTelefono()
    }

    private fun configurarListaSintomas() {
        val opcionesSintomas = listOf("Síntomas") + Constants.SINTOMAS
        if (binding.actvSintoma.text.isNullOrBlank()) {
            binding.actvSintoma.setText("Síntomas", false)
        }

        val adaptador = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            opcionesSintomas
        )
        binding.actvSintoma.setAdapter(adaptador)

        binding.actvSintoma.setOnClickListener {
            binding.actvSintoma.showDropDown()
        }
    }

    private fun validarFormulario(): Boolean {
        val nombre = binding.etNombreMascota.text?.toString()?.trim().orEmpty()
        val raza = binding.actvRaza.text?.toString()?.trim().orEmpty()
        val propietario = binding.etPropietario.text?.toString()?.trim().orEmpty()
        val telefono = binding.etTelefono.text?.toString()?.trim().orEmpty()

        val camposCompletos =
            nombre.isNotEmpty() &&
                nombre.length <= 15 &&
                raza.isNotEmpty() &&
                propietario.isNotEmpty() &&
                propietario.length <= 30 &&
                telefono.isNotEmpty() &&
                telefono.length <= 10 &&
                telefono.all { it.isDigit() }

        // Criterios 7 y 9: botón activo solo cuando los 4 campos están diligenciados.
        binding.btnGuardarCita.isEnabled = camposCompletos && !cargandoOperacion
        return camposCompletos
    }

    private fun configurarBotonGuardar() {
        binding.btnGuardarCita.setOnClickListener {
            mostrarErroresFormulario()

            if (!validarFormulario()) {
                return@setOnClickListener
            }

            val sintoma = binding.actvSintoma.text?.toString()?.trim().orEmpty()
            if (sintoma.isEmpty() || sintoma == "Síntomas" || sintoma !in Constants.SINTOMAS) {
                Toast.makeText(
                    requireContext(),
                    "Selecciona un síntoma",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            guardarCita(sintoma)
        }
    }

    private fun guardarCita(sintomaSeleccionado: String) {
        val nuevaCita = Cita(
            nombreMascota = binding.etNombreMascota.text.toString().trim(),
            raza = binding.actvRaza.text.toString().trim(),
            nombrePropietario = binding.etPropietario.text.toString().trim(),
            telefono = binding.etTelefono.text.toString().trim(),
            sintoma = sintomaSeleccionado
        )

        binding.btnGuardarCita.isEnabled = false
        dogViewModel.limpiarEstadoOperacion()
        dogViewModel.guardarCita(nuevaCita)
    }

    private fun observarCarga() {
        dogViewModel.isLoading.observe(viewLifecycleOwner) { cargando ->
            binding.progressRazas.visibility = if (cargando) View.VISIBLE else View.GONE
            cargandoOperacion = cargando
            validarFormulario()
        }
    }

    private fun observarErrores() {
        dogViewModel.error.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrBlank()) {
                cargandoRazas = false
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
                validarFormulario()
            }
        }
    }

    private fun observarGuardado() {
        dogViewModel.operacionCompletada.observe(viewLifecycleOwner) { completada ->
            if (completada == true) {
                Toast.makeText(
                    requireContext(),
                    "Cita guardada correctamente",
                    Toast.LENGTH_SHORT
                ).show()
                dogViewModel.limpiarEstadoOperacion()

                val navController = findNavController()
                if (navController.currentDestination?.id == R.id.nuevaCitaFragment) {
                    navController.popBackStack(R.id.homeCitasFragment, false)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
