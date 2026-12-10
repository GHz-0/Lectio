package com.middleware.librolens.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.middleware.librolens.data.Book
import java.util.Locale

/** Referencia bibliográfica APA aproximada con los datos disponibles de Open Library. */
object Citation {

    fun apa(book: Book): String {
        val authors = book.author.split(",").map(String::trim).filter(String::isNotBlank)
        val authorText = when (authors.size) {
            0 -> "Autor desconocido"
            1 -> apaAuthor(authors.first())
            2 -> "${apaAuthor(authors[0])} & ${apaAuthor(authors[1])}"
            else -> authors.take(20).map(::apaAuthor).dropLast(1).joinToString(", ") +
                ", & " + apaAuthor(authors.take(20).last())
        }
        val year = book.year.takeIf { it > 0 }?.toString() ?: "n.d."
        return "$authorText ($year). ${book.title}."
    }

    private fun apaAuthor(full: String): String {
        val parts = full.trim().split(Regex("\\s+")).filter(String::isNotBlank)
        if (parts.size < 2) return full
        val particles = setOf("da", "de", "del", "di", "dos", "la", "las", "los", "van", "von")
        var surnameStart = parts.lastIndex
        while (surnameStart > 1 && parts[surnameStart - 1].lowercase(Locale.ROOT) in particles) {
            surnameStart--
        }
        if (surnameStart == parts.lastIndex && parts.size >= 3) surnameStart = parts.lastIndex - 1
        val surname = parts.drop(surnameStart).joinToString(" ")
        val initials = parts.take(surnameStart).joinToString(" ") { "${it.first().uppercaseChar()}." }
        return if (initials.isBlank()) surname else "$surname, $initials"
    }

    fun copy(context: Context, text: String) {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        manager.setPrimaryClip(ClipData.newPlainText("Cita APA", text))
    }
}
