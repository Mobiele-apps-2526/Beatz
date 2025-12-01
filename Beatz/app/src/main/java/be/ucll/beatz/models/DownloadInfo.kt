package be.ucll.beatz.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadInfo(
    @PrimaryKey val songId: Int,
    val localPath: String?,           // local file path if downloaded
    val status: DownloadStatus = DownloadStatus.IDLE,
    val error: String? = null
)