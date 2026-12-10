package com.illary.app.ui.screens.negocio

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NegocioScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text("Mi negocio", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Aquí el responsable podrá solicitar el registro de su negocio, editar su ficha y ver el estado de aprobación (Semana 5).",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
