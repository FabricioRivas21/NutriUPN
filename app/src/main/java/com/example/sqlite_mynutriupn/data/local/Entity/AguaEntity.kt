package com.example.sqlite_mynutriupn.data.local.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registro_agua")
data class AguaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cantidadMl: Double, // Ej: 250.0 ml o 500.0 ml añadidos
    val fechaTimestamp: Long = System.currentTimeMillis() // Para saber cuándo se consumió
)