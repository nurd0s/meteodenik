package cz.utb.meteodenik.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Tři stavy načítání: indikátor, hotovo, chyba (s důvodem). */
sealed interface StavNacitani {
    data object Nacita : StavNacitani
    data object Hotovo : StavNacitani
    data class Chyba(val duvod: DuvodSelhani) : StavNacitani
}

/** Celý stav obrazovky v jednom neměnném objektu. */
data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val jeChyba: Boolean = false, // duplicitní název města v poli
    val pocasi: Map<Int, MeteoZaznam> = emptyMap(), // klíč = id města
    val nacitani: StavNacitani = StavNacitani.Nacita,
)

class MestaViewModel(
    private val meteo: MeteoRepository = Repozitare.meteo
) : ViewModel() {

    private val _jeChyba = MutableStateFlow(false)
    private val _pocasi = MutableStateFlow<Map<Int, MeteoZaznam>>(emptyMap())
    private val _nacitani = MutableStateFlow<StavNacitani>(StavNacitani.Nacita)

    val uiState: StateFlow<MestaUiState> =
        combine(MestaZdroj.mesta, _jeChyba, _pocasi, _nacitani) { mesta, jeChyba, pocasi, nacitani ->
            MestaUiState(mesta = mesta, jeChyba = jeChyba, pocasi = pocasi, nacitani = nacitani)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MestaUiState(mesta = MestaZdroj.mesta.value),
        )

    init {
        nacistPocasi()
    }

    /** Stáhne počasí. Co už je v paměti repozitáře, se znovu nestahuje. */
    fun nacistPocasi() {
        viewModelScope.launch {
            _nacitani.value = StavNacitani.Nacita
            var prvniChyba: DuvodSelhani? = null

            // jen města se souřadnicemi se dají dotázat
            val mesta = MestaZdroj.mesta.value.filter { it.sirka != null && it.delka != null }
            for (mesto in mesta) {
                when (val vysledek = meteo.aktualni(mesto)) {
                    is VysledekSite.Uspech ->
                        _pocasi.update { it + (mesto.id to vysledek.data) }
                    is VysledekSite.Chyba ->
                        if (prvniChyba == null) prvniChyba = vysledek.duvod
                }
            }

            // data zůstávají v _pocasi, mění se jen stav načítání
            _nacitani.value = prvniChyba?.let { StavNacitani.Chyba(it) } ?: StavNacitani.Hotovo
        }
    }

    /** Vrací true, když se město opravdu přidalo (obrazovka podle toho smaže pole). */
    fun pridatMesto(nazev: String): Boolean {
        if (nazev.isBlank()) return false
        val pridano = MestaZdroj.pridej(nazev)
        _jeChyba.value = !pridano
        return pridano
    }

    fun smazatMesto(id: Int) {
        MestaZdroj.smaz(id)
    }

    fun zrusitChybu() {
        _jeChyba.update { false }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Cyklus", "MestaViewModel onCleared")
    }
}