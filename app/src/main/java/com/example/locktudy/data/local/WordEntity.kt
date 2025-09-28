package com.example.locktudy.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val word: String,
    val meaning: String,
    var level: Int,       // 0 = chưa nhớ, 1 = mơ hồ, 2 = nhớ chắc
    var nextReview: Long  // thời điểm lần ôn tiếp theo (millis)
)