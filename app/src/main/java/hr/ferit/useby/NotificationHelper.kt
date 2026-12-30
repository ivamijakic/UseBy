
package hr.ferit.useby

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object NotificationHelper {

    private const val CHANNEL_ID = "expiry_notifications"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Rok trajanja namirnica",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Obavijesti o namirnicama kojima se približava rok trajanja"
            }

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    fun showExpiryNotification(
        context: Context,
        foodId: Int,
        foodName: String,
        daysLeft: Long
    ) {
        val message = when (daysLeft) {
            0L -> "$foodName istječe danas!"
            1L -> "$foodName istječe sutra!"
            else -> "$foodName istječe za $daysLeft dana."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("UseBy – podsjetnik")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context)
            .notify(foodId, notification)
    }
}
