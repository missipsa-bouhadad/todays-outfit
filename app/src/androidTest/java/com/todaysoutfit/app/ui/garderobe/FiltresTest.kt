package com.todaysoutfit.app.ui.garderobe

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FiltresTest {
    private val vesteHiver =
        Vetement(1, "", Categorie.VESTE, listOf(Saison.AUTOMNE, Saison.HIVER), chaleur = Chaleur.CHAUD, impermeable = true)
    private val vesteEte = Vetement(2, "", Categorie.VESTE, listOf(Saison.ETE), chaleur = Chaleur.LEGER)
    private val basHiver = Vetement(3, "", Categorie.BAS, listOf(Saison.HIVER), chaleur = Chaleur.CHAUD)
    private val tous = listOf(vesteHiver, vesteEte, basHiver)

    private fun filtrer(filtres: Filtres) = tous.filter { filtres.accepte(it) }

    @Test
    fun sansFiltreToutEstAffiche() = assertEquals(tous, filtrer(Filtres()))

    // Les filtres s'ajoutent : le vêtement doit être une veste ET se porter en hiver
    @Test
    fun vesteEtHiver() =
        assertEquals(listOf(vesteHiver), filtrer(Filtres(Categorie.VESTE, setOf(Saison.HIVER))))

    @Test
    fun deuxSaisons() =
        assertEquals(tous, filtrer(Filtres(saisons = setOf(Saison.ETE, Saison.HIVER))))

    @Test
    fun chaleurEtImpermeable() {
        assertEquals(listOf(vesteHiver, basHiver), filtrer(Filtres(chaleur = Chaleur.CHAUD)))
        assertEquals(listOf(vesteHiver), filtrer(Filtres(impermeable = true)))
    }
}
