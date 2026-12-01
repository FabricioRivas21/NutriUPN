package com.upn.nutriupn.data.repository

import com.upn.nutriupn.data.local.dao.ComidaDao
import com.upn.nutriupn.data.local.entity.toDomain
import com.upn.nutriupn.data.local.entity.toEntity
import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.repository.ComidaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ComidaRepositoryImpl(private val dao: ComidaDao) : ComidaRepository {
    override fun getComidas(usuarioId: Int): Flow<List<Comida>> =
        dao.getComidas(usuarioId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun insertarComida(comida: Comida) = dao.registrarComida(comida.toEntity())
    override suspend fun actualizarComida(comida: Comida) = dao.actualizarComida(comida.toEntity())
    override suspend fun eliminarComida(comida: Comida) = dao.eliminarComida(comida.toEntity())

    override suspend fun getRemotoIds(usuarioId: Int): List<String> = dao.getRemotoIds(usuarioId)
}
