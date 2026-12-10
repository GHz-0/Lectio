package com.middleware.librolens.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class LibraryDatabase_Impl : LibraryDatabase() {
  private val _libraryDao: Lazy<LibraryDao> = lazy {
    LibraryDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "ce58cc787971804d30e76c8eac41decb", "94c63761d4c72bbd19747740e38b5ced") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `saved_books` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `author` TEXT NOT NULL, `year` INTEGER NOT NULL, `isbn` TEXT NOT NULL, `pages` INTEGER NOT NULL, `language` TEXT NOT NULL, `category` TEXT NOT NULL, `synopsis` TEXT NOT NULL, `accent` INTEGER NOT NULL, `progress` REAL NOT NULL, `coverId` INTEGER, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `citations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `bookId` TEXT NOT NULL, `title` TEXT NOT NULL, `author` TEXT NOT NULL, `citation` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'ce58cc787971804d30e76c8eac41decb')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `saved_books`")
        connection.execSQL("DROP TABLE IF EXISTS `citations`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsSavedBooks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSavedBooks.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("author", TableInfo.Column("author", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("year", TableInfo.Column("year", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("isbn", TableInfo.Column("isbn", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("pages", TableInfo.Column("pages", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("language", TableInfo.Column("language", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("category", TableInfo.Column("category", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("synopsis", TableInfo.Column("synopsis", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("accent", TableInfo.Column("accent", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("progress", TableInfo.Column("progress", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedBooks.put("coverId", TableInfo.Column("coverId", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSavedBooks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSavedBooks: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSavedBooks: TableInfo = TableInfo("saved_books", _columnsSavedBooks,
            _foreignKeysSavedBooks, _indicesSavedBooks)
        val _existingSavedBooks: TableInfo = read(connection, "saved_books")
        if (!_infoSavedBooks.equals(_existingSavedBooks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |saved_books(com.middleware.librolens.data.SavedBookEntity).
              | Expected:
              |""".trimMargin() + _infoSavedBooks + """
              |
              | Found:
              |""".trimMargin() + _existingSavedBooks)
        }
        val _columnsCitations: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCitations.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCitations.put("bookId", TableInfo.Column("bookId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCitations.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCitations.put("author", TableInfo.Column("author", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCitations.put("citation", TableInfo.Column("citation", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCitations.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCitations: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCitations: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoCitations: TableInfo = TableInfo("citations", _columnsCitations,
            _foreignKeysCitations, _indicesCitations)
        val _existingCitations: TableInfo = read(connection, "citations")
        if (!_infoCitations.equals(_existingCitations)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |citations(com.middleware.librolens.data.CitationEntity).
              | Expected:
              |""".trimMargin() + _infoCitations + """
              |
              | Found:
              |""".trimMargin() + _existingCitations)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "saved_books", "citations")
  }

  public override fun clearAllTables() {
    super.performClear(false, "saved_books", "citations")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(LibraryDao::class, LibraryDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun libraryDao(): LibraryDao = _libraryDao.value
}
