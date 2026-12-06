package com.example.biblioapp.ui.screens.librarian

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.biblioapp.data.model.LoanStatus
import com.example.biblioapp.data.model.ScanMode
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun ScannerScreen(
    viewModel: BiblioViewModel,
    mode: ScanMode,
    onClose: () -> Unit
) {
    var flashlightOn by remember { mutableStateOf(false) }
    val transition = rememberInfiniteTransition(label = "escaneo")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "linea"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1E293B), Color(0xFF020617))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Cerrar escáner",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Escanear código",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                IconToggleButton(
                    checked = flashlightOn,
                    onCheckedChange = { flashlightOn = it }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FlashlightOn,
                        contentDescription = if (flashlightOn) {
                            "Apagar linterna"
                        } else {
                            "Encender linterna"
                        },
                        tint = if (flashlightOn) Color(0xFFFACC15) else Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(260.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 4.dp.toPx()
                        val corner = 38.dp.toPx()
                        val max = size.minDimension
                        val color = Color.White
                        drawLine(color, Offset(0f, 0f), Offset(corner, 0f), stroke, StrokeCap.Round)
                        drawLine(color, Offset(0f, 0f), Offset(0f, corner), stroke, StrokeCap.Round)
                        drawLine(color, Offset(max, 0f), Offset(max - corner, 0f), stroke, StrokeCap.Round)
                        drawLine(color, Offset(max, 0f), Offset(max, corner), stroke, StrokeCap.Round)
                        drawLine(color, Offset(0f, max), Offset(corner, max), stroke, StrokeCap.Round)
                        drawLine(color, Offset(0f, max), Offset(0f, max - corner), stroke, StrokeCap.Round)
                        drawLine(color, Offset(max, max), Offset(max - corner, max), stroke, StrokeCap.Round)
                        drawLine(color, Offset(max, max), Offset(max, max - corner), stroke, StrokeCap.Round)
                    }
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .fillMaxWidth()
                            .height(2.dp)
                            .offset(y = (10f + progress * 240f).dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White,
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Apunta al código ISBN o QR",
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    val value = when (mode) {
                        ScanMode.FILL_ISBN -> viewModel.books.value.firstOrNull()?.isbn
                            ?: "9780156012195"

                        ScanMode.SEARCH_BOOK -> viewModel.books.value.firstOrNull()?.isbn
                            ?: "9780156012195"

                        ScanMode.LOAN_QR -> viewModel.loans.value
                            .firstOrNull { it.status == LoanStatus.RESERVED }
                            ?.code ?: "#RES-0000"
                    }
                    viewModel.setScanResult(mode, value)
                    onClose()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 28.dp)
                    .height(48.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Text("Simular lectura")
            }
        }
    }
}
