package com.todaysoutfit.app.ui.garderobe

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RechercheTest {
    private val bonnet = Vetement(
        photo = "",
        categorie = Categorie.COUVRE_CHEF,
        saisons = listOf(Saison.HIVER),
        nom = "Bonnet d'Été",
        couleur = "Bleu foncé",
        chaleur = Chaleur.CHAUD,
    )

    @Test
    fun rechercheVideAccepteTout() {
        assertTrue(bonnet.correspondA(""))
        assertTrue(bonnet.correspondA("   "))
    }

    @Test
    fun chercheDansNomCouleurEtCategorie() {
        assertTrue(bonnet.correspondA("bonn"))
        assertTrue(bonnet.correspondA("FONCE"))
        assertTrue(bonnet.correspondA("couvre-chef"))
        assertTrue(bonnet.correspondA("bleu  été "))
    }

    @Test
    fun tousLesMotsDoiventCorrespondre() = assertFalse(bonnet.correspondA("bonnet rouge"))

    // Nom et couleur sont facultatifs
    @Test
    fun sansNomNiCouleur() {
        val vetement = bonnet.copy(nom = null, couleur = null)
        assertTrue(vetement.correspondA("chef"))
        assertFalse(vetement.correspondA("null"))
    }
}
