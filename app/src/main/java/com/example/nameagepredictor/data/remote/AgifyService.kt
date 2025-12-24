package com.example.nameagepredictor.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface AgifyService {
    @GET("/")
    suspend fun predictAge(@Query("name") name: String): AgifyResponse

    companion object {
        const val BASE_URL = "https://api.agify.io"
    }
}
