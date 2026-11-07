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
    val sesionActiva: Boolean
)

fun UsuarioEntity.toDomain() = Usuario(id, nombre, correo, metaAguaMl, metaKcal, avatar)
