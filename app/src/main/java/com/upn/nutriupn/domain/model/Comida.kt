package com.upn.nutriupn.domain.model

enum class TipoComida(val titulo: String) {
    DESAYUNO("Desayuno"),
    ALMUERZO("Almuerzo"),
    CENA("Cena"),
    SNACKS("Snacks")
}

data class Comida(
    val id: Int = 0,
    val usuarioId: Int,
    val tipo: TipoComida,
    val nombre: String,
    val resumen: String = nombre,
    val horaMinutos: Int,
    val kcal: Int = 0,
    val proteinasG: Int = 0,
    val carbosG: Int = 0,
    val grasasG: Int = 0,
    val detalle: String = "",
    val imagen: String? = null,
    val imagenResumen: String? = imagen,
    val completada: Boolean = true,
    val metaKcal: Int = 0,
    val remotoId: String? = null
)
