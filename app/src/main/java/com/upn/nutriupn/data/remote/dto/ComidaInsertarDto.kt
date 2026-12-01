package com.upn.nutriupn.data.remote.dto

data class ComidaInsertarDto(
    val tipo: String,
    val nombre: String,
    val detalle: String,
    val hora: String,
    val kcal: Int,
    val proteinasG: Int,
    val carbosG: Int,
    val grasasG: Int
)
