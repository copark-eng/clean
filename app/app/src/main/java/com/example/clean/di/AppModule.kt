package com.example.clean.di

import android.content.Context
import androidx.room.Room
import com.example.clean.data.api.GithubApi
import com.example.clean.data.db.AppDatabase
import com.example.clean.data.db.SearchHistoryDao
import com.example.clean.data.repository.UserRepositoryImpl
import com.example.clean.domain.repository.UserRepository
import com.example.clean.domain.usecase.SearchUsersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideGithubApi(
        okHttpClient: OkHttpClient
    ): GithubApi {
        return Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GithubApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "clean_database"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideSearchHistoryDao(
        database: AppDatabase
    ): SearchHistoryDao {
        return database.searchHistoryDao()
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        githubApi: GithubApi,
        searchHistoryDao: SearchHistoryDao
    ): UserRepository {
        return UserRepositoryImpl(githubApi, searchHistoryDao)
    }

    @Provides
    @Singleton
    fun provideSearchUsersUseCase(
        userRepository: UserRepository,
        @IoDispatcher ioDispatcher: CoroutineDispatcher
    ): SearchUsersUseCase {
        return SearchUsersUseCase(userRepository, ioDispatcher)
    }
}
