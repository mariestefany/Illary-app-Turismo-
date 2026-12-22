package com.illary.app.prototipo.ui.screens.perfil

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Rol
import com.illary.app.prototipo.model.Usuario
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.Cargando
import com.illary.app.prototipo.ui.components.Fila
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Seccion
import com.illary.app.prototipo.ui.components.Tarjeta
import com.illary.app.prototipo.ui.components.Titulo
import com.illary.app.prototipo.ui.components.Vacio

@Composable
fun PerfilScreen(
    usuario: Usuario,
    favoritos: List<Lugar>,
    cargandoFavoritos: Boolean,
    onLugar: (Int) -> Unit,
    onQuitarFavorito: (Int) -> Unit,
    onMisReservas: () -> Unit,
    onMiNegocio: () -> Unit,
    onAdmin: () -> Unit,
    onSalir: () -> Unit,
) {
    val etiquetaRol = when (usuario.rol) {
        Rol.TURISTA -> "turista"
        Rol.RESPONSABLE -> "negocio"
        Rol.ADMIN -> "administrador"
    }

    Pantalla {
        Titulo("Perfil")
        Tarjeta {
            Text(usuario.nombre, fontWeight = FontWeight.SemiBold)
            Apoyo("${usuario.email} · Rol: $etiquetaRol")
        }
        Spacer(Modifier.height(8.dp))
        if (usuario.rol == Rol.RESPONSABLE || usuario.rol == Rol.ADMIN) {
            OutlinedButton(onClick = onMiNegocio, modifier = Modifier.fillMaxWidth()) { Text("Mi negocio") }
        }
        if (usuario.rol == Rol.ADMIN) {
            OutlinedButton(onClick = onAdmin, modifier = Modifier.fillMaxWidth()) { Text("Administración") }
        }
        OutlinedButton(onClick = onMisReservas, modifier = Modifier.fillMaxWidth()) { Text("Mis reservas") }
        OutlinedButton(onClick = onSalir, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesión") }

        Seccion("Mis favoritos")
        if (cargandoFavoritos && favoritos.isEmpty()) {
            Cargando("Cargando favoritos...")
        } else if (favoritos.isEmpty()) {
            Vacio("Aún no tienes lugares favoritos. Abre un lugar y toca Favorito.")
        } else {
            favoritos.forEach { l ->
                Fila(l.emoji, l.nombre, l.tipo, imagenUrl = l.imagenUrl, onClick = { onLugar(l.id) }) {
                    TextButton(onClick = { onQuitarFavorito(l.id) }) { Text("Quitar de favoritos") }
                }
            }
        }
    }
}
