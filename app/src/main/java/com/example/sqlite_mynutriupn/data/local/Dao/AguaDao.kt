package com.example.sqlite_mynutriupn.data.local.Dao


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.sqlite_mynutriupn.data.local.Entity.AguaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AguaDao {

    // Inserta un nuevo registro de consumo de agua (ej. +250ml o +500ml)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarAgua(agua: AguaEntity)

    // Obtiene la lista de todos los registros de agua en tiempo real
    @Query("SELECT * FROM registro_agua")
    fun obtenerRegistrosAgua(): Flow<List<AguaEntity>>

    // Obtiene la suma total en mililitros del agua consumida
    @Query("SELECT SUM(cantidadMl) FROM registro_agua")
    fun obtenerTotalAgua(): Flow<Double?>
}