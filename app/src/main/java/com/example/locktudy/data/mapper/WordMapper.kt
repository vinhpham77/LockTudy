package com.example.locktudy.data.mapper

import com.example.locktudy.data.local.WordEntity
import com.example.locktudy.domain.model.Word

fun WordEntity.toDomain(): Word {
    return Word(
        id = id,
        text = word,
        meaning = meaning,
        level = level,
        nextReview = nextReview
    )
}

fun Word.toEntity(): WordEntity {
    return WordEntity(
        id = id,
        word = text,
        meaning = meaning,
        level = level,
        nextReview = nextReview
    )
}