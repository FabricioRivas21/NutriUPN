package com.upn.nutriupn.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.upn.nutriupn.data.local.entity.ComidaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ComidaDao {
    @Query("SELECT * FROM comidas WHERE usuarioId = :usuarioId ORDER BY horaMinutos ASC")
    fun getComidas(usuarioId: Int): Flow<List<ComidaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarComida(comida: ComidaEntity)

    @Update
    suspend fun actualizarComida(comida: ComidaEntity)

    @Delete
    suspend fun eliminarComida(comida: ComidaEntity)

    @Query("SELECT remotoId FROM comidas WHERE usuarioId = :usuarioId AND remotoId IS NOT NULL")
    suspend fun getRemotoIds(usuarioId: Int): List<String>

    @Query("DELETE FROM comidas WHERE usuarioId = :usuarioId AND tipo = :tipo AND completada = 0")
    suspend fun eliminarPendientes(usuarioId: Int, tipo: String)

    /** Una comida registrada reemplaza a la programada (pendiente) de ese tipo. */
    @Transaction
    suspend fun registrarComida(comida: ComidaEntity) {
        eliminarPendientes(comida.usuarioId, comida.tipo)
        insertarComida(comida)
    }
}
