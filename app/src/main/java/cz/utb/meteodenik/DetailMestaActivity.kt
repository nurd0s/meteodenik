package cz.utb.meteodenik

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import androidx.compose.ui.res.stringResource

class DetailMestaActivity : ComponentActivity() {

    companion object {
        const val EXTRA_MESTO = "cz.utb.meteodenik.extra.MESTO"
        const val EXTRA_TEPLOTA = "cz.utb.meteodenik.extra.TEPLOTA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Cyklus", "DetailMestaActivity onCreate")

        val mesto = intent.getStringExtra(EXTRA_MESTO)
            ?: getString(R.string.mesto_nezname)

        val teplota = intent.getDoubleExtra(
            EXTRA_TEPLOTA,
            Double.NaN
        )

        setContent {
            MeteoDenikTheme {
                DetailObrazovka(mesto, teplota)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("Cyklus", "DetailMestaActivity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Cyklus", "DetailMestaActivity onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("Cyklus", "DetailMestaActivity onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Cyklus", "DetailMestaActivity onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("Cyklus", "DetailMestaActivity onDestroy")
    }
}

@Composable
fun DetailObrazovka(mesto: String, teplota: Double) {
    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = if (teplota.isNaN()) {
                    "$mesto — ${stringResource(R.string.teplota_nedostupna)}"
                } else {
                    stringResource(
                        R.string.detail_mesta_format,
                        mesto,
                        teplota
                    )
                }
            )

        }
    }
}
