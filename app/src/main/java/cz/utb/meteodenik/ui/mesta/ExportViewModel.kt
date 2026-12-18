package cz.utb.meteodenik.ui.mesta

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.CsvExporter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface ExportUdalost {
    data class Pripraven(val uri: Uri) : ExportUdalost
    data object Chyba : ExportUdalost
}

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val exporter: CsvExporter,
) : ViewModel() {

    // jednorázové události (otevřít sdílení) nejsou stav, proto Channel, ne StateFlow
    private val _udalosti = Channel<ExportUdalost>(Channel.BUFFERED)
    val udalosti = _udalosti.receiveAsFlow()

    fun exportovat() {
        viewModelScope.launch {
            try {
                _udalosti.send(ExportUdalost.Pripraven(exporter.exportuj()))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("Export", "Export selhal: ${e.message}")
                _udalosti.send(ExportUdalost.Chyba)
            }
        }
    }
}