package cz.utb.meteodenik.navigace

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.utb.meteodenik.R
import cz.utb.meteodenik.SeznamMestObrazovka
import cz.utb.meteodenik.ui.detail.DetailObrazovka
import cz.utb.meteodenik.ui.mesta.ExportUdalost
import cz.utb.meteodenik.ui.mesta.ExportViewModel

/**
 * Jediné místo, které zná navController. Obrazovky dostávají jen lambdy.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeteoDenikNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Seznam,
        modifier = modifier
    ) {
        composable<Seznam> {
            val exportVm: ExportViewModel = hiltViewModel()
            val context = LocalContext.current

            // jednorázové události z ViewModelu: otevři sdílení / ukaž chybu
            LaunchedEffect(exportVm) {
                exportVm.udalosti.collect { udalost ->
                    when (udalost) {
                        is ExportUdalost.Pripraven -> {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_STREAM, udalost.uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    intent,
                                    context.getString(R.string.export_sdilet_nadpis)
                                )
                            )
                        }

                        ExportUdalost.Chyba -> Toast.makeText(
                            context,
                            R.string.export_chyba,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    TopAppBar(
                        title = { Text(stringResource(R.string.app_name)) },
                        actions = {
                            IconButton(onClick = exportVm::exportovat) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_share),
                                    contentDescription = stringResource(R.string.export_sdilet_popis)
                                )
                            }
                        }
                    )
                }
            ) { innerPadding ->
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