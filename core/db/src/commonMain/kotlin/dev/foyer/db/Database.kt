package dev.foyer.db

import androidx.room.*
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.foyer.domain.Film
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "films")
data class FilmEntity(
    @PrimaryKey val id: Int,
    val title: String?,
    val year: Int?,
    val rating: Double?,
    val poster: String?,
    val description: String?,
    val genres: String?,
    val countries: String?,
    val minutes: Int?,
    val page: Int?,
    val position: Int?,
    val detailed: Boolean,
    @ColumnInfo(defaultValue = "0") val favorite: Boolean = false
)

@Entity(tableName = "preferences")
data class Preference(@PrimaryKey val name: String, val value: String)

@Dao
abstract class FilmDao {
    @Upsert abstract suspend fun save(film: FilmEntity)
    @Query("SELECT * FROM films WHERE id = :id") abstract suspend fun find(id: Int): FilmEntity?
    @Query("SELECT * FROM films WHERE id = :id") abstract fun watch(id: Int): Flow<FilmEntity?>
    @Query("SELECT * FROM films WHERE page <= :through ORDER BY page, position, id")
    abstract fun catalog(through: Int): Flow<List<FilmEntity>>

    @Query("UPDATE films SET favorite = NOT favorite WHERE id = :id")
    abstract suspend fun toggle(id: Int)

    @Query("SELECT * FROM films WHERE favorite = 1 ORDER BY title COLLATE NOCASE, id LIMIT :limit OFFSET :offset")
    abstract fun favorites(limit: Int, offset: Int = 0): Flow<List<FilmEntity>>

    @Query("UPDATE films SET page = NULL, position = NULL WHERE page = :number OR page > :last")
    protected abstract suspend fun clearMembership(number: Int, last: Int)

    @Transaction
    open suspend fun replacePage(number: Int, last: Int, items: List<Film>) {
        clearMembership(number, last)
        items.distinctBy { it.id }.forEachIndexed { index, film ->
            // The first appearance wins when adjacent pages overlap.
            if ((find(film.id)?.page ?: number) >= number) merge(film, number, index)
        }
    }

    @Query("SELECT COALESCE(MAX(page), 0) FROM films")
    abstract suspend fun cachedPages(): Int

    @Transaction
    open suspend fun merge(film: Film, page: Int? = null, position: Int? = null) {
        val old = find(film.id)
        val details = page == null
        val description = if (!details && old?.detailed == true) old.description else film.description
        save(FilmEntity(
            film.id, film.title ?: old?.title, film.year ?: old?.year, film.rating ?: old?.rating,
            film.poster ?: old?.poster, description ?: old?.description,
            film.genres ?: old?.genres, film.countries ?: old?.countries, film.minutes ?: old?.minutes,
            page ?: old?.page, position ?: old?.position, details || old?.detailed == true,
            old?.favorite ?: false
        ))
    }

    @Query("SELECT value FROM preferences WHERE name = :name")
    abstract fun preference(name: String): Flow<String?>
    @Upsert abstract suspend fun savePreference(pref: Preference)
}

@Database(entities = [FilmEntity::class, Preference::class], version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)], exportSchema = true)
@ConstructedBy(FoyerConstructor::class)
abstract class FoyerDatabase : RoomDatabase() {
    abstract fun films(): FilmDao
}

@Suppress("KotlinNoActualForExpect")
expect object FoyerConstructor : RoomDatabaseConstructor<FoyerDatabase> {
    override fun initialize(): FoyerDatabase
}

fun RoomDatabase.Builder<FoyerDatabase>.openFoyer() = setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .build()

fun FilmEntity.toFilm() = Film(id, title, year, rating, poster, description, genres, countries, minutes, favorite)
