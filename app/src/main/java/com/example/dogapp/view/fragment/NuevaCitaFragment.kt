
package com.example.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import dagger.hilt.android.AndroidEntryPoint
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.dogapp.databinding.FragmentNuevaCitaBinding
import com.example.dogapp.model.Cita
import com.example.dogapp.utils.Constants
import com.example.dogapp.viewmodel.DogViewModel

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
        _binding = FragmentNuevaCitaBinding.inflate(
            inflater,
            container,
            false
        )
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

    // Regresar al Home de citas
    private fun configurarBotonVolver() {
        binding.btnVolver.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    // HU 3.2: Nombre de la mascota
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

    // HU 3.3: Selección de raza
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

                if (binding.actvRaza.text.length >= 2) {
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

    // HU 3.4: Nombre del propietario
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

    // HU 3.4: Teléfono de contacto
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
        binding.tilRaza.error =
            if (razaVisitada && !razaValida) "Selecciona una raza de las sugerencias." else null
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

    // HU 3.4: Selector de síntomas
    private fun configurarListaSintomas() {

        val adaptador = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            Constants.SINTOMAS
        )

        binding.actvSintoma.setAdapter(adaptador)

        binding.actvSintoma.setOnClickListener {
            binding.actvSintoma.showDropDown()
        }
    }

    // HU 3.5: Validación de los campos obligatorios
    private fun validarFormulario(): Boolean {

        val nombre = binding.etNombreMascota.text
            ?.toString()?.trim().orEmpty()

        val raza = binding.actvRaza.text
            ?.toString()?.trim().orEmpty()

        val propietario = binding.etPropietario.text
            ?.toString()?.trim().orEmpty()

        val telefono = binding.etTelefono.text
            ?.toString()?.trim().orEmpty()

        val razaValida = listaRazas.any {
            it.equals(raza, ignoreCase = true)
        }

        val camposCompletos =
            nombre.isNotEmpty() &&
            nombre.length <= 15 &&
            razaValida &&
            propietario.isNotEmpty() &&
            propietario.length <= 30 &&
            telefono.isNotEmpty() &&
            telefono.all { it.isDigit() } &&
            telefono.length <= 10

        binding.btnGuardarCita.isEnabled = !cargandoOperacion
        return camposCompletos
    }

    private fun configurarBotonGuardar() {

        binding.btnGuardarCita.setOnClickListener {

            mostrarErroresFormulario()

            if (!validarFormulario()) {
                return@setOnClickListener
            }

            val sintoma = binding.actvSintoma.text
                ?.toString()?.trim().orEmpty()

            if (sintoma !in Constants.SINTOMAS) {
                Toast.makeText(
                    requireContext(),
                    "Selecciona un síntoma",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            guardarCita()
        }
    }

    // HU 3.5: ViewModel coordina el guardado; Room genera el turno y Firestore persiste la cita.
    private fun guardarCita() {

        val nuevaCita = Cita(
            nombreMascota = binding.etNombreMascota.text
                .toString().trim(),

            raza = binding.actvRaza.text
                .toString().trim(),

            nombrePropietario = binding.etPropietario.text
                .toString().trim(),

            telefono = binding.etTelefono.text
                .toString().trim(),

            sintoma = binding.actvSintoma.text
                .toString().trim()
        )

        binding.btnGuardarCita.isEnabled = false

        dogViewModel.limpiarEstadoOperacion()
        dogViewModel.guardarCita(nuevaCita)
    }

    private fun observarCarga() {

        dogViewModel.isLoading.observe(viewLifecycleOwner) { cargando ->

            binding.progressRazas.visibility =
                if (cargando) View.VISIBLE else View.GONE

            cargandoOperacion = cargando
            validarFormulario()
        }
    }

    private fun observarErrores() {

        dogViewModel.error.observe(viewLifecycleOwner) { mensaje ->

            if (!mensaje.isNullOrBlank()) {

                cargandoRazas = false

                Toast.makeText(
                    requireContext(),
                    mensaje,
                    Toast.LENGTH_LONG
                ).show()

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

                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
