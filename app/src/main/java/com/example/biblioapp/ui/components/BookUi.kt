package com.example.biblioapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.biblioapp.data.model.Book
import com.example.biblioapp.data.model.LoanStatus
import com.example.biblioapp.ui.theme.DeepNavy
import com.example.biblioapp.ui.theme.Destructive
import com.example.biblioapp.ui.theme.Success
import com.example.biblioapp.ui.theme.Warning

@Composable
fun BookCover(
    title: String,
    coverColor: Long,
    modifier: Modifier = Modifier
) {
    val base = Color(coverColor)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        base,
                        base.copy(alpha = 0.82f),
                        DeepNavy
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(4.dp)
                .background(Color.White.copy(alpha = 0.18f))
        )
        Icon(
            imageVector = Icons.Outlined.MenuBook,
            contentDescription = "Portada de $title",
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize(0.38f),
            tint = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
fun Pill(
    text: String,
    contentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun AvailabilityPill(available: Int, modifier: Modifier = Modifier) {
    if (available > 0) {
        Pill(
            text = "Disponible",
            contentColor = Success,
            containerColor = Success.copy(alpha = 0.12f),
            modifier = modifier
        )
    } else {
        Pill(
            text = "Agotado",
            contentColor = Destructive,
            containerColor = Destructive.copy(alpha = 0.12f),
            modifier = modifier
        )
    }
}

@Composable
fun StockPill(available: Int, total: Int, modifier: Modifier = Modifier) {
    if (available > 0) {
        Pill(
            text = "$available/$total disponibles",
            contentColor = Success,
            containerColor = Success.copy(alpha = 0.12f),
            modifier = modifier
        )
    } else {
        Pill(
            text = "0/$total agotado",
            contentColor = Destructive,
            containerColor = Destructive.copy(alpha = 0.12f),
            modifier = modifier
        )
    }
}

@Composable
fun LoanStatusPill(status: LoanStatus, modifier: Modifier = Modifier) {
    when (status) {
        LoanStatus.RESERVED -> Pill(
            text = "Reservado (24h)",
            contentColor = Warning,
            containerColor = Warning.copy(alpha = 0.12f),
            modifier = modifier
        )

        LoanStatus.ACTIVE -> Pill(
            text = "En préstamo",
            contentColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            modifier = modifier
        )

        LoanStatus.OVERDUE -> Pill(
            text = "Vencido",
            contentColor = Destructive,
            containerColor = Destructive.copy(alpha = 0.12f),
            modifier = modifier
        )

        LoanStatus.RETURNED -> Pill(
            text = "Devuelto",
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = modifier
        )
    }
}

@Composable
fun BookRowCard(
    book: Book,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCover(
                title = book.title,
                coverColor = book.coverColor,
                modifier = Modifier
                    .size(width = 56.dp, height = 76.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun BookCoverLarge(
    book: Book,
    modifier: Modifier = Modifier,
    width: Dp = 130.dp,
    height: Dp = 184.dp
) {
    BookCover(
        title = book.title,
        coverColor = book.coverColor,
        modifier = modifier.size(width = width, height = height)
    )
}
