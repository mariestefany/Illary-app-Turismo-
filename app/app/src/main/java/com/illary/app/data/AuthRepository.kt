package com.illary.app.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import com.illary.app.prototipo.model.Rol
import com.illary.app.prototipo.model.Usuario
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

@Singleton
class AuthRepository @Inject constructor() {

    private val auth = FirebaseAuth.getInstance()
    private val usuarios = FirebaseFirestore.getInstance().collection("usuarios")

    suspend fun registrar(nombre: String, correo: String, clave: String, rol: Rol): Usuario {
        val cuenta = auth.createUserWithEmailAndPassword(correo, clave).await().user!!
        try {
            usuarios.document(cuenta.uid)
                .set(mapOf("nombre" to nombre, "email" to correo, "rol" to rol.name))
                .await()
        } catch (e: Exception) {
            cuenta.delete().await()
            throw e
        }
        return Usuario(nombre, correo, rol)
    }

    suspend fun entrar(correo: String, clave: String): Usuario {
        auth.signInWithEmailAndPassword(correo, clave).await()
        return usuarioActual()!!
    }

    suspend fun usuarioActual(): Usuario? {
        val cuenta = auth.currentUser ?: return null
        val datos = usuarios.document(cuenta.uid).get().await()
        val correo = cuenta.email.orEmpty()
        val rol = Rol.entries.firstOrNull { it.name == datos.getString("rol") } ?: Rol.TURISTA
        return Usuario(datos.getString("nombre") ?: correo.substringBefore("@"), correo, rol)
    }

    fun salir() = auth.signOut()

    fun mensajeDeError(error: Throwable): String = when (error) {
        is FirebaseAuthUserCollisionException -> "Ese correo ya está registrado. Prueba iniciar sesión."
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
        is FirebaseNetworkException -> "No hay conexión a internet."
        else -> "No se pudo completar: ${error.localizedMessage}"
    }
}
