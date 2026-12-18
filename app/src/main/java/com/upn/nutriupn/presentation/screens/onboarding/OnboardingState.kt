package com.upn.nutriupn.presentation.screens.onboarding

import com.upn.nutriupn.domain.model.NivelActividad
import com.upn.nutriupn.domain.model.PlanNutricional

data class OnboardingState(
    val primerNombre: String = "",
    val avatar: String? = null,
    val peso: String = "",
    val altura: String = "",
    val edad: String = "",
    val nivel: NivelActividad = NivelActividad.MODERADO,
    val plan: PlanNutricional = PlanNutricional(2500, 2100),
    val errorPeso: String? = null,
    val errorAltura: String? = null,
    val errorEdad: String? = null,
    val calculado: Boolean = false,
    val calculos: Int = 0,
    val guardando: Boolean = false,
    val guardado: Boolean = false
)
