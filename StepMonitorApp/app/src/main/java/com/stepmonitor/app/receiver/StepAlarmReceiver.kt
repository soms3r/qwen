package com.stepmonitor.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class StepAlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val ALARM_NOTIFICATION_ID = 2001
        private const val CHANNEL_ID = "step_alarm_channel"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val stepGoal = intent.getIntExtra("step_goal", 10000)
        val currentSteps = intent.getIntExtra("current_steps", 0)

        if (currentSteps < stepGoal) {
            // User didn't reach their step goal - send alarm notification
            sendAlarmNotification(context, stepGoal, currentSteps)
        }
        
        // Reschedule for the next day
        scheduleNextDayAlarm(context)
    }

    private fun sendAlarmNotification(context: Context, goal: Int, steps: Int) {
        val remaining = goal - steps
        
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("⚠️ Step Goal Not Reached!")
            .setContentText("You walked $steps out of $goal steps. $remaining steps remaining!")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .addAction(
                android.R.drawable.ic_menu_today,
                "View Progress",
                createMainActivityPendingIntent(context)
            )

        NotificationManagerCompat.from(context).notify(ALARM_NOTIFICATION_ID, builder.build())
    }

    private fun createMainActivityPendingIntent(context: Context): android.app.PendingIntent {
        val intent = Intent(context, com.stepmonitor.app.MainActivity::class.java)
        return android.app.PendingIntent.getActivity(
            context,
            0,
            intent,
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun scheduleNextDayAlarm(context: Context) {
        val calendar = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 22)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            
            // If it's already past 10 PM today, schedule for tomorrow
            if (java.util.Calendar.getInstance().after(this)) {
                add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, StepAlarmReceiver::class.java)
        val pendingIntent = android.app.PendingIntent.getBroadcast(
            context,
            0,
            intent,
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                android.app.AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                android.app.AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }
}
