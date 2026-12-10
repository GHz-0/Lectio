package com.middleware.librolens.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.middleware.librolens.data.Book
import com.middleware.librolens.data.BookRepository
import com.middleware.librolens.data.Edition
import com.middleware.librolens.data.SampleData
import com.middleware.librolens.ui.components.AppBackground
import com.middleware.librolens.ui.components.GlassTabBar
import com.middleware.librolens.ui.components.TabItem
import com.middleware.librolens.ui.screens.BookDetailScreen
import com.middleware.librolens.ui.screens.CHIP_ALL
import com.middleware.librolens.ui.screens.HomeScreen
import com.middleware.librolens.ui.screens.LibraryScreen
import com.middleware.librolens.ui.screens.ProfileScreen
import com.middleware.librolens.ui.screens.ScannerScreen
import com.middleware.librolens.ui.screens.SearchScreen
import com.middleware.librolens.ui.theme.Lavender
import com.middleware.librolens.ui.theme.Mint
import com.middleware.librolens.ui.theme.Peach
import com.middleware.librolens.ui.theme.Teal
import com.middleware.librolens.ui.theme.TextPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val LIBRARY = "library"
    const val PROFILE = "profile"
    const val SCANNER = "scanner"
    const val BOOK = "book/{id}"
    fun book(id: String) = "book/$id"
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val repository = remember(context) { BookRepository(context) }
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val savedBooks by repository.savedBooks.collectAsState(initial = emptyList())
    val citations by repository.citations.collectAsState(initial = emptyList())
    val savedIds = remember(savedBooks) { savedBooks.map(Book::id) }

    val homeBooks = remember { mutableStateListOf<Book>().apply { addAll(SampleData.books) } }
    val searchBooks = remember { mutableStateListOf<Book>() }
    var searchLoading by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }
    var searchCategory by rememberSaveable { mutableStateOf(CHIP_ALL) }
    var pendingCameraQuery by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(repository) {
        runCatching { withContext(Dispatchers.IO) { repository.searchBooks("", CHIP_ALL) } }
            .getOrNull()
            ?.takeIf { it.isNotEmpty() }
            ?.let { homeBooks.clear(); homeBooks.addAll(it) }
    }

    val books = remember(searchBooks.toList(), homeBooks.toList(), savedBooks) {
        (searchBooks + homeBooks + savedBooks + SampleData.books)
            .distinctBy { it.isbn.takeIf(String::isNotBlank) ?: it.id }
    }

    val toggleSave: (Book) -> Unit = { book ->
        scope.launch(Dispatchers.IO) {
            if (book.id in savedIds) repository.remove(book.id) else repository.save(book)
        }
    }

    val tabs = remember {
        listOf(
            TabItem(Routes.HOME, "Inicio", Icons.Rounded.Home, Mint),
            TabItem(Routes.SEARCH, "Buscar", Icons.Rounded.Search, Teal),
            TabItem(Routes.LIBRARY, "Biblioteca", Icons.Rounded.Bookmarks, Lavender),
            TabItem(Routes.PROFILE, "Perfil", Icons.Rounded.Person, Peach),
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    var lastTab by rememberSaveable { mutableIntStateOf(0) }
    var barHidden by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(route) {
        val index = tabs.indexOfFirst { it.route == route }
        if (index >= 0) lastTab = index
        barHidden = false
    }
    val scrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -4f) barHidden = true
                if (available.y > 4f) barHidden = false
                return Offset.Zero
            }
        }
    }
    val showBar = route != Routes.SCANNER && !barHidden

    fun goToTab(target: String) {
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openDetectedBook(book: Book?, fromScanner: Boolean = false) {
        if (book == null) return
        if (searchBooks.none { it.id == book.id }) searchBooks.add(0, book)
        navController.navigate(Routes.book(book.id)) {
            if (fromScanner) popUpTo(Routes.SCANNER) { inclusive = true }
        }
    }

    AppBackground {
        CompositionLocalProvider(LocalContentColor provides TextPrimary) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier.fillMaxSize().nestedScroll(scrollConnection),
                enterTransition = { fadeIn(tween(200)) },
                exitTransition = { fadeOut(tween(120)) },
                popEnterTransition = { fadeIn(tween(200)) },
                popExitTransition = { fadeOut(tween(120)) }
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        books = books,
                        savedIds = savedIds,
                        onOpenBook = { id -> books.firstOrNull { it.id == id }?.let(::openDetectedBook) },
                        onToggleSave = { id -> books.firstOrNull { it.id == id }?.let(toggleSave) },
                        onSearchClick = { goToTab(Routes.SEARCH) },
                        onScanClick = { navController.navigate(Routes.SCANNER) },
                        onCategoryClick = { name ->
                            searchCategory = name
                            searchBooks.clear()
                            goToTab(Routes.SEARCH)
                        }
                    )
                }
                composable(Routes.SEARCH) {
                    SearchScreen(
                        books = searchBooks,
                        savedIds = savedIds,
                        category = searchCategory,
                        initialQuery = pendingCameraQuery,
                        onInitialQueryConsumed = { pendingCameraQuery = null },
                        onCategoryChange = { searchCategory = it },
                        onOpenBook = { id -> books.firstOrNull { it.id == id }?.let(::openDetectedBook) },
                        onToggleSave = toggleSave,
                        onScanClick = { navController.navigate(Routes.SCANNER) },
                        loading = searchLoading,
                        error = searchError,
                        onSearch = { query, category ->
                            searchLoading = true
                            searchError = null
                            try {
                                val results = withContext(Dispatchers.IO) {
                                    repository.searchBooks(query, category)
                                }
                                searchBooks.clear()
                                searchBooks.addAll(results)
                            } catch (_: Exception) {
                                searchError = "No se pudo conectar con Open Library. Mostrando coincidencias de ejemplo."
                                searchBooks.clear()
                                searchBooks.addAll(
                                    SampleData.books.filter { book ->
                                        (category == CHIP_ALL || category == "Apoyo escolar" || book.category == category) &&
                                            (query.isBlank() || listOf(book.title, book.author, book.isbn)
                                                .any { it.contains(query, ignoreCase = true) })
                                    }
                                )
                            } finally {
                                searchLoading = false
                            }
                        }
                    )
                }
                composable(Routes.LIBRARY) {
                    LibraryScreen(
                        books = books,
                        savedIds = savedIds,
                        onOpenBook = { id -> books.firstOrNull { it.id == id }?.let(::openDetectedBook) }
                    )
                }
                composable(Routes.PROFILE) {
                    ProfileScreen(
                        books = books,
                        savedIds = savedIds,
                        citations = citations,
                        onRemoveCitation = { id -> scope.launch(Dispatchers.IO) { repository.removeCitation(id) } }
                    )
                }
                composable(
                    route = Routes.BOOK,
                    arguments = listOf(navArgument("id") { type = NavType.StringType })
                ) { entry ->
                    val book = books.firstOrNull { it.id == entry.arguments?.getString("id") }
                    if (book != null) {
                        var editions by remember(book.id) { mutableStateOf<List<Edition>>(emptyList()) }
                        LaunchedEffect(book.id) {
                            editions = withContext(Dispatchers.IO) { repository.editions(book) }
                        }
                        BookDetailScreen(
                            book = book,
                            isSaved = book.id in savedIds,
                            editions = editions,
                            onToggleSave = { toggleSave(book) },
                            onProgressChange = { progress ->
                                scope.launch(Dispatchers.IO) {
                                    repository.save(book.copy(progress = progress))
                                }
                            },
                            onSaveCitation = { citation ->
                                scope.launch(Dispatchers.IO) { repository.addCitation(book, citation) }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
                composable(Routes.SCANNER) {
                    ScannerScreen(
                        onClose = { navController.popBackStack() },
                        onSearchIsbn = { isbn ->
                            withContext(Dispatchers.IO) {
                                repository.searchBooks(isbn).firstOrNull { it.isbn == isbn }
                            }
                        },
                        onSearchCover = { text ->
                            withContext(Dispatchers.IO) { repository.searchBooks(text) }
                        },
                        onOpenBook = { found ->
                            if (searchBooks.none { it.id == found.id }) searchBooks.add(0, found)
                            navController.navigate(Routes.book(found.id))
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = showBar,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 12.dp),
                enter = slideInVertically(tween(220)) { it } + fadeIn(tween(220)),
                exit = slideOutVertically(tween(160)) { it } + fadeOut(tween(160))
            ) {
                GlassTabBar(items = tabs, selectedIndex = lastTab, onSelect = { goToTab(tabs[it].route) })
            }
        }
    }
}
