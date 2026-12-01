package com.upn.nutriupn.data.repository

import com.upn.nutriupn.data.remote.api.ComidaApiService
import com.upn.nutriupn.data.remote.dto.ComidaDTO
import com.upn.nutriupn.data.remote.dto.ComidaInsertarDto
import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.model.TipoComida
import com.upn.nutriupn.domain.repository.ComidaRemotaRepository
import javax.inject.Inject

class ComidaRemotaRepositoryImpl @Inject constructor(
    private val api: ComidaApiService
) : ComidaRemotaRepository {

    override suspend fun listarComidas(correo: String, usuarioId: Int): Result<List<Comida>> = runCatching {
        val response = api.listarComidas(correo)
        if (!response.success || response.data == null) throw Exception(response.message ?: "Error al listar comidas")
        response.data.items.map { it.toDomain(usuarioId) }
    }

    override suspend fun registrarComida(correo: String, comida: Comida): Result<String> = runCatching {
        val response = api.registrarComida(correo, comida.toInsertarDto())
        if (!response.success || response.data == null) throw Exception(response.message ?: "Error al registrar la comida")
        response.data.comidaId
    }

    override suspend fun actualizarComida(correo: String, comida: Comida): Result<Unit> = runCatching {
        val remotoId = comida.remotoId ?: throw Exception("La comida no está en el servidor")
        val response = api.actualizarComida(correo, remotoId, comida.toInsertarDto())
        if (!response.success) throw Exception(response.message ?: "Error al actualizar la comida")
    }

    override suspend fun eliminarComida(correo: String, remotoId: String): Result<Unit> = runCatching {
        val response = api.eliminarComida(correo, remotoId)
        if (!response.isSuccessful) throw Exception("Error al eliminar la comida")
    }

    private fun Comida.toInsertarDto() = ComidaInsertarDto(
        tipo = tipo.name,
        nombre = nombre,
        detalle = detalle,
        hora = "%02d:%02d".format(horaMinutos / 60, horaMinutos % 60),
        kcal = kcal,
        proteinasG = proteinasG,
        carbosG = carbosG,
        grasasG = grasasG
    )

    private fun ComidaDTO.toDomain(usuarioId: Int): Comida {
        val partes = hora.split(":")
        val minutos = (partes.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (partes.getOrNull(1)?.toIntOrNull() ?: 0)
        return Comida(
            usuarioId = usuarioId,
            tipo = TipoComida.valueOf(tipo),
            nombre = nombre,
            resumen = nombre,
            horaMinutos = minutos,
            kcal = kcal,
            proteinasG = proteinasG,
            carbosG = carbosG,
            grasasG = grasasG,
            detalle = detalle.orEmpty(),
            completada = true,
            remotoId = comidaId
        )
    }
}
