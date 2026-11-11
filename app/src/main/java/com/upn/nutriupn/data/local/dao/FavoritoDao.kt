package com.upn.nutriupn.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.upn.nutriupn.data.local.entity.FavoritoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritoDao {
    @Query("SELECT guiaId FROM favoritos WHERE usuarioId = :usuarioId")
    fun getFavoritos(usuarioId: Int): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(favorito: FavoritoEntity)

    @Query("DELETE FROM favoritos WHERE usuarioId = :usuarioId AND guiaId = :guiaId")
    suspend fun eliminar(usuarioId: Int, guiaId: Int)
}
