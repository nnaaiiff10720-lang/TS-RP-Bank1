package com.tsrp.bank.di

import android.content.Context
import androidx.room.Room
import com.tsrp.bank.data.local.SettingsStore
import com.tsrp.bank.data.local.TSRPDatabase
import com.tsrp.bank.data.local.dao.AccountDao
import com.tsrp.bank.data.local.dao.BeneficiaryDao
import com.tsrp.bank.data.local.dao.CardDao
import com.tsrp.bank.data.local.dao.NotificationDao
import com.tsrp.bank.data.local.dao.TransactionDao
import com.tsrp.bank.data.local.dao.UserDao
import com.tsrp.bank.data.remote.api.TSRPApi
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideSettings(@ApplicationContext ctx: Context): SettingsStore = SettingsStore(ctx)

    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): TSRPDatabase =
        Room.databaseBuilder(ctx, TSRPDatabase::class.java, TSRPDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun userDao(db: TSRPDatabase): UserDao = db.userDao()
    @Provides fun accountDao(db: TSRPDatabase): AccountDao = db.accountDao()
    @Provides fun cardDao(db: TSRPDatabase): CardDao = db.cardDao()
    @Provides fun transactionDao(db: TSRPDatabase): TransactionDao = db.transactionDao()
    @Provides fun beneficiaryDao(db: TSRPDatabase): BeneficiaryDao = db.beneficiaryDao()
    @Provides fun notificationDao(db: TSRPDatabase): NotificationDao = db.notificationDao()

    @Provides @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    @Provides @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    @Provides @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(com.tsrp.bank.BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides @Singleton
    fun provideApi(retrofit: Retrofit): TSRPApi = retrofit.create(TSRPApi::class.java)
}