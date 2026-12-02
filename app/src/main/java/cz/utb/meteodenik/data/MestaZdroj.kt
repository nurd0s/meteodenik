package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Dočasný sdílený zdroj dat (singleton). Později ho nahradí databáze.
 * Zapisovat smí jen tento objekt, ven jde jen read-only StateFlow.
 */
object MestaZdroj {

    private val _mesta = MutableStateFlow(UKAZKOVA_MESTA)
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    /** Vrací true, když se město přidalo; false u prázdného názvu nebo duplikátu. */
    fun pridej(nazev: String): Boolean {
        val cisty = nazev.trim()
        if (cisty.isEmpty()) return false

        val aktualni = _mesta.value
        val jeDuplikat = aktualni.any { it.nazev.trim().equals(cisty, ignoreCase = true) }
        if (jeDuplikat) return false

        val noveId = (aktualni.maxOfOrNull { it.id } ?: 0) + 1
        _mesta.value = aktualni + Mesto(id = noveId, nazev = cisty, teplota = 0.0)
        return true
    }

    fun smaz(id: Int) {
        _mesta.value = _mesta.value.filterNot { it.id == id }
    }

    /** Vrací null, když město s tímto id neexistuje. */
    fun podleId(id: Int): Mesto? = _mesta.value.firstOrNull { it.id == id }
}