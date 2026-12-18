package cz.utb.meteodenik.data

import android.util.Log
import androidx.annotation.StringRes
import cz.utb.meteodenik.BuildConfig
import cz.utb.meteodenik.R
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Výsledek síťového volání: buď data, nebo pojmenovaný důvod selhání. */
sealed interface VysledekSite<out T> {
    data class Uspech<T>(val data: T) : VysledekSite<T>
    data class Chyba(val duvod: DuvodSelhani) : VysledekSite<Nothing>
}

/** Sedm různých důvodů, proč volání selhat. */
enum class DuvodSelhani {
    BEZ_PRIPOJENI,
    CASOVY_LIMIT,
    CHYBA_SITE,
    CHYBNY_POZADAVEK,
    PRILIS_MNOHO_POZADAVKU,
    CHYBA_SERVERU,
    NECEKANA_ODPOVED;

    /** when bez else: když přidáš nový důvod a zapomeneš text, kód se nepřeloží. */
    @StringRes
    fun textProUzivatele(): Int = when (this) {
        BEZ_PRIPOJENI -> R.string.chyba_bez_pripojeni
        CASOVY_LIMIT -> R.string.chyba_casovy_limit
        CHYBA_SITE -> R.string.chyba_site
        CHYBNY_POZADAVEK -> R.string.chyba_pozadavek
        PRILIS_MNOHO_POZADAVKU -> R.string.chyba_moc_pozadavku
        CHYBA_SERVERU -> R.string.chyba_server
        NECEKANA_ODPOVED -> R.string.chyba_odpoved
    }
}

/**
 * Zabalí síťové volání: výjimky se změní na VysledekSite.Chyba.
 * Pořadí catch je důležité: CancellationException první, obecná IOException poslední.
 */
suspend fun <T> bezpecneVolani(volani: suspend () -> T): VysledekSite<T> =
    try {
        VysledekSite.Uspech(volani())
    } catch (e: CancellationException) {
        throw e // korutina se ruší, to se nesmí spolknout
    } catch (e: HttpException) {
        val duvod = when (e.code()) {
            429 -> DuvodSelhani.PRILIS_MNOHO_POZADAVKU
            in 400..499 -> DuvodSelhani.CHYBNY_POZADAVEK
            else -> DuvodSelhani.CHYBA_SERVERU
        }
        selhani(duvod, e)
    } catch (e: SerializationException) {
        selhani(DuvodSelhani.NECEKANA_ODPOVED, e)
    } catch (e: UnknownHostException) {
        selhani(DuvodSelhani.BEZ_PRIPOJENI, e)
    } catch (e: SocketTimeoutException) {
        selhani(DuvodSelhani.CASOVY_LIMIT, e)
    } catch (e: IOException) {
        selhani(DuvodSelhani.CHYBA_SITE, e)
    }

// řádek v Logcatu (tag "Sit") je důkaz pro cvičení 11.2
// audit 13.1 (bod 8): zprávy výjimek (adresy serverů apod.) se logují jen v debug sestavení
private fun selhani(duvod: DuvodSelhani, e: Exception): VysledekSite.Chyba {
    if (BuildConfig.DEBUG) {
        Log.w("Sit", "Volání selhalo: $duvod (${e::class.simpleName}: ${e.message})")
    }
    return VysledekSite.Chyba(duvod)
}