package com.example.biblioapp.ui.screens.librarian

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.FilledButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioapp.data.model.ActionResult
import com.example.biblioapp.data.model.Book
import com.example.biblioapp.data.model.ScanMode
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.components.BookCover
import com.example.biblioapp.ui.theme.CoverPalette
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun BookFormScreen(
    viewModel: BiblioViewModel,
    bookId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onScanIsbn: () -> Unit
) {
    val books by viewModel.books.collectAsStateWithLifecycle()
    val scanResult by viewModel.scanResult.collectAsStateWithLifecycle()
    val existing = books.firstOrNull { it.id == bookId }
    val isEditing = existing != null

    var title by rememberSaveable(bookId) { mutableStateOf(existing?.title.orEmpty()) }
    var author by rememberSaveable(bookId) { mutableStateOf(existing?.author.orEmpty()) }
    var isbn by rememberSaveable(bookId) { mutableStateOf(existing?.isbn.orEmpty()) }
    var category by rememberSaveable(bookId) { mutableStateOf(existing?.category.orEmpty()) }
    var synopsis by rememberSaveable(bookId) { mutableStateOf(existing?.synopsis.orEmpty()) }
    var copies by rememberSaveable(bookId) {
        mutableIntStateOf(existing?.totalCopies?.coerceAtLeast(1) ?: 1)
    }
    var coverColor by rememberSaveable(bookId) {
        mutableLongStateOf(existing?.coverColor ?: CoverPalette.first())
    }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(scanResult) {
        val result = scanResult
        if (result?.mode == ScanMode.FILL_ISBN) {
            isbn = result.value
            error = null
            viewModel.consumeScanResult(ScanMode.FILL_ISBN)
        }
    }

    fun save() {
        error = when {
            title.isBlank() -> "Ingresa el título del libro"
            author.isBlank() -> "Ingresa el autor del libro"
            isbn.isBlank() -> "Ingresa el ISBN del libro"
            category.isBlank() -> "Ingresa la categoría del libro"
            synopsis.isBlank() -> "Ingresa una sinopsis del libro"
            copies < 1 -> "Debe haber al menos una copia"
            else -> null
        }
        if (error != null) return

        val book = Book(
            id = existing?.id.orEmpty(),
            title = title,
            author = author,
            isbn = isbn,
            category = category,
            synopsis = synopsis,
            totalCopies = copies,
            availableCopies = copies,
            coverColor = coverColor
        )
        val result = if (existing == null) {
            viewModel.addBook(book)
        } else {
            viewModel.updateBook(book)
        }
        when (result) {
            is ActionResult.Success -> onSaved()
            is ActionResult.Failure -> error = result.message
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BiblioTopAppBar(
                title = if (isEditing) "Editar Libro" else "Agregar Libro",
                onBack = onBack
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                FilledButton(
                    onClick = { save() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(52.dp)
                ) {
                    Text(if (isEditing) "Guardar cambios" else "Guardar libro")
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Portada",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BookCover(
                    title = title.ifBlank { "Libro" },
                    coverColor = coverColor,
                    modifier = Modifier.size(width = 72.dp, height = 100.dp)
                )
                Spacer(modifier = Modifier.size(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Elige un color para la portada",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CoverPalette.forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(color))
                                    .border(
                                        width = if (coverColor == color) 3.dp else 1.dp,
                                        color = if (coverColor == color) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        },
                                        shape = CircleShape
                                    )
                                    .clickable { coverColor = color }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            OutlinedButton(
                onClick = onScanIsbn,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = null
                )
                Text(
                    text = "Escanear ISBN",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Título") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = author,
                onValueChange = {
                    author = it
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Autor") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = isbn,
                onValueChange = {
                    isbn = it
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("ISBN") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = category,
                onValueChange = {
                    category = it
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Categoría") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = synopsis,
                onValueChange = {
                    synopsis = it
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Sinopsis") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(12.dp)
            )
            Text(
                text = "Cantidad de copias",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { if (copies > 1) copies -= 1 },
                    enabled = copies > 1,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp)
                ) {
                    Icon(Icons.Outlined.Remove, contentDescription = "Quitar copia")
                }
                Text(
                    text = copies.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                OutlinedButton(
                    onClick = { if (copies < 99) copies += 1 },
                    enabled = copies < 99,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Agregar copia")
                }
                if (existing != null) {
                    Text(
                        text = "En uso: ${(existing.totalCopies - existing.availableCopies).coerceAtLeast(0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
