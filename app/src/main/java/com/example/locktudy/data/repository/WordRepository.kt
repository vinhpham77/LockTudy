package com.example.locktudy.data.repository

import com.example.locktudy.data.local.WordDao
import com.example.locktudy.data.local.WordEntity
import com.example.locktudy.data.mapper.toDomain
import com.example.locktudy.domain.model.Word
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WordRepository(private val dao: WordDao) {

    suspend fun getNextWord(): Word {
        val entity = dao.getDueWord(System.currentTimeMillis())
            ?: WordEntity(
                word = "\uD83C\uDF89",
                meaning = "Không có từ để ôn ngay bây giờ",
                level = 0,
                nextReview = 0
            )
        return entity.toDomain()
    }

    suspend fun insertWord(word: WordEntity) = withContext(Dispatchers.IO) {
        dao.insertWord(word)
    }

    suspend fun saveReviewResult(word: Word, level: Int) {
        val nextReviewTime = when (level) {
            0 -> System.currentTimeMillis() + 5 * 60 * 1000       // 5 phút
            1 -> System.currentTimeMillis() + 60 * 60 * 1000      // 1 giờ
            2 -> System.currentTimeMillis() + 24 * 60 * 60 * 1000 // 1 ngày
            else -> System.currentTimeMillis()
        }

        val updated = WordEntity(
            id = word.id,
            word = word.text,
            meaning = word.meaning,
            level = level,
            nextReview = nextReviewTime
        )
        dao.updateWord(updated)
    }
}
