package com.example.locktudy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface WordDao {

    // Thêm từ mới
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: WordEntity)

    // Cập nhật từ đã có
    @Update
    suspend fun updateWord(word: WordEntity)

    // Lấy ngẫu nhiên 1 từ cần ôn (nextReview <= now)
    @Query("SELECT * FROM words WHERE nextReview <= :now ORDER BY RANDOM() LIMIT 1")
    suspend fun getDueWord(now: Long): WordEntity?

    // Lấy tất cả từ trong DB
    @Query("SELECT * FROM words ORDER BY id ASC")
    suspend fun getAllWords(): List<WordEntity>

    // Xoá 1 từ theo id
    @Query("DELETE FROM words WHERE id = :id")
    suspend fun deleteWordById(id: Int)

    // Đếm số từ vựng trong DB
    @Query("SELECT COUNT(*) FROM words")
    suspend fun countWords(): Int
}
