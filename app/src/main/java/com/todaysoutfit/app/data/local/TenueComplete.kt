package com.todaysoutfit.app.data.local

import androidx.room.Embedded
import androidx.room.Relation

// Une tenue avec ses vêtements : Room fait lui-même le lien entre les tables
data class TenueComplete(
    @Embedded val tenue: TenueEnregistree,
    @Relation(entity = TenueEnregistreeVetement::class, parentColumn = "id", entityColumn = "tenueId")
    val vetements: List<VetementPlace>, // sans ordre précis : à trier avec place.ordre
)

// Un vêtement et sa place dans la tenue
data class VetementPlace(
    @Embedded val place: TenueEnregistreeVetement,
    @Relation(parentColumn = "vetementId", entityColumn = "id")
    val vetement: Vetement,
)
