package be.ucll.beatz.services

import be.ucll.beatz.models.Song
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

private const val BASE_URL =
    "https://ljwuuingiufvyscnwdac.supabase.co/rest/v1/"

const val API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imxqd3V1aW5naXVmdnlzY253ZGFjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjAyOTIzMDEsImV4cCI6MjA3NTg2ODMwMX0.vHTQSDt90ayNYCR33SlsHGXSkAjYogKqRi67MogryiY"
private val json = Json { ignoreUnknownKeys = true }

private val retrofit = Retrofit.Builder()
    .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
    .baseUrl(BASE_URL)
    .build()
interface SongApiService {
    @GET("songs")
    suspend fun getSong(
        @Query("id") id: String, // e.g. "eq.5"
        @Query("select") select: String = "*", // get all columns
        @Header("apikey") apiKey: String = API_KEY,
        @Header("Authorization") auth: String = "Bearer $API_KEY",
        @Header("Accept") accept: String = "application/json"
    ): List<Song>

    @GET("songs")
    suspend fun getSongs(
        @Query("select") select: String = "*",
        @Query("limit") limit: String,
        @Header("apikey") apiKey: String = API_KEY,
        @Header("Authorization") auth: String = "Bearer $API_KEY",
        @Header("Accept") accept: String = "application/json"
    ): List<Song>
}
object SongApi {
    val retrofitService : SongApiService by lazy {
        retrofit.create(SongApiService::class.java)
    }
}