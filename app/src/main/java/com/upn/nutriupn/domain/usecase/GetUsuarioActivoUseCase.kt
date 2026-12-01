package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.model.Usuario
import com.upn.nutriupn.domain.repository.UsuarioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUsuarioActivoUseCase @Inject constructor(private val repository: UsuarioRepository) {
    operator fun invoke(): Flow<Usuario?> = repository.getUsuarioActivo()
}
