package com.example.dogapp.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentLoginBinding
import com.example.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

/** HU 1.0: Ventana Login y Registro con Firebase Authentication. */
@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        controladores()
        observadorViewModel()
    }

    private fun controladores() {
        // Criterios 8, 9, 12 y 13: cada cambio en los campos revisa si ambos están llenos
        binding.etEmail.doAfterTextChanged { validarCampos() }
        binding.etPassword.doAfterTextChanged { validarCampos() }

        // Criterios 10 y 11
        binding.btnLogin.setOnClickListener {
            loginViewModel.iniciarSesion(emailIngresado(), passwordIngresado())
        }

        // Criterios 14 y 15
        binding.tvRegistrate.setOnClickListener {
            loginViewModel.registrarUsuario(emailIngresado(), passwordIngresado())
        }
    }

    private fun observadorViewModel() {
        loginViewModel.camposLlenos.observe(viewLifecycleOwner) { llenos ->
            binding.btnLogin.isEnabled = llenos
            // Criterio 9: el texto "Login" queda en blanco bold solo cuando se habilita
            binding.btnLogin.setTypeface(null, if (llenos) Typeface.BOLD else Typeface.NORMAL)
            binding.tvRegistrate.isEnabled = llenos
        }

        loginViewModel.resultadoLogin.observe(viewLifecycleOwner) { exitoso ->
            when (exitoso) {
                true -> irAlHome()
                false -> mostrarMensaje(getString(R.string.login_incorrecto))
                null -> Unit
            }
            if (exitoso != null) loginViewModel.limpiarResultados()
        }

        loginViewModel.resultadoRegistro.observe(viewLifecycleOwner) { exitoso ->
            when (exitoso) {
                true -> irAlHome()
                false -> mostrarMensaje(getString(R.string.error_registro))
                null -> Unit
            }
            if (exitoso != null) loginViewModel.limpiarResultados()
        }

        loginViewModel.isLoading.observe(viewLifecycleOwner) { cargando ->
            binding.progressLogin.visibility = if (cargando) View.VISIBLE else View.GONE
            // Mientras Firebase responde no se puede volver a pulsar
            binding.btnLogin.isClickable = !cargando
            binding.tvRegistrate.isClickable = !cargando
        }
    }

    private fun validarCampos() {
        loginViewModel.validarCampos(emailIngresado(), passwordIngresado())
    }

    private fun emailIngresado() = binding.etEmail.text?.toString().orEmpty()

    private fun passwordIngresado() = binding.etPassword.text?.toString().orEmpty()

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
    }

    /** Criterios 10 y 15: va al Home. La acción saca el Login de la pila (HU 2.0 criterio 1). */
    private fun irAlHome() {
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.loginFragment) {
            navController.navigate(R.id.action_loginFragment_to_homeCitasFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}