package com.upn.nutriupn.presentation.screens.login

data class LoginState(
    val esRegistro: Boolean = false,
    val correo: String = "estudiante@upn.pe",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val errorCredenciales: Boolean = false,
    val nombreRegistro: String = "",
    val correoRegistro: String = "",
    val passwordRegistro: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorPassword: String? = null,
    val cargando: Boolean = false,
    val sesionIniciada: Boolean = false,
    val perfilCompleto: Boolean = false
)
