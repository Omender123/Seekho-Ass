package com.example.shikoass.DataModels

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "anime")
data class Anime(
    @PrimaryKey
    @SerializedName("mal_id")
    val malId: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("title_english")
    val titleEnglish: String?,

    @SerializedName("episodes")
    val episodes: Int?,

    @SerializedName("score")
    val score: Double?,

    @SerializedName("synopsis")
    val synopsis: String?,

    @SerializedName("images")
    val images: Images?,

    @SerializedName("trailer")
    val trailer: Trailer?,

    @SerializedName("genres")
    val genres: List<Genre>?,

    @SerializedName("studios")
    val studios: List<Studio>?,

    @SerializedName("status")
    val status: String?,

    @SerializedName("aired")
    val aired: Aired?,

    @SerializedName("duration")
    val duration: String?,

    @SerializedName("rating")
    val rating: String?,

    @SerializedName("year")
    val year: Int?
)

data class Images(
    @SerializedName("jpg")
    val jpg: ImageUrls?
)

data class ImageUrls(
    @SerializedName("image_url")
    val imageUrl: String?,
    @SerializedName("small_image_url")
    val smallImageUrl: String?,
    @SerializedName("large_image_url")
    val largeImageUrl: String?
)

data class Trailer(
    @SerializedName("youtube_id")
    val youtubeId: String?,
    @SerializedName("url")
    val url: String?,
    @SerializedName("embed_url")
    val embedUrl: String?
)

data class Genre(
    @SerializedName("mal_id")
    val malId: Int,
    @SerializedName("type")
    val type: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("url")
    val url: String
)

data class Studio(
    @SerializedName("mal_id")
    val malId: Int,
    @SerializedName("type")
    val type: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("url")
    val url: String
)

data class Aired(
    @SerializedName("from")
    val from: String?,
    @SerializedName("to")
    val to: String?,
    @SerializedName("string")
    val string: String?
)

