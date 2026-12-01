package com.upn.nutriupn.data.local.entity

import androidx.room.Entity

@Entity(tableName = "favoritos", primaryKeys = ["usuarioId", "guiaId"])
data class FavoritoEntity(
    val usuarioId: Int,
    val guiaId: Int
)
