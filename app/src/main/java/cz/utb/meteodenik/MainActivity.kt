package cz.utb.meteodenik

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import cz.utb.meteodenik.navigace.MeteoDenikNavHost
import cz.utb.meteodenik.ui.MestaViewModel
import cz.utb.meteodenik.ui.StavNacitani
import cz.utb.meteodenik.ui.mesta.HistorieSekce
import cz.utb.meteodenik.ui.mesta.PlanovacSekce
import cz.utb.meteodenik.ui.mesta.ProviderSekce
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Cyklus", "MainActivity onCreate (savedInstanceState null = ${savedInstanceState == null})")

        enableEdgeToEdge()
        setContent {
            MeteoDenikTheme {
                MeteoDenikNavHost()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("Cyklus", "MainActivity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Cyklus", "MainActivity onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("Cyklus", "MainActivity onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Cyklus", "MainActivity onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("Cyklus", "MainActivity onDestroy (isFinishing = $isFinishing)")
    }
}

// ---------------------------------------------------------------------------
// Stavová obálka: bere stav z ViewModelu a posílá mu události
// ---------------------------------------------------------------------------
@Composable
fun SeznamMestObrazovka(
    onOtevritDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    // Rozepsaný text je čistě stav UI (ne data aplikace), proto zůstává tady v rememberSaveable.
    var novyNazev by rememberSaveable { mutableStateOf("") }

    SeznamMestObsah(
        mesta = stav.mesta,
        pocasi = stav.pocasi,
        nacitani = stav.nacitani,
        novyNazev = novyNazev,
        jeChyba = stav.jeChyba,
        onNovyNazevChange = {
            novyNazev = it
            viewModel.zrusitChybu()
        },
        onPridatMesto = {
            // pole vymažeme jen tehdy, když se město opravdu přidalo
            if (viewModel.pridatMesto(novyNazev)) novyNazev = ""
        },
        onSmazatMesto = viewModel::smazatMesto,
        onOtevritDetail = onOtevritDetail,
        onZkusitZnovu = viewModel::nacistPocasi,
        dolniObsah = {
            Column {
                HistorieSekce(nazevMesta = "Zlín")
                PlanovacSekce()
                ProviderSekce()
                PolohaKarta()
            }
        },
        modifier = modifier
    )
}

// ---------------------------------------------------------------------------
// Bezstavové komponenty
// ---------------------------------------------------------------------------
@Composable
fun SeznamMestObsah(
    mesta: List<Mesto>,
    pocasi: Map<Int, MeteoZaznam>,
    nacitani: StavNacitani,
    novyNazev: String,
    jeChyba: Boolean,
    onNovyNazevChange: (String) -> Unit,
    onPridatMesto: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    onOtevritDetail: (Int) -> Unit,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier,
    dolniObsah: @Composable () -> Unit = {}
) {
    Column(modifier = modifier) {
        PridatMestoRadek(
            nazev = novyNazev,
            jeChyba = jeChyba,
            onNazevChange = onNovyNazevChange,
            onPridat = onPridatMesto,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        StavNacitaniPanel(
            nacitani = nacitani,
            onZkusitZnovu = onZkusitZnovu
        )

        Text(
            text = pluralStringResource(
                R.plurals.pocet_zaznamu,
                mesta.size,
                mesta.size
            ),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(items = mesta, key = { it.id }) { mesto ->
                MestoRadek(
                    mesto = mesto,
                    zaznam = pocasi[mesto.id],
                    onOtevrit = { onOtevritDetail(mesto.id) },
                    onSmazat = { onSmazatMesto(mesto.id) }
                )
            }
            item { dolniObsah() }
        }
    }
}

/** Tři stavy: indikátor načítání, nic (hotovo), chyba s tlačítkem. Seznam pod ním zůstává. */
@Composable
fun StavNacitaniPanel(
    nacitani: StavNacitani,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (nacitani) {
        StavNacitani.Nacita -> Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text(
                text = stringResource(R.string.nacitam_pocasi),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        StavNacitani.Hotovo -> Unit

        is StavNacitani.Chyba -> Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(nacitani.duvod.textProUzivatele()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onZkusitZnovu) {
                Text(stringResource(R.string.zkusit_znovu))
            }
        }
    }
}

@Composable
fun MestoRadek(
    mesto: Mesto,
    zaznam: MeteoZaznam?,
    onOtevrit: () -> Unit,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onOtevrit)
                .padding(16.dp)
        ) {
            Text(text = mesto.nazev)
            Text(
                text = if (zaznam != null) {
                    stringResource(
                        R.string.pocasi_radek,
                        zaznam.teplotaC,
                        stringResource(zaznam.stav.popisId)
                    )
                } else {
                    stringResource(R.string.pocasi_nenacteno)
                }
            )
        }
        TextButton(onClick = onSmazat) {
            Text(stringResource(R.string.mesto_smazat))
        }
    }
}

