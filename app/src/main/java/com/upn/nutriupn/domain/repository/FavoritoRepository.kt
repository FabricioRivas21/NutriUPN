package com.upn.nutriupn.domain.repository

import kotlinx.coroutines.flow.Flow

interface FavoritoRepository {
    fun getFavoritos(usuarioId: Int): Flow<Set<Int>>
    suspend fun agregar(usuarioId: Int, guiaId: Int)
    suspend fun quitar(usuarioId: Int, guiaId: Int)
}
