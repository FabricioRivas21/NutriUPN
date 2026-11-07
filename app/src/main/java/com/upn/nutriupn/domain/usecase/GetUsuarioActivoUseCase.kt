package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.model.Usuario
import com.upn.nutriupn.domain.repository.UsuarioRepository
import kotlinx.coroutines.flow.Flow

class GetUsuarioActivoUseCase(private val repository: UsuarioRepository) {
    operator fun invoke(): Flow<Usuario?> = repository.getUsuarioActivo()
}
