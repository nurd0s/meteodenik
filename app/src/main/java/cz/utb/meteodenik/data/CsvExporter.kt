package cz.utb.meteodenik.data

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class CsvExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("io") private val ioDispatcher: CoroutineDispatcher,
    private val mestaRepo: MestaRepository,
    private val meteo: MeteoRepository,
) {

    /** Zapíše CSV do privátní cache a vrátí content:// adresu pro sdílení. */
    suspend fun exportuj(): Uri {
        val mesta = mestaRepo.mesta.first()
        val pocasi = meteo.vsechna().first()

        return withContext(ioDispatcher) {
            Log.d("Export", "zapis CSV na vlakne: ${Thread.currentThread().name}")
            val adresar = File(context.cacheDir, "export").apply { mkdirs() }
            val soubor = File(adresar, "meteodenik.csv")

            soubor.bufferedWriter(Charsets.UTF_8).use { out ->
                out.write("id;mesto;teplota\n")
                for (mesto in mesta) {
                    val teplota = pocasi[mesto.id]?.teplotaC
                        ?.let { String.format(Locale.ROOT, "%.1f", it) }
                        ?: ""
                    out.write("${mesto.id};${mesto.nazev.csvPole()};$teplota\n")
                }
            }

            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", soubor)
        }
    }
}

/** Název s ; nebo uvozovkou se v CSV musí dát do uvozovek. */
private fun String.csvPole(): String =
    if (any { it == ';' || it == '"' || it == '\n' }) "\"" + replace("\"", "\"\"") + "\"" else this