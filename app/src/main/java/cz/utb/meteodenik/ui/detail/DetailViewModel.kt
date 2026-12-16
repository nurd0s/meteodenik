package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MestaRepository
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.navigace.Detail
import cz.utb.meteodenik.ui.StavNacitani
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** mesto == null znamená, že město s tímto id neexistuje. */
data class DetailUiState(
    val mesto: Mesto? = null,
    val zaznam: MeteoZaznam? = null,
    val nacitani: StavNacitani = StavNacitani.Nacita,
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val mestaRepo: MestaRepository,
    private val meteo: MeteoRepository,
) : ViewModel() {

    // id z navigační trasy; SavedStateHandle ho přežije i zabití procesu
    private val mestoId: Int = savedStateHandle.toRoute<Detail>().mestoId

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        nacist()
    }

    fun nacist() {
        viewModelScope.launch {
            _uiState.update { it.copy(nacitani = StavNacitani.Nacita) }

            // město čteme z databáze (suspend), proto až tady v coroutine
            val mesto = _uiState.value.mesto ?: mestaRepo.podleId(mestoId)
            if (mesto == null) {
                _uiState.update { it.copy(mesto = null, nacitani = StavNacitani.Hotovo) }
                return@launch
            }
            _uiState.update { it.copy(mesto = mesto) }

            when (val vysledek = meteo.aktualni(mesto)) {
                is VysledekSite.Uspech ->
                    _uiState.update { it.copy(zaznam = vysledek.data, nacitani = StavNacitani.Hotovo) }
                is VysledekSite.Chyba ->
                    _uiState.update { it.copy(nacitani = StavNacitani.Chyba(vysledek.duvod)) }
            }
        }
    }
}