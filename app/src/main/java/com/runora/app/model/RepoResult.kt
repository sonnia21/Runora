package com.runora.app.model

sealed interface RepoResult<out T> {
    data class Success<T>(val value: T) : RepoResult<T>
    data class Failure(val error: RepoError) : RepoResult<Nothing>
}

data class RepoError(
    val code: ErrorCode,
    val fields: Map<String, FieldError> = emptyMap(),
    val entityId: String? = null,
)

enum class ErrorCode {
    VALIDATION_FAILED, NOT_FOUND, WORKOUT_EXISTS, STALE_WIDGET_ACTION, STORAGE_FAILURE,
}

enum class FieldError { REQUIRED, TOO_LONG, OUT_OF_RANGE, INVALID_FORMAT, INVALID_CHOICE }
