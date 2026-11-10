package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.repository.UsuarioRepository

class CerrarSesionUseCase(private val repository: UsuarioRepository) {
    suspend operator fun invoke() {
        repository.cerrarSesion()
    }
}