package com.example.shikoass.ApiService

import com.example.shikoass.DataModels.AnimeDetailResponse
import com.example.shikoass.DataModels.AnimeListResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface  JikanApiService {

    @GET("top/anime")
    suspend fun getTopAnime(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 25
    ): Response<AnimeListResponse>

    @GET("anime/{id}")
    suspend fun getAnimeDetail(
        @Path("id") animeId: Int
    ): Response<AnimeDetailResponse>
}