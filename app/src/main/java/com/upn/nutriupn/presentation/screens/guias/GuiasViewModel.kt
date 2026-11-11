package com.upn.nutriupn.presentation.screens.guias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.usecase.AlternarFavoritoUseCase
import com.upn.nutriupn.domain.usecase.GetFavoritosUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class GuiasViewModel(
    getUsuarioActivoUseCase: GetUsuarioActivoUseCase,
    getFavoritosUseCase: GetFavoritosUseCase,
    private val alternarFavoritoUseCase: AlternarFavoritoUseCase
) : ViewModel() {

    private val _estados = MutableStateFlow(GuiasState())
    val estados: StateFlow<GuiasState> = _estados.asStateFlow()

    init {
        // Los favoritos se leen de Room, asi no se pierden al cambiar de pantalla
        viewModelScope.launch {
            getUsuarioActivoUseCase().filterNotNull().flatMapLatest { usuario ->
                getFavoritosUseCase(usuario.id).map { favoritos -> usuario to favoritos }
            }.collect { (usuario, favoritos) ->
                _estados.update { it.copy(usuario = usuario, favoritos = favoritos) }
            }
        }
    }

    fun onBusqueda(texto: String) = _estados.update { it.copy(busqueda = texto) }

    fun onCategoria(categoria: String) = _estados.update { it.copy(categoria = categoria, soloFavoritos = false) }

    fun onAlternarSoloFavoritos() = _estados.update { it.copy(soloFavoritos = !it.soloFavoritos) }

    fun onLimpiarFiltros() = _estados.update { it.copy(categoria = "Todos", soloFavoritos = false, busqueda = "") }

    fun onAbrirGuia(id: Int?) = _estados.update { it.copy(guiaAbiertaId = id) }

    fun alternarFavorito(guiaId: Int) {
        val estado = _estados.value
        val usuario = estado.usuario ?: return
        viewModelScope.launch {
            alternarFavoritoUseCase(usuario.id, guiaId, estado.favoritos.contains(guiaId))
        }
    }
}
