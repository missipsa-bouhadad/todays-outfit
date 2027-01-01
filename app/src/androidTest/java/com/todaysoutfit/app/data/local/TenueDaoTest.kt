package com.todaysoutfit.app.data.local

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TenueDaoTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var database: AppDatabase

    private val jean = Vetement(
        photo = "jean.jpg",
        categorie = Categorie.BAS,
        saisons = listOf(Saison.HIVER),
        chaleur = Chaleur.MOYEN,
    )

    // Une base en mémoire, pour ne pas toucher à celle de l'app
    @Before
    fun preparer() {
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun nettoyer() = database.close()

    private fun place(vetementId: Long, ordre: Int) =
        TenueEnregistreeVetement(0, vetementId, x = 0.25f, y = 0.5f, taille = 0.4f, rotation = 90f, ordre = ordre)

    @Test
    fun tenueGardeLaPlaceDeSesVetements() = runBlocking {
        val devant = database.vetementDao().ajouter(jean)
        val derriere = database.vetementDao().ajouter(jean)

        val id = database.tenueDao().ajouter(TenueEnregistree(nom = "Ville"), listOf(place(devant, 1), place(derriere, 0)))

        val tenue = database.tenueDao().observerToutes().first().single()
        assertEquals(TenueEnregistree(id, "Ville"), tenue.tenue)
        assertEquals(
            listOf(
                VetementPlace(place(derriere, 0).copy(tenueId = id), jean.copy(id = derriere)),
                VetementPlace(place(devant, 1).copy(tenueId = id), jean.copy(id = devant)),
            ),
            tenue.vetements.sortedBy { it.place.ordre },
        )
    }

    @Test
    fun rienNEstEnregistreSiUnVetementNExistePas() = runBlocking {
        val resultat = runCatching {
            database.tenueDao().ajouter(TenueEnregistree(nom = "Ville"), listOf(place(99, 0)))
        }

        assertTrue(resultat.exceptionOrNull() is SQLiteConstraintException)
        assertEquals(emptyList<TenueComplete>(), database.tenueDao().observerToutes().first())
    }

    @Test
    fun uneModificationRefuseeGardeLesAnciensVetements() = runBlocking {
        val dao = database.tenueDao()
        val vetement = database.vetementDao().ajouter(jean)
        val id = dao.ajouter(TenueEnregistree(nom = "Ville"), listOf(place(vetement, 0)))

        val resultat = runCatching { dao.remplacerVetements(id, listOf(place(99, 0))) }

        assertTrue(resultat.exceptionOrNull() is SQLiteConstraintException)
        assertEquals(listOf(vetement), dao.trouver(id)?.vetements?.map { it.vetement.id })
    }

    @Test
    fun supprimerMasqueLaTenueSansLEffacer() = runBlocking {
        val dao = database.tenueDao()
        val vetement = database.vetementDao().ajouter(jean)
        val ville = dao.ajouter(TenueEnregistree(nom = "Ville"), listOf(place(vetement, 0)))
        dao.ajouter(TenueEnregistree(nom = "Sport"), emptyList())

        dao.supprimer(ville)

        assertEquals(listOf("Sport"), dao.observerToutes().first().map { it.tenue.nom })
        assertEquals(1, dao.trouver(ville)?.vetements?.size)
    }

    @Test
    fun renommerChangeSeulementCetteTenue() = runBlocking {
        val dao = database.tenueDao()
        val ville = dao.ajouter(TenueEnregistree(nom = "Ville"), emptyList())
        dao.ajouter(TenueEnregistree(nom = "Sport"), emptyList())

        dao.renommer(ville, "Bureau")

        assertEquals(listOf("Sport", "Bureau"), dao.observerToutes().first().map { it.tenue.nom })
    }
}
