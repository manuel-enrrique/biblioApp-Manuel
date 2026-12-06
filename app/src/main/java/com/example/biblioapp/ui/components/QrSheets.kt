package com.example.biblioapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biblioapp.data.model.Loan
import com.example.biblioapp.ui.theme.Success
import com.example.biblioapp.ui.theme.Warning
import com.example.biblioapp.ui.util.formatShort

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrPassModalBottomSheet(
    loan: Loan,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Pase de Biblioteca",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = loan.bookTitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.size(12.dp))
            LoanStatusPill(status = loan.status)
            Spacer(modifier = Modifier.size(20.dp))
            QrCodeView(data = loan.code, size = 220.dp)
            Spacer(modifier = Modifier.size(14.dp))
            Text(
                text = loan.code,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "Muéstralo en el mostrador de la biblioteca",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.size(20.dp))
            FilledButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar")
            }
        }
    }
}

@Composable
fun QrCodeView(
    data: String,
    modifier: Modifier = Modifier,
    size: Dp = 220.dp
) {
    val cells = remember(data) { buildQrCells(data, 25) }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val n = cells.size
            val cellSize = this.size.minDimension / n
            for (row in 0 until n) {
                for (col in 0 until n) {
                    if (cells[row][col]) {
                        drawRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset(col * cellSize, row * cellSize),
                            size = Size(cellSize, cellSize)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmHandoverBottomSheet(
    loan: Loan,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Entregar libro",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = "Confirma la entrega del ejemplar reservado. El préstamo tendrá una vigencia de 7 días.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.size(18.dp))
            SheetLoanInfo(loan = loan)
            Spacer(modifier = Modifier.size(22.dp))
            FilledButton(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirmar entrega")
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmReturnBottomSheet(
    loan: Loan,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Recibir devolución",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = "Confirma que el ejemplar fue devuelto. Volverá a estar disponible en el catálogo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.size(18.dp))
            SheetLoanInfo(loan = loan)
            Spacer(modifier = Modifier.size(22.dp))
            FilledButton(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirmar devolución")
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }
}

@Composable
private fun SheetLoanInfo(loan: Loan) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = loan.bookTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = loan.readerName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Fecha límite: ${loan.dueDate.formatShort()}",
                style = MaterialTheme.typography.bodySmall,
                color = if (loan.status == com.example.biblioapp.data.model.LoanStatus.OVERDUE) {
                    MaterialTheme.colorScheme.error
                } else {
                    Warning
                }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = loan.code,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun buildQrCells(data: String, n: Int): Array<BooleanArray> {
    val grid = Array(n) { BooleanArray(n) }
    var seed = (data.hashCode().toLong() and 0x7FFFFFFF) + 17
    fun nextBit(): Boolean {
        seed = (seed * 1103515245 + 12345) and 0x7FFFFFFF
        return seed % 100 < 48
    }
    for (row in 0 until n) {
        for (col in 0 until n) {
            grid[row][col] = nextBit()
        }
    }
    fun placeFinder(startRow: Int, startCol: Int) {
        for (row in 0 until 7) {
            for (col in 0 until 7) {
                val border = row == 0 || row == 6 || col == 0 || col == 6
                val center = row in 2..4 && col in 2..4
                if (startRow + row < n && startCol + col < n) {
                    grid[startRow + row][startCol + col] = border || center
                }
            }
        }
        for (offset in 0..7) {
            if (startRow + 7 < n && startCol + offset < n) {
                grid[startRow + 7][startCol + offset] = false
            }
            if (startCol + 7 < n && startRow + offset < n) {
                grid[startRow + offset][startCol + 7] = false
            }
        }
    }
    placeFinder(0, 0)
    placeFinder(0, n - 7)
    placeFinder(n - 7, 0)
    return grid
}

@Suppress("unused")
private val successSwatch = Success
