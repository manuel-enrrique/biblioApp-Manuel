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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioapp.ui.components.AvailabilityPill
import com.example.biblioapp.ui.components.BiblioTopAppBar
import com.example.biblioapp.ui.components.BookRowCard
import com.example.biblioapp.ui.components.EmptyState
import com.example.biblioapp.ui.components.SearchField
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun ReaderCatalogScreen(
    viewModel: BiblioViewModel,
    onBookClick: (String) -> Unit
) {
    val books by viewModel.books.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var onlyAvailable by rememberSaveable { mutableStateOf(false) }

    val filtered = books.filter { book ->
        val matchesQuery = query.isBlank() ||
            book.title.contains(query, ignoreCase = true) ||
            book.author.contains(query, ignoreCase = true)
        val matchesAvailability = !onlyAvailable || book.availableCopies > 0
        matchesQuery && matchesAvailability
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BiblioTopAppBar(title = "Catálogo") }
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
                    placeholder = "Buscar por título o autor"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !onlyAvailable,
                        onClick = { onlyAvailable = false },
                        label = { Text("Todos") }
                    )
                    FilterChip(
                        selected = onlyAvailable,
                        onClick = { onlyAvailable = true },
                        label = { Text("Disponibles") }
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
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filtered.isEmpty()) {
                    item {
                        EmptyState(
                            title = "Sin resultados",
                            message = "Prueba con otro título, autor o cambia los filtros."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { book ->
                        BookRowCard(
                            book = book,
                            subtitle = book.category,
                            onClick = { onBookClick(book.id) }
                        ) {
                            AvailabilityPill(available = book.availableCopies)
                        }
                    }
                }
            }
        }
    }
}
