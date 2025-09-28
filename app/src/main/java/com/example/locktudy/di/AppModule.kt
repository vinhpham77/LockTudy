package com.example.locktudy.di

import android.content.Context
import com.example.locktudy.data.local.AppDatabase
import com.example.locktudy.data.repository.WordRepository
import com.example.locktudy.domain.usecase.GetNextWordUseCase
import com.example.locktudy.domain.usecase.SaveReviewResultUseCase

object AppModule {

    // Database
    fun provideDatabase(context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    // Repository
    fun provideRepository(context: Context): WordRepository {
        val db = provideDatabase(context)
        return WordRepository(db.wordDao())
    }

    // UseCases
    fun provideGetNextWordUseCase(context: Context): GetNextWordUseCase {
        return GetNextWordUseCase(provideRepository(context))
    }

    fun provideSaveReviewResultUseCase(context: Context): SaveReviewResultUseCase {
        return SaveReviewResultUseCase(provideRepository(context))
    }
}
