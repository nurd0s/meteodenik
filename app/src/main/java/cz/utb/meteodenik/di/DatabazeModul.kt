package cz.utb.meteodenik.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import cz.utb.meteodenik.data.db.MestoDao
import cz.utb.meteodenik.data.db.MeteoDatabaze
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabazeModul {

    @Provides
    @Singleton
    fun databaze(@ApplicationContext context: Context): MeteoDatabaze =
        Room.databaseBuilder(context, MeteoDatabaze::class.java, "meteodenik.db")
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
}