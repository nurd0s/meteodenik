package cz.utb.meteodenik

import android.util.Log
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Cyklus", "MainActivity onCreate (savedInstanceState null = ${savedInstanceState == null})")

        enableEdgeToEdge()
        setContent {
            MeteoDenikTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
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
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MeteoDenikTheme {
        Greeting("Android")
    }
}