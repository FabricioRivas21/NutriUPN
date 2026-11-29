package com.upn.nutriupn.domain.usecase

import com.upn.nutriupn.domain.repository.UsuarioRepository

class ActualizarPerfilUseCase(private val repository: UsuarioRepository) {
    private val calcularPlan = CalcularPlanUseCase()

    suspend operator fun invoke(id: Int, peso: Double, altura: Double, edad: Int, nivelActividad: String) {
        val plan = calcularPlan(peso, altura, edad, nivelActividad)
        repository.actualizarPerfil(
            id = id,
            peso = peso,
            altura = altura,
            edad = edad,
            nivelActividad = nivelActividad,
            metaAguaMl = plan.metaAguaMl,
            metaKcal = plan.metaKcal
        )
    }
}