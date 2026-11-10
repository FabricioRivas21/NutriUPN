package com.upn.nutriupn.domain.repository

import com.upn.nutriupn.domain.model.Usuario
import kotlinx.coroutines.flow.Flow

interface UsuarioRepository {
    fun getUsuarioActivo(): Flow<Usuario?>
    suspend fun iniciarSesion(correo: String, password: String): Usuario?
    suspend fun registrar(nombre: String, correo: String, password: String): Boolean

    // NUEVOS MÉTODOS
    suspend fun actualizarPerfil(id: Int, peso: Double, altura: Double, edad: Int, nivelActividad: String, metaAguaMl: Int, metaKcal: Int)
    suspend fun cerrarSesion()
}
