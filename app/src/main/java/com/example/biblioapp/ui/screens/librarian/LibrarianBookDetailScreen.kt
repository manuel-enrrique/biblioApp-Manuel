package com.example.biblioapp.ui.screens.librarian

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioapp.data.model.ActionResult
import com.example.biblioapp.data.model.LoanStatus
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.components.BlockedDeleteDialog
import com.example.biblioapp.ui.components.BookCoverLarge
import com.example.biblioapp.ui.components.DeleteBookDialog
import com.example.biblioapp.ui.components.EmptyState
import com.example.biblioapp.ui.components.LabeledValue
import com.example.biblioapp.ui.theme.Destructive
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun LibrarianBookDetailScreen(
    viewModel: BiblioViewModel,
    bookId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onDeleted: () -> Unit
) {
    val books by viewModel.books.collectAsStateWithLifecycle()
    val loans by viewModel.loans.collectAsStateWithLifecycle()
    val book = books.firstOrNull { it.id == bookId }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showBlockedDialog by rememberSaveable { mutableStateOf(false) }

    if (book == null) {
        EmptyState(
            title = "Libro no encontrado",
            message = "Es posible que ya haya sido eliminado del inventario."
        )
        return
    }

    val bookLoans = loans.filter { it.bookId == book.id }
    val loaned = bookLoans.count {
        it.status == LoanStatus.ACTIVE || it.status == LoanStatus.OVERDUE
    }
    val reserved = bookLoans.count { it.status == LoanStatus.RESERVED }
    val hasCommittedCopies = loaned + reserved > 0

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BiblioTopAppBar(title = "Gestión de Ejemplar", onBack = onBack)
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (hasCommittedCopies) {
                                showBlockedDialog = true
                            } else {
                                showDeleteDialog = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Destructive),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Destructive)
                    ) {
                        Text("Eliminar")
                    }
                    FilledButton(
                        onClick = { onEdit(book.id) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Editar")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BookCoverLarge(book = book, width = 130.dp, height = 184.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = book.title,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = book.author,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                LabeledValue(label = "ISBN", value = book.isbn)
                LabeledValue(label = "Categoría", value = book.category)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryStat(
                    label = "Total",
                    value = book.totalCopies.toString(),
                    modifier = Modifier.weight(1f)
                )
                SummaryStat(
                    label = "Disponibles",
                    value = book.availableCopies.toString(),
                    modifier = Modifier.weight(1f)
                )
                SummaryStat(
                    label = "Prestados",
                    value = loaned.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
            if (reserved > 0) {
                Text(
                    text = "$reserved ${if (reserved == 1) "copia reservada" else "copias reservadas"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Sinopsis",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = book.synopsis,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDeleteDialog) {
        DeleteBookDialog(
            bookTitle = book.title,
            onConfirm = {
                showDeleteDialog = false
                when (viewModel.deleteBook(book.id)) {
                    is ActionResult.Success -> onDeleted()
                    is ActionResult.Failure -> Unit
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (showBlockedDialog) {
        BlockedDeleteDialog(onDismiss = { showBlockedDialog = false })
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
