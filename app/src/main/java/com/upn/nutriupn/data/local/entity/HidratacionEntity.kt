package com.upn.nutriupn.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hidratacion")
data class HidratacionEntity(
    @PrimaryKey val usuarioId: Int,
    val consumoMl: Int
)
