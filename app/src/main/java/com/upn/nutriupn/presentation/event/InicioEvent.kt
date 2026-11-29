package com.upn.nutriupn.presentation.event

sealed interface InicioEvent {
    data class OnAgregarAgua(val ml: Int) : InicioEvent
    object OnCerrarAvisoMeta : InicioEvent
}
