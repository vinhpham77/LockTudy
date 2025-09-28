package com.example.locktudy.ui.main

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.locktudy.data.local.AppDatabase
import com.example.locktudy.data.local.WordEntity
import com.example.locktudy.data.mapper.toDomain
import com.example.locktudy.data.repository.WordRepository
import com.example.locktudy.domain.model.Word
import com.example.locktudy.ui.theme.LockTudyTheme
import com.example.locktudy.utils.OverlayPermissionHelper
import com.example.locktudy.service.FlashcardService
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        checkAndStartService()
    }

    private val batteryOptimizationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        // Sau khi xin quyền battery optimization
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (!OverlayPermissionHelper.canDrawOverlay(this)) {
            OverlayPermissionHelper.requestOverlayPermission(this, overlayPermissionLauncher)
        }

        val dao = AppDatabase.getInstance(this).wordDao()
        val repository = WordRepository(dao) // tạo instance repository

        setContent {
            LockTudyTheme {
                val scope = rememberCoroutineScope()
                var currentWord by remember { mutableStateOf<Word?>(null) }

                // Load từ cần học khi Activity start
                LaunchedEffect(Unit) {
                    currentWord = repository.getNextWord()
                }

                MainScreen(
                    word = currentWord?.text ?: "Chưa có từ",
                    meaning = currentWord?.meaning ?: "—",
                    onInsertSample = {
                        scope.launch {
                            val sampleEntity = WordEntity(
                                word = "apple",
                                meaning = "quả táo",
                                level = 0,
                                nextReview = 0
                            )
                            repository.insertWord(sampleEntity)
                            currentWord = sampleEntity.toDomain()
                        }
                    },
                    onOpenAppSettings = {
                        // mở trang cài đặt app
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        intent.data = "package:$packageName".toUri()
                        startActivity(intent)
                    }
                )
            }
        }
    }

    private fun requestOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                "package:$packageName".toUri()
            )
            overlayPermissionLauncher.launch(intent)
        } else {
            checkAndStartService()
        }
    }

    private fun requestBatteryOptimizationExemption() {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = "package:$packageName".toUri()
        }
        batteryOptimizationLauncher.launch(intent)
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (!notificationManager.areNotificationsEnabled()) {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                }
                startActivity(intent)
            }
        }
    }

    private fun checkAndStartService() {
        val serviceIntent = Intent(this, FlashcardService::class.java)
        startForegroundService(serviceIntent)
    }


    @Composable
    fun MainScreen(
        word: String,
        meaning: String,
        onInsertSample: () -> Unit,
        onOpenAppSettings: () -> Unit
    ) {
        Scaffold { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = word, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = meaning, style = MaterialTheme.typography.bodyLarge)

                Spacer(modifier = Modifier.height(24.dp))

                Button(onClick = onInsertSample) {
                    Text("Thêm từ mẫu")
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { requestOverlayPermission() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Xin quyền hiển thị trên màn hình khác")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { requestBatteryOptimizationExemption() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Xin quyền bỏ qua tối ưu pin")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { requestNotificationPermission() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Xin quyền thông báo")
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        checkAndStartService()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("Bắt đầu dịch vụ")
                }
            }
        }
    }

}


