package com.upn.nutriupn.domain.model

data class PlanNutricional(val aguaMl: Int, val kcal: Int) {
    val proteinasG: Int get() = Math.round(kcal * 0.20f / 4)
    val carbosG: Int get() = Math.round(kcal * 0.50f / 4)
    val grasasG: Int get() = Math.round(kcal * 0.30f / 9)
    val vasos: Int get() = Math.round(aguaMl / 250f)
}
