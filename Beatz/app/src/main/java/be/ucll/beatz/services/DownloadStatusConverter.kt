package be.ucll.beatz.services

import androidx.room.TypeConverter
import be.ucll.beatz.models.DownloadStatus

class DownloadStatusConverter {
    @TypeConverter
    fun fromStatus(status: DownloadStatus?): String? = status?.name

    @TypeConverter
    fun toStatus(value: String?): DownloadStatus = value?.let { DownloadStatus.valueOf(it) } ?: DownloadStatus.IDLE
}
