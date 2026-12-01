package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.repository.FavoritoRepository
import kotlinx.coroutines.flow.Flow

class GetFavoritosUseCase(private val repository: FavoritoRepository) {
    operator fun invoke(usuarioId: Int): Flow<Set<Int>> = repository.getFavoritos(usuarioId)
}
