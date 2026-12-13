package com.himma.app.service

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.himma.app.MainActivity
import com.himma.app.R
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Handles Doze wake-up alarms for the rest timer safely via BroadcastReceiver
 * instead of PendingIntent.getService(), avoiding Android 8+ background service restrictions.
 */
@AndroidEntryPoint
class RestTimerAlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var stateHolder: RestTimerStateHolder

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != RestTimerForegroundService.ACTION_ALARM_FIRED) return
        if (!stateHolder.state.value.isRunning) return

        val exerciseName = intent.getStringExtra(RestTimerForegroundService.EXTRA_EXERCISE_NAME)
            .orEmpty()
            .ifBlank { stateHolder.state.value.exerciseName }

        stateHolder.clear()
        runCatching {
            context.stopService(Intent(context, RestTimerForegroundService::class.java))
        }

        triggerVibration(context)
        postCompletionNotification(context, exerciseName)
    }

    private fun triggerVibration(context: Context) {
        val pattern = longArrayOf(0L, 220L, 120L, 280L)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }

    private fun postCompletionNotification(context: Context, exerciseName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(RestTimerForegroundService.EXTRA_OPEN_ACTIVE_WORKOUT, true)
        }
        val launchPendingIntent = PendingIntent.getActivity(
            context,
            100,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val contentText = if (exerciseName.isBlank()) {
            context.getString(R.string.rest_timer_done_body_generic)
        } else {
            context.getString(R.string.rest_timer_done_body, exerciseName)
        }
        val notification = NotificationCompat.Builder(context, RestTimerForegroundService.CHANNEL_COMPLETE)
            .setSmallIcon(R.drawable.ic_timer_notification)
            .setContentTitle(context.getString(R.string.rest_timer_done_title))
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(launchPendingIntent)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.notify(RestTimerForegroundService.NOTIFICATION_ID_COMPLETE, notification)
    }
}
