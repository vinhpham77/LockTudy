package com.example.locktudy.ui.flashcard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.locktudy.data.local.WordEntity
import com.example.locktudy.data.mapper.toDomain
import com.example.locktudy.data.mapper.toEntity
import com.example.locktudy.data.repository.WordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FlashcardViewModel(private val repository: WordRepository) : ViewModel() {

    private val _currentWord = MutableStateFlow<WordEntity?>(null)
    val currentWord: StateFlow<WordEntity?> = _currentWord

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading

    init {
        loadNextWord()
    }

    private fun loadNextWord() {
        viewModelScope.launch {
            _loading.value = true
            val word = repository.getNextWord()
            _currentWord.value = word.toEntity()
            _loading.value = false
        }
    }

    fun reviewWord(level: Int, onFinish: () -> Unit) {
        val wordEntity = _currentWord.value ?: return
        viewModelScope.launch {
            repository.saveReviewResult(wordEntity.toDomain(), level)
            onFinish()
        }
    }
}
