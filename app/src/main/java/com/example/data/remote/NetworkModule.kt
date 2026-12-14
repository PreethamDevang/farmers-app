package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    const val OPEN_METEO_BASE_URL = "https://api.open-meteo.com/"
    const val DATA_GOV_BASE_URL = "https://api.data.gov.in/"

    fun createMoshi(): Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    fun createOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    fun createOpenMeteoApi(
        baseUrl: String = OPEN_METEO_BASE_URL,
        client: OkHttpClient = createOkHttpClient(),
        moshi: Moshi = createMoshi()
    ): OpenMeteoApi {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoApi::class.java)
    }

    fun createAgmarknetApi(
        baseUrl: String = DATA_GOV_BASE_URL,
        client: OkHttpClient = createOkHttpClient(),
        moshi: Moshi = createMoshi()
    ): AgmarknetApi {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AgmarknetApi::class.java)
    }
}
