package com.upn.nutriupn.domain.repository

import com.upn.nutriupn.domain.model.Comida

interface ComidaRemotaRepository {
    suspend fun listarComidas(correo: String, usuarioId: Int): Result<List<Comida>>
    suspend fun registrarComida(correo: String, comida: Comida): Result<String>
    suspend fun actualizarComida(correo: String, comida: Comida): Result<Unit>
    suspend fun eliminarComida(correo: String, remotoId: String): Result<Unit>
}
