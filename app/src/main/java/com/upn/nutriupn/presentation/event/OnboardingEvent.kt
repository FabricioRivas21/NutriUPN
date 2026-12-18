package com.upn.nutriupn.presentation.event

import com.upn.nutriupn.domain.model.NivelActividad

sealed interface OnboardingEvent {
    data class OnPesoChange(val peso: String) : OnboardingEvent
    data class OnPesoRapido(val peso: Int) : OnboardingEvent
    data class OnAlturaChange(val altura: String) : OnboardingEvent
    data class OnEdadChange(val edad: String) : OnboardingEvent
    data class OnNivelChange(val nivel: NivelActividad) : OnboardingEvent
    object OnCalcular : OnboardingEvent
    object OnGuardar : OnboardingEvent
    object OnGuardadoConsumido : OnboardingEvent
}
