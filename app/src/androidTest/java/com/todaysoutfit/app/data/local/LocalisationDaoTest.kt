package com.todaysoutfit.app.data.local

import android.content.Context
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

@RunWith(AndroidJUnit4::class)
class LocalisationDaoTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var database: AppDatabase

    @Before
    fun preparer() {
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun nettoyer() = database.close()

    @Test
    fun uneSeuleLocalisationEstConservee() = runBlocking {
        val dao = database.localisationDao()
        assertEquals(null, dao.observer().first())

        dao.enregistrer(Localisation(latitude = 48.1, longitude = 2.3, dateReception = 100))
        dao.enregistrer(Localisation(latitude = 48.2, longitude = 2.4, dateReception = 200))

        assertEquals(
            Localisation(id = 0, latitude = 48.2, longitude = 2.4, dateReception = 200),
            dao.observer().first(),
        )
    }
}
