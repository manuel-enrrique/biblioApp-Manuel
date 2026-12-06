package com.example.biblioapp.ui.screens.librarian

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioapp.data.model.LoanStatus
import com.example.biblioapp.data.model.ScanMode
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.components.KpiCard
import com.example.biblioapp.ui.components.RolePill
import com.example.biblioapp.ui.components.SectionHeader
import com.example.biblioapp.ui.theme.Destructive
import com.example.biblioapp.ui.util.formatShort
import com.example.biblioapp.ui.viewmodel.BiblioViewModel
import java.time.LocalDate

@Composable
fun LibrarianDashboardScreen(
    viewModel: BiblioViewModel,
    onScanQr: () -> Unit,
    onNewBook: () -> Unit,
    onDirectLoan: () -> Unit,
    onOpenLoans: (String) -> Unit
) {
    val loans by viewModel.loans.collectAsStateWithLifecycle()
    val scanResult by viewModel.scanResult.collectAsStateWithLifecycle()

    LaunchedEffect(scanResult) {
        if (scanResult?.mode == ScanMode.LOAN_QR) {
            onOpenLoans("POR_ENTREGAR")
        }
    }

    val pending = loans.count { it.status == LoanStatus.RESERVED }
    val active = loans.count { it.status == LoanStatus.ACTIVE }
    val overdue = loans.count { it.status == LoanStatus.OVERDUE }
    val dueToday = loans.filter {
        it.status == LoanStatus.ACTIVE && it.dueDate == LocalDate.now()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BiblioTopAppBar(
                title = "Panel",
                actions = {
                    RolePill(
                        text = "Bibliotecario",
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiCard(
                    value = pending.toString(),
                    label = "Por entregar",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    value = active.toString(),
                    label = "Prestados",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    value = overdue.toString(),
                    label = "Vencidos",
                    accent = Destructive,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Acciones rápidas")
                OutlinedButton(
                    onClick = onScanQr,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Outlined.QrCodeScanner, contentDescription = null)
                    Spacer(modifier = Modifier.height(0.dp))
                    Text(
                        text = "Escanear QR",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                OutlinedButton(
                    onClick = onNewBook,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
                    Text(
                        text = "+ Nuevo libro",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                OutlinedButton(
                    onClick = onDirectLoan,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Outlined.SwapHoriz, contentDescription = null)
                    Text(
                        text = "Préstamo directo",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = "Vencimientos de hoy",
                    action = {
                        TextButton(onClick = { onOpenLoans("VENCIDOS") }) {
                            Text("Ver todos")
                        }
                    }
                )
                if (dueToday.isEmpty()) {
                    SurfaceMessage(text = "No hay vencimientos para hoy.")
                } else {
                    dueToday.forEach { loan ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenLoans("VENCIDOS") },
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = loan.bookTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = loan.readerName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = loan.dueDate.formatShort(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Destructive,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurfaceMessage(text: String) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
