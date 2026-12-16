package com.example.dogapp.view.fragment

import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentEditarCitaBinding
import com.example.dogapp.model.Cita
import com.example.dogapp.utils.Constants
import com.example.dogapp.viewmodel.DogViewModel
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EditarCitaFragment : Fragment(R.layout.fragment_editar_cita) {

    private var _binding: FragmentEditarCitaBinding? = null
    private val binding get() = _binding!!

    private val dogViewModel: DogViewModel by viewModels()

    private var citaOriginal: Cita? = null
    private var firestoreIdActual: String = ""
    private var listaRazas: List<String> = emptyList()
    private var citaCargada = false
    private val camposVisitados = mutableSetOf<Int>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentEditarCitaBinding.bind(view)

        configurarBotonVolver()
        configurarObservadores()
        configurarCampos()
        configurarBotonEditar()

        cargarCita()
        dogViewModel.cargarRazas()
    }

    private fun configurarBotonVolver() {
        binding.btnVolver.setOnClickListener {
            // Criterio 1: regresa a Detalle de la Cita.
            findNavController().popBackStack()
        }
    }

    private fun configurarObservadores() {
        dogViewModel.razas.observe(viewLifecycleOwner) { razas ->
            listaRazas = razas

            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                listaRazas
            )
            binding.actvRaza.setAdapter(adapter)
            binding.actvRaza.threshold = 2

            actualizarErroresCampos()
            validarCampos()
        }

        dogViewModel.isLoading.observe(viewLifecycleOwner) { cargando ->
            binding.progressEdicion.visibility = if (cargando) View.VISIBLE else View.GONE
            validarCampos()
        }

        dogViewModel.error.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrBlank()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
                validarCampos()
            }
        }

        dogViewModel.operacionCompletada.observe(viewLifecycleOwner) { completada ->
            if (completada) {
                Toast.makeText(
                    requireContext(),
                    "Cita actualizada correctamente",
                    Toast.LENGTH_SHORT
                ).show()
                dogViewModel.limpiarEstadoOperacion()
                regresarAHome()
            }
        }
    }

    private fun configurarCampos() {
        observarCambios(binding.etNombreMascota)
        observarCambios(binding.actvRaza)
        observarCambios(binding.etPropietario)
        observarCambios(binding.etTelefono)
    }

    private fun observarCambios(campo: EditText) {
        campo.setOnFocusChangeListener { _, tieneFoco ->
            if (!tieneFoco) camposVisitados.add(campo.id)
            actualizarErroresCampos()
        }

        campo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (campo.hasFocus()) camposVisitados.add(campo.id)
                actualizarErroresCampos()
                validarCampos()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun obtenerCitaArgumento(): Cita? {
        val args = arguments ?: return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            args.getSerializable(Constants.CLAVE_CITA, Cita::class.java)
        } else {
            @Suppress("DEPRECATION")
            args.getSerializable(Constants.CLAVE_CITA) as? Cita
        }
    }

    private fun cargarCita() {
        val citaArg = obtenerCitaArgumento()
        val firestoreId = arguments?.getString(Constants.CLAVE_CITA_FIRESTORE_ID)
            ?.takeIf { it.isNotBlank() }
            ?: citaArg?.firestoreId.orEmpty()

        firestoreIdActual = firestoreId

        if (citaArg != null) {
            precargarCita(citaArg, firestoreId)
        }

        if (firestoreId.isNotBlank()) {
            dogViewModel.obtenerCita(firestoreId) { citaRemota ->
                if (!isAdded || _binding == null) return@obtenerCita
                if (citaRemota != null) {
                    precargarCita(citaRemota, firestoreId)
                } else if (citaArg == null) {
                    Toast.makeText(
                        requireContext(),
                        "No se encontró la cita seleccionada",
                        Toast.LENGTH_LONG
                    ).show()
                    binding.btnEditarCita.isEnabled = false
                }
            }
        } else if (citaArg == null) {
            Toast.makeText(
                requireContext(),
                "No se recibió una cita válida para editar",
                Toast.LENGTH_LONG
            ).show()
            binding.btnEditarCita.isEnabled = false
        }
    }

    private fun precargarCita(cita: Cita, firestoreId: String) {
        citaOriginal = cita
        if (firestoreId.isNotBlank()) {
            firestoreIdActual = firestoreId
        }
        citaCargada = true

        binding.etNombreMascota.setText(cita.nombreMascota)
        binding.actvRaza.setText(cita.raza, false)
        binding.etPropietario.setText(cita.nombrePropietario)
        binding.etTelefono.setText(cita.telefono)

        validarCampos()
    }

    private fun configurarBotonEditar() {
        binding.btnEditarCita.setOnClickListener {
            mostrarErroresCampos()
            actualizarCita()
        }
    }

    private fun mostrarErroresCampos() {
        camposVisitados.add(binding.etNombreMascota.id)
        camposVisitados.add(binding.actvRaza.id)
        camposVisitados.add(binding.etPropietario.id)
        camposVisitados.add(binding.etTelefono.id)
        actualizarErroresCampos()
    }

    private fun actualizarErroresCampos() {
        mostrarErrorSiVacio(
            binding.etNombreMascota,
            binding.tilNombreMascota,
            "Ingresa el nombre de la mascota."
        )

        val raza = binding.actvRaza.text?.toString()?.trim().orEmpty()
        binding.tilRaza.error =
            if (binding.actvRaza.id in camposVisitados && raza.isEmpty()) {
                "Ingresa o selecciona una raza."
            } else {
                null
            }

        mostrarErrorSiVacio(
            binding.etPropietario,
            binding.tilPropietario,
            "Ingresa el nombre del propietario."
        )
        mostrarErrorSiVacio(
            binding.etTelefono,
            binding.tilTelefono,
            "Ingresa el teléfono de contacto."
        )
    }

    private fun mostrarErrorSiVacio(
        campo: EditText,
        contenedor: TextInputLayout,
        mensaje: String
    ) {
        contenedor.error = if (
            campo.id in camposVisitados && campo.text.toString().trim().isEmpty()
        ) mensaje else null
    }

    private fun formularioValido(): Boolean {
        val nombre = binding.etNombreMascota.text?.toString()?.trim().orEmpty()
        val raza = binding.actvRaza.text?.toString()?.trim().orEmpty()
        val propietario = binding.etPropietario.text?.toString()?.trim().orEmpty()
        val telefono = binding.etTelefono.text?.toString()?.trim().orEmpty()

        return citaCargada &&
            citaOriginal != null &&
            nombre.isNotEmpty() &&
            nombre.length <= 15 &&
            raza.isNotEmpty() &&
            propietario.isNotEmpty() &&
            propietario.length <= 30 &&
            telefono.isNotEmpty() &&
            telefono.length <= 10 &&
            telefono.all { it.isDigit() }
    }

    private fun validarCampos() {
        // Criterios 6 y 7: habilitado solo cuando los 4 campos están diligenciados y la cita está cargada.
        binding.btnEditarCita.isEnabled =
            formularioValido() && dogViewModel.isLoading.value != true
    }

    private fun actualizarCita() {
        mostrarErroresCampos()

        if (!formularioValido()) {
            Toast.makeText(
                requireContext(),
                "Completa correctamente todos los campos",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val citaBase = citaOriginal ?: return
        val idDocumento = firestoreIdActual.ifBlank { citaBase.firestoreId }

        // Conserva id, sintoma original e imagenUrl previa hasta que el repositorio resuelva la raza.
        val citaActualizada = citaBase.copy(
            nombreMascota = binding.etNombreMascota.text.toString().trim(),
            raza = binding.actvRaza.text.toString().trim(),
            nombrePropietario = binding.etPropietario.text.toString().trim(),
            telefono = binding.etTelefono.text.toString().trim()
        ).apply {
            firestoreId = idDocumento
        }

        binding.btnEditarCita.isEnabled = false
        dogViewModel.limpiarEstadoOperacion()
        dogViewModel.actualizarCita(citaActualizada)
    }

    private fun regresarAHome() {
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.editarCitaFragment) {
            navController.popBackStack(R.id.homeCitasFragment, false)
        } else {
            navController.navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
