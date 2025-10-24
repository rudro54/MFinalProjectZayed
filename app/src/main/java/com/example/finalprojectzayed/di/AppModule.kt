package com.example.finalprojectzayed.di

import android.content.Context
import com.example.finalprojectzayed.BuildConfig
import com.example.finalprojectzayed.data.local.DatabaseManager
import com.example.finalprojectzayed.data.remote.QuoteApiService
import com.example.finalprojectzayed.data.repository.AIRepository
import com.example.finalprojectzayed.data.repository.QuoteRepository
import com.example.finalprojectzayed.data.repository.SessionRepository
import com.example.finalprojectzayed.data.repository.UserRepository
import com.example.finalprojectzayed.data.repository.impl.AIRepositoryImpl
import com.example.finalprojectzayed.data.repository.impl.QuoteRepositoryImpl
import com.example.finalprojectzayed.data.repository.impl.SessionRepositoryImpl
import com.example.finalprojectzayed.data.repository.impl.UserRepositoryImpl
import com.example.finalprojectzayed.domain.usecase.*
import com.example.finalprojectzayed.util.PrefsManager
import com.example.finalprojectzayed.util.PrefsStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabaseManager(@ApplicationContext context: Context): DatabaseManager {
        return DatabaseManager(context)
    }

    @Provides
    @Singleton
    fun provideUserRepository(manager: DatabaseManager): UserRepository {
        // UserRepositoryImpl expects DatabaseManager so pass manager directly
        return UserRepositoryImpl(manager)
    }

    @Provides
    @Singleton
    fun provideSessionRepository(manager: DatabaseManager): SessionRepository {
        return SessionRepositoryImpl(manager.getDatabase().sessionDao())
    }

    @Provides
    @Singleton
    fun provideQuoteRepository(api: QuoteApiService): QuoteRepository {
        return QuoteRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideOpenAiKey(): String = BuildConfig.OPENAI_API_KEY

    @Provides
    @Singleton
    fun provideAIRepository(client: OkHttpClient, apiKey: String): AIRepository = AIRepositoryImpl(client, apiKey)

    @Provides
    @Singleton
    fun providePrefsManager(@ApplicationContext context: Context): PrefsManager {
        return PrefsManager(context)
    }

    // Bind PrefsStore to the PrefsManager implementation
    @Provides
    @Singleton
    fun providePrefsStore(manager: PrefsManager): PrefsStore = manager

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor()
        logging.level = HttpLoggingInterceptor.Level.BASIC
        return OkHttpClient.Builder()
            .callTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideQuoteApi(client: OkHttpClient): QuoteApiService {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://zenquotes.io/api/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create(QuoteApiService::class.java)
    }

    // Provide use-cases built from repositories
    @Provides
    @Singleton
    fun provideSignUpUser(repo: UserRepository): SignUpUser = SignUpUser(repo)

    @Provides
    @Singleton
    fun provideGetUserByEmail(repo: UserRepository): GetUserByEmail = GetUserByEmail(repo)

    @Provides
    @Singleton
    fun provideAddSession(repo: SessionRepository): AddSession = AddSession(repo)

    @Provides
    @Singleton
    fun provideGetSessions(repo: SessionRepository): GetSessions = GetSessions(repo)

    @Provides
    @Singleton
    fun provideGetCompletedCount(repo: SessionRepository): GetCompletedCount = GetCompletedCount(repo)

    @Provides
    @Singleton
    fun provideGetRandomQuote(repo: QuoteRepository): GetRandomQuote = GetRandomQuote(repo)

    @Provides
    @Singleton
    fun provideGenerateReflection(aiRepo: AIRepository): GenerateReflection = GenerateReflection(aiRepo)
}
