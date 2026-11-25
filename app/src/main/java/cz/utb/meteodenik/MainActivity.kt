package cz.utb.meteodenik

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import androidx.compose.material3.TextButton
import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Cyklus", "MainActivity onCreate (savedInstanceState null = ${savedInstanceState == null})")

        enableEdgeToEdge()
        setContent {
            MeteoDenikTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SeznamMestObrazovka(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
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
// JEDINÁ stavová funkce: remember / mutableStateOf smí být jen tady
// ---------------------------------------------------------------------------
@Composable
fun SeznamMestObrazovka(modifier: Modifier = Modifier) {
    var mesta by remember { mutableStateOf(UKAZKOVA_MESTA) }
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var jeChyba by rememberSaveable { mutableStateOf(false) }

    SeznamMestObsah(
        mesta = mesta,
        novyNazev = novyNazev,
        jeChyba = jeChyba,
        onNovyNazevChange = {
            novyNazev = it
            jeChyba = false // chyba zmizí, jakmile uživatel text upraví
        },
        onPridatMesto = {
            val nazev = novyNazev.trim()
            val jeDuplikat = mesta.any { it.nazev.trim().equals(nazev, ignoreCase = true) }
            if (nazev.isNotEmpty()) {
                if (jeDuplikat) {
                    jeChyba = true
                } else {
                    val noveId = (mesta.maxOfOrNull { it.id } ?: 0) + 1
                    // teplota 0.0 je dočasná, protože Mesto vyžaduje číslo
                    mesta = mesta + Mesto(id = noveId, nazev = nazev, teplota = 0.0)
                    novyNazev = ""
                }
            }
        },
        // nový seznam přes filterNot, starý se nikdy nemění
        onSmazatMesto = { id -> mesta = mesta.filterNot { it.id == id } },
        dolniObsah = { PolohaKarta() },
        modifier = modifier
    )
}

// ---------------------------------------------------------------------------
// Bezstavové komponenty
// ---------------------------------------------------------------------------
@Composable
fun SeznamMestObsah(
    mesta: List<Mesto>,
    novyNazev: String,
    jeChyba: Boolean,
    onNovyNazevChange: (String) -> Unit,
    onPridatMesto: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    dolniObsah: @Composable () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(modifier = modifier) {
        PridatMestoRadek(
            nazev = novyNazev,
            jeChyba = jeChyba,
            onNazevChange = onNovyNazevChange,
            onPridat = onPridatMesto,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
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
                    onOtevrit = {
                        val intent = Intent(context, DetailMestaActivity::class.java).apply {
                            putExtra(DetailMestaActivity.EXTRA_MESTO, mesto.nazev)
                            putExtra(DetailMestaActivity.EXTRA_TEPLOTA, mesto.teplota)
                        }
                        context.startActivity(intent)
                    },
                    onSmazat = { onSmazatMesto(mesto.id) }
                )
            }
            item { dolniObsah() }
        }
    }
}

@Composable
fun MestoRadek(
    mesto: Mesto,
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
            Text(text = stringResource(R.string.teplota_format, mesto.teplota))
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
// Náhledy: světlý, tmavý, prázdný seznam, chyba duplikátu
// ---------------------------------------------------------------------------
@Preview(name = "Světlý", showBackground = true)
@Composable
private fun SeznamMestSvetlyPreview() {
    MeteoDenikTheme(darkTheme = false) {
        SeznamMestObsah(UKAZKOVA_MESTA, "", false, {}, {}, {})
    }
}

@Preview(
    name = "Tmavý",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
@Composable
private fun SeznamMestTmavyPreview() {
    MeteoDenikTheme(darkTheme = true) {
        SeznamMestObsah(UKAZKOVA_MESTA, "", false, {}, {}, {})
    }
}

@Preview(name = "Prázdný seznam", showBackground = true)
@Composable
private fun SeznamMestPrazdnyPreview() {
    MeteoDenikTheme(darkTheme = false) {
        SeznamMestObsah(emptyList(), "", false, {}, {}, {})
    }
}

@Preview(name = "Chyba duplikátu", showBackground = true)
@Composable
private fun SeznamMestChybaPreview() {
    MeteoDenikTheme(darkTheme = false) {
        SeznamMestObsah(UKAZKOVA_MESTA, "brno", true, {}, {}, {})
    }
}