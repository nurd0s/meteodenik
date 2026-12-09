package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.navigace.Detail
import cz.utb.meteodenik.ui.StavNacitani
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

class DetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    // id z navigační trasy; SavedStateHandle ho přežije i zabití procesu
    private val mestoId: Int = savedStateHandle.toRoute<Detail>().mestoId

    // sdílený repozitář: data z seznamu jsou už v jeho paměti, takže nevznikne nový požadavek
    private val meteo: MeteoRepository = Repozitare.meteo

    private val _uiState = MutableStateFlow(
        DetailUiState(mesto = MestaZdroj.podleId(mestoId))
    )
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        nacist()
    }

    fun nacist() {
        val mesto = _uiState.value.mesto
        if (mesto == null) {
            _uiState.update { it.copy(nacitani = StavNacitani.Hotovo) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(nacitani = StavNacitani.Nacita) }
            when (val vysledek = meteo.aktualni(mesto)) {
                is VysledekSite.Uspech ->
                    _uiState.update { it.copy(zaznam = vysledek.data, nacitani = StavNacitani.Hotovo) }
                is VysledekSite.Chyba ->
                    _uiState.update { it.copy(nacitani = StavNacitani.Chyba(vysledek.duvod)) }
            }
        }
    }
}