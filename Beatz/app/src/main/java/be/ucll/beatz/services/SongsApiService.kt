package be.ucll.beatz.services

import be.ucll.beatz.models.Song
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

private const val BASE_URL =
    "https://ljwuuingiufvyscnwdac.supabase.co/rest/v1/"

// WARNING: Storing API keys directly in code is a security risk.
// Consider moving this to your build configuration (build.gradle) and local.properties.
private const val API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imxqd3V1aW5naXVmdnlzY253ZGFjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjAyOTIzMDEsImV4cCI6MjA3NTg2ODMwMX0.vHTQSDt90ayNYCR33SlsHGXSkAjYogKqRi67MogryiY"

private val json = Json { ignoreUnknownKeys = true }

// Create an OkHttp client with an interceptor to add headers
private val httpClient = OkHttpClient.Builder().addInterceptor { chain ->
    val original = chain.request()
    val requestBuilder = original.newBuilder()
        .header("apikey", API_KEY)
        .header("Authorization", "Bearer $API_KEY")
        .header("Accept", "application/json")
    val request = requestBuilder.build()
    chain.proceed(request)
}.build()


private val retrofit = Retrofit.Builder()
    .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
    .baseUrl(BASE_URL)
    .client(httpClient) // Set the custom OkHttp client
    .build()

interface SongApiService {
    @GET("songs")
    suspend fun getSong(
        @Query("id") id: String, // e.g. "eq.5"
        @Query("select") select: String = "*" // get all columns
    ): List<Song>

    @GET("songs")
    suspend fun getSongs(
        @Query("select") select: String = "*",
        @Query("limit") limit: String
    ): List<Song>
}

object SongApi {
    val retrofitService : SongApiService by lazy {
        retrofit.create(SongApiService::class.java)
    }
}