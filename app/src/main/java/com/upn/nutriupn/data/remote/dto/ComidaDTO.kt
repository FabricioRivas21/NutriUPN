package com.upn.nutriupn.data.remote.dto

data class ComidaDTO(
    val comidaId: String,
    val usuarioId: String,
    val tipo: String,
    val nombre: String,
    val detalle: String?,
    val fecha: String,
    val hora: String,
    val kcal: Int,
    val proteinasG: Int,
    val carbosG: Int,
    val grasasG: Int
)
