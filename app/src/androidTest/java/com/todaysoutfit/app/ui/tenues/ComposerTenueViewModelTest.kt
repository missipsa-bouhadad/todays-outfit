package com.todaysoutfit.app.ui.tenues

import android.content.Context
import android.database.sqlite.SQLiteFullException
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.todaysoutfit.app.data.local.AppDatabase
import com.todaysoutfit.app.data.local.TenueDao
import com.todaysoutfit.app.data.local.TenueEnregistree
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.data.repository.TenueRepository
import com.todaysoutfit.app.data.repository.VetementRepository
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison
import com.todaysoutfit.app.ui.garderobe.PARAM_ID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComposerTenueViewModelTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var database: AppDatabase
    private lateinit var viewModel: ComposerTenueViewModel

    private val formulaire get() = viewModel.formulaire.value

    // Une base en mémoire, pour ne pas toucher à celle de l'app
    @Before
    fun preparer() {
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        viewModel = creer(database.tenueDao())
    }

    @After
    fun nettoyer() = database.close()

    // id : la tenue à modifier, null pour une nouvelle
    private fun creer(dao: TenueDao, id: Long? = null) = ComposerTenueViewModel(
        TenueRepository(dao),
        VetementRepository(database.vetementDao()),
        SavedStateHandle(if (id == null) emptyMap() else mapOf(PARAM_ID to id)),
    )

    private fun vetement(id: Long) = Vetement(
        id = id,
        photo = "$id.jpg",
        categorie = Categorie.HAUT,
        saisons = listOf(Saison.HIVER),
        chaleur = Chaleur.MOYEN,
    )

    @Test
    fun basculerAjoutePuisRetire() {
        viewModel.basculer(vetement(1))
        assertEquals(listOf(vetement(1)), formulaire.choisis)
        assertEquals(listOf(1L), formulaire.vetementsPoses.map { it.vetement.id })

        viewModel.basculer(vetement(1))
        assertEquals(emptyList<Vetement>(), formulaire.choisis)
        assertEquals(emptyList<VetementPose>(), formulaire.vetementsPoses)
    }

    @Test
    fun pasPlusDeVetementsQueLeMaximum() {
        for (id in 1L..VETEMENTS_MAX + 1L) viewModel.basculer(vetement(id))

        assertEquals(VETEMENTS_MAX, formulaire.vetementsPoses.size)
        assertEquals(VETEMENTS_MAX, formulaire.choisis.size)
    }

    @Test
    fun selectionnerMetDevantSansChangerLaLigne() {
        for (id in 1L..3L) viewModel.basculer(vetement(id))

        viewModel.selectionner(1)

        assertEquals(listOf(2L, 3L, 1L), formulaire.vetementsPoses.map { it.vetement.id })
        assertEquals(listOf(1L, 2L, 3L), formulaire.choisis.map { it.id })
    }

    @Test
    fun leNomEstObligatoireEtLimite() {
        viewModel.changerNom("   ")
        viewModel.validerNom()
        assertFalse(formulaire.nomValide)

        viewModel.changerNom("a".repeat(NOM_MAX + 5))
        viewModel.validerNom()
        assertTrue(formulaire.nomValide)
        assertEquals(NOM_MAX, formulaire.nom.length)
    }

    @Test
    fun enregistrerDeuxFoisCreeUneSeuleTenue() = runBlocking {
        database.vetementDao().ajouter(vetement(1))
        viewModel.changerNom(" Ville ")
        viewModel.basculer(vetement(1))

        viewModel.enregistrer()
        viewModel.enregistrer()
        withTimeout(5_000) { viewModel.formulaire.first { it.enregistre } }

        assertEquals("Ville", database.tenueDao().observerToutes().first().single().tenue.nom)
    }

    @Test
    fun uneErreurGardeLaSaisie() = runBlocking {
        // Le vêtement n'est pas dans la base : elle refuse la tenue
        viewModel.changerNom("Ville")
        viewModel.basculer(vetement(99))

        viewModel.enregistrer()
        withTimeout(5_000) { viewModel.formulaire.first { it.echec } }

        assertFalse(formulaire.enregistre)
        assertEquals(1, formulaire.vetementsPoses.size)
    }

    @Test
    fun modifierChangeLaMemeTenue() = runBlocking {
        for (id in 1L..2L) database.vetementDao().ajouter(vetement(id))
        viewModel.changerNom("Ville")
        viewModel.basculer(vetement(1))
        viewModel.enregistrer()
        withTimeout(5_000) { viewModel.formulaire.first { it.enregistre } }
        val avant = database.tenueDao().observerToutes().first().single()

        viewModel = creer(database.tenueDao(), avant.tenue.id)
        withTimeout(5_000) { viewModel.formulaire.first { !it.enCours } }
        assertEquals(avant.vetementsPoses(), formulaire.vetementsPoses)
        assertFalse(formulaire.modifiee)
        viewModel.basculer(vetement(2))
        assertTrue(formulaire.modifiee)
        viewModel.retirer(1)
        viewModel.transformer(2, facteur = 1f, angle = 45f)
        viewModel.enregistrer()
        withTimeout(5_000) { viewModel.formulaire.first { it.enregistre } }

        val apres = database.tenueDao().observerToutes().first().single()
        assertEquals(avant.tenue, apres.tenue)
        assertEquals(formulaire.vetementsPoses, apres.vetementsPoses())
        assertEquals(listOf(2L), apres.vetements.map { it.vetement.id })
    }

    @Test
    fun renommerSansPlaceNeFaitPasPlanter() = runBlocking {
        val dao = database.tenueDao()
        val id = dao.ajouter(TenueEnregistree(nom = "Ville"), emptyList())
        // Une base qui refuse de changer le nom, comme quand le téléphone est plein
        val pleine = object : TenueDao by dao {
            override suspend fun renommer(id: Long, nom: String) = throw SQLiteFullException()
        }
        val tenues = TenuesViewModel(TenueRepository(pleine))

        tenues.renommer(id, "Bureau")
        withTimeout(5_000) { tenues.echec.first { it } }

        assertEquals("Ville", dao.observerToutes().first().single().tenue.nom)
    }
}
