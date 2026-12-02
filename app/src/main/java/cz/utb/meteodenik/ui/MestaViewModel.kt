package cz.utb.meteodenik.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.model.Mesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** Celý stav obrazovky v jednom neměnném objektu. */
data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val jeChyba: Boolean = false,
)

class MestaViewModel : ViewModel() {

    // chyba duplikátu je stav obrazovky, města jsou ve sdíleném zdroji
    private val _jeChyba = MutableStateFlow(false)

    val uiState: StateFlow<MestaUiState> =
        combine(MestaZdroj.mesta, _jeChyba) { mesta, jeChyba ->
            MestaUiState(mesta = mesta, jeChyba = jeChyba)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MestaUiState(mesta = MestaZdroj.mesta.value),
        )

    /** Vrací true, když se město opravdu přidalo (obrazovka podle toho smaže pole). */
    fun pridatMesto(nazev: String): Boolean {
        if (nazev.isBlank()) return false // prázdný vstup ignorujeme
        val pridano = MestaZdroj.pridej(nazev)
        _jeChyba.value = !pridano // false z pridej() u neprázdného názvu = duplikát
        return pridano
    }

    fun smazatMesto(id: Int) {
        MestaZdroj.smaz(id)
    }

    fun zrusitChybu() {
        _jeChyba.update { false }
    }

    // log pro test rotace: při otočení displeje se NESMÍ objevit
    override fun onCleared() {
        super.onCleared()
        Log.d("Cyklus", "MestaViewModel onCleared")
    }
}