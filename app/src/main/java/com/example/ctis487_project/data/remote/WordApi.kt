package com.example.ctis487_project.data.remote

import retrofit2.http.GET
import retrofit2.http.Url

/**
 * Retrofit interface. The whole vocabulary JSON is served from one address,
 * so the full URL is passed per request with @Url (see [RetrofitClient.WORDS_URL]).
 * This way the address can be pasted exactly as the hosting site gives it.
 */
interface WordApi {

    @GET
    suspend fun getWords(@Url url: String): WordResponse
}
