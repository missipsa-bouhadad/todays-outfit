package com.todaysoutfit.app.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

private const val NOM_BASE = "test_migration.db"

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    @After
    fun nettoyer() {
        context.deleteDatabase(NOM_BASE)
    }

    @Test
    fun version1VersVersion2GardeLesVetements() = runBlocking {
        // La base telle qu'elle était en version 1, sans les tenues
        context.openOrCreateDatabase(NOM_BASE, Context.MODE_PRIVATE, null).use { base: SQLiteDatabase ->
            base.execSQL(
                "CREATE TABLE IF NOT EXISTS `vetement` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `photo` TEXT NOT NULL, `categorie` TEXT NOT NULL, `saisons` TEXT NOT NULL," +
                    " `nom` TEXT, `couleur` TEXT, `chaleur` TEXT NOT NULL, `impermeable` INTEGER NOT NULL, `supprime` INTEGER NOT NULL)",
            )
            base.execSQL(
                "INSERT INTO vetement (photo, categorie, saisons, chaleur, impermeable, supprime) " +
                    "VALUES ('jean.jpg', 'BAS', 'HIVER', 'MOYEN', 0, 0)",
            )
            base.version = 1
        }

        val database = Room.databaseBuilder(context, AppDatabase::class.java, NOM_BASE).build()

        assertEquals("jean.jpg", database.vetementDao().observerTous().first().single().photo)
        assertEquals(emptyList<TenueComplete>(), database.tenueDao().observerToutes().first())
        database.close()
    }
}
