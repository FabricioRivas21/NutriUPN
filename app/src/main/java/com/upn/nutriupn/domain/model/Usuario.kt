package com.upn.nutriupn.domain.model

data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val correo: String,
    val metaAguaMl: Int,
    val metaKcal: Int,
    val avatar: String? = null,
    val peso: Double = 0.0,       // NUEVO
    val altura: Double = 0.0,     // NUEVO
    val edad: Int = 0,            // NUEVO
    val nivelActividad: String = "Sedentario" // NUEVO
) {
    val primerNombre: String get() = nombre.trim().substringBefore(" ")
}
