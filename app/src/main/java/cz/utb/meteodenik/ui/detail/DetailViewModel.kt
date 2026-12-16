package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MestaRepository
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.navigace.Detail
import cz.utb.meteodenik.ui.StavNacitani
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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

    private val _mesto = MutableStateFlow<Mesto?>(null)
    private val _nacitani = MutableStateFlow<StavNacitani>(StavNacitani.Nacita)

    // počasí jen čteme z databáze: otevření detailu nevytváří žádný síťový požadavek
    val uiState: StateFlow<DetailUiState> =
        combine(_mesto, meteo.pocasiMesta(mestoId), _nacitani) { mesto, zaznam, nacitani ->
            DetailUiState(mesto = mesto, zaznam = zaznam, nacitani = nacitani)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState(),
        )

    init {
        viewModelScope.launch {
            _mesto.value = mestaRepo.podleId(mestoId)
            _nacitani.value = StavNacitani.Hotovo
        }
    }

    /** Tlačítko "Zkusit znovu": jediné místo, kde detail sahá na síť. */
    fun nacist() {
        val mesto = _mesto.value ?: return
        viewModelScope.launch {
            _nacitani.value = StavNacitani.Nacita
            val duvod = meteo.obnov(mesto)
            _nacitani.value = duvod?.let { StavNacitani.Chyba(it) } ?: StavNacitani.Hotovo
        }
    }
}