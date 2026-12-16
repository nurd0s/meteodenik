package cz.utb.meteodenik.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [MestoEntita::class, PocasiEntita::class],
    version = 2,
    exportSchema = true,
)
abstract class MeteoDatabaze : RoomDatabase() {
    abstract fun mestoDao(): MestoDao
    abstract fun pocasiDao(): PocasiDao
}