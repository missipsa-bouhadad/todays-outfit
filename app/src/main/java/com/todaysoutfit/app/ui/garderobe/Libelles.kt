package com.todaysoutfit.app.ui.garderobe

import com.todaysoutfit.app.R
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison

// Donne l'identifiant du texte à afficher pour chaque valeur

val Categorie.libelle: Int
    get() = when (this) {
        Categorie.HAUT -> R.string.categorie_haut
        Categorie.BAS -> R.string.categorie_bas
        Categorie.ROBE -> R.string.categorie_robe
        Categorie.VESTE -> R.string.categorie_veste
        Categorie.MANTEAU -> R.string.categorie_manteau
        Categorie.CHAUSSURES -> R.string.categorie_chaussures
        Categorie.ACCESSOIRE -> R.string.categorie_accessoire
        Categorie.COUVRE_CHEF -> R.string.categorie_couvre_chef
        Categorie.AUTRE -> R.string.categorie_autre
    }

val Saison.libelle: Int
    get() = when (this) {
        Saison.PRINTEMPS -> R.string.saison_printemps
        Saison.ETE -> R.string.saison_ete
        Saison.AUTOMNE -> R.string.saison_automne
        Saison.HIVER -> R.string.saison_hiver
    }

val Chaleur.libelle: Int
    get() = when (this) {
        Chaleur.LEGER -> R.string.chaleur_leger
        Chaleur.MOYEN -> R.string.chaleur_moyen
        Chaleur.CHAUD -> R.string.chaleur_chaud
    }
