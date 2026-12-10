package com.middleware.librolens.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.middleware.librolens.data.Book
import com.middleware.librolens.data.SampleData
import com.middleware.librolens.ui.components.BookStrip
import com.middleware.librolens.ui.components.EmptyState
import com.middleware.librolens.ui.components.GlassChip
import com.middleware.librolens.ui.components.GlassSearchBar
import com.middleware.librolens.ui.components.GlassSurface
import com.middleware.librolens.ui.components.rememberScreenPadding
import com.middleware.librolens.ui.theme.AppShapes
import com.middleware.librolens.ui.theme.Sky
import com.middleware.librolens.ui.theme.TextPrimary
import kotlinx.coroutines.delay

const val CHIP_ALL = "Todos"
const val CHIP_SCHOOL = "Apoyo escolar"

@Composable
fun SearchScreen(
    books: List<Book>,
    savedIds: List<String>,
    category: String,
    initialQuery: String?,
    onInitialQueryConsumed: () -> Unit,
    onCategoryChange: (String) -> Unit,
    onOpenBook: (String) -> Unit,
    onToggleSave: (Book) -> Unit,
    onSearch: suspend (String, String) -> Unit,
    onScanClick: () -> Unit,
    loading: Boolean,
    error: String?,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var cameraQueryToClear by remember { mutableStateOf<String?>(null) }
    var searchRequestId by remember { mutableIntStateOf(0) }
    var skipNextBlankSearch by remember { mutableStateOf(false) }
    val chips = remember { listOf(CHIP_ALL) + SampleData.categories.map { it.name } + CHIP_SCHOOL }

    LaunchedEffect(initialQuery) {
        if (!initialQuery.isNullOrBlank()) {
            query = initialQuery
            cameraQueryToClear = initialQuery
            searchRequestId++
            onInitialQueryConsumed()
        }
    }
    LaunchedEffect(query, category, searchRequestId) {
        if (query.isBlank() && skipNextBlankSearch) {
            skipNextBlankSearch = false
            return@LaunchedEffect
        }
        delay(350)
        val searchedQuery = query
        onSearch(searchedQuery, category)
        if (searchedQuery.isNotBlank() && cameraQueryToClear == searchedQuery) {
            cameraQueryToClear = null
            skipNextBlankSearch = true
            query = ""
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = rememberScreenPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassSearchBar(
                query = query,
                onQueryChange = {
                    query = it
                    if (it != cameraQueryToClear) cameraQueryToClear = null
                },
                onScanClick = onScanClick
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(chips) { chip ->
                    GlassChip(chip, selected = chip == category, onClick = { onCategoryChange(chip) })
                }
            }
        }
        if (category == CHIP_SCHOOL) {
            item {
                GlassSurface(modifier = Modifier.fillMaxWidth(), shape = AppShapes.Strip, glow = Sky) {
                    Text(
                        "Busca títulos o autores para tus tareas; abre una ficha para copiar y guardar la cita bibliográfica.",
                        modifier = Modifier.padding(16.dp),
                        color = TextPrimary,
                        fontSize = 15.sp,
                        lineHeight = 21.sp
                    )
                }
            }
        }
        if (loading) {
            item { CircularProgressIndicator(color = Sky) }
        }
        if (error != null) {
            item {
                Text(error, modifier = Modifier.fillMaxWidth(), color = Sky, fontSize = 14.sp)
            }
        }
        if (!loading && books.isEmpty()) {
            item {
                EmptyState(
                    title = "Sin resultados",
                    message = "Prueba con otro título, autor o tema."
                )
            }
        } else {
            items(books, key = { it.id }) { book ->
                BookStrip(
                    book = book,
                    isSaved = book.id in savedIds,
                    onClick = { onOpenBook(book.id) },
                    onSaveClick = { onToggleSave(book) }
                )
            }
        }
    }
}
