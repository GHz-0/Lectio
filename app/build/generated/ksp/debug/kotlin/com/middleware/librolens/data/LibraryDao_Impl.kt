package com.middleware.librolens.`data`

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class LibraryDao_Impl(
  __db: RoomDatabase,
) : LibraryDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSavedBookEntity: EntityInsertAdapter<SavedBookEntity>

  private val __insertAdapterOfCitationEntity: EntityInsertAdapter<CitationEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSavedBookEntity = object : EntityInsertAdapter<SavedBookEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `saved_books` (`id`,`title`,`author`,`year`,`isbn`,`pages`,`language`,`category`,`synopsis`,`accent`,`progress`,`coverId`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SavedBookEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.author)
        statement.bindLong(4, entity.year.toLong())
        statement.bindText(5, entity.isbn)
        statement.bindLong(6, entity.pages.toLong())
        statement.bindText(7, entity.language)
        statement.bindText(8, entity.category)
        statement.bindText(9, entity.synopsis)
        statement.bindLong(10, entity.accent)
        statement.bindDouble(11, entity.progress.toDouble())
        val _tmpCoverId: Long? = entity.coverId
        if (_tmpCoverId == null) {
          statement.bindNull(12)
        } else {
          statement.bindLong(12, _tmpCoverId)
        }
      }
    }
    this.__insertAdapterOfCitationEntity = object : EntityInsertAdapter<CitationEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `citations` (`id`,`bookId`,`title`,`author`,`citation`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CitationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.bookId)
        statement.bindText(3, entity.title)
        statement.bindText(4, entity.author)
        statement.bindText(5, entity.citation)
        statement.bindLong(6, entity.createdAt)
      }
    }
  }

  public override suspend fun saveBook(book: SavedBookEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfSavedBookEntity.insert(_connection, book)
  }

  public override suspend fun addCitation(citation: CitationEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfCitationEntity.insert(_connection, citation)
  }

  public override fun observeBooks(): Flow<List<SavedBookEntity>> {
    val _sql: String = "SELECT * FROM saved_books ORDER BY title COLLATE NOCASE"
    return createFlow(__db, false, arrayOf("saved_books")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfIsbn: Int = getColumnIndexOrThrow(_stmt, "isbn")
        val _columnIndexOfPages: Int = getColumnIndexOrThrow(_stmt, "pages")
        val _columnIndexOfLanguage: Int = getColumnIndexOrThrow(_stmt, "language")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfSynopsis: Int = getColumnIndexOrThrow(_stmt, "synopsis")
        val _columnIndexOfAccent: Int = getColumnIndexOrThrow(_stmt, "accent")
        val _columnIndexOfProgress: Int = getColumnIndexOrThrow(_stmt, "progress")
        val _columnIndexOfCoverId: Int = getColumnIndexOrThrow(_stmt, "coverId")
        val _result: MutableList<SavedBookEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SavedBookEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpIsbn: String
          _tmpIsbn = _stmt.getText(_columnIndexOfIsbn)
          val _tmpPages: Int
          _tmpPages = _stmt.getLong(_columnIndexOfPages).toInt()
          val _tmpLanguage: String
          _tmpLanguage = _stmt.getText(_columnIndexOfLanguage)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpSynopsis: String
          _tmpSynopsis = _stmt.getText(_columnIndexOfSynopsis)
          val _tmpAccent: Long
          _tmpAccent = _stmt.getLong(_columnIndexOfAccent)
          val _tmpProgress: Float
          _tmpProgress = _stmt.getDouble(_columnIndexOfProgress).toFloat()
          val _tmpCoverId: Long?
          if (_stmt.isNull(_columnIndexOfCoverId)) {
            _tmpCoverId = null
          } else {
            _tmpCoverId = _stmt.getLong(_columnIndexOfCoverId)
          }
          _item =
              SavedBookEntity(_tmpId,_tmpTitle,_tmpAuthor,_tmpYear,_tmpIsbn,_tmpPages,_tmpLanguage,_tmpCategory,_tmpSynopsis,_tmpAccent,_tmpProgress,_tmpCoverId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCitations(): Flow<List<CitationEntity>> {
    val _sql: String = "SELECT * FROM citations ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("citations")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBookId: Int = getColumnIndexOrThrow(_stmt, "bookId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfCitation: Int = getColumnIndexOrThrow(_stmt, "citation")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<CitationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CitationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpBookId: String
          _tmpBookId = _stmt.getText(_columnIndexOfBookId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpCitation: String
          _tmpCitation = _stmt.getText(_columnIndexOfCitation)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = CitationEntity(_tmpId,_tmpBookId,_tmpTitle,_tmpAuthor,_tmpCitation,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun removeBook(id: String) {
    val _sql: String = "DELETE FROM saved_books WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun removeCitation(id: Long) {
    val _sql: String = "DELETE FROM citations WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
