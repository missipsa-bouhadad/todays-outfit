package com.todaysoutfit.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VetementDaoTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var database: AppDatabase

    private val manteau = Vetement(
        photo = "manteau.jpg",
        categorie = Categorie.MANTEAU,
        saisons = listOf(Saison.AUTOMNE, Saison.HIVER),
        nom = "Manteau noir",
        couleur = "noir",
        chaleur = Chaleur.CHAUD,
        impermeable = true,
    )

    // Une base à part, pour ne pas toucher à celle de l'app
    private fun ouvrirBase() =
        Room.databaseBuilder(context, AppDatabase::class.java, "test.db").build()

    // Avant chaque test, on part d'une base vide
    @Before
    fun preparer() {
        context.deleteDatabase("test.db")
        database = ouvrirBase()
    }

    // Après chaque test, on ferme la base et on l'efface
    @After
    fun nettoyer() {
        database.close()
        context.deleteDatabase("test.db")
    }

    @Test
    fun vetementConserveApresFermeture() = runBlocking {
        val idEnBase = database.vetementDao().ajouter(manteau)

        database.close()
        database = ouvrirBase()

        assertEquals(listOf(manteau.copy(id = idEnBase)), database.vetementDao().observerTous().first())
    }

    @Test
    fun vetementModifieGardeSonId() = runBlocking {
        val dao = database.vetementDao()
        val id = dao.ajouter(manteau)
        val modifie = manteau.copy(id = id, photo = "autre.jpg", nom = null, saisons = listOf(Saison.HIVER))

        dao.modifier(modifie)

        assertEquals(listOf(modifie), dao.observerTous().first())
    }

    @Test
    fun vetementSupprimeEstMasqueMaisConserve() = runBlocking {
        val dao = database.vetementDao()
        val idSupprime = dao.ajouter(manteau)
        val idGarde = dao.ajouter(manteau)

        dao.supprimer(idSupprime)

        assertEquals(listOf(manteau.copy(id = idGarde)), dao.observerTous().first())
        assertEquals(manteau.copy(id = idSupprime, supprime = true), dao.trouver(idSupprime))
    }
}
