package com.upn.nutriupn.data.repository

import com.upn.nutriupn.data.local.dao.FavoritoDao
import com.upn.nutriupn.data.local.entity.FavoritoEntity
import com.upn.nutriupn.domain.repository.FavoritoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritoRepositoryImpl(private val dao: FavoritoDao) : FavoritoRepository {
    override fun getFavoritos(usuarioId: Int): Flow<Set<Int>> = dao.getFavoritos(usuarioId).map { it.toSet() }

    override suspend fun agregar(usuarioId: Int, guiaId: Int) {
        dao.insertar(FavoritoEntity(usuarioId, guiaId))
    }

    override suspend fun quitar(usuarioId: Int, guiaId: Int) {
        dao.eliminar(usuarioId, guiaId)
    }
}
