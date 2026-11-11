package com.upn.nutriupn.presentation.screens.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.usecase.CerrarSesionUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerfilViewModel(
    private val getUsuarioActivoUseCase: GetUsuarioActivoUseCase,
    private val cerrarSesionUseCase: CerrarSesionUseCase
) : ViewModel() {

    private val _estados = MutableStateFlow(PerfilState(isLoading = true))
    val estados: StateFlow<PerfilState> = _estados.asStateFlow()

    init {
        cargarUsuario()
    }

    private fun cargarUsuario() {
        viewModelScope.launch {
            getUsuarioActivoUseCase().collect { usuario ->
                _estados.update { it.copy(usuario = usuario, isLoading = false) }
            }
        }
    }

    fun cerrarSesion(onCerrado: () -> Unit) {
        viewModelScope.launch {
            cerrarSesionUseCase()
            onCerrado()
        }
    }
}
