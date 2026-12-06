package com.example.biblioapp.ui.screens.librarian

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.FilledButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioapp.data.model.ActionResult
import com.example.biblioapp.data.model.ScanMode
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun DirectLoanScreen(
    viewModel: BiblioViewModel,
    onBack: () -> Unit,
    onRegistered: () -> Unit,
    onScanBook: () -> Unit
) {
    var readerQuery by rememberSaveable { mutableStateOf("") }
    var bookQuery by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val scanResult by viewModel.scanResult.collectAsStateWithLifecycle()

    LaunchedEffect(scanResult) {
        val result = scanResult
        if (result?.mode == ScanMode.FILL_ISBN) {
            bookQuery = result.value
            error = null
            viewModel.consumeScanResult(ScanMode.FILL_ISBN)
        }
    }

    fun submit() {
        error = when {
            readerQuery.isBlank() -> "Ingresa el correo o ID del lector"
            bookQuery.isBlank() -> "Ingresa el ISBN o título del libro"
            else -> null
        }
        if (error != null) return
        when (val result = viewModel.directLoan(readerQuery, bookQuery)) {
            is ActionResult.Success -> onRegistered()
            is ActionResult.Failure -> error = result.message
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BiblioTopAppBar(title = "Préstamo Directo", onBack = onBack)
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                FilledButton(
                    onClick = { submit() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(52.dp)
                ) {
                    Text("Registrar préstamo")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Registra un préstamo para un lector sin necesidad de una reserva previa.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = readerQuery,
                onValueChange = {
                    readerQuery = it
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Correo o ID del lector") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = bookQuery,
                onValueChange = {
                    bookQuery = it
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("ISBN o título del libro") },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = onScanBook) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = "Escanear ISBN"
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp)
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Fecha de devolución: +7 días",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (error != null) {
                Text(
                    text = error.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