@Composable
fun PridatMestoRadek(
    nazev: String,
    jeChyba: Boolean,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = nazev,
            onValueChange = onNazevChange,
            label = { Text(stringResource(R.string.mesto_pole_label)) },
            singleLine = true,
            isError = jeChyba,
            supportingText = if (jeChyba) {
                { Text(stringResource(R.string.mesto_duplikat)) }
            } else {
                null
            },
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onPridat,
            enabled = nazev.isNotBlank(),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(stringResource(R.string.mesto_pridat))
        }
    }
}

// ---------------------------------------------------------------------------
// Náhledy
// ---------------------------------------------------------------------------
private val UKAZKOVE_POCASI = mapOf(
    1 to MeteoZaznam(0.5, 94, 13.7, "18:15", StavPocasi.SNIH),
    2 to MeteoZaznam(2.1, 88, 9.0, "18:15", StavPocasi.ZATAZENO),
    3 to MeteoZaznam(-1.3, 91, 5.4, "18:15", StavPocasi.MLHA),
)

@Composable
private fun UkazkaSeznam(
    mesta: List<Mesto> = UKAZKOVA_MESTA,
    pocasi: Map<Int, MeteoZaznam> = UKAZKOVE_POCASI,
    nacitani: StavNacitani = StavNacitani.Hotovo,
    novyNazev: String = "",
    jeChyba: Boolean = false
) {
    SeznamMestObsah(
        mesta = mesta,
        pocasi = pocasi,
        nacitani = nacitani,
        novyNazev = novyNazev,
        jeChyba = jeChyba,
        onNovyNazevChange = {},
        onPridatMesto = {},
        onSmazatMesto = {},
        onOtevritDetail = {},
        onZkusitZnovu = {}
    )
}

@Preview(name = "Světlý", showBackground = true)
@Composable
private fun SeznamMestSvetlyPreview() {
    MeteoDenikTheme(darkTheme = false) { UkazkaSeznam() }
}

@Preview(
    name = "Tmavý",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
@Composable
private fun SeznamMestTmavyPreview() {
    MeteoDenikTheme(darkTheme = true) { UkazkaSeznam() }
}

@Preview(name = "Načítání", showBackground = true)
@Composable
private fun SeznamMestNacitaniPreview() {
    MeteoDenikTheme(darkTheme = false) {
        UkazkaSeznam(pocasi = emptyMap(), nacitani = StavNacitani.Nacita)
    }
}

@Preview(name = "Chyba sítě (data zůstávají)", showBackground = true)
@Composable
private fun SeznamMestChybaSitePreview() {
    MeteoDenikTheme(darkTheme = false) {
        UkazkaSeznam(nacitani = StavNacitani.Chyba(DuvodSelhani.BEZ_PRIPOJENI))
    }
}

@Preview(name = "Prázdný seznam", showBackground = true)
@Composable
private fun SeznamMestPrazdnyPreview() {
    MeteoDenikTheme(darkTheme = false) {
        UkazkaSeznam(mesta = emptyList(), pocasi = emptyMap())
    }
}

@Preview(name = "Chyba duplikátu", showBackground = true)
@Composable
private fun SeznamMestChybaDuplikatuPreview() {
    MeteoDenikTheme(darkTheme = false) {
        UkazkaSeznam(novyNazev = "brno", jeChyba = true)
    }
}