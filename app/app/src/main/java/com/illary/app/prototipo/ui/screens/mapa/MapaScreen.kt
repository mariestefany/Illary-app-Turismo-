package com.illary.app.prototipo.ui.screens.mapa

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Ruta
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.Tarjeta

/**
 * Mapa de ejemplo dibujado con Canvas (lago + puntos).
 * Más adelante se reemplaza por osmdroid con las coordenadas reales (lat/lng).
 */
@Composable
fun MapaScreen(
    lugares: List<Lugar>,
    ruta: Ruta?,
    onQuitarRuta: () -> Unit,
    onVerDetalle: (Int) -> Unit,
) {
    var seleccionado by rememberSaveable { mutableStateOf<Int?>(null) }
    val publicados = lugares.filter { it.estado == "publicado" }
    val lago = Color(0xFF4A8FD6).copy(alpha = 0.35f)
    val linea = MaterialTheme.colorScheme.primary
    val fondoPunto = MaterialTheme.colorScheme.surface
    val sel = publicados.firstOrNull { it.id == seleccionado }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(MaterialTheme.colorScheme.primaryContainer),
        ) {
            val ancho = maxWidth
            val alto = maxHeight

            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val p = Path().apply {
                    moveTo(0.58f * w, 0f)
                    cubicTo(0.80f * w, 0.08f * h, w, 0.14f * h, w, 0.40f * h)
                    lineTo(w, h)
                    lineTo(0.38f * w, h)
                    cubicTo(0.46f * w, 0.84f * h, 0.56f * w, 0.78f * h, 0.50f * w, 0.64f * h)
                    cubicTo(0.47f * w, 0.52f * h, 0.52f * w, 0.40f * h, 0.56f * w, 0.28f * h)
                    cubicTo(0.58f * w, 0.18f * h, 0.56f * w, 0.08f * h, 0.58f * w, 0f)
                    close()
                }
                drawPath(p, lago)
                if (ruta != null) {
                    val pts = ruta.lugarIds.mapNotNull { id -> publicados.firstOrNull { it.id == id } }
                    for (k in 0 until pts.size - 1) {
                        drawLine(
                            color = linea,
                            start = Offset(pts[k].x * w, pts[k].y * h),
                            end = Offset(pts[k + 1].x * w, pts[k + 1].y * h),
                            strokeWidth = 5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)),
                        )
                    }
                }
            }

            Text("Puno", fontSize = 12.sp, modifier = Modifier.offset(x = ancho * 0.22f, y = alto * 0.62f))

            publicados.forEach { l ->
                Column(
                    modifier = Modifier
                        .offset(x = ancho * l.x - 22.dp, y = alto * l.y - 22.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(fondoPunto)
                        .border(2.dp, linea, CircleShape)
                        .clickable { seleccionado = l.id },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) { Text(l.emoji, fontSize = 20.sp) }
            }
        }

        Column(Modifier.padding(16.dp)) {
            if (ruta != null) {
                Tarjeta {
                    Text("Ruta: ${ruta.nombre}", fontWeight = FontWeight.Bold)
                    Apoyo(ruta.duracion)
                    OutlinedButton(onClick = onQuitarRuta) { Text("Quitar ruta") }
                }
            }
            if (sel != null) {
                Tarjeta {
                    Text(sel.nombre, fontWeight = FontWeight.Bold)
                    Apoyo(sel.tipo)
                    Button(onClick = { onVerDetalle(sel.id) }) { Text("Ver detalle") }
                }
            } else {
                Apoyo("Toca un punto del mapa para ver el lugar. Este mapa es de ejemplo: después usarás osmdroid.")
            }
        }
    }
}
