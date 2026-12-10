package com.middleware.librolens.data

import com.middleware.librolens.ui.theme.Lavender
import com.middleware.librolens.ui.theme.Mint
import com.middleware.librolens.ui.theme.Peach
import com.middleware.librolens.ui.theme.Sky
import com.middleware.librolens.ui.theme.Teal

/**
 * Datos de ejemplo para ver el diseño sin conexión a la API.
 * Se reemplazan por Open Library (Retrofit) y Room en las fases 2 a 5 del plan.
 */
object SampleData {

    val categories = listOf(
        Category("Ciencia ficción", Sky),
        Category("Programación", Mint),
        Category("Historia", Peach),
        Category("Novela", Lavender),
        Category("Ciencia", Teal),
    )

    val books = listOf(
        Book(
            id = "b1", title = "Cien años de soledad", author = "Gabriel García Márquez",
            year = 1967, isbn = "9780307474728", pages = 496, language = "Español", category = "Novela",
            synopsis = "La saga de la familia Buendía en el pueblo de Macondo, desde su fundación hasta su desaparición. Una novela que mezcla lo cotidiano con lo mágico y retrata la soledad a lo largo de siete generaciones.",
            accent = Lavender, progress = 0.8f
        ),
        Book(
            id = "b2", title = "1984", author = "George Orwell",
            year = 1949, isbn = "9780451524935", pages = 328, language = "Inglés", category = "Novela",
            synopsis = "En un Estado que vigila cada gesto y reescribe la historia, Winston Smith intenta conservar su libertad de pensar. Una novela clásica sobre el poder, la verdad y la vigilancia.",
            accent = Peach, progress = 0.2f
        ),
        Book(
            id = "b3", title = "A Brief History of Time", author = "Stephen Hawking",
            year = 1988, isbn = "9780553380163", pages = 212, language = "Inglés", category = "Ciencia",
            synopsis = "Un recorrido accesible por el origen del universo, los agujeros negros y la naturaleza del tiempo, escrito para lectores sin formación en física.",
            accent = Sky, progress = 0.6f
        ),
        Book(
            id = "b4", title = "Dune", author = "Frank Herbert",
            year = 1965, isbn = "9780441013593", pages = 688, language = "Inglés", category = "Ciencia ficción",
            synopsis = "En el desértico planeta Arrakis, único productor de la especia más valiosa del universo, el joven Paul Atreides se ve envuelto en una lucha de poder que cambia su destino.",
            accent = Teal
        ),
        Book(
            id = "b5", title = "Clean Code", author = "Robert C. Martin",
            year = 2008, isbn = "9780132350884", pages = 464, language = "Inglés", category = "Programación",
            synopsis = "Principios y ejemplos para escribir código legible, mantenible y fácil de probar, con casos de mejora paso a paso.",
            accent = Mint, progress = 0.45f
        ),
        Book(
            id = "b6", title = "Sapiens", author = "Yuval Noah Harari",
            year = 2015, isbn = "9780062316097", pages = 464, language = "Inglés", category = "Historia",
            synopsis = "Un repaso por la historia de la humanidad, desde los primeros Homo sapiens hasta la actualidad, y las ideas que permitieron cooperar a millones de personas.",
            accent = Peach, progress = 1f
        ),
        Book(
            id = "b7", title = "Introduction to Algorithms", author = "Thomas H. Cormen",
            year = 2022, isbn = "9780262046305", pages = 1312, language = "Inglés", category = "Programación",
            synopsis = "Referencia completa sobre algoritmos y estructuras de datos, con análisis de eficiencia y problemas para practicar.",
            accent = Sky
        ),
        Book(
            id = "b8", title = "The Little Prince", author = "Antoine de Saint-Exupéry",
            year = 1943, isbn = "9780156012195", pages = 96, language = "Inglés", category = "Novela",
            synopsis = "Un piloto varado en el desierto conoce a un pequeño príncipe que le cuenta sus viajes entre planetas. Un cuento sobre la amistad y la mirada infantil.",
            accent = Lavender, progress = 0.1f
        ),
    )

    fun byId(id: String?): Book? = books.firstOrNull { it.id == id }

    fun byIsbn(isbn: String): Book? = books.firstOrNull { it.isbn == isbn }

    fun editionsOf(book: Book): List<Edition> = listOf(
        Edition("Editorial Ejemplo A", book.year + 20, book.language, book.pages),
        Edition("Editorial Ejemplo B", book.year + 35, "Español", book.pages + 24),
        Edition("Editorial Ejemplo C", book.year + 50, book.language, book.pages - 8),
    )
}
