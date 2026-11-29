package com.upn.nutriupn.domain.model

data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val correo: String,
    val metaAguaMl: Int,
    val metaKcal: Int,
    val avatar: String? = null,
    val peso: Double = 0.0,
    val altura: Double = 0.0,
    val edad: Int = 0,
    val nivelActividad: String = "Sedentario"
) {
    val primerNombre: String get() = nombre.trim().substringBefore(" ")
}
