package com.todaysoutfit.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// Plan de la base : ses tables, sa version et ses requêtes (la base est créée dans AppContainer.kt)
@Database(entities = [Vetement::class], version = 1)
@TypeConverters(Convertisseurs::class)
// abstract : on déclare seulement, Room écrit le vrai code à la compilation
abstract class AppDatabase : RoomDatabase() {
    abstract fun vetementDao(): VetementDao
}
