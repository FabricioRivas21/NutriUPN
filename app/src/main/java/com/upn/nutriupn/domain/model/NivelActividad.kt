package com.upn.nutriupn.domain.model

enum class NivelActividad(val titulo: String, val descripcion: String) {
    SEDENTARIO("Sedentario", "Muchas horas de clase y estudio sentado"),
    LIGERO("Ligero", "Caminatas entre sedes o deporte 1 a 2 veces por semana"),
    MODERADO("Moderado", "Ejercicio de 3 a 4 veces por semana"),
    ACTIVO("Activo", "Deporte o gimnasio casi todos los días");

    companion object {
        fun desde(titulo: String?): NivelActividad =
            entries.firstOrNull { it.titulo.equals(titulo, ignoreCase = true) } ?: SEDENTARIO
    }
}
