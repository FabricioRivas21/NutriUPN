package com.upn.nutriupn.domain.repository

import kotlinx.coroutines.flow.Flow

interface HidratacionRepository {
    fun getConsumoMl(usuarioId: Int): Flow<Int>
    suspend fun sumarAgua(usuarioId: Int, ml: Int, metaMl: Int)
}
