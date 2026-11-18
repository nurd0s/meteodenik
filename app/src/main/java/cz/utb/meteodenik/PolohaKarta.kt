
package cz.utb.meteodenik

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.res.stringResource
import android.location.LocationManager

@Composable
fun PolohaKarta() {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val permission = Manifest.permission.ACCESS_COARSE_LOCATION

    val prefs = remember {
        context.getSharedPreferences("poloha", Context.MODE_PRIVATE)
    }

    var requested by remember {
        mutableStateOf(prefs.getBoolean("requested", false))
    }

    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, permission
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var resultCount by remember { mutableIntStateOf(0) }

    val showRationale = remember(resultCount, requested) {
        ActivityCompat.shouldShowRequestPermissionRationale(
            activity, permission
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { allowed ->
        granted = allowed
        resultCount++
    }

    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                granted = ContextCompat.checkSelfPermission(
                    context,
                    permission
                ) == PackageManager.PERMISSION_GRANTED

                resultCount++
            }
        }

        activity.lifecycle.addObserver(observer)

        onDispose {
            activity.lifecycle.removeObserver(observer)
        }
    }



    Column(modifier = Modifier.padding(16.dp)) {
        when {

            granted -> {
                Text(
                    text = stringResource(R.string.poloha_povolena)
                )

                val locationManager =
                    context.getSystemService(Context.LOCATION_SERVICE)
                            as LocationManager

                val lastLocation = try {
                    if (
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        locationManager.getLastKnownLocation(
                            LocationManager.NETWORK_PROVIDER
                        )
                    } else {
                        null
                    }
                } catch (e: SecurityException) {
                    null
                } catch (e: IllegalArgumentException) {
                    null
                }

                if (lastLocation != null) {
                    Text(
                        text = stringResource(
                            R.string.poloha_souradnice,
                            lastLocation.latitude,
                            lastLocation.longitude
                        )
                    )
                } else {
                    Text(
                        text = stringResource(R.string.poloha_nedostupna)
                    )
                }
            }


            requested && !showRationale -> {
                Text(
                    text = stringResource(R.string.poloha_nastaveni_info)
                )

                Button(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.poloha_otevrit_nastaveni)
                    )
                }
            }

            else -> {
                Text(
                    text = if (requested) {
                        stringResource(R.string.poloha_zamitnuta)
                    } else {
                        stringResource(R.string.poloha_nepozadana)
                    }
                )

                Button(onClick = {
                    requested = true
                    prefs.edit().putBoolean("requested", true).apply()
                    launcher.launch(permission)
                }) {
                    Text(
                        text = stringResource(R.string.poloha_pozadat)
                    )
                }
            }
        }
    }

}
