package com.upn.nutriupn.presentation.screens.perfil

import com.upn.nutriupn.domain.model.NivelActividad
import com.upn.nutriupn.domain.model.PlanNutricional
import com.upn.nutriupn.domain.model.Usuario

data class PerfilState(
    val usuario: Usuario? = null,
    val totalFavoritos: Int = 0,
    val consumoAguaMl: Int = 0,
    val confirmarCierre: Boolean = false,
    val sesionCerrada: Boolean = false
) {
    val perfilCompleto: Boolean
        get() = usuario != null && usuario.peso > 0 && usuario.altura > 0 && usuario.edad > 0

    val imc: Double?
        get() {
            val u = usuario ?: return null
            if (u.peso <= 0 || u.altura <= 0) return null
            val metros = u.altura / 100.0
            return u.peso / (metros * metros)
        }

    val nivel: NivelActividad get() = NivelActividad.desde(usuario?.nivelActividad)

    val plan: PlanNutricional get() = PlanNutricional(usuario?.metaAguaMl ?: 2500, usuario?.metaKcal ?: 2100)

    val codigo: String?
        get() {
            val usuarioCorreo = usuario?.correo?.substringBefore("@") ?: return null
            return if (usuarioCorreo.matches(Regex("[nN]\\d{8}"))) usuarioCorreo.uppercase() else null
        }

    val iniciales: String
        get() = usuario?.nombre?.trim()?.split(" ")?.filter { it.isNotEmpty() }?.take(2)
            ?.joinToString("") { it.first().uppercase() } ?: ""
}
