package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.repository.HidratacionRepository
import kotlinx.coroutines.flow.Flow

class GetHidratacionUseCase(private val repository: HidratacionRepository) {
    operator fun invoke(usuarioId: Int): Flow<Int> = repository.getConsumoMl(usuarioId)
}
