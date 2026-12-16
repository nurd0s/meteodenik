package cz.utb.meteodenik.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MestaRepository
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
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

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val mestaRepo: MestaRepository,
    private val meteo: MeteoRepository,
) : ViewModel() {

    private val _jeChyba = MutableStateFlow(false)
    private val _nacitani = MutableStateFlow<StavNacitani>(StavNacitani.Nacita)

    // města i počasí přicházejí z databáze, ve stavu zůstává jen to, co z ní nejde přečíst
    val uiState: StateFlow<MestaUiState> =
        combine(mestaRepo.mesta, meteo.vsechna(), _jeChyba, _nacitani) { mesta, pocasi, jeChyba, nacitani ->
            MestaUiState(mesta = mesta, jeChyba = jeChyba, pocasi = pocasi, nacitani = nacitani)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MestaUiState(),
        )

    init {
        nacistPocasi()
    }

    /** Obnoví počasí ze sítě. Uložená data zůstávají vidět i při chybě. */
    fun nacistPocasi() {
        viewModelScope.launch {
            _nacitani.value = StavNacitani.Nacita
            var prvniChyba: DuvodSelhani? = null

            val mesta = mestaRepo.mesta.first().filter { it.sirka != null && it.delka != null }
            for (mesto in mesta) {
                val duvod = meteo.obnov(mesto)
                if (duvod != null && prvniChyba == null) prvniChyba = duvod
            }

            _nacitani.value = prvniChyba?.let { StavNacitani.Chyba(it) } ?: StavNacitani.Hotovo
        }
    }

    /** Vrací true, když se město přidává (obrazovka podle toho smaže pole). */
    fun pridatMesto(nazev: String): Boolean {
        val cisty = nazev.trim()
        if (cisty.isBlank()) return false

        val uzExistuje = uiState.value.mesta.any { it.nazev.equals(cisty, ignoreCase = true) }
        _jeChyba.value = uzExistuje
        if (uzExistuje) return false

        viewModelScope.launch { mestaRepo.pridej(cisty) }
        return true
    }

    fun smazatMesto(id: Int) {
        viewModelScope.launch { mestaRepo.smaz(id) }
    }

    fun zrusitChybu() {
        _jeChyba.update { false }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Cyklus", "MestaViewModel onCleared")
    }
}