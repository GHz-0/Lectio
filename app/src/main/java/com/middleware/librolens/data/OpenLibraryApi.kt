package com.middleware.librolens.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("works/{workId}/editions.json")
    suspend fun editions(@Path("workId") workId: String): OpenLibraryEditionsResponse

    @GET("search.json")
    suspend fun search(
        @Query("q") query: String,
        @Query("limit") limit: Int = 30,
        @Query("fields") fields: String =
            "key,title,author_name,first_publish_year,isbn,number_of_pages_median,language,subject,cover_i,first_sentence",
    ): OpenLibrarySearchResponse

    companion object {
        fun create(): OpenLibraryApi = Retrofit.Builder()
            .baseUrl("https://openlibrary.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenLibraryApi::class.java)
    }
}

data class OpenLibrarySearchResponse(
    @SerializedName("docs") val books: List<OpenLibraryBookDto> = emptyList(),
)

data class OpenLibraryBookDto(
    val key: String = "",
    val title: String = "",
    @SerializedName("author_name") val authors: List<String> = emptyList(),
    @SerializedName("first_publish_year") val year: Int? = null,
    val isbn: List<String> = emptyList(),
    @SerializedName("number_of_pages_median") val pages: Int? = null,
    val language: List<String> = emptyList(),
    val subject: List<String> = emptyList(),
    @SerializedName("cover_i") val coverId: Long? = null,
    @SerializedName("first_sentence") val firstSentences: List<String> = emptyList(),
)

data class OpenLibraryEditionsResponse(
    val entries: List<OpenLibraryEditionDto> = emptyList(),
)

data class OpenLibraryEditionDto(
    val publishers: List<String> = emptyList(),
    @SerializedName("publish_date") val publishDate: String? = null,
    val languages: List<OpenLibraryReferenceDto> = emptyList(),
    @SerializedName("number_of_pages") val pages: Int? = null,
)

data class OpenLibraryReferenceDto(val key: String = "")
