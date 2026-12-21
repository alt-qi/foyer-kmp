package dev.foyer.db

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import dev.foyer.domain.Film
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.*

abstract class MigrationContract {
    abstract fun temporaryFile(): String
    abstract fun builder(path: String): RoomDatabase.Builder<FoyerDatabase>

    @Test fun migrateNonEmptyDatabaseAndReopen() = runTest {
        val path = temporaryFile()
        val old = BundledSQLiteDriver().open(path)
        try {
            old.execSQL("""CREATE TABLE films (
                id INTEGER NOT NULL PRIMARY KEY, title TEXT, year INTEGER, rating REAL, poster TEXT,
                description TEXT, genres TEXT, countries TEXT, minutes INTEGER, page INTEGER,
                position INTEGER, detailed INTEGER NOT NULL)""")
            old.execSQL("CREATE TABLE preferences (name TEXT NOT NULL PRIMARY KEY, value TEXT NOT NULL)")
            old.execSQL("INSERT INTO films (id, title, page, position, detailed) VALUES (9, 'Rio', 1, 0, 0)")
            old.execSQL("PRAGMA user_version = 1")
        } finally {
            old.close()
        }
        val db = builder(path).openFoyer()
        try {
            val dao = db.films()
            val film = assertNotNull(dao.find(9))
            assertEquals("Rio", film.title)
            assertFalse(film.favorite)
            dao.toggle(9)
            dao.merge(Film(9, "Rio", description = "Full story"))
            dao.merge(Film(9, "Rio II", description = "Short"), 1, 0)
        } finally {
            db.close()
        }
        val reopened = builder(path).openFoyer()
        try {
            val film = reopened.films().favorites(5).first().single()
            assertEquals("Rio II", film.title)
            assertEquals("Full story", film.description)
            assertEquals(film, reopened.films().catalog(1).first().single())
        } finally {
            reopened.close()
        }
    }
}
