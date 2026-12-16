package cz.utb.meteodenik.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MestoEntita::class], version = 1, exportSchema = true)
abstract class MeteoDatabaze : RoomDatabase() {
    abstract fun mestoDao(): MestoDao
}