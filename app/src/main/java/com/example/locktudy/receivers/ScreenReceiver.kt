
package com.example.locktudy.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.locktudy.service.FlashcardService

class ScreenReceiver(
    private val onScreenStateChanged: (Boolean) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SCREEN_ON -> {
                onScreenStateChanged(true)
            }
            Intent.ACTION_SCREEN_OFF -> {
                onScreenStateChanged(false)
            }
        }
    }
}

// BroadcastReceiver để khởi động service khi device boot
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            context?.let {
                val serviceIntent = Intent(it, FlashcardService::class.java)
                it.startForegroundService(serviceIntent)
            }
        }
    }
}