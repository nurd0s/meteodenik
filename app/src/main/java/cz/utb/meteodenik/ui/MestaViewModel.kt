package cz.utb.meteodenik.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Celý stav obrazovky v jednom neměnném objektu. */
data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val jeChyba: Boolean = false,
)

class MestaViewModel : ViewModel() {

    // zapisovat smí jen ViewModel; ven jde jen read-only verze
    private val _uiState = MutableStateFlow(MestaUiState(mesta = UKAZKOVA_MESTA))
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    /** Vrací true, když se město opravdu přidalo (obrazovka podle toho smaže pole). */
    fun pridatMesto(nazev: String): Boolean {
        val cisty = nazev.trim()
        if (cisty.isEmpty()) return false // prázdný vstup ignorujeme

        val aktualni = _uiState.value
        val jeDuplikat = aktualni.mesta.any { it.nazev.trim().equals(cisty, ignoreCase = true) }
        if (jeDuplikat) {
            _uiState.update { it.copy(jeChyba = true) }
            return false
        }

        val noveId = (aktualni.mesta.maxOfOrNull { it.id } ?: 0) + 1
        _uiState.update {
            it.copy(
                mesta = it.mesta + Mesto(id = noveId, nazev = cisty, teplota = 0.0),
                jeChyba = false,
            )
        }
        return true
    }

    fun smazatMesto(id: Int) {
        _uiState.update { stav ->
            stav.copy(mesta = stav.mesta.filterNot { it.id == id })
        }
    }

    fun zrusitChybu() {
        if (_uiState.value.jeChyba) {
            _uiState.update { it.copy(jeChyba = false) }
        }
    }

    // log pro test rotace: při otočení displeje se NESMÍ objevit
    override fun onCleared() {
        super.onCleared()
        Log.d("Cyklus", "MestaViewModel onCleared")
    }
}