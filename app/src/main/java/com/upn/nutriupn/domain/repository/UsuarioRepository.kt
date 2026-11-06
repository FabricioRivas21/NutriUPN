package com.upn.nutriupn.domain.repository

import com.upn.nutriupn.domain.model.Usuario

interface UsuarioRepository {
    suspend fun iniciarSesion(correo: String, password: String): Usuario?
    suspend fun registrar(nombre: String, correo: String, password: String): Boolean
}
