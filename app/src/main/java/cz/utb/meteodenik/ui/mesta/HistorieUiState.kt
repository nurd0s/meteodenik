package cz.utb.meteodenik.ui.mesta

data class HistorieUiState(
    val nacita: Boolean = false,
    val hodnoty: List<Double> = emptyList(),
    val chyba: Boolean = false,
)