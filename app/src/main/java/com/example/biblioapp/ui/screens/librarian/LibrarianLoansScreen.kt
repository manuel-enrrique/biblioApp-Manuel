package com.example.biblioapp.ui.screens.librarian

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioapp.data.model.Loan
import com.example.biblioapp.data.model.LoanStatus
import com.example.biblioapp.data.model.ScanMode
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.components.ConfirmHandoverBottomSheet
import com.example.biblioapp.ui.components.ConfirmReturnBottomSheet
import com.example.biblioapp.ui.components.EmptyState
import com.example.biblioapp.ui.components.LoanStatusPill
import com.example.biblioapp.ui.theme.Destructive
import com.example.biblioapp.ui.util.formatShort
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun LibrarianLoansScreen(
    viewModel: BiblioViewModel,
    initialTab: String,
    onScanQr: () -> Unit,
    onDirectLoan: () -> Unit
) {
    val allLoans by viewModel.loans.collectAsStateWithLifecycle()
    val scanResult by viewModel.scanResult.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable(initialTab) {
        mutableIntStateOf(
            when (initialTab) {
                "ACTIVOS" -> 1
                "VENCIDOS" -> 2
                else -> 0
            }
        )
    }
    var handoverLoan by rememberSaveable { mutableStateOf<String?>(null) }
    var returnLoan by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(scanResult) {
        val result = scanResult
        if (result?.mode == ScanMode.LOAN_QR) {
            val reserved = allLoans.firstOrNull {
                it.code.equals(result.value, ignoreCase = true) && it.status == LoanStatus.RESERVED
            }
            if (reserved != null) {
                selectedTab = 0
                handoverLoan = reserved.id
            } else {
                viewModel.showMessage("No se encontró una reserva para el código escaneado")
            }
            viewModel.consumeScanResult(ScanMode.LOAN_QR)
        }
    }

    val displayed = when (selectedTab) {
        0 -> allLoans.filter { it.status == LoanStatus.RESERVED }
        1 -> allLoans.filter { it.status == LoanStatus.ACTIVE }
        else -> allLoans.filter { it.status == LoanStatus.OVERDUE }
    }
    val handoverModel = allLoans.firstOrNull { it.id == handoverLoan }
    val returnModel = allLoans.firstOrNull { it.id == returnLoan }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BiblioTopAppBar(
                title = "Préstamos",
                actions = {
                    IconButton(onClick = onScanQr) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = "Escanear QR"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onDirectLoan,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Préstamo directo") }
            )
        }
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
                    text = { Text("Por entregar") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Activos") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Vencidos") }
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (displayed.isEmpty()) {
                    item {
                        EmptyState(
                            title = "Sin préstamos",
                            message = when (selectedTab) {
                                0 -> "No hay reservas pendientes de entrega."
                                1 -> "No hay préstamos activos en este momento."
                                else -> "No hay préstamos vencidos."
                            }
                        )
                    }
                } else {
                    items(displayed, key = { it.id }) { loan ->
                        LibrarianLoanCard(
                            loan = loan,
                            onAction = {
                                if (loan.status == LoanStatus.RESERVED) {
                                    handoverLoan = loan.id
                                } else {
                                    returnLoan = loan.id
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    handoverModel?.let { loan ->
        ConfirmHandoverBottomSheet(
            loan = loan,
            onConfirm = {
                viewModel.handoverLoan(loan.id)
                handoverLoan = null
            },
            onDismiss = { handoverLoan = null }
        )
    }

    returnModel?.let { loan ->
        ConfirmReturnBottomSheet(
            loan = loan,
            onConfirm = {
                viewModel.returnLoan(loan.id)
                returnLoan = null
            },
            onDismiss = { returnLoan = null }
        )
    }
}

@Composable
private fun LibrarianLoanCard(
    loan: Loan,
    onAction: () -> Unit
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
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = loan.bookTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = loan.readerName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = loan.readerEmail,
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
                    LoanStatus.ACTIVE -> "Vence el ${loan.dueDate.formatShort()}"
                    LoanStatus.OVERDUE -> "Venció el ${loan.dueDate.formatShort()}"
                    LoanStatus.RETURNED -> "Devuelto el ${loan.returnDate?.formatShort().orEmpty()}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (loan.status == LoanStatus.OVERDUE) {
                    Destructive
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            Text(
                text = "Código ${loan.code}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            FilledButton(
                onClick = onAction,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (loan.status == LoanStatus.RESERVED) {
                        "Entregar libro"
                    } else {
                        "Recibir devolución"
                    }
                )
            }
        }
    }
}
