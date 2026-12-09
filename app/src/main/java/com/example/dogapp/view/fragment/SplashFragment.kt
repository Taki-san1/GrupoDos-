package com.example.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentSplashBinding
import com.example.dogapp.utils.Constants
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** HU 0.1: Ventana Splash. Se muestra 5 segundos y luego abre la HU 1.0 Login y Registro. */
class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        iniciarTemporizador()
    }

    /**
     * Criterio 4: espera 5 segundos con una corrutina y luego navega al Login.
     * repeatOnLifecycle(RESUMED) solo cuenta mientras el splash está en pantalla:
     * si el usuario sale de la app, la espera se cancela y no se navega en segundo plano.
     */
    private fun iniciarTemporizador() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                delay(Constants.DURACION_SPLASH)
                irAlLogin()
            }
        }
    }

    /** Criterio 5: la acción saca el Splash de la pila, así Atrás en el Login sale de la app. */
    private fun irAlLogin() {
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.splashFragment) {
            navController.navigate(R.id.action_splashFragment_to_loginFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}