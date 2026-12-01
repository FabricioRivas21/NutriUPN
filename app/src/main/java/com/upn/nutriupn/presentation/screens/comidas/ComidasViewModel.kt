package com.upn.nutriupn.presentation.screens.comidas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.usecase.ActualizarComidaUseCase
import com.upn.nutriupn.domain.usecase.EliminarComidaUseCase
import com.upn.nutriupn.domain.usecase.GetComidasUseCase
import com.upn.nutriupn.domain.usecase.GetUsuarioActivoUseCase
import com.upn.nutriupn.domain.usecase.RegistrarComidaUseCase
import com.upn.nutriupn.domain.usecase.SincronizarComidasUseCase
import com.upn.nutriupn.presentation.event.ComidasEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ComidasViewModel @Inject constructor(
    getUsuarioActivoUseCase: GetUsuarioActivoUseCase,
    getComidasUseCase: GetComidasUseCase,
    private val registrarComidaUseCase: RegistrarComidaUseCase,
    private val actualizarComidaUseCase: ActualizarComidaUseCase,
    private val eliminarComidaUseCase: EliminarComidaUseCase,
    private val sincronizarComidasUseCase: SincronizarComidasUseCase
) : ViewModel() {
    private val _estados = MutableStateFlow(ComidasState())
    val estados: StateFlow<ComidasState> = _estados.asStateFlow()

    init {
        viewModelScope.launch {
            getUsuarioActivoUseCase()
                .filterNotNull()
                .flatMapLatest { usuario ->
                    getComidasUseCase(usuario.id).map { comidas -> usuario to comidas }
                }
                .collect { (usuario, comidas) ->
                    _estados.update { actual ->
                        actual.copy(usuario = usuario, comidas = comidas, cargando = false)
                    }
                }
        }
        viewModelScope.launch {
            getUsuarioActivoUseCase()
                .filterNotNull()
                .distinctUntilChangedBy { it.id }
                .collect { usuario -> sincronizarComidasUseCase(usuario) }
        }
    }

    fun onEvento(evento: ComidasEvent) {
        when (evento) {
            is ComidasEvent.OnSeleccionarComida ->
                _estados.update { it.copy(comidaSeleccionada = evento.comida, mensajeError = null, mensajeExito = null) }

            is ComidasEvent.OnBuscarAlimentoChange ->
                _estados.update { it.copy(consultaAlimento = evento.consulta, mensajeError = null, mensajeExito = null) }

            is ComidasEvent.OnDescripcionRapidaChange ->
                _estados.update { it.copy(descripcionRapida = evento.descripcion, mensajeError = null, mensajeExito = null) }

            is ComidasEvent.OnAgregarComida ->
                _estados.update {
                    it.copy(
                        mostrarFormularioAgregar = true,
                        tipoNuevaComida = evento.tipo ?: it.comidaSeleccionada,
                        nombreNuevaComida = "",
                        kcalNuevaComida = "",
                        proteinasNuevaComida = "",
                        carbosNuevaComida = "",
                        grasasNuevaComida = "",
                        comidaEditandoId = null,
                        mensajeError = null,
                        mensajeExito = null
                    )
                }

            is ComidasEvent.OnNombreNuevaComidaChange ->
                _estados.update { it.copy(nombreNuevaComida = evento.nombre, mensajeError = null) }

            is ComidasEvent.OnKcalNuevaComidaChange ->
                _estados.update { it.copy(kcalNuevaComida = evento.kcal, mensajeError = null) }

            is ComidasEvent.OnProteinasNuevaComidaChange ->
                _estados.update { it.copy(proteinasNuevaComida = evento.gramos, mensajeError = null) }

            is ComidasEvent.OnCarbosNuevaComidaChange ->
                _estados.update { it.copy(carbosNuevaComida = evento.gramos, mensajeError = null) }

            is ComidasEvent.OnGrasasNuevaComidaChange ->
                _estados.update { it.copy(grasasNuevaComida = evento.gramos, mensajeError = null) }

            is ComidasEvent.OnTipoNuevaComidaChange ->
                _estados.update { it.copy(tipoNuevaComida = evento.tipo, mensajeError = null) }

            ComidasEvent.OnCancelarAgregarComida ->
                _estados.update { it.copy(mostrarFormularioAgregar = false, comidaEditandoId = null, mensajeError = null) }

            ComidasEvent.OnGuardarComida -> guardarComidaManual()

            ComidasEvent.OnRegistrarRapido -> {
                val actual = _estados.value
                val descripcion = actual.descripcionRapida.trim()
                val usuario = actual.usuario
                when {
                    actual.cargando -> Unit
                    descripcion.isBlank() -> _estados.update {
                        it.copy(mensajeError = "Escribe qué comiste antes de registrar.", mensajeExito = null)
                    }
                    usuario == null -> _estados.update {
                        it.copy(mensajeError = "No se encontró un usuario activo.", mensajeExito = null)
                    }
                    else -> {
                        _estados.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
                        viewModelScope.launch {
                            val nutrientes = EstimadorNutricional.estimar(descripcion)
                            registrarComidaUseCase(
                                Comida(
                                    usuarioId = usuario.id,
                                    tipo = actual.comidaSeleccionada,
                                    nombre = descripcion,
                                    resumen = descripcion.take(80),
                                    horaMinutos = com.upn.nutriupn.presentation.common.Formatos.minutosActuales(),
                                    kcal = nutrientes.kcal,
                                    proteinasG = nutrientes.proteinasG,
                                    carbosG = nutrientes.carbosG,
                                    grasasG = nutrientes.grasasG,
                                    detalle = "Estimación local aproximada",
                                    completada = true
                                ),
                                usuario.correo
                            ).onSuccess {
                                _estados.update {
                                    it.copy(
                                        descripcionRapida = "",
                                        cargando = false,
                                        mensajeExito = "Comida registrada: ${nutrientes.kcal} kcal estimadas.",
                                        mensajeError = null
                                    )
                                }
                            }.onFailure {
                                _estados.update {
                                    it.copy(cargando = false, mensajeError = "No se pudo guardar la comida. Intenta nuevamente.")
                                }
                            }
                        }
                    }
                }
            }

            ComidasEvent.OnAbrirCamara ->
                _estados.update { it.copy(mensajeError = "La cámara todavía no está conectada.") }

            is ComidasEvent.OnEditarComida -> {
                val comida = _estados.value.comidas.firstOrNull { it.id == evento.comidaId }
                if (comida == null) {
                    _estados.update { it.copy(mensajeError = "No se encontró esa comida.") }
                } else {
                    _estados.update {
                        it.copy(
                            mostrarFormularioAgregar = true,
                            comidaEditandoId = comida.id,
                            tipoNuevaComida = comida.tipo,
                            nombreNuevaComida = comida.nombre,
                            kcalNuevaComida = comida.kcal.toString(),
                            proteinasNuevaComida = comida.proteinasG.toString(),
                            carbosNuevaComida = comida.carbosG.toString(),
                            grasasNuevaComida = comida.grasasG.toString(),
                            mensajeError = null,
                            mensajeExito = null
                        )
                    }
                }
            }

            ComidasEvent.OnSolicitarEliminarComida ->
                _estados.update { it.copy(mostrarConfirmarEliminar = true, mensajeError = null) }

            ComidasEvent.OnCancelarEliminarComida ->
                _estados.update { it.copy(mostrarConfirmarEliminar = false) }

            ComidasEvent.OnConfirmarEliminarComida -> eliminarComida()
        }
    }

    private fun guardarComidaManual() {
        val actual = _estados.value
        val usuario = actual.usuario
        val nombre = actual.nombreNuevaComida.trim()
        val kcal = actual.kcalNuevaComida.toIntOrNull()
        val proteinas = actual.proteinasNuevaComida.toIntOrBlankZero()
        val carbos = actual.carbosNuevaComida.toIntOrBlankZero()
        val grasas = actual.grasasNuevaComida.toIntOrBlankZero()

        when {
            actual.cargando -> return
            nombre.isBlank() -> _estados.update { it.copy(mensajeError = "Escribe el nombre de la comida.") }
            kcal == null || proteinas == null || carbos == null || grasas == null ->
                _estados.update { it.copy(mensajeError = "Ingresa cantidades numéricas válidas.") }
            kcal < 0 || proteinas < 0 || carbos < 0 || grasas < 0 ->
                _estados.update { it.copy(mensajeError = "Los valores nutricionales no pueden ser negativos.") }
            usuario == null -> _estados.update { it.copy(mensajeError = "No se encontró un usuario activo.") }
            else -> {
                _estados.update { it.copy(cargando = true, mensajeError = null) }
                viewModelScope.launch {
                    val original = actual.comidas.firstOrNull { it.id == actual.comidaEditandoId }
                    val comida = Comida(
                        id = actual.comidaEditandoId ?: 0,
                        usuarioId = usuario.id,
                        tipo = actual.tipoNuevaComida,
                        nombre = nombre,
                        resumen = nombre,
                        horaMinutos = original?.horaMinutos
                            ?: com.upn.nutriupn.presentation.common.Formatos.minutosActuales(),
                        kcal = kcal,
                        proteinasG = proteinas,
                        carbosG = carbos,
                        grasasG = grasas,
                        detalle = original?.detalle ?: "Registrado manualmente",
                        imagen = original?.imagen,
                        imagenResumen = original?.imagenResumen,
                        completada = true,
                        remotoId = original?.remotoId
                    )
                    val resultado = if (actual.comidaEditandoId == null) registrarComidaUseCase(comida, usuario.correo)
                    else actualizarComidaUseCase(comida, usuario.correo)
                    resultado.onSuccess {
                        _estados.update {
                            it.copy(
                                mostrarFormularioAgregar = false,
                                comidaEditandoId = null,
                                comidaSeleccionada = actual.tipoNuevaComida,
                                nombreNuevaComida = "",
                                kcalNuevaComida = "",
                                proteinasNuevaComida = "",
                                carbosNuevaComida = "",
                                grasasNuevaComida = "",
                                cargando = false,
                                mensajeExito = if (actual.comidaEditandoId == null) "Comida agregada correctamente." else "Cambios guardados.",
                                mensajeError = null
                            )
                        }
                    }.onFailure {
                        _estados.update {
                            it.copy(cargando = false, mensajeError = "No se pudo guardar la comida. Intenta nuevamente.")
                        }
                    }
                }
            }
        }
    }

    private fun String.toIntOrBlankZero(): Int? = if (isBlank()) 0 else toIntOrNull()

    private fun eliminarComida() {
        val actual = _estados.value
        val usuario = actual.usuario ?: return
        val id = actual.comidaEditandoId ?: return
        val comida = actual.comidas.firstOrNull { it.id == id } ?: run {
            _estados.update { it.copy(mostrarConfirmarEliminar = false, mensajeError = "No se encontró esa comida.") }
            return
        }
        if (actual.cargando) return
        _estados.update { it.copy(cargando = true, mensajeError = null) }
        viewModelScope.launch {
            eliminarComidaUseCase(comida, usuario.correo).onSuccess {
                _estados.update {
                    it.copy(
                        cargando = false,
                        mostrarConfirmarEliminar = false,
                        mostrarFormularioAgregar = false,
                        comidaEditandoId = null,
                        mensajeExito = "Comida eliminada.",
                        mensajeError = null
                    )
                }
            }.onFailure {
                _estados.update { it.copy(cargando = false, mensajeError = "No se pudo eliminar la comida.") }
            }
        }
    }
}
