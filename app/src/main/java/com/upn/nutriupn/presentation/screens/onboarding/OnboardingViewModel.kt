package com.upn.nutriupn.presentation.screens.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.usecase.ActualizarPerfilUseCase
import com.upn.nutriupn.domain.usecase.CalcularPlanUseCase
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val actualizarPerfilUseCase: ActualizarPerfilUseCase,
    private val usuarioId: Int = 1
) : ViewModel() {

    var state by mutableStateOf(OnboardingState())
        private set

    private val calcularPlan = CalcularPlanUseCase()

    fun onPesoChanged(nuevoPeso: String) {
        state = state.copy(peso = nuevoPeso)
        recalcularMetas()
    }

    fun onAlturaChanged(nuevaAltura: String) {
        state = state.copy(altura = nuevaAltura)
        recalcularMetas()
    }

    fun onEdadChanged(nuevaEdad: String) {
        state = state.copy(edad = nuevaEdad)
    }

    fun onNivelActividadChanged(nuevoNivel: String) {
        state = state.copy(nivelActividad = nuevoNivel)
        recalcularMetas()
    }

    private fun recalcularMetas() {
        val p = state.peso.toDoubleOrNull() ?: 0.0
        val a = state.altura.toDoubleOrNull() ?: 0.0
        val e = state.edad.toIntOrNull() ?: 0
        val plan = calcularPlan(p, a, e, state.nivelActividad)
        state = state.copy(metaAguaMl = plan.metaAguaMl, metaKcal = plan.metaKcal)
    }

    fun guardarPerfil(onSuccess: () -> Unit) {
        val p = state.peso.toDoubleOrNull()
        val a = state.altura.toDoubleOrNull()
        val e = state.edad.toIntOrNull()

        if (p == null || p <= 0 || a == null || a <= 0 || e == null || e <= 0) {
            state = state.copy(error = "Por favor ingresa valores numéricos válidos y positivos.")
            return
        }

        viewModelScope.launch {
            try {
                state = state.copy(isLoading = true, error = null)
                actualizarPerfilUseCase(
                    id = usuarioId,
                    peso = p,
                    altura = a,
                    edad = e,
                    nivelActividad = state.nivelActividad
                )
                state = state.copy(isLoading = false, guardadoExitoso = true)
                onSuccess()
            } catch (e: Exception) {
                state = state.copy(isLoading = false, error = e.localizedMessage ?: "Error al guardar")
            }
        }
    }

    class Factory(
        private val actualizarPerfilUseCase: ActualizarPerfilUseCase,
        private val usuarioId: Int
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OnboardingViewModel(actualizarPerfilUseCase, usuarioId) as T
        }
    }
}