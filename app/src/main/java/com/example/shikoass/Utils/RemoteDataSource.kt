package com.example.shikoass.Utils

import com.example.shikoass.ApiService.JikanApiService
import javax.inject.Inject

class RemoteDataSource @Inject
constructor(private val apiService: JikanApiService) {
    suspend fun getAnimeList(page:Int,limit:Int) = apiService.getTopAnime(page, limit)
    suspend fun getAnimeDetail(id:Int) = apiService.getAnimeDetail(id)
}