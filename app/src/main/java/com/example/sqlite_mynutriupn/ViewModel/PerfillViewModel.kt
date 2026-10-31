package com.example.sqlite_mynutriupn.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sqlite_mynutriupn.data.local.Database.NutriDatabase
import com.example.sqlite_mynutriupn.data.local.Entity.Perfil_Entity
import com.example.sqlite_mynutriupn.data.reporsitory.PerfilRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PerfillViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PerfilRepository

    init {
        val perfilDao = NutriDatabase.getDatabase(application).perfilDao()
        repository = PerfilRepository(perfilDao)
    }


    //Flujo de datos expuesto para que la pantalla (compose) lo lea en tiempo real
    val perfilUsuario: StateFlow<Perfil_Entity?> = repository.perfilUsuario.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(50000),
        initialValue = null
    )

    //Funcion para guardar datos y calcular automaticamente la meta de agua (HU02)
    fun guardarOactualizarPerfil(peso: Double, altura: Double, edad: Int){
        viewModelScope.launch {
            //Regla practica nutricional simple: 35 ml de agua por cada kilo de peso
            val metaAguaCalculada = peso * 35.0

            val nuevoPerfil = Perfil_Entity(
                peso = peso,
                altura = altura,
                edad = edad,
                metaAguaMl = metaAguaCalculada
            )
            repository.guardarPerfil(nuevoPerfil)
        }
    }
}