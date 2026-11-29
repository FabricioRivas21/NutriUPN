package com.upn.nutriupn.presentation.screens.inicio

import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.model.Usuario

data class InicioState(
    val usuario: Usuario? = null,
    val comidas: List<Comida> = emptyList(),
    val consumoAguaMl: Int = 0,
    val mostrarAvisoMeta: Boolean = false
) {
    val metaAguaAlcanzada: Boolean get() = consumoAguaMl >= metaAguaMl
    val metaAguaMl: Int get() = usuario?.metaAguaMl ?: 2500
    val metaKcal: Int get() = usuario?.metaKcal ?: 2100
    val kcalConsumidas: Int get() = comidas.filter { it.completada }.sumOf { it.kcal }
    val avanceAgua: Float get() = (consumoAguaMl.toFloat() / metaAguaMl).coerceIn(0f, 1f)
    val porcentajeAgua: Int get() = Math.round(avanceAgua * 100)
}
