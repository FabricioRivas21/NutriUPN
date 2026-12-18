package com.upn.nutriupn.presentation.event

sealed interface PerfilEvent {
    object OnPedirCerrarSesion : PerfilEvent
    object OnCancelarCerrarSesion : PerfilEvent
    object OnCerrarSesion : PerfilEvent
    object OnSesionCerradaConsumida : PerfilEvent
}
