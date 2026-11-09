package com.upn.nutriupn.presentation.event

import com.upn.nutriupn.domain.model.TipoComida

/** Acciones que el usuario puede realizar en la pantalla de registro de comidas. */
sealed interface ComidasEvent {
    data class OnSeleccionarComida(val comida: TipoComida) : ComidasEvent
    data class OnBuscarAlimentoChange(val consulta: String) : ComidasEvent
    data class OnDescripcionRapidaChange(val descripcion: String) : ComidasEvent
    object OnRegistrarRapido : ComidasEvent
    object OnAbrirCamara : ComidasEvent
    data class OnAgregarComida(val tipo: TipoComida? = null) : ComidasEvent
    data class OnNombreNuevaComidaChange(val nombre: String) : ComidasEvent
    data class OnKcalNuevaComidaChange(val kcal: String) : ComidasEvent
    data class OnProteinasNuevaComidaChange(val gramos: String) : ComidasEvent
    data class OnCarbosNuevaComidaChange(val gramos: String) : ComidasEvent
    data class OnGrasasNuevaComidaChange(val gramos: String) : ComidasEvent
    data class OnTipoNuevaComidaChange(val tipo: TipoComida) : ComidasEvent
    object OnGuardarComida : ComidasEvent
    object OnCancelarAgregarComida : ComidasEvent
    data class OnEditarComida(val comidaId: Int) : ComidasEvent
    object OnSolicitarEliminarComida : ComidasEvent
    object OnConfirmarEliminarComida : ComidasEvent
    object OnCancelarEliminarComida : ComidasEvent
}
