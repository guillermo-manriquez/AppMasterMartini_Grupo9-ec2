package com.example.appmastermartini_grupo9.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.ui.theme.MartiniDarkKhaki
import com.example.appmastermartini_grupo9.ui.theme.MartiniFloralWhite
import com.example.appmastermartini_grupo9.ui.theme.MartiniGoldAccent
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreen
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreenDark
import com.example.appmastermartini_grupo9.ui.theme.MartiniSlate
import com.example.appmastermartini_grupo9.ui.theme.MartiniTeal
import com.example.appmastermartini_grupo9.ui.utils.CertificadoPdf
import kotlin.math.sin

/*
 * Certificados (M14): pantalla de felicitación al terminar un curso, la tarjeta del certificado
 * y la sección "Mis certificados" del perfil. Los datos vienen de CursosViewModel.
 */

/** Genera el PDF y abre "Compartir"; si algo falla se avisa con un Toast. */
fun compartirCertificado(context: Context, certificado: Certificado) {
    runCatching { CertificadoPdf.compartir(context, certificado) }
        .onFailure { Toast.makeText(context, "No se pudo generar el PDF del certificado", Toast.LENGTH_LONG).show() }
}

/**
 * Pantalla completa que aparece al aprobar el quiz que termina el curso:
 * trofeo con rebote, confeti cayendo y el certificado que sube desde abajo.
 */
@Composable
fun PantallaFelicitacion(certificado: Certificado, onCerrar: () -> Unit) {
    val context = LocalContext.current

    // Trofeo: entra con un rebote (escala 0 -> 1 con resorte)
    val escalaTrofeo = remember { Animatable(0f) }
    var mostrarCertificado by remember { mutableStateOf(false) }
    LaunchedEffect(certificado.codigo) {
        escalaTrofeo.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        mostrarCertificado = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Confeti(modifier = Modifier.fillMaxSize())

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MartiniGoldAccent.copy(alpha = 0.18f),
                modifier = Modifier
                    .size(112.dp)
                    .scale(escalaTrofeo.value)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = MartiniGoldAccent,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
            Text(
                "¡Felicitaciones!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Terminaste el curso y obtuviste tu certificado.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            AnimatedVisibility(
                visible = mostrarCertificado,
                enter = fadeIn(tween(500)) + slideInVertically(tween(600)) { it / 2 }
            ) {
                TarjetaCertificado(certificado)
            }

            Button(
                onClick = { compartirCertificado(context, certificado) },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Compartir certificado (PDF)", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onCerrar,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Volver al curso")
            }
            Text(
                "Lo encontrarás siempre en tu perfil, en «Mis certificados».",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Confeti de colores de marca que cae sin parar detrás del contenido. */
@Composable
private fun Confeti(modifier: Modifier = Modifier) {
    val transicion = rememberInfiniteTransition(label = "confeti")
    val avance by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "caida"
    )
    val colores = listOf(MartiniGoldAccent, MartiniGreen, MartiniTeal, MartiniDarkKhaki)
    Canvas(modifier = modifier) {
        val piezas = 36
        for (i in 0 until piezas) {
            // Cada pieza tiene su columna, velocidad y desfase fijos (derivados de i), así no salta entre cuadros
            val x = size.width * ((i * 37 % piezas) + 0.5f) / piezas
            val desfase = (i * 0.137f) % 1f
            val velocidad = 0.7f + (i % 4) * 0.15f
            val y = ((avance * velocidad + desfase) % 1f) * (size.height + 40f) - 20f
            val vaiven = sin((avance * 6.28f * 2) + i) * 12f
            drawCircle(
                color = colores[i % colores.size].copy(alpha = 0.55f),
                radius = 4f + (i % 3) * 2f,
                center = Offset(x + vaiven, y)
            )
        }
    }
}

/** El certificado como "diploma": crema con marco verde y dorado, igual que el PDF. */
@Composable
fun TarjetaCertificado(certificado: Certificado, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MartiniFloralWhite,
        border = BorderStroke(4.dp, MartiniGreen),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .padding(8.dp)
                .border(1.dp, MartiniDarkKhaki, RoundedCornerShape(10.dp))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = MartiniDarkKhaki, modifier = Modifier.size(36.dp))
            Text(
                "MASTER MARTINI ACADEMY",
                color = MartiniDarkKhaki,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )
            Text(
                "Certificado de Aprobación",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MartiniGreenDark,
                textAlign = TextAlign.Center
            )
            Text("Se certifica que", fontStyle = FontStyle.Italic, fontSize = 13.sp, color = MartiniSlate)
            Text(
                certificado.usuarioNombre,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MartiniGreen,
                textAlign = TextAlign.Center
            )
            Text("aprobó el curso", fontStyle = FontStyle.Italic, fontSize = 13.sp, color = MartiniSlate)
            Text(
                certificado.cursoTitulo,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MartiniGreenDark,
                textAlign = TextAlign.Center
            )
            Text(
                "${certificado.chef} · ${certificado.horasTexto}",
                fontSize = 13.sp,
                color = MartiniSlate,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                DatoPie(titulo = "Fecha", valor = certificado.fechaLegible)
                DatoPie(titulo = "Código", valor = certificado.codigo, alFinal = true)
            }
        }
    }
}

@Composable
private fun DatoPie(titulo: String, valor: String, alFinal: Boolean = false) {
    Column(horizontalAlignment = if (alFinal) Alignment.End else Alignment.Start) {
        Text(valor, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MartiniGreenDark)
        Text(titulo, fontSize = 11.sp, color = MartiniSlate)
    }
}

/**
 * Sección "Mis certificados" del perfil. Al tocar uno se abre en un diálogo con el botón de compartir.
 */
@Composable
fun SeccionMisCertificados(
    certificados: List<Certificado>,
    cargando: Boolean,
    error: String?,
    onReintentar: () -> Unit,
    onIrACursos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var abierto by remember { mutableStateOf<Certificado?>(null) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = MartiniGoldAccent)
            Spacer(Modifier.size(8.dp))
            Text(
                "Mis certificados",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            if (certificados.isNotEmpty()) {
                Text(
                    "${certificados.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when {
            cargando && certificados.isEmpty() -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
            error != null && certificados.isEmpty() -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "No se pudieron cargar tus certificados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onReintentar) { Text("Reintentar") }
            }
            certificados.isEmpty() -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Termina un curso y aprueba su quiz final para obtener tu primer certificado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onIrACursos) { Text("Ver cursos") }
            }
            else -> certificados.forEach { certificado ->
                FilaCertificado(certificado, onClick = { abierto = certificado })
            }
        }
    }

    abierto?.let { certificado ->
        Dialog(onDismissRequest = { abierto = null }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaCertificado(certificado)
                Button(
                    onClick = { compartirCertificado(context, certificado) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Compartir PDF")
                }
                OutlinedButton(
                    onClick = { abierto = null },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Cerrar") }
            }
        }
    }
}

@Composable
private fun FilaCertificado(certificado: Certificado, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Surface(shape = CircleShape, color = MartiniGoldAccent.copy(alpha = 0.2f), modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MartiniGoldAccent)
                }
            }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    certificado.cursoTitulo,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${certificado.fechaLegible} · ${certificado.codigo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
