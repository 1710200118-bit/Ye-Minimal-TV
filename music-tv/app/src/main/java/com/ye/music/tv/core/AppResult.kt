package com.ye.music.tv.core

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}
sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Content<T>(val data: T) : UiState<T>
    data class Empty(val message: String) : UiState<Nothing>
    data class Error(val error: AppError) : UiState<Nothing>
}
enum class ErrorType {
    NETWORK, TIMEOUT, NO_DATA, INVALID_RESPONSE, SOURCE_UNAVAILABLE,
    PLAYBACK_RESTRICTED, PLAYBACK_FAILED, STORAGE, UNKNOWN
}
data class AppError(val type: ErrorType, val message: String, val sourceId: String? = null, val cause: Throwable? = null)
object AppLog {
    fun info(tag: String, message: String) = android.util.Log.i(tag, message)
    fun warn(tag: String, message: String, error: Throwable? = null) = android.util.Log.w(tag, message, error)
    fun error(tag: String, message: String, error: Throwable? = null) = android.util.Log.e(tag, message, error)
}