package com.example.shikoass.Utils

import androidx.room.TypeConverter
import com.example.shikoass.DataModels.Aired
import com.example.shikoass.DataModels.Genre
import com.example.shikoass.DataModels.Images
import com.example.shikoass.DataModels.Studio
import com.example.shikoass.DataModels.Trailer
import com.google.common.reflect.TypeToken
import com.google.gson.Gson


class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromImages(images: Images?): String? {
        return gson.toJson(images)
    }

    @TypeConverter
    fun toImages(imagesString: String?): Images? {
        return if (imagesString == null) null else gson.fromJson(imagesString, Images::class.java)
    }

    @TypeConverter
    fun fromTrailer(trailer: Trailer?): String? {
        return gson.toJson(trailer)
    }

    @TypeConverter
    fun toTrailer(trailerString: String?): Trailer? {
        return if (trailerString == null) null else gson.fromJson(trailerString, Trailer::class.java)
    }

    @TypeConverter
    fun fromGenreList(genres: List<Genre>?): String? {
        return gson.toJson(genres)
    }

    @TypeConverter
    fun toGenreList(genresString: String?): List<Genre>? {
        return if (genresString == null) null else {
            val type = object : TypeToken<List<Genre>>() {}.type
            gson.fromJson(genresString, type)
        }
    }

    @TypeConverter
    fun fromStudioList(studios: List<Studio>?): String? {
        return gson.toJson(studios)
    }

    @TypeConverter
    fun toStudioList(studiosString: String?): List<Studio>? {
        return if (studiosString == null) null else {
            val type = object : TypeToken<List<Studio>>() {}.type
            gson.fromJson(studiosString, type)
        }
    }

    @TypeConverter
    fun fromAired(aired: Aired?): String? {
        return gson.toJson(aired)
    }

    @TypeConverter
    fun toAired(airedString: String?): Aired? {
        return if (airedString == null) null else gson.fromJson(airedString, Aired::class.java)
    }
}