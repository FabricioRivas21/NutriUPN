package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.repository.UsuarioRepository

class RegistrarUsuarioUseCase(private val repository: UsuarioRepository) {
    /** Devuelve false si el correo ya estaba registrado. */
    suspend operator fun invoke(nombre: String, correo: String, password: String): Boolean =
        repository.registrar(nombre.trim(), correo.trim().lowercase(), password)
}
