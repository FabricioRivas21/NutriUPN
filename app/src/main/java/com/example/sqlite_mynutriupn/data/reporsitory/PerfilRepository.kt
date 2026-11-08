package com.example.sqlite_mynutriupn.data.reporsitory

import com.example.sqlite_mynutriupn.data.local.Dao.PerfilDao
import com.example.sqlite_mynutriupn.data.local.Entity.Perfil_Entity
import kotlinx.coroutines.flow.Flow

class PerfilRepository(private val  perfilDao: PerfilDao) {

    //Obtener el flujo del perfil del usuario en tiempo real
    val perfilUsuario: Flow<Perfil_Entity?> = perfilDao.obtenerPerfil()


    //Insertar o actualizar el perfil en la base de datos
    suspend fun guardarPerfil(perfil: Perfil_Entity){
        perfilDao.guardarPerfil(perfil)
    }

    suspend fun eliminarPerfil(){
        perfilDao.eliminarPerfil()
    }
}