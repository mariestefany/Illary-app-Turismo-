package com.illary.app.ui.screens.perfil

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.illary.app.ui.screens.auth.AuthViewModel

@Composable
fun PerfilScreen(
    onNavigateAuth: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val session by viewModel.session.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text("Perfil", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))
        if (session.isLoggedIn) {
            Text("Nombre: ${session.userName.orEmpty()}", style = MaterialTheme.typography.titleMedium)
            Text("Rol: ${session.userRole.orEmpty()}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(20.dp))
            OutlinedButton(onClick = viewModel::logout, modifier = Modifier.fillMaxWidth()) {
                Text("Cerrar sesión")
            }
        } else {
            Text(
                "Estás explorando como Visitante. Inicia sesión para guardar favoritos, itinerarios y reseñas.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onNavigateAuth, modifier = Modifier.fillMaxWidth()) {
                Text("Iniciar sesión / Registrarse")
            }
        }
    }
}
