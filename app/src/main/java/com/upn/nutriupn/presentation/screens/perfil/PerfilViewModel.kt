package com.upn.nutriupn.presentation.screens.perfil

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.repository.UsuarioRepository
import com.upn.nutriupn.domain.usecase.CerrarSesionUseCase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PerfilViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val cerrarSesionUseCase: CerrarSesionUseCase
) : ViewModel() {

    var state by mutableStateOf(PerfilState())
        private set

    init {
        cargarUsuario()
    }

    private fun cargarUsuario() {
        viewModelScope.launch {
            usuarioRepository.getUsuarioActivo().collectLatest { usuario ->
                state = state.copy(usuario = usuario)
            }
        }
    }

    fun cerrarSesion(onCerrado: () -> Unit) {
        viewModelScope.launch {
            cerrarSesionUseCase()
            onCerrado()
        }
    }

    class Factory(
        private val usuarioRepository: UsuarioRepository,
        private val cerrarSesionUseCase: CerrarSesionUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PerfilViewModel(usuarioRepository, cerrarSesionUseCase) as T
        }
    }
}