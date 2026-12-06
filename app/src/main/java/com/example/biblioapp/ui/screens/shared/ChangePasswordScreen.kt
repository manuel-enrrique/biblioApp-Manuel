package com.example.biblioapp.ui.screens.shared

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.biblioapp.data.model.ActionResult
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.components.PasswordField
import com.example.biblioapp.ui.components.SuccessDialog
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun ChangePasswordScreen(
    viewModel: BiblioViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var currentPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var showSuccess by rememberSaveable { mutableStateOf(false) }

    fun submit() {
        error = when {
            currentPassword.isBlank() -> "Ingresa tu contraseña actual"
            newPassword.length < 6 -> "La nueva contraseña debe tener al menos 6 caracteres"
            newPassword != confirmPassword -> "Las contraseñas no coinciden"
            else -> null
        }
        if (error != null) return

        when (val result = viewModel.changePassword(currentPassword, newPassword)) {
            is ActionResult.Success -> showSuccess = true
            is ActionResult.Failure -> error = result.message
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BiblioTopAppBar(title = "Cambiar Contraseña", onBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            PasswordField(
                value = currentPassword,
                onValueChange = {
                    currentPassword = it
                    error = null
                },
                label = "Contraseña actual"
            )
            Spacer(modifier = Modifier.height(12.dp))
            PasswordField(
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    error = null
                },
                label = "Nueva contraseña"
            )
            Spacer(modifier = Modifier.height(12.dp))
            PasswordField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    error = null
                },
                label = "Confirmar nueva contraseña"
            )
            if (error != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = error.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            FilledButton(
                onClick = { submit() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Actualizar contraseña")
            }
        }
    }

    if (showSuccess) {
        SuccessDialog(
            title = "Contraseña actualizada",
            message = "Tu contraseña se actualizó correctamente.",
            onDismiss = onSaved
        )
    }
}
