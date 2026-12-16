package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.db.PocasiDao
import cz.utb.meteodenik.data.db.PocasiEntita
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** ViewModely znají jen toto rozhraní. Čtení a obnova jsou oddělené. */
interface MeteoRepository {
    /** Poslední uložené počasí všech měst, klíč = id města. Jediný zdroj pravdy je databáze. */
    fun vsechna(): Flow<Map<Int, MeteoZaznam>>

    /** Poslední uložené počasí jednoho města (null = zatím nic nestaženo). */
    fun pocasiMesta(mestoId: Int): Flow<MeteoZaznam?>

    /** Stáhne nová data a při úspěchu je uloží do databáze. Vrací jen důvod selhání (null = úspěch). */
    suspend fun obnov(mesto: Mesto): DuvodSelhani?
}

class MeteoRepositoryImpl(
    private val api: MeteoApi,
    private val dao: PocasiDao,
) : MeteoRepository {

    override fun vsechna(): Flow<Map<Int, MeteoZaznam>> =
        dao.sledujVse().map { seznam -> seznam.associate { it.mestoId to it.naZaznam() } }

    override fun pocasiMesta(mestoId: Int): Flow<MeteoZaznam?> =
        dao.sleduj(mestoId).map { it?.naZaznam() }

    override suspend fun obnov(mesto: Mesto): DuvodSelhani? {
        val sirka = mesto.sirka
        val delka = mesto.delka
        if (sirka == null || delka == null) {
            // město bez souřadnic (ručně přidané) se nedá dotázat
            return DuvodSelhani.CHYBNY_POZADAVEK
        }

        return when (val vysledek = bezpecneVolani { api.aktualniPocasi(sirka, delka).toDomain() }) {
            is VysledekSite.Uspech -> {
                dao.uloz(vysledek.data.naEntitu(mesto.id)) // do databáze jen úspěch
                null
            }
            is VysledekSite.Chyba -> vysledek.duvod // chyba se neukládá, stará data zůstávají
        }
    }
}

private fun PocasiEntita.naZaznam() = MeteoZaznam(
    teplotaC = teplotaC,
    vlhkostProcent = vlhkostProcent,
    vitrKmH = vitrKmH,
    casMereni = casMereni,
    stav = runCatching { StavPocasi.valueOf(stav) }.getOrDefault(StavPocasi.NEZNAME),
)

private fun MeteoZaznam.naEntitu(mestoId: Int) = PocasiEntita(
    mestoId = mestoId,
    teplotaC = teplotaC,
    vlhkostProcent = vlhkostProcent,
    vitrKmH = vitrKmH,
    casMereni = casMereni,
    stav = stav.name,
)