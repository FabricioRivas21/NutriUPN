package com.example.sqlite_mynutriupn.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sqlite_mynutriupn.data.local.Database.NutriDatabase
import com.example.sqlite_mynutriupn.data.local.Entity.AguaEntity
import com.example.sqlite_mynutriupn.data.reporsitory.AguaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class AguaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AguaRepository

    init {
        val aguaDao = NutriDatabase.getDatabase(application).aguaDao()
        repository = AguaRepository(aguaDao)
    }

    // Total de agua consumida en tiempo real (si es null, devuelve 0.0)
    val totalAguaConsumida: StateFlow<Double> = repository.totalAgua
        .map { it?:0.0 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    // Función para registrar un consumo de agua (+250ml, +500ml, etc.)
    fun agregarAgua(cantidadMl: Double) {
        viewModelScope.launch {
            repository.insertarAgua(AguaEntity(cantidadMl = cantidadMl))
        }
    }

}
