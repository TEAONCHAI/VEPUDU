package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.BuildConfig
import com.example.data.local.AppDatabase
import com.example.data.remote.ApiService
import com.example.data.remote.GeminiApiService
import com.example.data.local.SessionManager
import com.example.data.repository.AiRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.CartRepository
import com.example.data.repository.MenuRepository
import com.example.data.repository.RestaurantRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(private val applicationContext: Context) {
    
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "delivery_app.db"
        )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    private val geminiOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.example.com/") // Placeholder for Phase 1
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    private val geminiRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(geminiOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    private val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    private val geminiApiService: GeminiApiService by lazy {
        geminiRetrofit.create(GeminiApiService::class.java)
    }

    val aiRepository: AiRepository by lazy {
        AiRepository(geminiApiService, BuildConfig.GEMINI_API_KEY)
    }

    val restaurantRepository: RestaurantRepository by lazy {
        RestaurantRepository(database.restaurantDao(), apiService)
    }

    val menuRepository: MenuRepository by lazy {
        MenuRepository(database.menuDao(), apiService)
    }

    val cartRepository: CartRepository by lazy {
        CartRepository(database.cartDao())
    }

    val localizationManager: com.example.data.local.LocalizationManager by lazy {
        com.example.data.local.LocalizationManager(applicationContext)
    }

    val sessionManager: SessionManager by lazy {
        SessionManager(applicationContext)
    }

    val userPreferencesRepository: com.example.data.repository.UserPreferencesRepository by lazy {
        com.example.data.repository.UserPreferencesRepository(sessionManager)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(sessionManager)
    }

    val userRepository: com.example.data.repository.UserRepository by lazy {
        com.example.data.repository.UserRepository(database.userDao())
    }

    val orderRepository: com.example.data.repository.OrderRepository by lazy {
        com.example.data.repository.OrderRepository(database.orderDao())
    }

    val placesRepository: com.example.data.repository.PlacesRepository by lazy {
        com.example.data.repository.PlacesRepository(applicationContext)
    }

    val networkMonitor: com.example.util.NetworkMonitor by lazy {
        com.example.util.NetworkMonitor(applicationContext)
    }

    val remoteConfigManager: com.example.util.RemoteConfigManager by lazy {
        com.example.util.RemoteConfigManager()
    }

    val securityManager: com.example.util.SecurityManager by lazy {
        com.example.util.SecurityManager(applicationContext)
    }

    val orderSyncManager: com.example.util.OrderSyncManager by lazy {
        com.example.util.OrderSyncManager(networkMonitor, orderRepository)
    }
}
