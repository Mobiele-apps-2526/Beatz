package be.ucll.beatz.services

import be.ucll.beatz.models.Song
import be.ucll.beatz.utils.SupabaseConstants
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

private const val BASE_URL =
    "https://ljwuuingiufvyscnwdac.supabase.co"
private val retrofit = Retrofit.Builder()
    .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
    .baseUrl(BASE_URL)
    .build()
interface SongApiService {
    @GET("songs")
    suspend fun getSongs(
        @Header("apikey") apiKey: String = SupabaseConstants.API_KEY,
        @Header("Authorization") auth: String = "Bearer ${SupabaseConstants.API_KEY}"
    ): List<Song>
    @GET("songs/{id}")
    suspend fun getSong(
        @Path("id") id : String,
        @Header("apikey") apiKey: String = SupabaseConstants.API_KEY,
        @Header("Authorization") auth: String = "Bearer ${SupabaseConstants.API_KEY}"
        ): Song
}
object SongApi {
    val retrofitService : SongApiService by lazy {
        retrofit.create(SongApiService::class.java)
    }
}