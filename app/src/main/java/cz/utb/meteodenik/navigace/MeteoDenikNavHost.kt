package cz.utb.meteodenik.navigace

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.utb.meteodenik.SeznamMestObrazovka
import cz.utb.meteodenik.ui.detail.DetailObrazovka

/**
 * Jediné místo, které zná navController. Obrazovky dostávají jen lambdy.
 */
@Composable
fun MeteoDenikNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Seznam,
        modifier = modifier
    ) {
        composable<Seznam> {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                SeznamMestObrazovka(
                    onOtevritDetail = { id ->
                        navController.navigate(Detail(mestoId = id)) {
                            launchSingleTop = true // dvojklik nevytvoří dva detaily
                        }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        composable<Detail> {
            DetailObrazovka(onZpet = { navController.popBackStack() })
        }
    }
}