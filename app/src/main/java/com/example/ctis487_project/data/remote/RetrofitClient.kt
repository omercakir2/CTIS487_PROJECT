package com.example.ctis487_project.data.remote

import android.R.attr.level
import com.example.ctis487_project.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.getValue

/** Single Retrofit instance for the app. */
object RetrofitClient {

    // Retrofit requires a base URL; the real address is given per request via @Url.
    private const val BASE_URL = "https://www.jsonkeeper.com/"

    // TODO(Enes): upload app/src/main/assets/words.json to jsonkeeper / jsonbin and
    // paste the address here exactly as the site shows it (no trailing slash needed).
    // While it is a placeholder the request fails and the repository falls back
    // to the bundled copy, so the game still works.
    const val WORDS_URL = "https://jsonkeeper.com/b/JTAEN"

    private val okHttp: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(
                HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
            )
        }
        builder.build()
    }

    val wordApi: WordApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WordApi::class.java)
    }
}
