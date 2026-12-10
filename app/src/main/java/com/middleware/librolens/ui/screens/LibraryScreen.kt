package com.middleware.librolens.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.middleware.librolens.data.Book
import com.middleware.librolens.ui.components.EmptyState
import com.middleware.librolens.ui.components.GlassChip
import com.middleware.librolens.ui.components.LibraryCard
import com.middleware.librolens.ui.components.rememberScreenPadding
import com.middleware.librolens.ui.theme.TextPrimary

private val FILTERS = listOf("Todos", "Pendientes", "Leyendo", "Leídos")

private fun statusOf(book: Book): String = when {
    book.progress >= 1f -> "Leídos"
    book.progress > 0f -> "Leyendo"
    else -> "Pendientes"
}

@Composable
fun LibraryScreen(
    books: List<Book>,
    savedIds: List<String>,
    onOpenBook: (String) -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf("Todos") }
    // Datos de ejemplo. En la fase 5 esta lista viene de Room.
    val saved = books.filter { it.id in savedIds }
    val visible = remember(saved, filter) {
        saved.filter { filter == "Todos" || statusOf(it) == filter }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = rememberScreenPadding(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "Mi Biblioteca",
                color = TextPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(FILTERS) { name ->
                    GlassChip(
                        text = name,
                        selected = name == filter,
                        onClick = { filter = name }
                    )
                }
            }
        }
        if (visible.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(
                    title = "Aquí aún no hay libros",
                    message = "Guarda libros desde Buscar para verlos en esta lista."
                )
            }
        } else {
            items(visible, key = { it.id }) { book ->
                LibraryCard(book = book, onClick = { onOpenBook(book.id) })
            }
        }
    }
}
