//package com.example.locktudy
//
//import android.app.KeyguardManager
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.enableEdgeToEdge
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import com.example.locktudy.data.local.AppDatabase
//import com.example.locktudy.data.local.WordDao
//import com.example.locktudy.data.local.WordEntity
//import com.example.locktudy.data.repository.WordRepository
//import com.example.locktudy.ui.theme.LockTudyTheme
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//
//class FullScreenVocabActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        // cho hiển thị trên màn hình khoá
//        setShowWhenLocked(true)
//        setTurnScreenOn(true)
//        val km = getSystemService(KeyguardManager::class.java)
//        km?.requestDismissKeyguard(this, null)
//
//        val dao = AppDatabase.getInstance(this).wordDao()
//
//        enableEdgeToEdge()
//        setContent {
//            LockTudyTheme {
//                Scaffold { innerPadding ->
//                    FullScreenVocabScreen(
//                        dao = dao,
//                        modifier = Modifier.padding(innerPadding),
//                        onFinish = { finish() }
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun FullScreenVocabScreen(
//    dao: WordDao,
//    modifier: Modifier = Modifier,
//    onFinish: () -> Unit
//) {
//    val scope = rememberCoroutineScope()
//
//    var word by remember { mutableStateOf<WordEntity?>(null) }
//
//    // Lấy 1 từ cần ôn từ DB
//    LaunchedEffect(Unit) {
//        withContext(Dispatchers.IO) {
//            word = dao.getDueWord(System.currentTimeMillis())
//                ?: WordEntity(word = "banana", meaning = "quả chuối", level = 0, nextReview = 0)
//        }
//    }
//
//    Box(
//        modifier = modifier.fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ) {
//        if (word == null) {
//            Text("Đang tải...", style = MaterialTheme.typography.bodyLarge)
//        } else {
//            Column(
//                horizontalAlignment = Alignment.CenterHorizontally,
//                verticalArrangement = Arrangement.spacedBy(20.dp)
//            ) {
//                Text(text = word!!.word, style = MaterialTheme.typography.headlineLarge)
//                Text(text = word!!.meaning, style = MaterialTheme.typography.titleMedium)
//
//                Spacer(modifier = Modifier.height(24.dp))
//
//                Button(onClick = {
//                    scope.launch { WordRepository.saveReviewResult(dao, word!!, 1); onFinish() }
//                }) {
//                    Text("Tiếp tục")
//                }
//            }
//        }
//    }
//}
//
