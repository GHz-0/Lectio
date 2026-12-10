package com.middleware.librolens.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_books")
data class SavedBookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val year: Int,
    val isbn: String,
    val pages: Int,
    val language: String,
    val category: String,
    val synopsis: String,
    val accent: Long,
    val progress: Float,
    val coverId: Long?,
)

@Entity(tableName = "citations")
data class CitationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: String,
    val title: String,
    val author: String,
    val citation: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Dao
interface LibraryDao {
    @Query("SELECT * FROM saved_books ORDER BY title COLLATE NOCASE")
    fun observeBooks(): Flow<List<SavedBookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBook(book: SavedBookEntity)

    @Query("DELETE FROM saved_books WHERE id = :id")
    suspend fun removeBook(id: String)

    @Query("SELECT * FROM citations ORDER BY createdAt DESC")
    fun observeCitations(): Flow<List<CitationEntity>>

    @Insert
    suspend fun addCitation(citation: CitationEntity)

    @Query("DELETE FROM citations WHERE id = :id")
    suspend fun removeCitation(id: Long)
}

@Database(entities = [SavedBookEntity::class, CitationEntity::class], version = 1, exportSchema = false)
abstract class LibraryDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao

    companion object {
        @Volatile private var instance: LibraryDatabase? = null

        fun get(context: Context): LibraryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                LibraryDatabase::class.java,
                "librolens.db",
            ).build().also { instance = it }
        }
    }
}
