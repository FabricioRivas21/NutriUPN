package com.upn.nutriupn.presentation.common

import java.util.Calendar
import java.util.Locale

object Formatos {
    // El diseno usa una fecha fija de ejemplo
    const val FECHA_LARGA = "Jueves, 24 de octubre"
    const val FECHA_CORTA = "Hoy, Jueves 24 Oct"

    fun miles(valor: Int): String = String.format(Locale.US, "%,d", valor)

    /** 1250 -> "1.25", 2500 -> "2.5", 1000 -> "1" */
    fun litros(ml: Int): String =
        String.format(Locale.US, "%.2f", ml / 1000.0).trimEnd('0').trimEnd('.')

    fun hora(minutos: Int, conCero: Boolean = true): String {
        val h24 = minutos / 60
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        val sufijo = if (h24 < 12) "AM" else "PM"
        return if (conCero) String.format(Locale.US, "%02d:%02d %s", h12, minutos % 60, sufijo)
        else String.format(Locale.US, "%d:%02d %s", h12, minutos % 60, sufijo)
    }

    fun horaEntera(hora: Int): String = hora(hora * 60)

    fun minutosActuales(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    }

    fun categoriaImc(imc: Double): String = when {
        imc < 18.5 -> "Bajo peso"
        imc < 25.0 -> "Saludable"
        imc < 30.0 -> "Sobrepeso"
        else -> "Obesidad"
    }
}
