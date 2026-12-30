
package hr.ferit.useby

import android.Manifest
import android.content.pm.PackageManager
import android.content.Context
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import hr.ferit.useby.data.database.FoodDatabase
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.first

class ExpiryNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val settings = applicationContext.getSharedPreferences(
            "useby_settings",
            Context.MODE_PRIVATE
        )

        val enabled = settings.getBoolean("notifications_enabled", true)
        val warningDays = settings.getInt("notification_days", 3)

        if (!enabled) return Result.success()

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        NotificationHelper.createNotificationChannel(applicationContext)

        val database = FoodDatabase.getDatabase(applicationContext)
        val foods = database.foodDao().getAllFoodItems().first()

        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.")
        val today = LocalDate.now()

        foods.forEach { food ->
            try {
                val expiryDate = LocalDate.parse(
                    food.expiryDate.trim(),
                    formatter
                )

                val daysLeft = ChronoUnit.DAYS.between(
                    today,
                    expiryDate
                )

                if (daysLeft in 0..warningDays.toLong()) {

                    val notificationKey =
                        "notification_${food.id}_${food.expiryDate}_$warningDays"

                    val alreadySent = settings.getBoolean(
                        notificationKey,
                        false
                    )

                    if (!alreadySent) {
                        NotificationHelper.showExpiryNotification(
                            context = applicationContext,
                            foodId = food.id,
                            foodName = food.name,
                            daysLeft = daysLeft
                        )

                        settings.edit()
                            .putBoolean(notificationKey, true)
                            .apply()
                    }
                }
            } catch (e: Exception) {
                // Preskačemo namirnicu ako datum nije ispravan.
            }
        }

        return Result.success()
    }
}
