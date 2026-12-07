package com.example.proyectokotlin

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.proyectokotlin.db.LuminaDatabase
import java.util.concurrent.TimeUnit

object LuminaAndroidContext {
    lateinit var value: Context
}

actual fun createLuminaDatabase(): LuminaDatabase = LuminaDatabase(
    AndroidSqliteDriver(LuminaDatabase.Schema, LuminaAndroidContext.value, "lumina.db")
)

actual object SupportActions {
    actual fun call(phone: String) { if (phone.isNotBlank()) open("tel:$phone") }
    actual fun message(phone: String) { if (phone.isNotBlank()) open("sms:$phone") }
    actual fun copy(phone: String) { /* Android call/message actions are the least surprising one-tap support. */ }
    private fun open(uri: String) = LuminaAndroidContext.value.startActivity(
        Intent(Intent.ACTION_VIEW, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

actual class GentleReminderScheduler {
    private val preferences by lazy {
        LuminaAndroidContext.value.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }

    actual fun isEnabled(): Boolean = preferences.getBoolean(REMINDERS_ENABLED_KEY, false)

    actual fun setEnabled(enabled: Boolean) {
        val manager = WorkManager.getInstance(LuminaAndroidContext.value)
        // Persist first so reopening after process death restores the user's choice.
        preferences.edit().putBoolean(REMINDERS_ENABLED_KEY, enabled).apply()
        if (enabled) {
            val request = PeriodicWorkRequestBuilder<GentleReminderWorker>(24, TimeUnit.HOURS).build()
            // Restoring/checking the setting must not reset an existing periodic schedule.
            manager.enqueueUniquePeriodicWork(UNIQUE_REMINDER_WORK, ExistingPeriodicWorkPolicy.KEEP, request)
        } else manager.cancelUniqueWork(UNIQUE_REMINDER_WORK)
    }

    private companion object {
        const val PREFERENCES_NAME = "lumina_preferences"
        const val REMINDERS_ENABLED_KEY = "gentle_reminders_enabled"
        const val UNIQUE_REMINDER_WORK = "lumina-gentle-reminder"
    }
}

class GentleReminderWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        if (Build.VERSION.SDK_INT >= 33 && applicationContext.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) return Result.success()
        val channel = "lumina_gentle_reminders"
        if (Build.VERSION.SDK_INT >= 26) {
            val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.createNotificationChannel(android.app.NotificationChannel(channel, "Gentle reminders", android.app.NotificationManager.IMPORTANCE_LOW))
        }
        val notification = NotificationCompat.Builder(applicationContext, channel)
            .setSmallIcon(android.R.drawable.btn_star_big_on).setContentTitle("Lumina")
            .setContentText("Si tienes un minuto, aquí hay un paso pequeño para ti.")
            .setPriority(NotificationCompat.PRIORITY_LOW).build()
        NotificationManagerCompat.from(applicationContext).notify(73, notification)
        return Result.success()
    }
}
