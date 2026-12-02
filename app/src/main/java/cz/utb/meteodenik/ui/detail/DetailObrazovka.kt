package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

// Stavová obálka: bere stav z ViewModelu. Žádný navController, jen lambda onZpet.
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(mesto = stav.mesto, onZpet = onZpet, modifier = modifier)
}

// Bezstavový obsah: dá se zobrazit v náhledu.
@Composable
fun DetailObsah(
    mesto: Mesto?,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (mesto == null) {
                    stringResource(R.string.mesto_nezname)
                } else {
                    stringResource(R.string.detail_mesta_format, mesto.nazev, mesto.teplota)
                }
            )
            Button(onClick = onZpet) {
                Text(stringResource(R.string.detail_zpet))
            }
        }
    }
}

@Preview(name = "Město existuje", showBackground = true)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(mesto = Mesto(1, "Zlín", 21.4), onZpet = {})
    }
}

@Preview(name = "Město neexistuje", showBackground = true)
@Composable
private fun DetailObsahChybiPreview() {
    MeteoDenikTheme {
        DetailObsah(mesto = null, onZpet = {})
    }
}