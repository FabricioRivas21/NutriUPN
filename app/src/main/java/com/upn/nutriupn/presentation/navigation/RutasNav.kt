package com.upn.nutriupn.presentation.navigation

object RutasNav {
    const val LOGIN = "login"
    const val ONBOARDING = "onboarding?desdePerfil={desdePerfil}"
    const val INICIO = "inicio"
    const val COMIDAS = "comidas"
    const val GUIAS = "guias"
    const val PERFIL = "perfil"
    const val RECORDATORIOS = "recordatorios"

    fun onboarding(desdePerfil: Boolean = false) = "onboarding?desdePerfil=$desdePerfil"

    fun tieneBarraInferior(ruta: String?): Boolean =
        ruta == INICIO || ruta == COMIDAS || ruta == GUIAS || ruta == PERFIL
}
