package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

@Composable
fun ProviderSekce(
    modifier: Modifier = Modifier,
    viewModel: ProviderViewModel = hiltViewModel(),
) {
    val vysledek by viewModel.vysledek.collectAsStateWithLifecycle()
    val odsazeni = PaddingValues(horizontal = 10.dp, vertical = 6.dp)

    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = stringResource(R.string.provider_nadpis),
            style = MaterialTheme.typography.titleSmall
        )
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = viewModel::vsechnaMesta, contentPadding = odsazeni) {
                Text(stringResource(R.string.provider_vsechna))
            }
            OutlinedButton(onClick = viewModel::mesto2, contentPadding = odsazeni) {
                Text(stringResource(R.string.provider_mesto2))
            }
            OutlinedButton(onClick = viewModel::neznama, contentPadding = odsazeni) {
                Text(stringResource(R.string.provider_neznama))
            }
        }
        if (vysledek.isNotEmpty()) {
            Text(text = vysledek, modifier = Modifier.padding(top = 8.dp))
        }
    }
}