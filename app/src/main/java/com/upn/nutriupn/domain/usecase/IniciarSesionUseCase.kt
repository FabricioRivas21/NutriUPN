package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.model.Usuario
import com.upn.nutriupn.domain.repository.UsuarioRepository

class IniciarSesionUseCase(private val repository: UsuarioRepository) {
    suspend operator fun invoke(correo: String, password: String): Usuario? {
        if (correo.isBlank() || password.isBlank()) return null
        return repository.iniciarSesion(correo.trim().lowercase(), password)
    }
}
