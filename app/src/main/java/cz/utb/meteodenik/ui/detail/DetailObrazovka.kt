package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.StavNacitaniPanel
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.StavNacitani
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import androidx.hilt.navigation.compose.hiltViewModel

// Stavová obálka: bere stav z ViewModelu. Žádný navController, jen lambda onZpet.
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(
        stav = stav,
        onZkusitZnovu = viewModel::nacist,
        onZpet = onZpet,
        modifier = modifier
    )
}

// Bezstavový obsah: dá se zobrazit v náhledu.
@Composable
fun DetailObsah(
    stav: DetailUiState,
    onZkusitZnovu: () -> Unit,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val mesto = stav.mesto
            if (mesto == null) {
                Text(stringResource(R.string.mesto_nezname))
            } else {
                Text(text = mesto.nazev, style = MaterialTheme.typography.headlineMedium)

                StavNacitaniPanel(
                    nacitani = stav.nacitani,
                    onZkusitZnovu = onZkusitZnovu
                )

                stav.zaznam?.let { zaznam ->
                    Text(
                        text = stringResource(
                            R.string.pocasi_radek,
                            zaznam.teplotaC,
                            stringResource(zaznam.stav.popisId)
                        ),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(stringResource(R.string.detail_vlhkost, zaznam.vlhkostProcent))
                    Text(stringResource(R.string.detail_vitr, zaznam.vitrKmH))
                    Text(stringResource(R.string.detail_cas, zaznam.casMereni))
                }
            }

            Button(onClick = onZpet) {
                Text(stringResource(R.string.detail_zpet))
            }
        }
    }
}

private val UKAZKOVE_MESTO = Mesto(1, "Zlín", 0.0, sirka = 49.2242, delka = 17.6627)
private val UKAZKOVY_ZAZNAM = MeteoZaznam(0.5, 94, 13.7, "18:15", StavPocasi.SNIH)

@Preview(name = "Hotovo", showBackground = true)
@Composable
private fun DetailHotovoPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(UKAZKOVE_MESTO, UKAZKOVY_ZAZNAM, StavNacitani.Hotovo),
            onZkusitZnovu = {},
            onZpet = {}
        )
    }
}

@Preview(name = "Načítání", showBackground = true)
@Composable
private fun DetailNacitaniPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(UKAZKOVE_MESTO, null, StavNacitani.Nacita),
            onZkusitZnovu = {},
            onZpet = {}
        )
    }
}

@Preview(name = "Chyba", showBackground = true)
@Composable
private fun DetailChybaPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                UKAZKOVE_MESTO, null, StavNacitani.Chyba(DuvodSelhani.CASOVY_LIMIT)
            ),
            onZkusitZnovu = {},
            onZpet = {}
        )
    }
}

@Preview(name = "Město neexistuje", showBackground = true)
@Composable
private fun DetailNeexistujePreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(mesto = null, nacitani = StavNacitani.Hotovo),
            onZkusitZnovu = {},
            onZpet = {}
        )
    }
}