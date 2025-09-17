package com.example.shikoass.Repositories

import androidx.lifecycle.LiveData
import com.example.shikoass.Dao.AnimeDao
import com.example.shikoass.DataModels.Anime
import com.example.shikoass.Utils.NetworkUtils
import com.example.shikoass.Utils.RemoteDataSource
import com.example.shikoass.Utils.Resource
import dagger.hilt.android.scopes.ActivityRetainedScoped
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@ActivityRetainedScoped
class AnimeRepository @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val animeDao: AnimeDao,
    private val networkUtils: NetworkUtils
) {

    fun getAllAnime(): LiveData<List<Anime>> = animeDao.getAllAnime()

    suspend fun refreshAnime(): Resource<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                if (networkUtils.isNetworkAvailable()) {
                    val response = remoteDataSource.getAnimeList(1,25)
                    if (response.isSuccessful && response.body() != null) {
                        val animeList = response.body()!!.data
                        animeDao.insertAllAnime(animeList)
                        Resource.Success(Unit)
                    } else {
                        Resource.Error("Failed to fetch anime list")
                    }
                } else {
                    Resource.Error("No internet connection")
                }
            } catch (e: Exception) {
                Resource.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    suspend fun getAnimeDetail(animeId: Int): Resource<Anime> {
        return withContext(Dispatchers.IO) {
            try {
                // First check local database
                val cachedAnime = animeDao.getAnimeById(animeId)

                if (networkUtils.isNetworkAvailable()) {
                    // Fetch from API if online
                    val response = remoteDataSource.getAnimeDetail(animeId)
                    if (response.isSuccessful && response.body() != null) {
                        val anime = response.body()!!.data
                        animeDao.insertAnime(anime)
                        Resource.Success(anime)
                    } else {
                        // Fallback to cached data if API fails
                        if (cachedAnime != null) {
                            Resource.Success(cachedAnime)
                        } else {
                            Resource.Error("Failed to fetch anime details")
                        }
                    }
                } else {
                    // Use cached data when offline
                    if (cachedAnime != null) {
                        Resource.Success(cachedAnime)
                    } else {
                        Resource.Error("No internet connection and no cached data available")
                    }
                }
            } catch (e: Exception) {
                // Fallback to cached data on exception
                val cachedAnime = animeDao.getAnimeById(animeId)
                if (cachedAnime != null) {
                    Resource.Success(cachedAnime)
                } else {
                    Resource.Error(e.message ?: "Unknown error occurred")
                }
            }
        }
    }

    suspend fun hasLocalData(): Boolean {
        return withContext(Dispatchers.IO) {
            animeDao.getCount() > 0
        }
    }
}
