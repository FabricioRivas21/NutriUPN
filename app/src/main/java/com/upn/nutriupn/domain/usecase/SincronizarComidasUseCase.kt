package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.model.Usuario
import com.upn.nutriupn.domain.repository.ComidaRemotaRepository
import com.upn.nutriupn.domain.repository.ComidaRepository
import javax.inject.Inject

/** Trae de AWS las comidas de hoy que todavía no están guardadas en el celular. */
class SincronizarComidasUseCase @Inject constructor(
    private val repository: ComidaRepository,
    private val remotaRepository: ComidaRemotaRepository
) {
    suspend operator fun invoke(usuario: Usuario): Result<Int> = runCatching {
        val remotas = remotaRepository.listarComidas(usuario.correo, usuario.id).getOrThrow()
        val guardadas = repository.getRemotoIds(usuario.id).toSet()
        val nuevas = remotas.filter { it.remotoId !in guardadas }
        nuevas.forEach { repository.insertarComida(it) }
        nuevas.size
    }
}
