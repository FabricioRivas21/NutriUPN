package com.upn.nutriupn.presentation.screens.perfil

import com.upn.nutriupn.domain.model.Usuario

data class PerfilState(
    val usuario: Usuario? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)