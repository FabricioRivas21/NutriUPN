package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.repository.ComidaRepository
import kotlinx.coroutines.flow.Flow

class GetComidasUseCase(private val repository: ComidaRepository) {
    operator fun invoke(usuarioId: Int): Flow<List<Comida>> = repository.getComidas(usuarioId)
}
