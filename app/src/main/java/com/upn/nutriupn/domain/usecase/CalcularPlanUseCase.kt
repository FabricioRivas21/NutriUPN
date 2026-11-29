package com.upn.nutriupn.domain.usecase

class CalcularPlanUseCase {

    data class ResultadoPlan(
        val metaAguaMl: Int,
        val metaKcal: Int
    )

    operator fun invoke(
        peso: Double,
        altura: Double,
        edad: Int,
        nivelActividad: String
    ): ResultadoPlan {

        val metaAgua = if (peso > 0) (peso * 35).toInt() else 2500

        val factorActividad = when (nivelActividad) {
            "Ligero" -> 1.2
            "Moderado" -> 1.4
            "Activo" -> 1.6
            else -> 1.1
        }

        val metaKcal = if (peso > 0 && altura > 0 && edad > 0) {
            val tmbBase = (10 * peso) + (6.25 * altura) - (5 * edad) + 5
            val calculo = (tmbBase * factorActividad).toInt()
            if (calculo < 1500) 1500 else calculo
        } else {
            2100
        }

        return ResultadoPlan(
            metaAguaMl = metaAgua,
            metaKcal = metaKcal
        )
    }
}