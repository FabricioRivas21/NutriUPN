package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.repository.FavoritoRepository

/** Si la guia ya es favorita la quita; si no, la agrega. */
class AlternarFavoritoUseCase(private val repository: FavoritoRepository) {
    suspend operator fun invoke(usuarioId: Int, guiaId: Int, esFavorito: Boolean) {
        if (esFavorito) repository.quitar(usuarioId, guiaId) else repository.agregar(usuarioId, guiaId)
    }
}
