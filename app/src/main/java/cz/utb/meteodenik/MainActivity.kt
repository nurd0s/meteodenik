package cz.utb.meteodenik

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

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

@Composable
fun SeznamMestObrazovka(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Column(modifier = modifier) {

        Text(
            text = pluralStringResource(
                R.plurals.pocet_zaznamu,
                UKAZKOVA_MESTA.size,
                UKAZKOVA_MESTA.size
            ),
            modifier = Modifier.padding(16.dp)
        )


        UKAZKOVA_MESTA.forEach { mesto ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val intent = Intent(
                            context,
                            DetailMestaActivity::class.java
                        ).apply {
                            putExtra(
                                DetailMestaActivity.EXTRA_MESTO,
                                mesto.nazev
                            )
                            putExtra(
                                DetailMestaActivity.EXTRA_TEPLOTA,
                                mesto.teplota
                            )
                        }
                        context.startActivity(intent)
                    }
                    .padding(16.dp)
            ) {
                Text(text = mesto.nazev)
                Text(
                    text = stringResource(
                        R.string.teplota_format,
                        mesto.teplota
                    )
                )
            }
        }
        PolohaKarta()
    }
}
