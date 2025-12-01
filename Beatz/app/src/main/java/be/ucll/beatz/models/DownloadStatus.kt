package be.ucll.beatz.models

enum class DownloadStatus {
    IDLE, // Not started or removed
    DOWNLOADING, // In progress
    PAUSED, // Paused by user
    COMPLETED, // Successfully completed
    FAILED // Failed due to error
}