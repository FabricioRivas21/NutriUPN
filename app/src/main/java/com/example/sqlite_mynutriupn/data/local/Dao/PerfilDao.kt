package com.example.sqlite_mynutriupn.data.local.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.sqlite_mynutriupn.data.local.Entity.Perfil_Entity
import kotlinx.coroutines.flow.Flow


@Dao
interface PerfilDao {

    //Inserta o actualiza el perfil del estudiante
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarPerfil(perfil: Perfil_Entity)

    //Optiene el perfil de forma reactiva utiizando Flow
    @Query("SELECT * FROM perfil_usuario LIMIT 1")
    fun obtenerPerfil(): Flow<Perfil_Entity?>

    @Query("DELETE FROM perfil_usuario")
    suspend fun eliminarPerfil()
}