package com.example.di

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.network.FinancialDataRepository
import com.example.data.network.YahooFinanceService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

interface AppContainer {
    val repository: FinancialDataRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    private val baseUrl = "https://query1.finance.yahoo.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
         level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val yahooFinanceService: YahooFinanceService by lazy {
        retrofit.create(YahooFinanceService::class.java)
    }

    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    override val repository: FinancialDataRepository by lazy {
        FinancialDataRepository(
            portfolioDao = database.portfolioDao(),
            indicatorDao = database.indicatorDao(),
            yahooFinanceService = yahooFinanceService
        )
    }
}
