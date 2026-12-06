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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioapp.data.model.ScanMode
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.components.BookRowCard
import com.example.biblioapp.ui.components.EmptyState
import com.example.biblioapp.ui.components.SearchField
import com.example.biblioapp.ui.components.StockPill
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun LibrarianInventoryScreen(
    viewModel: BiblioViewModel,
    onBookClick: (String) -> Unit,
    onAddBook: () -> Unit,
    onScan: () -> Unit
) {
    val books by viewModel.books.collectAsStateWithLifecycle()
    val scanResult by viewModel.scanResult.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var onlyOutOfStock by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(scanResult) {
        val result = scanResult
        if (result?.mode == ScanMode.SEARCH_BOOK) {
            query = result.value
            viewModel.consumeScanResult(ScanMode.SEARCH_BOOK)
        }
    }

    val filtered = books.filter { book ->
        val matchesQuery = query.isBlank() ||
            book.title.contains(query, ignoreCase = true) ||
            book.author.contains(query, ignoreCase = true) ||
            book.isbn.contains(query, ignoreCase = true)
        val matchesStock = !onlyOutOfStock || book.availableCopies == 0
        matchesQuery && matchesStock
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BiblioTopAppBar(title = "Inventario") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddBook,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Agregar libro") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp)
            ) {
                SearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Buscar título, autor o ISBN",
                    trailing = {
                        IconButton(onClick = onScan) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = "Escanear libro"
                            )
                        }
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !onlyOutOfStock,
                        onClick = { onlyOutOfStock = false },
                        label = { Text("Todos") }
                    )
                    FilterChip(
                        selected = onlyOutOfStock,
                        onClick = { onlyOutOfStock = true },
                        label = { Text("Agotados") }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filtered.isEmpty()) {
                    item {
                        EmptyState(
                            title = "Sin resultados",
                            message = "No encontramos libros con esos criterios."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { book ->
                        BookRowCard(
                            book = book,
                            subtitle = "ISBN ${book.isbn}",
                            onClick = { onBookClick(book.id) }
                        ) {
                            StockPill(
                                available = book.availableCopies,
                                total = book.totalCopies
                            )
                        }
                    }
                }
            }
        }
    }
}
