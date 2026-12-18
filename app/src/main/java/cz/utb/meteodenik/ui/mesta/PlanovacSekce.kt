package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.work.Planovac

@Composable
fun PlanovacSekce(modifier: Modifier = Modifier) {
    // Context bereme z UI, do ViewModelu se neukládá
    val context = LocalContext.current
    val ulohy by remember(context) { Planovac.stav(context) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val stavUlohy = ulohy.firstOrNull()?.state?.name ?: "-"

    Column(modifier = modifier.padding(vertical = 8.dp)) {
        Button(onClick = { Planovac.naplanujHistorii(context) }) {
            Text(stringResource(R.string.planovac_tlacitko))
        }
        Text(stringResource(R.string.planovac_stav, stavUlohy))
    }
}