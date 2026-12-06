package com.example.biblioapp.ui.screens.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioapp.data.model.Loan
import com.example.biblioapp.data.model.LoanStatus
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.components.CancelReservationDialog
import com.example.biblioapp.ui.components.EmptyState
import com.example.biblioapp.ui.components.LoanStatusPill
import com.example.biblioapp.ui.components.QrPassModalBottomSheet
import com.example.biblioapp.ui.theme.Destructive
import com.example.biblioapp.ui.theme.Warning
import com.example.biblioapp.ui.util.formatShort
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun ReaderLoansScreen(
    viewModel: BiblioViewModel,
    initialTab: String,
    onGoToCatalog: () -> Unit
) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val allLoans by viewModel.loans.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable(initialTab) {
        mutableIntStateOf(if (initialTab == "HISTORIAL") 1 else 0)
    }
    var qrLoan by rememberSaveable { mutableStateOf<String?>(null) }
    var cancelLoan by rememberSaveable { mutableStateOf<String?>(null) }

    val readerLoans = allLoans.filter { it.readerId == user?.id }
    val displayed = if (selectedTab == 0) {
        readerLoans.filter { it.status != LoanStatus.RETURNED }
    } else {
        readerLoans.filter { it.status == LoanStatus.RETURNED }
    }
    val qrLoanModel = readerLoans.firstOrNull { it.id == qrLoan }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BiblioTopAppBar(title = "Mis Préstamos") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("En curso") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Historial") }
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (displayed.isEmpty()) {
                    item {
                        EmptyState(
                            title = if (selectedTab == 0) "No tienes préstamos en curso" else "Tu historial está vacío",
                            message = if (selectedTab == 0) {
                                "Explora el catálogo y reserva tu próximo libro."
                            } else {
                                "Aquí verás los libros que ya devolviste."
                            }
                        )
                    }
                    if (selectedTab == 0) {
                        item {
                            TextButton(
                                onClick = onGoToCatalog,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Ir al catálogo")
                            }
                        }
                    }
                } else {
                    items(displayed, key = { it.id }) { loan ->
                        LoanCard(
                            loan = loan,
                            onShowQr = { qrLoan = loan.id },
                            onCancel = { cancelLoan = loan.id },
                            onRenew = { viewModel.renewLoan(loan.id) }
                        )
                    }
                }
            }
        }
    }

    qrLoanModel?.let { loan ->
        QrPassModalBottomSheet(
            loan = loan,
            onDismiss = { qrLoan = null }
        )
    }

    cancelLoan?.let { loanId ->
        CancelReservationDialog(
            onConfirm = {
                viewModel.cancelReservation(loanId)
                cancelLoan = null
            },
            onDismiss = { cancelLoan = null }
        )
    }
}

@Composable
private fun LoanCard(
    loan: Loan,
    onShowQr: () -> Unit,
    onCancel: () -> Unit,
    onRenew: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = loan.bookTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = loan.bookAuthor,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                LoanStatusPill(status = loan.status)
            }

            Text(
                text = when (loan.status) {
                    LoanStatus.RESERVED -> "Recoger antes de ${loan.dueDate.formatShort()}"
                    LoanStatus.ACTIVE -> "Fecha límite: ${loan.dueDate.formatShort()}"
                    LoanStatus.OVERDUE -> "Venció el ${loan.dueDate.formatShort()}"
                    LoanStatus.RETURNED -> "Devuelto el ${loan.returnDate?.formatShort() ?: loan.dueDate.formatShort()}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = when (loan.status) {
                    LoanStatus.OVERDUE -> Destructive
                    LoanStatus.RESERVED -> Warning
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            if (loan.renewalCount > 0) {
                Text(
                    text = "Renovado ${loan.renewalCount} vez",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (loan.status != LoanStatus.RETURNED) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onShowQr) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = null,
                            modifier = Modifier.width(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ver QR")
                    }
                    when (loan.status) {
                        LoanStatus.RESERVED -> TextButton(
                            onClick = onCancel,
                            colors = ButtonDefaults.textButtonColors(contentColor = Destructive)
                        ) {
                            Text("Cancelar")
                        }

                        LoanStatus.ACTIVE -> OutlinedButton(
                            onClick = onRenew,
                            enabled = loan.renewalCount < 1
                        ) {
                            Text(if (loan.renewalCount < 1) "Renovar" else "Renovado")
                        }

                        else -> Unit
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onShowQr) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = null,
                            modifier = Modifier.width(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ver QR")
                    }
                    Text(
                        text = loan.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
