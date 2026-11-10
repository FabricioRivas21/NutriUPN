package com.upn.nutriupn.domain.usecase

class CalcularPlanUseCase {
    data class ResultadoPlan(
        val metaAguaMl: Int,
        val metaKcal: Int
    )

    operator fun invoke(peso: Double, altura: Double, edad: Int, nivelActividad: String): ResultadoPlan {
        // Tu fórmula de agua: 35 ml por kilo
        val metaAgua = (peso * 35).toInt()

        // Cálculo base de calorías según el nivel de actividad y peso
        val factorActividad = when (nivelActividad) {
            "Ligero" -> 1.2
            "Moderado" -> 1.4
            "Activo" -> 1.6
            else -> 1.1 // Sedentario por defecto
        }

        // Fórmula básica de TMB corregida
        val tmbBase = (10 * peso) + (6.25 * altura) - (5 * edad) + 5
        val metaKcal = (tmbBase * factorActividad).toInt().coerceAtLeast(1500)

        return ResultadoPlan(
            metaAguaMl = if (metaAgua > 0) metaAgua else 2500,
            metaKcal = if (metaKcal > 0) metaKcal else 2100
        )
    }
}