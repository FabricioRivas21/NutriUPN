package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.repository.FavoritoRepository

class AlternarFavoritoUseCase(private val repository: FavoritoRepository) {
    suspend operator fun invoke(usuarioId: Int, guiaId: Int, esFavorito: Boolean) {
        if (esFavorito) repository.quitar(usuarioId, guiaId) else repository.agregar(usuarioId, guiaId)
    }
}
