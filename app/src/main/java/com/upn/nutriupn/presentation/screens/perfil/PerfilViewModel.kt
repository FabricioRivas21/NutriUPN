package com.upn.nutriupn.presentation.screens.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.usecase.CerrarSesionUseCase
import com.upn.nutriupn.domain.usecase.GetFavoritosUseCase
import com.upn.nutriupn.domain.usecase.GetHidratacionUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import com.upn.nutriupn.presentation.event.PerfilEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModel(
    getUsuarioActivoUseCase: GetUsuarioActivoUseCase,
    getFavoritosUseCase: GetFavoritosUseCase,
    getHidratacionUseCase: GetHidratacionUseCase,
    private val cerrarSesionUseCase: CerrarSesionUseCase
) : ViewModel() {
    private val _estados = MutableStateFlow(PerfilState())
    val estados: StateFlow<PerfilState> = _estados.asStateFlow()

    init {
        viewModelScope.launch {
            getUsuarioActivoUseCase().filterNotNull().flatMapLatest { usuario ->
                combine(getFavoritosUseCase(usuario.id), getHidratacionUseCase(usuario.id)) { favoritos, agua ->
                    Triple(usuario, favoritos.size, agua)
                }
            }.collect { (usuario, favoritos, agua) ->
                _estados.update { it.copy(usuario = usuario, totalFavoritos = favoritos, consumoAguaMl = agua) }
            }
        }
    }

    fun onEvento(evento: PerfilEvent) {
        when (evento) {
            is PerfilEvent.OnPedirCerrarSesion -> _estados.update { it.copy(confirmarCierre = true) }
            is PerfilEvent.OnCancelarCerrarSesion -> _estados.update { it.copy(confirmarCierre = false) }
            is PerfilEvent.OnCerrarSesion -> viewModelScope.launch {
                cerrarSesionUseCase()
                _estados.update { it.copy(confirmarCierre = false, sesionCerrada = true) }
            }
            is PerfilEvent.OnSesionCerradaConsumida -> _estados.update { it.copy(sesionCerrada = false) }
        }
    }
}
