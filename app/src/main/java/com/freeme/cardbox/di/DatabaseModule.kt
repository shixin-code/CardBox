package com.freeme.cardbox.di

import android.content.Context
import com.freeme.cardbox.data.AppDatabase
import com.freeme.cardbox.data.dao.BankDao
import com.freeme.cardbox.data.dao.CardDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    fun provideCardDao(database: AppDatabase): CardDao {
        return database.cardDao()
    }

    @Provides
    fun provideBankDao(database: AppDatabase): BankDao {
        return database.bankDao()
    }
}
