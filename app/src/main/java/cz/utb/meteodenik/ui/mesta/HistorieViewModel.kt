package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorieUiState())
    val uiState: StateFlow<HistorieUiState> = _uiState.asStateFlow()

    fun nactiHistorii(nazevMesta: String) {
        if (_uiState.value.nacita) return // druhé kliknutí během načítání nic nedělá
        viewModelScope.launch {
            _uiState.update { it.copy(nacita = true, chyba = false) }
            Log.d("Vlakno", "ViewModel pred volanim: ${Thread.currentThread().name}")
            try {
                val hodnoty = zdroj.tydenniHistorie(nazevMesta)
                Log.d("Vlakno", "ViewModel po volani: ${Thread.currentThread().name}")
                _uiState.update { it.copy(hodnoty = hodnoty) }
            } catch (e: CancellationException) {
                throw e // zrušení se nikdy nepolyká
            } catch (e: Exception) {
                _uiState.update { it.copy(chyba = true) }
            } finally {
                _uiState.update { it.copy(nacita = false) } // v úspěchu i v chybě
            }
        }
    }
}