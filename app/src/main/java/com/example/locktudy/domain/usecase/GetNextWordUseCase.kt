package com.example.locktudy.domain.usecase

import com.example.locktudy.data.repository.WordRepository
import com.example.locktudy.domain.model.Word
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GetNextWordUseCase(
    private val repository: WordRepository
) {
    suspend operator fun invoke(): Word {
        return withContext(Dispatchers.IO) {
            repository.getNextWord()
        }
    }
}
