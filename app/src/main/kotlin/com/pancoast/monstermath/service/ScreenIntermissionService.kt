package com.pancoast.monstermath.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.pancoast.monstermath.MainActivity
import com.pancoast.monstermath.data.PreferencesManager
import com.pancoast.monstermath.ui.intermission.IntermissionActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ScreenIntermissionService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private var monitorJob: Job? = null
    private lateinit var prefs: PreferencesManager
    private lateinit var notificationManager: NotificationManager
    private lateinit var floatingTimerManager: FloatingTimerManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var accumulatedSeconds = 0
    private var lastPottyPromptTriggered = false

    override fun onCreate() {
        super.onCreate()
        prefs = PreferencesManager(this)
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        floatingTimerManager = FloatingTimerManager(this)
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                mainHandler.post { floatingTimerManager.hide() }
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_TRIGGER_NOW -> {
                accumulatedSeconds = 0
                triggerIntermission(IntermissionActivity.MODE_MATH)
                return START_STICKY
            }
            ACTION_POTTY_START -> {
                val mins = intent.getIntExtra(EXTRA_POTTY_MINUTES, prefs.pottyDefaultMinutes)
                prefs.startPottyTimer(mins)
                lastPottyPromptTriggered = false
                updateNotification()
            }
            ACTION_POTTY_EXTEND -> {
                prefs.extendPottyTimer(1)
                lastPottyPromptTriggered = false
                updateNotification()
            }
            ACTION_POTTY_STOP -> {
                prefs.cancelPottyTimer()
                lastPottyPromptTriggered = false
                mainHandler.post { floatingTimerManager.hide() }
                updateNotification()
            }
        }

        startForeground(NOTIFICATION_ID, buildNotification())
        startMonitoring()

        return START_STICKY
    }

    private fun startMonitoring() {
        monitorJob?.cancel()
        monitorJob = serviceScope.launch {
            var secondTick = 0
            while (isActive) {
                delay(1000L)
                secondTick++

                // 1. Handle Potty Timer
                if (prefs.isPottyActive) {
                    val remaining = prefs.getPottyRemainingSeconds()
                    val mins = remaining / 60
                    val secs = remaining % 60
                    val timeStr = String.format("%d:%02d", mins, secs)

                    // Update floating pill on main thread
                    mainHandler.post {
                        floatingTimerManager.showOrUpdate(
                            text = "🚽 $timeStr",
                            isPotty = true,
                            onExtend = {
                                prefs.extendPottyTimer(1)
                                updateNotification()
                            },
                            onDone = {
                                prefs.cancelPottyTimer()
                                updateNotification()
                                triggerIntermission(IntermissionActivity.MODE_POTTY)
                            }
                        )
                    }

                    if (remaining <= 0) {
                        if (!lastPottyPromptTriggered) {
                            lastPottyPromptTriggered = true
                            mainHandler.post { floatingTimerManager.hide() }
                            triggerIntermission(IntermissionActivity.MODE_POTTY)
                        }
                    } else {
                        lastPottyPromptTriggered = false
                        if (secondTick % 5 == 0 || remaining <= 10) {
                            updateNotification()
                        }
                    }
                } else {
                    // Potty not active
                    if (!prefs.isServiceEnabled) {
                        mainHandler.post { floatingTimerManager.hide() }
                        continue
                    }

                    // 2. Handle Screen Time Guard
                    val isTargetForeground = checkIfTargetAppIsForeground()
                    if (isTargetForeground) {
                        accumulatedSeconds++
                        val thresholdSeconds = prefs.intervalMinutes * 60
                        val remainingScreenSeconds = (thresholdSeconds - accumulatedSeconds).coerceAtLeast(0)
                        val smins = remainingScreenSeconds / 60
                        val ssecs = remainingScreenSeconds % 60
                        val screenStr = String.format("%d:%02d", smins, ssecs)

                        if (prefs.isFloatingPillEnabled) {
                            mainHandler.post {
                                floatingTimerManager.showOrUpdate(
                                    text = "⏳ $screenStr",
                                    isPotty = false,
                                    onExtend = {},
                                    onDone = {}
                                )
                            }
                        } else {
                            mainHandler.post { floatingTimerManager.hide() }
                        }

                        if (accumulatedSeconds >= thresholdSeconds) {
                            accumulatedSeconds = 0
                            mainHandler.post { floatingTimerManager.hide() }
                            triggerIntermission(IntermissionActivity.MODE_MATH)
                        }
                    } else {
                        // User left YouTube Kids / target app
                        mainHandler.post { floatingTimerManager.hide() }
                    }
                }
            }
        }
    }

    private fun triggerIntermission(mode: String) {
        val alertIntent = Intent(this, IntermissionActivity::class.java).apply {
            putExtra(IntermissionActivity.EXTRA_MODE, mode)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingAlert = PendingIntent.getActivity(
            this,
            2001,
            alertIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = if (mode == IntermissionActivity.MODE_POTTY) "🚽 Potty Time Up!" else "⭐ Monster Math Break!"
        val content = if (mode == IntermissionActivity.MODE_POTTY) "Did you wash hands with soap? 🧼" else "Solve 1 quick problem to keep watching!"

        val alertNotification = NotificationCompat.Builder(this, CHANNEL_ALERT_ID)
            .setSmallIcon(android.R.drawable.star_on)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(pendingAlert, true)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ALERT_ID, alertNotification)

        // Also call startActivity directly from main thread
        mainHandler.post {
            try {
                startActivity(alertIntent)
            } catch (_: Exception) {}
        }
    }

    private fun updateNotification() {
        try {
            notificationManager.notify(NOTIFICATION_ID, buildNotification())
        } catch (_: Exception) {}
    }

    private fun checkIfTargetAppIsForeground(): Boolean {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return false
        val endTime = System.currentTimeMillis()
        val startTime = endTime - 10_000

        val usageEvents = usm.queryEvents(startTime, endTime)
        val event = UsageEvents.Event()
        var lastForegroundPackage: String? = null

        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                lastForegroundPackage = event.packageName
            }
        }

        return lastForegroundPackage != null && prefs.monitoredPackages.contains(lastForegroundPackage)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val normalChannel = NotificationChannel(
                CHANNEL_ID,
                "MonsterMath Screen Guard",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors screen time and potty timers for YouTube Kids"
            }
            notificationManager.createNotificationChannel(normalChannel)

            val alertChannel = NotificationChannel(
                CHANNEL_ALERT_ID,
                "MonsterMath Screen Intermission Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Full-screen intermissions and potty timer alarms"
                enableVibration(true)
                setBypassDnd(true)
            }
            notificationManager.createNotificationChannel(alertChannel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pendingOpen = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val isPotty = prefs.isPottyActive
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.star_on)
            .setContentIntent(pendingOpen)
            .setOngoing(true)

        if (isPotty) {
            val remainingSec = prefs.getPottyRemainingSeconds()
            val mins = remainingSec / 60
            val secs = remainingSec % 60
            val timeStr = String.format("%d:%02d", mins, secs)

            val extendIntent = Intent(this, ScreenIntermissionService::class.java).apply {
                action = ACTION_POTTY_EXTEND
            }
            val pendingExtend = PendingIntent.getService(
                this,
                101,
                extendIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val doneIntent = Intent(this, ScreenIntermissionService::class.java).apply {
                action = ACTION_POTTY_STOP
            }
            val pendingDone = PendingIntent.getService(
                this,
                102,
                doneIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            builder.setContentTitle("🚽 Potty Time: $timeStr remaining")
                .setContentText("Tap [+1 Min] if Theo is sitting nicely! ⭐")
                .addAction(android.R.drawable.ic_input_add, "➕ +1 Min", pendingExtend)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "🧼 Done", pendingDone)
        } else {
            builder.setContentTitle("MonsterMath Guard Active ⭐👾")
                .setContentText("Watching intervals (${prefs.intervalMinutes}m) with quick math breaks")
        }

        return builder.build()
    }

    override fun onDestroy() {
        mainHandler.post { floatingTimerManager.hide() }
        monitorJob?.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_ID = "monster_math_service_channel"
        const val CHANNEL_ALERT_ID = "monster_math_alert_channel"
        const val NOTIFICATION_ID = 1001
        const val NOTIFICATION_ALERT_ID = 2002

        const val ACTION_STOP = "com.pancoast.monstermath.STOP_SERVICE"
        const val ACTION_TRIGGER_NOW = "com.pancoast.monstermath.TRIGGER_NOW"
        const val ACTION_POTTY_START = "com.pancoast.monstermath.POTTY_START"
        const val ACTION_POTTY_EXTEND = "com.pancoast.monstermath.POTTY_EXTEND"
        const val ACTION_POTTY_STOP = "com.pancoast.monstermath.POTTY_STOP"
        const val EXTRA_POTTY_MINUTES = "extra_potty_minutes"

        fun start(context: Context) {
            val intent = Intent(context, ScreenIntermissionService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, ScreenIntermissionService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }

        fun triggerNow(context: Context) {
            val intent = Intent(context, ScreenIntermissionService::class.java).apply {
                action = ACTION_TRIGGER_NOW
            }
            context.startService(intent)
        }

        fun startPotty(context: Context, minutes: Int = 5) {
            val intent = Intent(context, ScreenIntermissionService::class.java).apply {
                action = ACTION_POTTY_START
                putExtra(EXTRA_POTTY_MINUTES, minutes)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun extendPotty(context: Context) {
            val intent = Intent(context, ScreenIntermissionService::class.java).apply {
                action = ACTION_POTTY_EXTEND
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopPotty(context: Context) {
            val intent = Intent(context, ScreenIntermissionService::class.java).apply {
                action = ACTION_POTTY_STOP
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
