package cz.utb.meteodenik.data

import android.util.Log
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher,
) {

    /** Main-safe: dá se volat z hlavního vlákna, těžká práce běží na IO vlákně. */
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> =
        withContext(ioDispatcher) {
            Log.d("Vlakno", "HistorieZdroj uvnitr withContext: ${Thread.currentThread().name}")
            Thread.sleep(2000) // simuluje blokující knihovnu, kterou nemůžeme změnit
            if (Random.nextInt(4) == 0) error("Historie se nepodařilo načíst")
            val zaklad = 10 + (nazevMesta.hashCode() and 0xF)
            List(7) { den -> zaklad + den * 0.7 }
        }
}