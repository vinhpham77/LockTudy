package com.example.locktudy.domain.usecase

import com.example.locktudy.data.repository.WordRepository
import com.example.locktudy.domain.model.Word
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SaveReviewResultUseCase(
    private val repository: WordRepository
) {
    suspend operator fun invoke(word: Word, level: Int) {
        withContext(Dispatchers.IO) {
            repository.saveReviewResult(word, level)
        }
    }
}
