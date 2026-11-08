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

    val perfilUsuario: StateFlow<Perfil_Entity?> = repository.perfilUsuario.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun guardarOactualizarPerfil(nombre: String, peso: Double, altura: Double, edad: Int) {
        viewModelScope.launch {
            val metaAguaCalculada = peso * 35.0 // 35 ml por kilo
            val nuevoPerfil = Perfil_Entity(
                nombre = nombre,
                peso = peso,
                altura = altura,
                edad = edad,
                metaAguaMl = metaAguaCalculada
            )
            repository.guardarPerfil(nuevoPerfil)
        }
    }

    fun borrarPerfil() {
        viewModelScope.launch {
            repository.eliminarPerfil()
        }
    }
}