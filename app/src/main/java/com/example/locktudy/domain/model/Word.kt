package com.example.locktudy.domain.model

data class Word(
    val id: Int = 0,
    val text: String,
    val meaning: String,
    val level: Int,
    val nextReview: Long
)