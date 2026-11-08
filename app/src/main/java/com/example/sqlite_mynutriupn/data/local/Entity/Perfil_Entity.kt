package com.example.sqlite_mynutriupn.data.local.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "perfil_usuario")
data class Perfil_Entity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val peso: Double,
    val altura: Double,
    val edad: Int,
    val metaAguaMl: Double // Ej: 2500.0 para 2.5 Litros (HU02)
)
