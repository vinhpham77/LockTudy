package com.example.locktudy.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.locktudy.receivers.ScreenReceiver
import com.example.locktudy.ui.flashcard.FlashcardActivity

class FlashcardService : Service() {

    private lateinit var screenReceiver: ScreenReceiver
    private var isScreenOn = true

    companion object {
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "LockScreenChannel"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())

        registerScreenReceiver()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY // Tự động khởi động lại nếu bị kill
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Lock Screen Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Service để hiển thị trên màn hình khóa"
        }

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Lock Screen Active")
            .setContentText("Ứng dụng đang chạy trong nền")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun registerScreenReceiver() {
        screenReceiver = ScreenReceiver { isScreenTurnedOn ->
            // Khi màn hình được bật lên, hiển thị activity
            if (isScreenTurnedOn && !isScreenOn) {
                showLockScreenActivity()
            }
            isScreenOn = isScreenTurnedOn
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }

        registerReceiver(screenReceiver, filter)
    }

    private fun showLockScreenActivity() {
        val intent = Intent(this, FlashcardActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(screenReceiver)
        } catch (e: Exception) {
            // Receiver có thể đã được unregister
        }
    }
}