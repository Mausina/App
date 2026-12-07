package ie.atu.mystuff.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import ie.atu.mystuff.MyStuffApplication
import ie.atu.mystuff.data.currentValueOf
import java.util.concurrent.TimeUnit

private const val WEEKLY_WORK_NAME = "weeklyValueUpdate"

// Counts the value of every thing again, the system starts it even when the app is closed
class ValueUpdateWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val application = applicationContext as MyStuffApplication
        val percent = application.settings.yearlyDropPercent.value
        val now = System.currentTimeMillis()

        return runCatching {
            application.repository.getAllItemsOnce().forEach { item ->
                val value = currentValueOf(item.price, item.purchaseDate, now, percent)
                if (value != item.currentValue) {
                    application.repository.update(item.copy(currentValue = value))
                }
            }
            application.settings.setLastUpdate(now)
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() }
        )
    }
}

// KEEP leaves the job alone if it was already planned, so a restart does not add a second one
fun scheduleWeeklyValueUpdate(context: Context) {
    val request = PeriodicWorkRequestBuilder<ValueUpdateWorker>(7, TimeUnit.DAYS).build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        WEEKLY_WORK_NAME,
        ExistingPeriodicWorkPolicy.KEEP,
        request
    )
}

fun runValueUpdateNow(context: Context) {
    WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<ValueUpdateWorker>().build())
}
