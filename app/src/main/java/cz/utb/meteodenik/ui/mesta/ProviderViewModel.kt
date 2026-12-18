package cz.utb.meteodenik.ui.mesta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaProviderKlient
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ProviderViewModel @Inject constructor(
    private val klient: MestaProviderKlient,
) : ViewModel() {

    private val _vysledek = MutableStateFlow("")
    val vysledek: StateFlow<String> = _vysledek.asStateFlow()

    fun vsechnaMesta() = spust { klient.vsechnaMesta() }
    fun mesto2() = spust { klient.mestoCislo2() }
    fun neznama() = spust { klient.neznamaCesta() }

    private fun spust(dotaz: suspend () -> String) {
        viewModelScope.launch { _vysledek.value = dotaz() }
    }
}