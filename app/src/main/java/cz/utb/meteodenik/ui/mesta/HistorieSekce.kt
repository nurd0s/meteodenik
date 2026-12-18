package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

@Composable
fun HistorieSekce(
    nazevMesta: String,
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel(),
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.padding(vertical = 8.dp)) {
        Button(
            onClick = { viewModel.nactiHistorii(nazevMesta) },
            enabled = !stav.nacita,
        ) {
            Text(stringResource(R.string.historie_nacist))
        }
        when {
            stav.nacita -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.historie_nacita))
            }
            stav.chyba -> Text(
                text = stringResource(R.string.historie_chyba),
                color = MaterialTheme.colorScheme.error,
            )
            stav.hodnoty.isNotEmpty() -> Text(
                stringResource(
                    R.string.historie_hodnoty,
                    stav.hodnoty.joinToString { "%.1f".format(it) },
                )
            )
        }
    }
}