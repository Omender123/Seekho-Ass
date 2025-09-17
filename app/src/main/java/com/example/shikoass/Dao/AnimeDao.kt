package com.example.shikoass.Dao


import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.shikoass.DataModels.Anime

@Dao
interface AnimeDao {

    @Query("SELECT * FROM anime ORDER BY score DESC")
    fun getAllAnime(): LiveData<List<Anime>>

    @Query("SELECT * FROM anime WHERE malId = :animeId")
    suspend fun getAnimeById(animeId: Int): Anime?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnime(anime: Anime)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAnime(animeList: List<Anime>)

    @Delete
    suspend fun deleteAnime(anime: Anime)

    @Query("DELETE FROM anime")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM anime")
    suspend fun getCount(): Int
}