package com.example.biblioapp.ui.screens.auth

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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.biblioapp.data.model.ActionResult
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.components.OtpInput
import com.example.biblioapp.ui.viewmodel.BiblioViewModel
import kotlinx.coroutines.delay

@Composable
fun VerifyOtpScreen(
    viewModel: BiblioViewModel,
    email: String,
    onBack: () -> Unit,
    onVerified: (String) -> Unit
) {
    var code by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var seconds by rememberSaveable { mutableIntStateOf(60) }

    LaunchedEffect(seconds) {
        if (seconds > 0) {
            delay(1000)
            seconds -= 1
        }
    }

    fun verify() {
        when (val result = viewModel.verifyOtp(code)) {
            is ActionResult.Success -> onVerified(email)
            is ActionResult.Failure -> error = result.message
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BiblioTopAppBar(title = "Verificar Código", onBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Ingresa el código de 6 dígitos que enviamos a",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = email,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
            OtpInput(
                value = code,
                onValueChange = {
                    code = it
                    error = null
                }
            )
            if (error != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = error.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            FilledButton(
                onClick = { verify() },
                enabled = code.length == 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Verificar")
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = {
                    seconds = 60
                    viewModel.showMessage("Código reenviado a $email")
                },
                enabled = seconds == 0
            ) {
                Text(
                    if (seconds > 0) {
                        "Reenviar código en ${seconds}s"
                    } else {
                        "Reenviar código"
                    }
                )
            }
        }
    }
}
