
package com.freeme.cardbox.di

import com.freeme.cardbox.data.dao.BankDao
import com.freeme.cardbox.data.dao.CardDao
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideCardRepository(cardDao: CardDao): CardRepository {
        return CardRepository(cardDao)
    }

    @Provides
    @Singleton
    fun provideBankRepository(bankDao: BankDao): BankRepository {
        return BankRepository(bankDao)
    }
}
