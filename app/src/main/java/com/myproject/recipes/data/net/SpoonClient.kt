package com.myproject.recipes.data.net

import com.myproject.recipes.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object SpoonClient {

    private const val BASE_URL = "https://api.spoonacular.com/"

    // Adds ?apiKey=... to every request
    private val apiKeyInterceptor = Interceptor { chain ->
        val orig = chain.request()
        val newUrl = orig.url.newBuilder()
            .addQueryParameter("apiKey", BuildConfig.SPOON_API_KEY)
            .build()
        val newReq = orig.newBuilder().url(newUrl).build()
        chain.proceed(newReq)
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(apiKeyInterceptor)
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .client(okHttp)
        .build()

    val api: SpoonApi = retrofit.create(SpoonApi::class.java)
}
