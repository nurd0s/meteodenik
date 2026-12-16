package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.db.MestoDao
import cz.utb.meteodenik.data.db.MestoEntita
import cz.utb.meteodenik.model.Mesto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface MestaRepository {
    val mesta: Flow<List<Mesto>>
    suspend fun pridej(nazev: String): Boolean
    suspend fun smaz(id: Int)
    suspend fun podleId(id: Int): Mesto?
}

class MestaRepositoryImpl(private val dao: MestoDao) : MestaRepository {
    override val mesta: Flow<List<Mesto>> =
        dao.sledujVse().map { seznam -> seznam.map { it.naMesto() } }

    override suspend fun pridej(nazev: String): Boolean {
        val cisty = nazev.trim()
        if (cisty.isBlank()) return false
        return dao.vloz(MestoEntita(nazev = cisty)) != -1L
    }

    override suspend fun smaz(id: Int) = dao.smaz(id)

    override suspend fun podleId(id: Int): Mesto? = dao.podleId(id)?.naMesto()
}

private fun MestoEntita.naMesto() =
    Mesto(id = id, nazev = nazev, teplota = 0.0, sirka = sirka, delka = delka)