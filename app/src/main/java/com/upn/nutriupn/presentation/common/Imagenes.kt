package com.upn.nutriupn.presentation.common

import androidx.annotation.DrawableRes
import com.upn.nutriupn.R

/** Traduce el nombre guardado en Room al drawable (los ids de R cambian entre compilaciones). */
@DrawableRes
fun imagenPorNombre(nombre: String?): Int? = when (nombre) {
    "img_avatar_fabricio" -> R.drawable.img_avatar_fabricio
    "img_comida_avena_manzana" -> R.drawable.img_comida_avena_manzana
    "img_comida_avena_platano" -> R.drawable.img_comida_avena_platano
    "img_comida_barra_frutos" -> R.drawable.img_comida_barra_frutos
    "img_comida_manzana_almendras" -> R.drawable.img_comida_manzana_almendras
    "img_comida_pechuga_quinua" -> R.drawable.img_comida_pechuga_quinua
    "img_comida_pollo_quinua" -> R.drawable.img_comida_pollo_quinua
    else -> null
}
