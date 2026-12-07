package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AquaDatabase
import com.example.data.AquaDroidEntity
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.model.DroidMood
import com.example.model.GrowthStage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object AquaNotificationHelper {
    const val CHANNEL_CARE_ID = "aquadroids_care_channel"
    private const val NOTIF_CARE_ID = 1001
    private const val NOTIF_MILESTONE_ID = 1002
    private const val NOTIF_FRIEND_ID = 1003
    private const val PREFS_NAME = "aquadroids_notif_prefs"
    private const val KEY_LAST_STATUS_SENT = "last_status_sent_ms"
    private const val COOLDOWN_MS = 90_000L

    fun hasPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_CARE_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_CARE_ID,
                    "AquaDroids Care, School & Friends",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Real-time notifications about your AquaDroid's health, mood, school friends, and growth."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun schedulePeriodicChecks(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AquaCareAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            404,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val intervalMs = 15 * 60 * 1000L
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + intervalMs,
            intervalMs,
            pendingIntent
        )
    }

    fun evaluateAndNotifyCare(
        context: Context,
        droid: AquaDroidEntity,
        languageCode: String,
        notificationsEnabled: Boolean,
        forceSend: Boolean = false
    ) {
        if (!notificationsEnabled || !hasPermission(context)) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val lastSent = prefs.getLong(KEY_LAST_STATUS_SENT, 0L)
        if (!forceSend && now - lastSent < COOLDOWN_MS) return

        val strings = stringsFor(AppLanguage.fromCode(languageCode))
        val name = droid.name

        val (title, body) = when {
            droid.isDead || droid.neglectLevel >= 4 -> {
                strings.notifDeadTitle.replace("{name}", name) to
                    strings.notifDeadBody.replace("{name}", name)
            }
            droid.growthStage == GrowthStage.EGG -> {
                if (!forceSend) return
                strings.notifEggTitle to strings.notifEggBody.replace("{name}", name)
            }
            droid.isNeglectedBadForm || droid.neglectLevel >= 3 -> {
                strings.notifNeedCareTitle.replace("{name}", name) to
                    strings.notifBadFormBody.replace("{name}", name)
            }
            droid.neglectLevel == 2 -> {
                strings.notifNeedCareTitle.replace("{name}", name) to
                    strings.notifRebelDirtyBody.replace("{name}", name)
            }
            droid.neglectLevel == 1 || droid.poopCount > 0 -> {
                strings.notifNeedCareTitle.replace("{name}", name) to
                    strings.notifPoopBoredBody.replace("{name}", name)
            }
            droid.techAddiction >= 75 && droid.equippedElectronicId != null -> {
                strings.notifNeedCareTitle.replace("{name}", name) to
                    strings.notifAddictBody.replace("{name}", name)
            }
            droid.mood == DroidMood.ENOJADO -> {
                strings.notifNeedCareTitle.replace("{name}", name) to
                    strings.notifAngryBody.replace("{name}", name)
            }
            droid.hunger < 35 || droid.hydration < 35 -> {
                strings.notifNeedCareTitle.replace("{name}", name) to
                    strings.notifHungryThirstyBody.replace("{name}", name)
            }
            droid.boredom >= 70 -> {
                strings.notifNeedCareTitle.replace("{name}", name) to
                    strings.notifBoredBody.replace("{name}", name)
            }
            droid.cleanliness < 35 -> {
                strings.notifNeedCareTitle.replace("{name}", name) to
                    strings.notifDirtyBody.replace("{name}", name)
            }
            droid.happiness < 40 || droid.mood == DroidMood.TRISTE -> {
                strings.notifNeedCareTitle.replace("{name}", name) to
                    strings.notifSadBody.replace("{name}", name)
            }
            droid.happiness >= 85 && droid.boredom <= 30 -> {
                if (!forceSend && (now - lastSent < COOLDOWN_MS * 4)) return
                strings.notifHappyTitle.replace("{name}", name) to
                    strings.notifHappyBody.replace("{name}", name)
            }
            else -> {
                if (!forceSend) return
                strings.notifStatusTitle.replace("{name}", name) to
                    "${strings.happiness}: ${droid.happiness}% · ${strings.boredom}: ${droid.boredom}%"
            }
        }

        prefs.edit().putLong(KEY_LAST_STATUS_SENT, now).apply()
        postNotification(context, NOTIF_CARE_ID, title, body)
    }

    fun notifyGrowthMilestone(
        context: Context,
        droidName: String,
        newStage: GrowthStage,
        languageCode: String,
        notificationsEnabled: Boolean
    ) {
        if (!notificationsEnabled || !hasPermission(context)) return
        val strings = stringsFor(AppLanguage.fromCode(languageCode))
        val (title, body) = when (newStage) {
            GrowthStage.BABY -> strings.notifHatchedTitle.replace("{name}", droidName) to
                strings.notifHatchedBody.replace("{name}", droidName)
            GrowthStage.CHILD -> strings.notifChildTitle.replace("{name}", droidName) to
                strings.notifChildBody.replace("{name}", droidName)
            GrowthStage.TEEN -> strings.notifTeenTitle.replace("{name}", droidName) to
                strings.notifTeenBody.replace("{name}", droidName)
            GrowthStage.ADULT -> strings.notifAdultTitle.replace("{name}", droidName) to
                strings.notifAdultBody.replace("{name}", droidName)
            GrowthStage.EGG -> return
        }
        postNotification(context, NOTIF_MILESTONE_ID, title, body)
    }

    fun notifyFriendRequest(
        context: Context,
        droidName: String,
        classmateName: String,
        languageCode: String,
        notificationsEnabled: Boolean
    ) {
        if (!notificationsEnabled || !hasPermission(context)) return
        val strings = stringsFor(AppLanguage.fromCode(languageCode))
        val title = strings.notifFriendTitle
            .replace("{name}", droidName)
            .replace("{friend}", classmateName)
        val body = strings.notifFriendBody
            .replace("{name}", droidName)
            .replace("{friend}", classmateName)
        postNotification(context, NOTIF_FRIEND_ID, title, body)
    }

    fun notifyDeathByContamination(
        context: Context,
        droidName: String,
        languageCode: String,
        notificationsEnabled: Boolean
    ) {
        if (!notificationsEnabled || !hasPermission(context)) return
        val strings = stringsFor(AppLanguage.fromCode(languageCode))
        val title = strings.notifDeadTitle.replace("{name}", droidName)
        val body = strings.notifDeadBody.replace("{name}", droidName)
        postNotification(context, NOTIF_CARE_ID, title, body)
    }

    private fun postNotification(
        context: Context,
        id: Int,
        title: String,
        body: String
    ) {
        ensureChannel(context)
        if (!hasPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_CARE_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            NotificationManagerCompat.from(context).notify(id, builder.build())
        } catch (_: SecurityException) {
            // Ignored if permission was revoked concurrently
        }
    }
}

class AquaCareAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AquaDatabase.getInstance(context).aquaDao()
                val droid = dao.getAllDroidsOnce().firstOrNull { it.isActive }
                val progress = dao.getProgressOnce()
                if (droid != null && progress != null) {
                    AquaNotificationHelper.evaluateAndNotifyCare(
                        context = context,
                        droid = droid,
                        languageCode = progress.languageCode,
                        notificationsEnabled = progress.notificationsEnabled,
                        forceSend = false
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
