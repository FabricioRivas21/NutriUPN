package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.repository.ComidaRepository

class RegistrarComidaUseCase(private val repository: ComidaRepository) {
    suspend operator fun invoke(comida: Comida) {
        repository.insertarComida(comida)
    }
}
