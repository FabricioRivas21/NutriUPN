package com.upn.nutriupn.data.repository

import com.upn.nutriupn.data.local.dao.HidratacionDao
import com.upn.nutriupn.data.local.entity.HidratacionEntity
import com.upn.nutriupn.domain.repository.HidratacionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HidratacionRepositoryImpl(private val dao: HidratacionDao) : HidratacionRepository {
    override fun getConsumoMl(usuarioId: Int): Flow<Int> = dao.getConsumo(usuarioId).map { it ?: 0 }

    override suspend fun sumarAgua(usuarioId: Int, ml: Int, metaMl: Int) {
        dao.crearSiNoExiste(HidratacionEntity(usuarioId, 0))
        dao.sumar(usuarioId, ml, metaMl)
    }
}
