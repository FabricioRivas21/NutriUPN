package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.repository.HidratacionRepository

class SumarAguaUseCase(private val repository: HidratacionRepository) {
    suspend operator fun invoke(usuarioId: Int, ml: Int, metaMl: Int) {
        if (ml > 0) repository.sumarAgua(usuarioId, ml, metaMl)
    }
}
