package com.example.ctis487_project.data.remote

import retrofit2.http.GET
import retrofit2.http.Url

interface WordApi {

    @GET
    suspend fun getWords(@Url url: String): WordResponse
}
