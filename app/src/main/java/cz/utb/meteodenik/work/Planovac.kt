package cz.utb.meteodenik.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow

object Planovac {

    const val NAZEV_PRACE = "historie-aktualizace"
    const val TAG = "meteo"

    fun naplanujHistorii(context: Context, mesto: String = "Zlín") {
        val omezeni = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val pozadavek = PeriodicWorkRequestBuilder<HistorieWorker>(15, TimeUnit.MINUTES)
            .setConstraints(omezeni)
            .setInputData(workDataOf(HistorieWorker.KLIC_MESTO to mesto))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag(TAG)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NAZEV_PRACE,
            ExistingPeriodicWorkPolicy.UPDATE,
            pozadavek,
        )
    }

    fun stav(context: Context): Flow<List<WorkInfo>> =
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(NAZEV_PRACE)
}