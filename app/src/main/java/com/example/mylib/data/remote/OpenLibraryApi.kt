package com.example.mylib.data.remote

import com.example.mylib.data.model.OpenLibraryResponse
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Streaming
import retrofit2.http.Url

interface OpenLibraryApi {
    // Endpoint tìm kiếm: https://openlibrary.org/search.json?q=keyword
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20 // Giới hạn 20 kết quả demo
    ): OpenLibraryResponse

    @Streaming
    @GET
    suspend fun downloadFile(@Url fileUrl: String): ResponseBody
}