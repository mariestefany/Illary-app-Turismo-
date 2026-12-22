package com.illary.app.prototipo.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illary.app.prototipo.model.Rol
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.BotonVolver
import com.illary.app.prototipo.ui.components.Campo
import com.illary.app.prototipo.ui.components.ErrorTexto
import com.illary.app.prototipo.ui.components.Fila
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Titulo

@Composable
private fun Centrado(emoji: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(emoji, fontSize = 64.sp)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
fun BienvenidaScreen(onCrear: () -> Unit, onIngresar: () -> Unit, onExplorar: () -> Unit) {
    Centrado("🌄") {
        Text("Illari", fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Text(
            "Descubre Puno, conoce su historia y arma tu ruta.",
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp),
        )
        Button(onClick = onCrear, modifier = Modifier.fillMaxWidth()) { Text("Crear cuenta") }
        OutlinedButton(onClick = onIngresar, modifier = Modifier.fillMaxWidth()) { Text("Ya tengo cuenta") }
        TextButton(onClick = onExplorar) { Text("Explorar sin cuenta") }
    }
}

@Composable
fun PedirScreen(onCrear: () -> Unit, onIngresar: () -> Unit, onAhoraNo: () -> Unit) {
    Centrado("🔒") {
        Text("Inicia sesión para continuar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(
            "Necesitas una cuenta para reservar, guardar tu itinerario y escribir reseñas.",
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp),
        )
        Button(onClick = onCrear, modifier = Modifier.fillMaxWidth()) { Text("Crear cuenta") }
        OutlinedButton(onClick = onIngresar, modifier = Modifier.fillMaxWidth()) { Text("Ya tengo cuenta") }
        TextButton(onClick = onAhoraNo) { Text("Ahora no") }
    }
}

@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    onIrALogin: () -> Unit,
    cargando: Boolean = false,
    onRegistrar: (nombre: String, email: String, pass: String, rol: Rol, onError: (String?) -> Unit) -> Unit,
) {
    var paso by rememberSaveable { mutableIntStateOf(1) }
    var esNegocio by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var verClave by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Pantalla {
        BotonVolver { if (paso == 2) { paso = 1; error = null } else onVolver() }
        if (paso == 1) {
            Apoyo("Paso 1 de 2")
            Titulo("¿Cómo usarás Illari?")
            Spacer(Modifier.height(8.dp))
            Fila("🧳", "Quiero conocer Puno", "Explora lugares, reserva y arma rutas.", onClick = { esNegocio = false; paso = 2 })
            Fila("🏪", "Tengo un negocio", "Registra tu hotel, restaurante o tour. Un administrador lo revisa.", onClick = { esNegocio = true; paso = 2 })
        } else {
            Apoyo("Paso 2 de 2")
            Titulo("Crea tu cuenta")
            Apoyo("Entrarás como ${if (esNegocio) "responsable de negocio" else "turista"}.")
            Spacer(Modifier.height(12.dp))
            Campo(nombre, { nombre = it; error = null }, "Nombre")
            Campo(correo, { correo = it; error = null }, "Correo", tipo = KeyboardType.Email)
            Campo(clave, { clave = it; error = null }, "Contraseña", tipo = KeyboardType.Password, oculto = !verClave)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { verClave = !verClave }) { Text(if (verClave) "Ocultar contraseña" else "Mostrar contraseña") }
                Spacer(Modifier.width(4.dp))
                Apoyo("Mínimo 6 caracteres")
            }
            ErrorTexto(error)
            Button(
                onClick = { onRegistrar(nombre, correo, clave, if (esNegocio) Rol.RESPONSABLE else Rol.TURISTA) { error = it } },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (cargando) "Creando cuenta..." else "Crear cuenta") }
            TextButton(onClick = onIrALogin) { Text("Ya tengo cuenta") }
        }
    }
}

@Composable
fun LoginScreen(
    onVolver: () -> Unit,
    onIrARegistro: () -> Unit,
    cargando: Boolean = false,
    onEntrar: (email: String, pass: String, onError: (String?) -> Unit) -> Unit,
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var verClave by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Pantalla {
        BotonVolver(onVolver)
        Titulo("Ingresar")
        Spacer(Modifier.height(12.dp))
        Campo(correo, { correo = it; error = null }, "Correo", tipo = KeyboardType.Email)
        Campo(clave, { clave = it; error = null }, "Contraseña", tipo = KeyboardType.Password, oculto = !verClave)
        TextButton(onClick = { verClave = !verClave }) { Text(if (verClave) "Ocultar contraseña" else "Mostrar contraseña") }
        ErrorTexto(error)
        Button(
            onClick = { onEntrar(correo, clave) { error = it } },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (cargando) "Ingresando..." else "Ingresar") }
        TextButton(onClick = onIrARegistro) { Text("No tengo cuenta, crear una") }
    }
}
