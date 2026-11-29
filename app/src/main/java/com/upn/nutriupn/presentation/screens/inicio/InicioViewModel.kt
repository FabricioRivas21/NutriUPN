package com.upn.nutriupn.presentation.screens.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.usecase.GetComidasUseCase
import com.upn.nutriupn.domain.usecase.GetHidratacionUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import com.upn.nutriupn.domain.usecase.SumarAguaUseCase
import com.upn.nutriupn.presentation.event.InicioEvent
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
class InicioViewModel(
    getUsuarioActivoUseCase: GetUsuarioActivoUseCase,
    getComidasUseCase: GetComidasUseCase,
    getHidratacionUseCase: GetHidratacionUseCase,
    private val sumarAguaUseCase: SumarAguaUseCase
) : ViewModel() {
    private val _estados = MutableStateFlow(InicioState())
    val estados: StateFlow<InicioState> = _estados.asStateFlow()

    init {
        viewModelScope.launch {
            getUsuarioActivoUseCase().filterNotNull().flatMapLatest { usuario ->
                combine(getComidasUseCase(usuario.id), getHidratacionUseCase(usuario.id)) { comidas, agua ->
                    InicioState(usuario, comidas, agua)
                }
            }.collect { nuevo -> _estados.update { nuevo.copy(mostrarAvisoMeta = it.mostrarAvisoMeta) } }
        }
    }

    fun onEvento(evento: InicioEvent) {
        when (evento) {
            is InicioEvent.OnAgregarAgua -> {
                val actual = _estados.value
                val usuario = actual.usuario ?: return
                if (actual.metaAguaAlcanzada) {
                    // Ya llego a la meta: no se suma mas agua, solo se avisa
                    _estados.update { it.copy(mostrarAvisoMeta = true) }
                    return
                }
                viewModelScope.launch { sumarAguaUseCase(usuario.id, evento.ml, usuario.metaAguaMl) }
            }
            is InicioEvent.OnCerrarAvisoMeta -> _estados.update { it.copy(mostrarAvisoMeta = false) }
        }
    }
}
