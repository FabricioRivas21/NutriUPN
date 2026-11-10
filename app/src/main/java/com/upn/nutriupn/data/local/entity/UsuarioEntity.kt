package com.upn.nutriupn.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.upn.nutriupn.domain.model.Usuario

@Entity(tableName = "usuarios", indices = [Index(value = ["correo"], unique = true)])
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val passwordHash: String,
    val passwordSal: String,
    val metaAguaMl: Int,
    val metaKcal: Int,
    val avatar: String?,
    val sesionActiva: Boolean,
    val peso: Double = 0.0,       // NUEVO
    val altura: Double = 0.0,     // NUEVO
    val edad: Int = 0,            // NUEVO
    val nivelActividad: String = "Sedentario" // NUEVO


)

fun UsuarioEntity.toDomain() = Usuario(
    id = id,
    nombre = nombre,
    correo = correo,
    metaAguaMl = metaAguaMl,
    metaKcal = metaKcal,
    avatar = avatar,
    peso = peso,       // NUEVO
    altura = altura,     // NUEVO
    edad = edad,         // NUEVO
    nivelActividad = nivelActividad // NUEVO
)
