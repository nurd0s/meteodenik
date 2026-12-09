package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto

/** ViewModely znají jen toto rozhraní, ne Retrofit. */
interface MeteoRepository {
    suspend fun aktualni(
        mesto: Mesto,
        vynutitObnoveni: Boolean = false
    ): VysledekSite<MeteoZaznam>
}

class MeteoRepositoryImpl(private val api: MeteoApi) : MeteoRepository {

    // paměť posledních úspěšných odpovědí podle id města
    private val cache = mutableMapOf<Int, MeteoZaznam>()

    override suspend fun aktualni(
        mesto: Mesto,
        vynutitObnoveni: Boolean
    ): VysledekSite<MeteoZaznam> {
        if (!vynutitObnoveni) {
            cache[mesto.id]?.let { return VysledekSite.Uspech(it) }
        }

        val sirka = mesto.sirka
        val delka = mesto.delka
        if (sirka == null || delka == null) {
            // město bez souřadnic (ručně přidané) se nedá dotázat
            return VysledekSite.Chyba(DuvodSelhani.CHYBNY_POZADAVEK)
        }

        val vysledek = bezpecneVolani { api.aktualniPocasi(sirka, delka).toDomain() }
        if (vysledek is VysledekSite.Uspech) {
            cache[mesto.id] = vysledek.data // do paměti jen úspěch, chyba se nikdy neukládá
        }
        return vysledek
    }
}

/** Dočasné místo, odkud ViewModely berou jednu sdílenou instanci. */
object Repozitare {
    val meteo: MeteoRepository by lazy { MeteoRepositoryImpl(Sit.meteoApi) }
}