package com.upn.nutriupn.data.remote.dto

data class ComidasDataDTO(
    val fecha: String,
    val totalKcal: Int,
    val items: List<ComidaDTO>
)
