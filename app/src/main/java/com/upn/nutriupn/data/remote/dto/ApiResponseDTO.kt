package com.upn.nutriupn.data.remote.dto

data class ApiResponseDTO<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)
