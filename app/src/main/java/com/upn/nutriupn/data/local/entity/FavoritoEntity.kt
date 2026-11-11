package com.upn.nutriupn.data.local.entity

import androidx.room.Entity

/** Guia marcada como favorita por un usuario (HU05: leerla despues). */
@Entity(tableName = "favoritos", primaryKeys = ["usuarioId", "guiaId"])
data class FavoritoEntity(
    val usuarioId: Int,
    val guiaId: Int
)
