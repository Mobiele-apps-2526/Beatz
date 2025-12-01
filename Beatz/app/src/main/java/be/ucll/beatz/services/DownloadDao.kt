package be.ucll.beatz.services

import androidx.room.*
import be.ucll.beatz.models.DownloadInfo

@Dao
interface DownloadDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(downloadInfo: DownloadInfo)

    @Update
    suspend fun update(downloadInfo: DownloadInfo)

    @Query("SELECT * FROM downloads WHERE songId = :id LIMIT 1")
    suspend fun getDownload(id: Int): DownloadInfo?

    @Query("SELECT * FROM downloads")
    suspend fun getAllDownloads(): List<DownloadInfo>
}