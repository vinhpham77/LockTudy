package com.example.locktudy.ui.flashcard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FlashcardScreen(
    viewModel: FlashcardViewModel,
    modifier: Modifier = Modifier,
    onFinish: () -> Unit
) {
    val word by viewModel.currentWord.collectAsState()
    val loading by viewModel.loading.collectAsState()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            Text("Đang tải...", style = MaterialTheme.typography.bodyLarge)
        } else if (word == null) {
            Text("Chưa có từ nào để học", style = MaterialTheme.typography.bodyLarge)
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(word!!.word, style = MaterialTheme.typography.headlineLarge)
                Text(word!!.meaning, style = MaterialTheme.typography.titleMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { viewModel.reviewWord(0, onFinish) }) { Text("Again") }
                    Button(onClick = { viewModel.reviewWord(1, onFinish) }) { Text("Hard") }
                    Button(onClick = { viewModel.reviewWord(2, onFinish) }) { Text("Easy") }
                }
            }
        }
    }
}
