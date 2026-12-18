package com.upn.nutriupn.presentation.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upn.nutriupn.domain.usecase.IniciarSesionUseCase
import com.upn.nutriupn.domain.usecase.RegistrarUsuarioUseCase
import com.upn.nutriupn.presentation.event.LoginEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val iniciarSesionUseCase: IniciarSesionUseCase,
    private val registrarUsuarioUseCase: RegistrarUsuarioUseCase
) : ViewModel() {
    private val _estados = MutableStateFlow(LoginState())
    val estados: StateFlow<LoginState> = _estados.asStateFlow()

    fun onEvento(evento: LoginEvent) {
        when (evento) {
            is LoginEvent.OnCambiarPestana -> _estados.update {
                it.copy(esRegistro = evento.esRegistro, passwordVisible = false)
            }
            is LoginEvent.OnCorreoChange -> _estados.update { it.copy(correo = evento.correo) }
            is LoginEvent.OnPasswordChange -> _estados.update { it.copy(password = evento.password) }
            is LoginEvent.OnAlternarPassword -> _estados.update { it.copy(passwordVisible = !it.passwordVisible) }
            is LoginEvent.OnCerrarError -> _estados.update { it.copy(errorCredenciales = false) }
            is LoginEvent.OnIniciarSesion -> iniciarSesion()
            is LoginEvent.OnNombreRegistroChange -> _estados.update {
                it.copy(nombreRegistro = evento.nombre, errorNombre = null)
            }
            is LoginEvent.OnCorreoRegistroChange -> _estados.update {
                it.copy(correoRegistro = evento.correo, errorCorreo = null)
            }
            is LoginEvent.OnPasswordRegistroChange -> _estados.update {
                it.copy(passwordRegistro = evento.password, errorPassword = null)
            }
            is LoginEvent.OnRegistrar -> registrar()
            is LoginEvent.OnSesionConsumida -> _estados.update {
                it.copy(sesionIniciada = false, password = "", passwordRegistro = "")
            }
        }
    }

    private fun iniciarSesion() {
        val actual = _estados.value
        if (actual.cargando) return
        _estados.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val usuario = iniciarSesionUseCase(actual.correo, actual.password)
            _estados.update {
                it.copy(
                    cargando = false,
                    errorCredenciales = usuario == null,
                    sesionIniciada = usuario != null,
                    perfilCompleto = usuario != null && usuario.peso > 0 && usuario.altura > 0 && usuario.edad > 0
                )
            }
        }
    }

    private fun registrar() {
        val actual = _estados.value
        if (actual.cargando) return
        val errorNombre = if (actual.nombreRegistro.isBlank()) "Ingresa tu nombre completo" else null
        val errorCorreo = if (!actual.correoRegistro.trim().lowercase().matches(CORREO_UPN)) {
            "Usa tu correo institucional @upn.pe"
        } else null
        val errorPassword = if (actual.passwordRegistro.length < 8) "Mínimo 8 caracteres" else null
        if (errorNombre != null || errorCorreo != null || errorPassword != null) {
            _estados.update {
                it.copy(errorNombre = errorNombre, errorCorreo = errorCorreo, errorPassword = errorPassword)
            }
            return
        }
        _estados.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val creado = registrarUsuarioUseCase(actual.nombreRegistro, actual.correoRegistro, actual.passwordRegistro)
            _estados.update {
                it.copy(
                    cargando = false,
                    sesionIniciada = creado,
                    errorCorreo = if (creado) null else "Este correo ya tiene una cuenta"
                )
            }
        }
    }

    private companion object {
        val CORREO_UPN = Regex("^[a-z0-9._%+-]+@upn\\.pe$")
    }
}
