package com.example.locktudy.ui.flashcard

import android.app.KeyguardManager
import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.locktudy.data.local.AppDatabase
import com.example.locktudy.data.repository.WordRepository
import com.example.locktudy.ui.theme.LockTudyTheme

class FlashcardActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupLockScreenFlags()

        val km = getSystemService(KeyguardManager::class.java)
        km?.requestDismissKeyguard(this, null)

        enableEdgeToEdge()

        val dao = AppDatabase.getInstance(this).wordDao()
        val repository = WordRepository(dao)
        val factory = FlashcardViewModelFactory(repository)
        val viewModel = factory.create(FlashcardViewModel::class.java)

        setContent {
            LockTudyTheme {
                FlashcardScreen(viewModel = viewModel, onFinish = { finish() })
            }
        }
    }

    private fun setupLockScreenFlags() {
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        keyguardManager.requestDismissKeyguard(this, null)

        // Để activity hiển thị trên lockscreen
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
