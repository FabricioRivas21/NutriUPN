package com.upn.nutriupn.presentation.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.usecase.ActualizarPerfilUseCase
import com.upn.nutriupn.domain.usecase.CalcularPlanUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val getUsuarioActivoUseCase: GetUsuarioActivoUseCase,
    private val actualizarPerfilUseCase: ActualizarPerfilUseCase
) : ViewModel() {

    private val _estados = MutableStateFlow(OnboardingState())
    val estados: StateFlow<OnboardingState> = _estados.asStateFlow()

    private val calcularPlan = CalcularPlanUseCase()

    // Se guarda el perfil del usuario que inicio sesion, no de un id fijo
    private var usuarioId: Int? = null

    init {
        // Precarga los datos actuales para que al editar desde Perfil no salgan vacios
        viewModelScope.launch {
            val usuario = getUsuarioActivoUseCase().filterNotNull().first()
            usuarioId = usuario.id
            _estados.update {
                it.copy(
                    nombre = usuario.primerNombre,
                    peso = if (usuario.peso > 0) numero(usuario.peso) else "",
                    altura = if (usuario.altura > 0) numero(usuario.altura) else "",
                    edad = if (usuario.edad > 0) usuario.edad.toString() else "",
                    nivelActividad = usuario.nivelActividad,
                    metaAguaMl = usuario.metaAguaMl,
                    metaKcal = usuario.metaKcal
                )
            }
        }
    }

    fun onPesoChanged(nuevoPeso: String) {
        _estados.update { it.copy(peso = nuevoPeso, error = null) }
        recalcularMetas()
    }

    fun onAlturaChanged(nuevaAltura: String) {
        _estados.update { it.copy(altura = nuevaAltura, error = null) }
        recalcularMetas()
    }

    fun onEdadChanged(nuevaEdad: String) {
        _estados.update { it.copy(edad = nuevaEdad, error = null) }
        recalcularMetas()
    }

    fun onNivelActividadChanged(nuevoNivel: String) {
        _estados.update { it.copy(nivelActividad = nuevoNivel) }
        recalcularMetas()
    }

    private fun recalcularMetas() {
        val estado = _estados.value
        val p = estado.peso.toDoubleOrNull() ?: return
        val a = estado.altura.toDoubleOrNull() ?: return
        val e = estado.edad.toIntOrNull() ?: return
        if (p <= 0 || a <= 0 || e <= 0) return
        val plan = calcularPlan(p, a, e, estado.nivelActividad)
        _estados.update { it.copy(metaAguaMl = plan.metaAguaMl, metaKcal = plan.metaKcal) }
    }

    fun guardarPerfil(onSuccess: () -> Unit) {
        val estado = _estados.value
        val p = estado.peso.toDoubleOrNull()
        val a = estado.altura.toDoubleOrNull()
        val e = estado.edad.toIntOrNull()

        if (p == null || p <= 0 || a == null || a <= 0 || e == null || e <= 0) {
            _estados.update { it.copy(error = "Por favor ingresa valores numéricos válidos y positivos.") }
            return
        }
        val id = usuarioId
        if (id == null) {
            _estados.update { it.copy(error = "No hay una sesión activa. Vuelve a iniciar sesión.") }
            return
        }

        viewModelScope.launch {
            try {
                _estados.update { it.copy(isLoading = true, error = null) }
                actualizarPerfilUseCase(
                    id = id,
                    peso = p,
                    altura = a,
                    edad = e,
                    nivelActividad = estado.nivelActividad
                )
                _estados.update { it.copy(isLoading = false) }
                onSuccess()
            } catch (ex: Exception) {
                _estados.update { it.copy(isLoading = false, error = ex.localizedMessage ?: "Error al guardar") }
            }
        }
    }

    /** 68.0 -> "68", 68.5 -> "68.5" */
    private fun numero(valor: Double): String =
        if (valor % 1.0 == 0.0) valor.toInt().toString() else valor.toString()
}
