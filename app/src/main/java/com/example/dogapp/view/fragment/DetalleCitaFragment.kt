package com.example.dogapp.view.fragment

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import dagger.hilt.android.AndroidEntryPoint
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentDetalleCitaBinding
import com.example.dogapp.model.Cita
import com.example.dogapp.utils.citaRecibida
import com.example.dogapp.utils.irAEditar
import com.example.dogapp.utils.volverAtras
import com.example.dogapp.viewmodel.DogViewModel

/** HU 4.0: presenta el detalle y permite eliminar o editar la cita seleccionada. */
@AndroidEntryPoint
class DetalleCitaFragment : Fragment() {

    private var _binding: FragmentDetalleCitaBinding? = null
    private val binding get() = _binding!!

    private val dogViewModel: DogViewModel by viewModels()
    private var citaSeleccionada: Cita? = null
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cita = try {
            citaRecibida()
        } catch (exception: Exception) {
            Toast.makeText(
                requireContext(),
                getString(R.string.detalle_sin_cita_recibida),
                Toast.LENGTH_LONG
            ).show()
            findNavController().navigateUp()
            return
        }
        citaSeleccionada = cita
        mostrarDetalle(cita)
        configurarControles()
        observarEstado()
        cargarCitaDesdeFirestore(cita)
    }

    private fun mostrarDetalle(cita: Cita) {
        binding.tvTituloDetalle.text = cita.nombreMascota
        binding.tvTurno.text = getString(R.string.detalle_turno, cita.id)
        binding.tvRaza.text = cita.raza
        binding.tvSintoma.text = cita.sintoma
        binding.tvPropietario.text = getString(
            R.string.detalle_propietario,
            cita.nombrePropietario
        )
        binding.tvTelefono.text = getString(R.string.detalle_telefono, cita.telefono)
        binding.ivImagenMascota.contentDescription = getString(
            R.string.detalle_imagen_mascota,
            cita.nombreMascota
        )

        Glide.with(this)
            .load(cita.imagenUrl.takeIf { it.isNotBlank() })
            .placeholder(R.drawable.perro_header)
            .error(R.drawable.perro_header)
            .centerCrop()
            .into(binding.ivImagenMascota)
    }

    private fun cargarCitaDesdeFirestore(citaResumen: Cita) {
        if (citaResumen.firestoreId.isBlank()) {
            Toast.makeText(
                requireContext(),
                R.string.detalle_id_firestore_faltante,
                Toast.LENGTH_LONG
            ).show()
            findNavController().navigateUp()
            return
        }

        dogViewModel.obtenerCita(citaResumen.firestoreId) { citaFirestore ->
            if (_binding == null) return@obtenerCita
            if (citaFirestore == null) {
                Toast.makeText(
                    requireContext(),
                    R.string.detalle_cita_no_encontrada,
                    Toast.LENGTH_LONG
                ).show()
                findNavController().navigateUp()
                return@obtenerCita
            }

            citaSeleccionada = citaFirestore
            mostrarDetalle(citaFirestore)
        }
    }

    private fun configurarControles() {
        binding.btnVolver.setOnClickListener {
            volverAtras()
        }

        binding.fabEliminar.setOnClickListener {
            val cita = citaSeleccionada ?: return@setOnClickListener
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.detalle_eliminar)
                .setMessage(getString(R.string.detalle_confirmar_eliminar, cita.nombreMascota))
                .setNegativeButton(R.string.detalle_cancelar, null)
                .setPositiveButton(R.string.detalle_confirmar) { _, _ ->
                    dogViewModel.limpiarEstadoOperacion()
                    dogViewModel.eliminarCita(cita)
                }
                .show()
        }

        binding.fabEditar.setOnClickListener {
            citaSeleccionada?.let { cita -> irAEditar(cita) }
        }
    }

    private fun observarEstado() {
        dogViewModel.isLoading.observe(viewLifecycleOwner) { cargando ->
            binding.progressDetalle.visibility =
                if (cargando) View.VISIBLE else View.GONE
            binding.fabEliminar.isEnabled = !cargando
            binding.fabEditar.isEnabled = !cargando
        }

        dogViewModel.error.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrBlank()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
            }
        }

        dogViewModel.operacionCompletada.observe(viewLifecycleOwner) { completada ->
            if (completada) {
                dogViewModel.limpiarEstadoOperacion()
                findNavController().popBackStack(R.id.homeCitasFragment, false)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        citaSeleccionada = null
        _binding = null
    }
}
