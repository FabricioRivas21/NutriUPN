package com.upn.nutriupn.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.upn.nutriupn.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE sesionActiva = 1 LIMIT 1")
    fun getUsuarioActivo(): Flow<UsuarioEntity?>

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun getPorCorreo(correo: String): UsuarioEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: UsuarioEntity): Long

    @Query("UPDATE usuarios SET sesionActiva = 0")
    suspend fun cerrarSesiones()

    @Query("UPDATE usuarios SET sesionActiva = 1 WHERE id = :id")
    suspend fun marcarSesion(id: Int)

    @Transaction
    suspend fun abrirSesion(id: Int) {
        cerrarSesiones()
        marcarSesion(id)
    }


    @Query("UPDATE usuarios SET peso = :peso, altura = :altura, edad = :edad, nivelActividad = :nivelActividad, metaAguaMl = :metaAguaMl, metaKcal = :metaKcal WHERE id = :id")
    suspend fun actualizarPerfil(id: Int, peso: Double, altura: Double, edad: Int, nivelActividad: String, metaAguaMl: Int, metaKcal: Int)
}
