package dev.foyer.db

import androidx.room.Room
import kotlin.io.path.createTempFile

class MigrationTest : MigrationContract() {
    override fun temporaryFile() = createTempFile(suffix = ".db").toString()
    override fun builder(path: String) = Room.databaseBuilder<FoyerDatabase>(name = path)
}
