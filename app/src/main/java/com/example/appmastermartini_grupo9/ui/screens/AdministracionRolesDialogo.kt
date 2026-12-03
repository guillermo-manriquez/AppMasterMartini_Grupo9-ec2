package com.example.appmastermartini_grupo9.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioDto
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreen
import com.example.appmastermartini_grupo9.viewmodel.AdministracionViewModel

/**
 * Panel de administración (M08, solo ADMIN): lista las cuentas de ms-usuarios y permite
 * cambiar su rol. La propia cuenta no se puede cambiar (el servidor también responde 409).
 */
@Composable
fun AdministracionRolesDialogo(
    usuarioIdActual: Long?,
    rolActual: Rol,
    onCerrar: () -> Unit,
    viewModel: AdministracionViewModel = viewModel()
) {
    val context = LocalContext.current
    val estado by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.cargarUsuarios() }
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.mensajeMostrado()
        }
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(
                text = "Gestionar roles",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Cliente: publica y comenta · Chef: además recetas oficiales · Administrador: además modera y cambia roles.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                when {
                    estado.cargando -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MartiniGreen)
                    }
                    estado.error != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(estado.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = { viewModel.cargarUsuarios() }) { Text("Reintentar") }
                    }
                    else -> LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(estado.usuarios, key = { it.id }) { usuario ->
                            FilaUsuarioRol(
                                usuario = usuario,
                                esUnoMismo = usuario.id == usuarioIdActual,
                                cambiando = estado.cambiandoId == usuario.id,
                                onCambiar = { nuevo -> viewModel.cambiarRol(usuario.id, nuevo, usuarioIdActual, rolActual) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) { Text("Cerrar", color = MartiniGreen) }
        }
    )
}

@Composable
private fun FilaUsuarioRol(
    usuario: UsuarioDto,
    esUnoMismo: Boolean,
    cambiando: Boolean,
    onCambiar: (Rol) -> Unit
) {
    val rol = Rol.desdeTexto(usuario.rol)
    var menuAbierto by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (esUnoMismo) "${usuario.nombre} (tú)" else usuario.nombre,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = usuario.correo,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (cambiando) {
            CircularProgressIndicator(color = MartiniGreen, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        } else {
            Box {
                OutlinedButton(
                    onClick = { menuAbierto = true },
                    enabled = !esUnoMismo,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(rol.etiqueta, style = MaterialTheme.typography.labelMedium)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Cambiar rol de ${usuario.nombre}")
                }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    Rol.asignables.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion.etiqueta) },
                            enabled = opcion != rol,
                            onClick = {
                                menuAbierto = false
                                onCambiar(opcion)
                            }
                        )
                    }
                }
            }
        }
    }
}
