package com.upn.nutriupn.presentation.screens.recordatorios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.usecase.GetHidratacionUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import com.upn.nutriupn.domain.usecase.SumarAguaUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Usa el mismo consumo de agua que Inicio, para que ambas pantallas muestren el mismo dato. */
@OptIn(ExperimentalCoroutinesApi::class)
class RecordatoriosViewModel(
    getUsuarioActivoUseCase: GetUsuarioActivoUseCase,
    getHidratacionUseCase: GetHidratacionUseCase,
    private val sumarAguaUseCase: SumarAguaUseCase
) : ViewModel() {

    private val _estados = MutableStateFlow(RecordatoriosState())
    val estados: StateFlow<RecordatoriosState> = _estados.asStateFlow()

    init {
        viewModelScope.launch {
            getUsuarioActivoUseCase().filterNotNull().flatMapLatest { usuario ->
                getHidratacionUseCase(usuario.id).map { consumo ->
                    RecordatoriosState(usuario.id, consumo, usuario.metaAguaMl)
                }
            }.collect { _estados.value = it }
        }
    }

    fun sumarAgua(ml: Int) {
        val estado = _estados.value
        val id = estado.usuarioId ?: return
        if (estado.metaAlcanzada) return
        viewModelScope.launch { sumarAguaUseCase(id, ml, estado.metaAguaMl) }
    }
}
