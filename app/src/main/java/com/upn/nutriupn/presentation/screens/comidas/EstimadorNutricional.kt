package com.upn.nutriupn.presentation.screens.comidas

import java.text.Normalizer
import java.util.Locale

/** Estimación de porciones estándar mediante palabras clave; no sustituye un análisis nutricional clínico. */
internal object EstimadorNutricional {
    data class Resultado(val kcal: Int, val proteinasG: Int, val carbosG: Int, val grasasG: Int)

    private data class Ingrediente(
        val claves: List<String>, val kcal: Int, val proteinas: Int, val carbos: Int, val grasas: Int
    )

    private val ingredientes = listOf(
        Ingrediente(listOf("lenteja", "frejol", "frijol", "garbanzo"), 230, 18, 40, 1),
        Ingrediente(listOf("huevo"), 90, 7, 1, 6),
        Ingrediente(listOf("palta", "aguacate"), 140, 2, 8, 13),
        Ingrediente(listOf("chicha morada", "refresco", "jugo"), 110, 0, 28, 0),
        Ingrediente(listOf("pollo", "pechuga"), 180, 34, 0, 4),
        Ingrediente(listOf("quinua", "quinoa"), 170, 6, 30, 3),
        Ingrediente(listOf("arroz"), 205, 4, 45, 1),
        Ingrediente(listOf("ensalada", "verduras", "vegetales", "tomate"), 45, 2, 9, 0),
        Ingrediente(listOf("avena"), 150, 5, 27, 3),
        Ingrediente(listOf("platano", "banana"), 105, 1, 27, 0),
        Ingrediente(listOf("leche"), 100, 7, 10, 3),
        Ingrediente(listOf("manzana"), 95, 0, 25, 0),
        Ingrediente(listOf("almendra", "nuez", "mani", "cacahuate"), 165, 6, 6, 14),
        Ingrediente(listOf("atun", "pescado"), 150, 30, 0, 4),
        Ingrediente(listOf("papa", "camote"), 130, 3, 30, 0)
    )

    fun estimar(descripcion: String): Resultado {
        val normalizada = Normalizer.normalize(descripcion.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        val encontrados = ingredientes.filter { ingrediente ->
            ingrediente.claves.any { clave -> normalizada.contains(clave) }
        }
        if (encontrados.isEmpty()) return Resultado(450, 20, 55, 15)
        return Resultado(
            kcal = encontrados.sumOf { it.kcal },
            proteinasG = encontrados.sumOf { it.proteinas },
            carbosG = encontrados.sumOf { it.carbos },
            grasasG = encontrados.sumOf { it.grasas }
        )
    }
}
