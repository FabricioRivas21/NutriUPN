package com.upn.nutriupn.presentation.event

sealed interface LoginEvent {
    data class OnCambiarPestana(val esRegistro: Boolean) : LoginEvent
    data class OnCorreoChange(val correo: String) : LoginEvent
    data class OnPasswordChange(val password: String) : LoginEvent
    object OnAlternarPassword : LoginEvent
    object OnCerrarError : LoginEvent
    object OnIniciarSesion : LoginEvent
    data class OnNombreRegistroChange(val nombre: String) : LoginEvent
    data class OnCorreoRegistroChange(val correo: String) : LoginEvent
    data class OnPasswordRegistroChange(val password: String) : LoginEvent
    object OnRegistrar : LoginEvent
    object OnSesionConsumida : LoginEvent
}
