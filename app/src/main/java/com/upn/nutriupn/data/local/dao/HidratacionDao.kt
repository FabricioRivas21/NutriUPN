package com.upn.nutriupn.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.upn.nutriupn.data.local.entity.HidratacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HidratacionDao {
    @Query("SELECT consumoMl FROM hidratacion WHERE usuarioId = :usuarioId")
    fun getConsumo(usuarioId: Int): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun crearSiNoExiste(hidratacion: HidratacionEntity)

    @Query("UPDATE hidratacion SET consumoMl = MIN(:metaMl, consumoMl + :ml) WHERE usuarioId = :usuarioId")
    suspend fun sumar(usuarioId: Int, ml: Int, metaMl: Int)
}
