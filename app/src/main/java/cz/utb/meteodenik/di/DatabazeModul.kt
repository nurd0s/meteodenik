package cz.utb.meteodenik.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import cz.utb.meteodenik.data.db.MestoDao
import cz.utb.meteodenik.data.db.MeteoDatabaze
import cz.utb.meteodenik.data.db.PocasiDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Verze 1 -> 2: přibyla tabulka s počasím. Města v tabulce mesta zůstávají. */
private val MIGRACE_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `pocasi` (" +
                    "`mesto_id` INTEGER NOT NULL, " +
                    "`teplota_c` REAL NOT NULL, " +
                    "`vlhkost_procent` INTEGER NOT NULL, " +
                    "`vitr_kmh` REAL NOT NULL, " +
                    "`cas_mereni` TEXT NOT NULL, " +
                    "`stav` TEXT NOT NULL, " +
                    "PRIMARY KEY(`mesto_id`))"
        )
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabazeModul {

    @Provides
    @Singleton
    fun databaze(@ApplicationContext context: Context): MeteoDatabaze =
        Room.databaseBuilder(context, MeteoDatabaze::class.java, "meteodenik.db")
            .addMigrations(MIGRACE_1_2)
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "INSERT INTO mesta (nazev, sirka, delka) VALUES " +
                                "('Zlín', 49.2242, 17.6627), " +
                                "('Brno', 49.1951, 16.6068), " +
                                "('Ostrava', 49.8209, 18.2625)"
                    )
                }
            })
            .build()

    @Provides
    fun mestoDao(db: MeteoDatabaze): MestoDao = db.mestoDao()

    @Provides
    fun pocasiDao(db: MeteoDatabaze): PocasiDao = db.pocasiDao()
}