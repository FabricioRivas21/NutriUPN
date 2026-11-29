package com.upn.nutriupn.presentation.screens.onboarding

data class OnboardingState(
    val peso: String = "",
    val altura: String = "",
    val edad: String = "",
    val nivelActividad: String = "Sedentario",
    val metaAguaMl: Int = 2500,
    val metaKcal: Int = 2100,
    val isLoading: Boolean = false,
    val error: String? = null,
    val guardadoExitoso: Boolean = false
)