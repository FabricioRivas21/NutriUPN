package com.upn.nutriupn.presentation.screens.recordatorios

data class RecordatoriosState(
    val usuarioId: Int? = null,
    val consumoAguaMl: Int = 0,
    val metaAguaMl: Int = 2500
) {
    val metaAlcanzada: Boolean get() = consumoAguaMl >= metaAguaMl
    val avance: Float get() = (consumoAguaMl.toFloat() / metaAguaMl).coerceIn(0f, 1f)
}
