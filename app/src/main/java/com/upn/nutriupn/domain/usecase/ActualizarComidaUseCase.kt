package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.repository.ComidaRemotaRepository
import com.upn.nutriupn.domain.repository.ComidaRepository
import javax.inject.Inject

class ActualizarComidaUseCase @Inject constructor(
    private val repository: ComidaRepository,
    private val remotaRepository: ComidaRemotaRepository
) {
    suspend operator fun invoke(comida: Comida, correo: String): Result<Unit> = runCatching {
        repository.actualizarComida(comida)
        if (comida.remotoId != null) remotaRepository.actualizarComida(correo, comida)
    }
}
