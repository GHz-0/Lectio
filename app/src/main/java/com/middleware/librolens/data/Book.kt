package com.middleware.librolens.data

import androidx.compose.ui.graphics.Color

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val year: Int,
    val isbn: String,
    val pages: Int,
    val language: String,
    val category: String,
    val synopsis: String,
    val accent: Color,
    val progress: Float = 0f,
    val coverId: Long? = null,
) {
    /** Portada de Open Library por identificador de portada o ISBN. */
    val coverUrl: String get() = when {
        coverId != null -> "https://covers.openlibrary.org/b/id/$coverId-M.jpg"
        isbn.isNotBlank() -> "https://covers.openlibrary.org/b/isbn/$isbn-M.jpg"
        else -> ""
    }
}

data class Category(val name: String, val accent: Color)

data class Edition(val publisher: String, val year: Int, val language: String, val pages: Int)
