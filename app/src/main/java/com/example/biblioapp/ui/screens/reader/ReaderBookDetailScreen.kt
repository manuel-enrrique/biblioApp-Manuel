package com.example.biblioapp.ui.screens.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioapp.data.model.ActionResult
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.components.BookCoverLarge
import com.example.biblioapp.ui.components.ConfirmReserveDialog
import com.example.biblioapp.ui.components.EmptyState
import com.example.biblioapp.ui.components.LabeledValue
import com.example.biblioapp.ui.components.Pill
import com.example.biblioapp.ui.theme.Destructive
import com.example.biblioapp.ui.theme.Success
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun ReaderBookDetailScreen(
    viewModel: BiblioViewModel,
    bookId: String,
    onBack: () -> Unit,
    onReserved: () -> Unit
) {
    val books by viewModel.books.collectAsStateWithLifecycle()
    val book = books.firstOrNull { it.id == bookId }
    var showReserveDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BiblioTopAppBar(title = "Detalle del Libro", onBack = onBack)
        },
        bottomBar = {
            if (book != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    FilledButton(
                        onClick = { showReserveDialog = true },
                        enabled = book.availableCopies > 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .height(52.dp)
                    ) {
                        Text("Reservar ejemplar")
                    }
                }
            }
        }
    ) { padding ->
        if (book == null) {
            EmptyState(
                title = "Libro no encontrado",
                message = "Este libro ya no está en el catálogo.",
                modifier = Modifier.padding(padding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BookCoverLarge(book = book, width = 138.dp, height = 196.dp)
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = book.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = book.author,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (book.availableCopies > 0) {
                Pill(
                    text = "${book.availableCopies} disponibles",
                    contentColor = Success,
                    containerColor = Success.copy(alpha = 0.12f)
                )
            } else {
                Pill(
                    text = "Agotado",
                    contentColor = Destructive,
                    containerColor = Destructive.copy(alpha = 0.12f)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                LabeledValue(label = "ISBN", value = book.isbn)
                LabeledValue(label = "Categoría", value = book.category)
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Sinopsis",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = book.synopsis,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showReserveDialog && book != null) {
        ConfirmReserveDialog(
            onConfirm = {
                showReserveDialog = false
                when (viewModel.reserve(book.id)) {
                    is ActionResult.Success -> onReserved()
                    is ActionResult.Failure -> Unit
                }
            },
            onDismiss = { showReserveDialog = false }
        )
    }
}
