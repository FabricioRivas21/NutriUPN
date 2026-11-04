package com.example.sqlite_mynutriupn.data.reporsitory

import com.example.sqlite_mynutriupn.data.local.Dao.AguaDao
import com.example.sqlite_mynutriupn.data.local.Entity.AguaEntity
import kotlinx.coroutines.flow.Flow

class AguaRepository(private val aguaDao: AguaDao) {

    // Obtener todos los registros en tiempo real
    val registrosAgua: Flow<List<AguaEntity>> = aguaDao.obtenerRegistrosAgua()

    // Obtener la suma total del agua consumida en mililitros
    val totalAgua: Flow<Double?> = aguaDao.obtenerTotalAgua()

    // Insertar un nuevo consumo de agua
    suspend fun insertarAgua(agua: AguaEntity) {
        aguaDao.insertarAgua(agua)
    }
}