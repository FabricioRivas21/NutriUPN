package com.upn.nutriupn.presentation.common

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatos {
    private val localePeru: Locale = Locale.forLanguageTag("es-PE")

    /** Fecha real del dia, ej. "Martes, 10 de noviembre" */
    val FECHA_LARGA: String
        get() = SimpleDateFormat("EEEE, d 'de' MMMM", localePeru).format(Date()).primeraMayuscula()

    /** Fecha real del dia, ej. "Hoy, Martes 10 Nov" */
    val FECHA_CORTA: String
        get() {
            val dia = SimpleDateFormat("EEEE d", localePeru).format(Date()).primeraMayuscula()
            val mes = SimpleDateFormat("MMM", localePeru).format(Date()).replace(".", "").primeraMayuscula()
            return "Hoy, $dia $mes"
        }

    private fun String.primeraMayuscula(): String =
        replaceFirstChar { if (it.isLowerCase()) it.titlecase(localePeru) else it.toString() }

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
