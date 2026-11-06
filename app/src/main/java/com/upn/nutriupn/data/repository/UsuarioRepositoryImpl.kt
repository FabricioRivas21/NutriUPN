package com.upn.nutriupn.data.repository

import com.upn.nutriupn.data.local.Seguridad
import com.upn.nutriupn.data.local.dao.UsuarioDao
import com.upn.nutriupn.data.local.entity.UsuarioEntity
import com.upn.nutriupn.data.local.entity.toDomain
import com.upn.nutriupn.domain.model.Usuario
import com.upn.nutriupn.domain.repository.UsuarioRepository

class UsuarioRepositoryImpl(private val dao: UsuarioDao) : UsuarioRepository {
    override suspend fun iniciarSesion(correo: String, password: String): Usuario? {
        val usuario = dao.getPorCorreo(correo) ?: return null
        if (Seguridad.hash(password, usuario.passwordSal) != usuario.passwordHash) return null
        dao.abrirSesion(usuario.id)
        return usuario.toDomain()
    }

    override suspend fun registrar(nombre: String, correo: String, password: String): Boolean {
        if (dao.getPorCorreo(correo) != null) return false
        val sal = Seguridad.generarSal()
        val id = dao.insertar(
            UsuarioEntity(
                nombre = nombre,
                correo = correo,
                passwordHash = Seguridad.hash(password, sal),
                passwordSal = sal,
                sesionActiva = false
            )
        )
        dao.abrirSesion(id.toInt())
        return true
    }
}
