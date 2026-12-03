package com.example.appmastermartini_grupo9.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo9.model.ValidadorAuth
import com.example.appmastermartini_grupo9.ui.theme.MartiniGreen
import com.example.appmastermartini_grupo9.viewmodel.PasoRecuperacion
import com.example.appmastermartini_grupo9.viewmodel.RecuperarClaveViewModel

/**
 * Diálogo de recuperación de contraseña (M09), en tres pasos:
 * 1) correo -> 2) código de 6 dígitos + nueva clave -> 3) éxito y volver al login.
 * El código lo imprime ms-usuarios en su consola (no hay servidor de correo).
 * Las validaciones las hace el ViewModel con [ValidadorAuth]; aquí solo se muestran.
 */
@Composable
fun RecuperarClaveDialogo(
    viewModel: RecuperarClaveViewModel,
    onCerrar: () -> Unit,
    onClaveRestablecida: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()

    var correo by rememberSaveable { mutableStateOf(estado.correo) }
    var codigo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var confirmacion by rememberSaveable { mutableStateOf("") }
    var claveVisible by rememberSaveable { mutableStateOf(false) }
    val colorIcono = MartiniGreen.copy(alpha = 0.7f)

    AlertDialog(
        onDismissRequest = { if (!estado.enviando) onCerrar() },
        title = {
            Text(
                text = when (estado.paso) {
                    PasoRecuperacion.CORREO -> "Recuperar contraseña"
                    PasoRecuperacion.CODIGO -> "Ingresa el código"
                    PasoRecuperacion.LISTO -> "¡Contraseña actualizada!"
                },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (estado.paso) {
                    PasoRecuperacion.CORREO -> {
                        Text(
                            "Escribe el correo de tu cuenta y te generaremos un código de 6 dígitos, válido por 15 minutos.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        AuthTextField(
                            label = "Correo electrónico",
                            value = correo,
                            onValueChange = { correo = it },
                            placeholder = "ejemplo@mastermartini.cl",
                            leadingIcon = {
                                Icon(Icons.Outlined.Email, contentDescription = "Correo", tint = colorIcono, modifier = Modifier.size(20.dp))
                            },
                            isError = estado.errores.containsKey(ValidadorAuth.CORREO),
                            errorMessage = estado.errores[ValidadorAuth.CORREO],
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                    }

                    PasoRecuperacion.CODIGO -> {
                        Text(
                            "Generamos un código para ${estado.correo}. Por ahora no se envía por correo: " +
                                "pídelo a quien administra el servidor (aparece en la consola de ms-usuarios).",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        AuthTextField(
                            label = "Código de 6 dígitos",
                            value = codigo,
                            onValueChange = { nuevo -> codigo = nuevo.filter { it.isDigit() }.take(6) },
                            placeholder = "123456",
                            isError = estado.errores.containsKey(ValidadorAuth.CODIGO),
                            errorMessage = estado.errores[ValidadorAuth.CODIGO],
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                        AuthTextField(
                            label = "Nueva contraseña",
                            value = clave,
                            onValueChange = { clave = it },
                            placeholder = "Mínimo 6 caracteres",
                            leadingIcon = {
                                Icon(Icons.Outlined.Lock, contentDescription = "Contraseña", tint = colorIcono, modifier = Modifier.size(20.dp))
                            },
                            trailingIcon = {
                                IconButton(onClick = { claveVisible = !claveVisible }) {
                                    Icon(
                                        imageVector = if (claveVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (claveVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                        tint = colorIcono,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            },
                            visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            isError = estado.errores.containsKey(ValidadorAuth.CLAVE),
                            errorMessage = estado.errores[ValidadorAuth.CLAVE],
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        AuthTextField(
                            label = "Confirmar contraseña",
                            value = confirmacion,
                            onValueChange = { confirmacion = it },
                            placeholder = "Repite la nueva contraseña",
                            visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            isError = estado.errores.containsKey(ValidadorAuth.CONFIRMACION),
                            errorMessage = estado.errores[ValidadorAuth.CONFIRMACION],
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { viewModel.volverAlCorreo() }, enabled = !estado.enviando) {
                                Text("Cambiar correo")
                            }
                            TextButton(onClick = { viewModel.reenviarCodigo() }, enabled = !estado.enviando) {
                                Text("Pedir otro código")
                            }
                        }
                    }

                    PasoRecuperacion.LISTO -> {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MartiniGreen,
                            modifier = Modifier
                                .size(56.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                        Text(
                            estado.mensaje ?: "Ya puedes iniciar sesión con tu nueva contraseña.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // Error del servidor (código incorrecto, sin conexión...)
                estado.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
                if (estado.enviando) {
                    Spacer(Modifier.height(4.dp))
                    CircularProgressIndicator(
                        color = MartiniGreen,
                        modifier = Modifier
                            .size(28.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (estado.paso) {
                        PasoRecuperacion.CORREO -> viewModel.solicitarCodigo(correo)
                        PasoRecuperacion.CODIGO -> viewModel.restablecer(codigo, clave, confirmacion)
                        PasoRecuperacion.LISTO -> onClaveRestablecida()
                    }
                },
                enabled = !estado.enviando,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MartiniGreen)
            ) {
                Text(
                    text = when (estado.paso) {
                        PasoRecuperacion.CORREO -> "Generar código"
                        PasoRecuperacion.CODIGO -> "Cambiar contraseña"
                        PasoRecuperacion.LISTO -> "Ir a iniciar sesión"
                    },
                    color = Color.White
                )
            }
        },
        dismissButton = {
            if (estado.paso != PasoRecuperacion.LISTO) {
                TextButton(onClick = onCerrar, enabled = !estado.enviando) { Text("Cancelar") }
            }
        }
    )
}
