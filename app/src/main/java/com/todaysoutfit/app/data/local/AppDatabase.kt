package com.todaysoutfit.app.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// Plan de la base : ses tables, sa version et ses requêtes (la base est créée dans AppContainer.kt)
@Database(
    entities = [Vetement::class, TenueEnregistree::class, TenueEnregistreeVetement::class],
    version = 2,
    // Room compare les deux versions et ajoute ce qui manque, sans toucher aux vêtements déjà enregistrés
    autoMigrations = [AutoMigration(from = 1, to = 2)], // 2 : les tenues enregistrées
)
@TypeConverters(Convertisseurs::class)
// abstract : on déclare seulement, Room écrit le vrai code à la compilation
abstract class AppDatabase : RoomDatabase() {
    abstract fun vetementDao(): VetementDao
    abstract fun tenueDao(): TenueDao
}
