package com.upn.nutriupn.presentation.screens.guias

import com.upn.nutriupn.domain.model.Usuario

data class GuiasState(
    val usuario: Usuario? = null,
    val favoritos: Set<Int> = emptySet(),
    val busqueda: String = "",
    val categoria: String = "Todos",
    val soloFavoritos: Boolean = false,
    val guiaAbiertaId: Int? = null
)
