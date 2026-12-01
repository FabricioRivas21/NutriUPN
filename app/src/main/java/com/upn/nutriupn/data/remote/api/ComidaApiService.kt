package com.upn.nutriupn.data.remote.api

import com.upn.nutriupn.data.remote.dto.ApiResponseDTO
import com.upn.nutriupn.data.remote.dto.ComidaDTO
import com.upn.nutriupn.data.remote.dto.ComidaInsertarDto
import com.upn.nutriupn.data.remote.dto.ComidasDataDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ComidaApiService {

    @GET("usuarios/{usuarioId}/comidas")
    suspend fun listarComidas(@Path("usuarioId") usuarioId: String): ApiResponseDTO<ComidasDataDTO>

    @POST("usuarios/{usuarioId}/comidas")
    suspend fun registrarComida(
        @Path("usuarioId") usuarioId: String,
        @Body comida: ComidaInsertarDto
    ): ApiResponseDTO<ComidaDTO>

    @PUT("usuarios/{usuarioId}/comidas/{comidaId}")
    suspend fun actualizarComida(
        @Path("usuarioId") usuarioId: String,
        @Path("comidaId") comidaId: String,
        @Body comida: ComidaInsertarDto
    ): ApiResponseDTO<ComidaDTO>

    @DELETE("usuarios/{usuarioId}/comidas/{comidaId}")
    suspend fun eliminarComida(
        @Path("usuarioId") usuarioId: String,
        @Path("comidaId") comidaId: String
    ): Response<Unit>
}
