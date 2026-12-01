package com.upn.nutriupn.domain.repository

import com.upn.nutriupn.domain.model.Comida
import kotlinx.coroutines.flow.Flow

interface ComidaRepository {
    fun getComidas(usuarioId: Int): Flow<List<Comida>>
    suspend fun insertarComida(comida: Comida)
    suspend fun actualizarComida(comida: Comida)
    suspend fun eliminarComida(comida: Comida)
    suspend fun getRemotoIds(usuarioId: Int): List<String>
}
