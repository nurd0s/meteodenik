package cz.utb.meteodenik.work

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

@HiltWorker
class HistorieWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val zdroj: HistorieZdroj,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val mesto = inputData.getString(KLIC_MESTO) ?: "Zlín"
        Log.d("Worker", "HistorieWorker start ($mesto), pokus ${runAttemptCount + 1}")
        return try {
            val hodnoty = zdroj.tydenniHistorie(mesto)
            Log.d("Worker", "HistorieWorker hotovo: ${hodnoty.size} dni")
            Result.success(workDataOf(KLIC_POCET_DNI to hodnoty.size))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Worker", "HistorieWorker selhal: ${e.message}")
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val KLIC_MESTO = "mesto"
        const val KLIC_POCET_DNI = "pocet_dni"
    }
}