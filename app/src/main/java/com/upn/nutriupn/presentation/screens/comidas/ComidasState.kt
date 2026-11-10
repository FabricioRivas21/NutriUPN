package com.upn.nutriupn.presentation.screens.comidas

import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.model.TipoComida
import com.upn.nutriupn.domain.model.Usuario

/** Estado visible de la pantalla de registro de comidas. */
data class ComidasState(
    val usuario: Usuario? = null,
    val comidas: List<Comida> = emptyList(),
    val comidaSeleccionada: TipoComida = TipoComida.ALMUERZO,
    val consultaAlimento: String = "",
    val descripcionRapida: String = "",
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
    val mostrarFormularioAgregar: Boolean = false,
    val tipoNuevaComida: TipoComida = TipoComida.ALMUERZO,
    val nombreNuevaComida: String = "",
    val kcalNuevaComida: String = "",
    val proteinasNuevaComida: String = "",
    val carbosNuevaComida: String = "",
    val grasasNuevaComida: String = "",
    val comidaEditandoId: Int? = null,
    val mostrarConfirmarEliminar: Boolean = false
) {
    val metaKcal: Int get() = usuario?.metaKcal ?: 2100
    val kcalConsumidas: Int get() = comidas.filter { it.completada }.sumOf { it.kcal }
    val kcalRestantes: Int get() = (metaKcal - kcalConsumidas).coerceAtLeast(0)
    val avanceKcal: Float get() = (kcalConsumidas.toFloat() / metaKcal).coerceIn(0f, 1f)
    val porcentajeMeta: Int get() = (avanceKcal * 100).toInt().let { porcentaje ->
        if (avanceKcal * 100 - porcentaje >= 0.5f) porcentaje + 1 else porcentaje
    }
    val comidasDelDia: List<Comida> get() = comidas.sortedBy { it.horaMinutos }
    val comidasPorTipo: List<Comida>
        get() = comidasDelDia.filter { it.tipo == comidaSeleccionada }
    val proteinasG: Int get() = comidas.filter { it.completada }.sumOf { it.proteinasG }
    val carbosG: Int get() = comidas.filter { it.completada }.sumOf { it.carbosG }
    val grasasG: Int get() = comidas.filter { it.completada }.sumOf { it.grasasG }
}
