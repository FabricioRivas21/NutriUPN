package com.upn.nutriupn.presentation.screens.perfil

import com.upn.nutriupn.domain.model.Usuario

data class PerfilState(
    val usuario: Usuario? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    /** Peso (kg) / altura (m)^2. Es null si el perfil aun no tiene peso o altura. */
    val imc: Double?
        get() {
            val u = usuario ?: return null
            if (u.peso <= 0 || u.altura <= 0) return null
            val metros = u.altura / 100.0
            return u.peso / (metros * metros)
        }

    val perfilCompleto: Boolean get() = (usuario?.peso ?: 0.0) > 0 && (usuario?.altura ?: 0.0) > 0
}
