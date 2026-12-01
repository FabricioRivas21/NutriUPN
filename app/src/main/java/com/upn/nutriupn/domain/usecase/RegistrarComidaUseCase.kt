package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.repository.ComidaRemotaRepository
import com.upn.nutriupn.domain.repository.ComidaRepository
import javax.inject.Inject

class RegistrarComidaUseCase @Inject constructor(
    private val repository: ComidaRepository,
    private val remotaRepository: ComidaRemotaRepository
) {
    suspend operator fun invoke(comida: Comida, correo: String): Result<Unit> = runCatching {
        // Si no hay conexión con AWS, la comida igual se guarda en el celular
        val remotoId = remotaRepository.registrarComida(correo, comida).getOrNull()
        repository.insertarComida(comida.copy(remotoId = remotoId))
    }
}
