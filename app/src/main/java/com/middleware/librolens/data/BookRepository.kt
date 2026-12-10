package com.middleware.librolens.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

class BookRepository(context: Context) {
    private val dao = LibraryDatabase.get(context).libraryDao()
    private val api = OpenLibraryApi.create()

    val savedBooks: Flow<List<Book>> = dao.observeBooks().map { rows -> rows.map(SavedBookEntity::toBook) }
    val citations: Flow<List<CitationEntity>> = dao.observeCitations()

    suspend fun searchBooks(query: String, category: String = "Todos"): List<Book> {
        val subject = category.takeUnless { it == "Todos" }?.let(::apiSubject)
        val subjectClause = subject?.let { "subject:\"${it.replace("\"", "")}\"" }
        val searchQuery = when {
            query.isBlank() && subjectClause != null -> subjectClause
            query.isBlank() -> "popular books"
            subjectClause != null -> "${query.trim()} $subjectClause"
            else -> query.trim()
        }
        val response = api.search(query = searchQuery, limit = 30)
        return response.books.mapNotNull(OpenLibraryBookDto::toBook)
    }

    suspend fun editions(book: Book): List<Edition> = runCatching {
        api.editions(book.id).entries.map { edition ->
            Edition(
                publisher = edition.publishers.firstOrNull() ?: "Editorial no especificada",
                year = edition.publishDate?.filter(Char::isDigit)?.take(4)?.toIntOrNull() ?: book.year,
                language = edition.languages.firstOrNull()?.key?.substringAfterLast('/')?.uppercase(Locale.ROOT)
                    ?: book.language,
                pages = edition.pages ?: book.pages,
            )
        }.distinctBy { listOf(it.publisher, it.year, it.language, it.pages) }.take(8)
    }.getOrDefault(emptyList())

    suspend fun save(book: Book) = dao.saveBook(book.toEntity())
    suspend fun remove(bookId: String) = dao.removeBook(bookId)
    suspend fun addCitation(book: Book, citation: String) {
        dao.addCitation(CitationEntity(bookId = book.id, title = book.title, author = book.author, citation = citation))
    }
    suspend fun removeCitation(id: Long) = dao.removeCitation(id)

    private fun apiSubject(category: String): String = when (category) {
        "Ciencia ficción" -> "science fiction"
        "Programación" -> "programming"
        "Historia" -> "history"
        "Novela" -> "fiction"
        "Ciencia" -> "science"
        "Apoyo escolar" -> "textbooks"
        else -> category.lowercase(Locale.ROOT)
    }
}

private fun OpenLibraryBookDto.toBook(): Book? {
    if (title.isBlank()) return null
    val cleanIsbn = isbn.firstOrNull { it.length == 13 } ?: isbn.firstOrNull().orEmpty()
    val id = key.substringAfterLast('/').ifBlank { cleanIsbn.ifBlank { title.hashCode().toString() } }
    val subjects = subject.joinToString(" ").lowercase(Locale.ROOT)
    val category = when {
        "science fiction" in subjects -> "Ciencia ficción"
        "programming" in subjects || "computer" in subjects -> "Programación"
        "history" in subjects -> "Historia"
        "science" in subjects -> "Ciencia"
        "fiction" in subjects || "novel" in subjects -> "Novela"
        else -> "Otros"
    }
    val accent = when (category) {
        "Ciencia ficción" -> Color(0xFF72D8D2)
        "Programación" -> Color(0xFF79E5BE)
        "Historia" -> Color(0xFFFFB787)
        "Ciencia" -> Color(0xFF8FCBFF)
        else -> Color(0xFFB9A4FF)
    }
    val language = when {
        language.any { it.endsWith("/spa") || it == "spa" } -> "Español"
        language.any { it.endsWith("/eng") || it == "eng" } -> "Inglés"
        else -> language.firstOrNull()?.substringAfterLast('/')?.uppercase(Locale.ROOT) ?: "No especificado"
    }
    return Book(
        id = id,
        title = title,
        author = authors.joinToString(", ").ifBlank { "Autor desconocido" },
        year = year ?: 0,
        isbn = cleanIsbn,
        pages = pages ?: 0,
        language = language,
        category = category,
        synopsis = firstSentences.firstOrNull() ?: subject.take(5).joinToString(", ")
            .ifBlank { "Descripción no disponible en Open Library." },
        accent = accent,
        coverId = coverId,
    )
}

private fun SavedBookEntity.toBook() = Book(
    id = id,
    title = title,
    author = author,
    year = year,
    isbn = isbn,
    pages = pages,
    language = language,
    category = category,
    synopsis = synopsis,
    accent = Color(accent.toULong()),
    progress = progress,
    coverId = coverId,
)

private fun Book.toEntity() = SavedBookEntity(
    id = id, title = title, author = author, year = year, isbn = isbn, pages = pages,
    language = language, category = category, synopsis = synopsis,
    accent = accent.value.toLong(), progress = progress, coverId = coverId,
)
