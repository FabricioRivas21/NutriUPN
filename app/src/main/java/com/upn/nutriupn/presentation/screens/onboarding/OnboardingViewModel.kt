package com.upn.nutriupn.presentation.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.model.NivelActividad
import com.upn.nutriupn.domain.model.PlanNutricional
import com.upn.nutriupn.domain.usecase.ActualizarPerfilUseCase
import com.upn.nutriupn.domain.usecase.CalcularPlanUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import com.upn.nutriupn.presentation.event.OnboardingEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    getUsuarioActivoUseCase: GetUsuarioActivoUseCase,
    private val actualizarPerfilUseCase: ActualizarPerfilUseCase
) : ViewModel() {
    private val _estados = MutableStateFlow(OnboardingState())
    val estados: StateFlow<OnboardingState> = _estados.asStateFlow()

    private val calcularPlan = CalcularPlanUseCase()
    private var usuarioId: Int? = null

    init {
        viewModelScope.launch {
            val usuario = getUsuarioActivoUseCase().filterNotNull().first()
            usuarioId = usuario.id
            val tieneDatos = usuario.peso > 0 && usuario.altura > 0 && usuario.edad > 0
            _estados.update {
                it.copy(
                    primerNombre = usuario.primerNombre,
                    avatar = usuario.avatar,
                    peso = if (usuario.peso > 0) entero(usuario.peso) else "",
                    altura = if (usuario.altura > 0) entero(usuario.altura) else "",
                    edad = if (usuario.edad > 0) usuario.edad.toString() else "",
                    nivel = if (tieneDatos) NivelActividad.desde(usuario.nivelActividad) else NivelActividad.MODERADO,
                    plan = PlanNutricional(usuario.metaAguaMl, usuario.metaKcal),
                    calculado = tieneDatos
                )
            }
        }
    }

    fun onEvento(evento: OnboardingEvent) {
        when (evento) {
            is OnboardingEvent.OnPesoChange -> {
                _estados.update { it.copy(peso = evento.peso.soloDigitos(), errorPeso = null) }
                recalcular()
            }
            is OnboardingEvent.OnPesoRapido -> {
                _estados.update { it.copy(peso = evento.peso.toString(), errorPeso = null) }
                recalcular()
            }
            is OnboardingEvent.OnAlturaChange -> {
                _estados.update { it.copy(altura = evento.altura.soloDigitos(), errorAltura = null) }
                recalcular()
            }
            is OnboardingEvent.OnEdadChange -> {
                _estados.update { it.copy(edad = evento.edad.soloDigitos(), errorEdad = null) }
                recalcular()
            }
            is OnboardingEvent.OnNivelChange -> {
                _estados.update { it.copy(nivel = evento.nivel) }
                recalcular()
            }
            is OnboardingEvent.OnCalcular -> if (validar()) {
                recalcular()
                _estados.update { it.copy(calculado = true, calculos = it.calculos + 1) }
            }
            is OnboardingEvent.OnGuardar -> guardar()
            is OnboardingEvent.OnGuardadoConsumido -> _estados.update { it.copy(guardado = false) }
        }
    }

    private fun recalcular() {
        val actual = _estados.value
        val peso = actual.peso.toIntOrNull() ?: return
        val altura = actual.altura.toIntOrNull() ?: return
        val edad = actual.edad.toIntOrNull() ?: return
        if (peso !in RANGO_PESO || altura !in RANGO_ALTURA || edad !in RANGO_EDAD) return
        val resultado = calcularPlan(peso.toDouble(), altura.toDouble(), edad, actual.nivel.titulo)
        _estados.update { it.copy(plan = PlanNutricional(resultado.metaAguaMl, resultado.metaKcal)) }
    }

    private fun validar(): Boolean {
        val actual = _estados.value
        val errorPeso = if (actual.peso.toIntOrNull() !in RANGO_PESO) "Entre 35 y 200 kg" else null
        val errorAltura = if (actual.altura.toIntOrNull() !in RANGO_ALTURA) "Entre 120 y 230" else null
        val errorEdad = if (actual.edad.toIntOrNull() !in RANGO_EDAD) "Entre 15 y 99" else null
        _estados.update { it.copy(errorPeso = errorPeso, errorAltura = errorAltura, errorEdad = errorEdad) }
        return errorPeso == null && errorAltura == null && errorEdad == null
    }

    private fun guardar() {
        val id = usuarioId ?: return
        if (_estados.value.guardando || !validar()) return
        val actual = _estados.value
        _estados.update { it.copy(guardando = true) }
        viewModelScope.launch {
            actualizarPerfilUseCase(
                id = id,
                peso = actual.peso.toDouble(),
                altura = actual.altura.toDouble(),
                edad = actual.edad.toInt(),
                nivelActividad = actual.nivel.titulo
            )
            _estados.update { it.copy(guardando = false, guardado = true) }
        }
    }

    private fun String.soloDigitos() = filter { it.isDigit() }.take(3)

    private fun entero(valor: Double) = Math.round(valor).toString()

    private companion object {
        val RANGO_PESO = 35..200
        val RANGO_ALTURA = 120..230
        val RANGO_EDAD = 15..99
    }
}
