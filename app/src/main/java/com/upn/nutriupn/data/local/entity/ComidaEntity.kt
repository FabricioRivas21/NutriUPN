package com.upn.nutriupn.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.upn.nutriupn.domain.model.Comida
import com.upn.nutriupn.domain.model.TipoComida

@Entity(tableName = "comidas", indices = [Index("usuarioId")])
data class ComidaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,
    val tipo: String,
    val nombre: String,
    val resumen: String,
    val horaMinutos: Int,
    val kcal: Int,
    val proteinasG: Int,
    val carbosG: Int,
    val grasasG: Int,
    val detalle: String,
    val imagen: String?,
    val imagenResumen: String?,
    val completada: Boolean,
    val metaKcal: Int,
    val remotoId: String? = null
)

fun ComidaEntity.toDomain() = Comida(
    id, usuarioId, TipoComida.valueOf(tipo), nombre, resumen, horaMinutos, kcal, proteinasG,
    carbosG, grasasG, detalle, imagen, imagenResumen, completada, metaKcal, remotoId
)

fun Comida.toEntity() = ComidaEntity(
    id, usuarioId, tipo.name, nombre, resumen, horaMinutos, kcal, proteinasG,
    carbosG, grasasG, detalle, imagen, imagenResumen, completada, metaKcal, remotoId
)
