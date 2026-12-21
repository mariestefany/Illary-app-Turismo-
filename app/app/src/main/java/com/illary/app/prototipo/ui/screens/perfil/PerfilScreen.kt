package com.illary.app.prototipo.ui.screens.perfil

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.illary.app.prototipo.model.Rol
import com.illary.app.prototipo.model.Usuario
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Tarjeta
import com.illary.app.prototipo.ui.components.Titulo

@Composable
fun PerfilScreen(
    usuario: Usuario,
    onMisReservas: () -> Unit,
    onMiNegocio: () -> Unit,
    onAdmin: () -> Unit,
    onSalir: () -> Unit,
) {
    Pantalla {
        Titulo("Perfil")
        Tarjeta {
            Text(usuario.nombre, fontWeight = FontWeight.SemiBold)
            Apoyo("${usuario.email} · Rol: ${usuario.rol.name.lowercase()}")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onMisReservas, modifier = Modifier.fillMaxWidth()) { Text("Mis reservas") }
        if (usuario.rol == Rol.RESPONSABLE) {
            OutlinedButton(onClick = onMiNegocio, modifier = Modifier.fillMaxWidth()) { Text("Mi negocio") }
        }
        if (usuario.rol == Rol.ADMIN) {
            OutlinedButton(onClick = onAdmin, modifier = Modifier.fillMaxWidth()) { Text("Administración") }
        }
        OutlinedButton(onClick = onSalir, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
    }
}
