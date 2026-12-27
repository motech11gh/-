package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class JuzApiResponse(
    val code: Int,
    val status: String,
    val data: JuzApiData,
)

@JsonClass(generateAdapter = true)
data class JuzApiData(
    val number: Int,
    val ayahs: List<AyahApiDto>,
)

@JsonClass(generateAdapter = true)
data class AyahApiDto(
    val number: Int,
    val text: String,
    val surah: SurahApiDto,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int,
)

@JsonClass(generateAdapter = true)
data class SurahApiDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
)

interface AlQuranCloudApi {
    @GET("v1/juz/{juzNumber}/{edition}")
    suspend fun getJuz(
        @Path("juzNumber") juzNumber: Int,
        @Path("edition") edition: String,
    ): JuzApiResponse

    companion object {
        const val BASE_URL = "https://api.alquran.cloud/"
        const val EDITION_UTHMANI = "quran-uthmani"
        const val EDITION_ENGLISH = "en.sahih"

        fun create(): AlQuranCloudApi {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(AlQuranCloudApi::class.java)
        }
    }
}
