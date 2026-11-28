package com.example.myapplication.domain.error

/**
 * The result of a business operation that can fail in a way the caller is expected to handle.
 *
 * The domain layer never throws across its boundary: an operation that can fail returns one of
 * these, so that the presentation layer handles a failure it can understand instead of catching an
 * exception it cannot.
 */
sealed interface AppResult<out T> {
    /**
     * The operation succeeded with [data].
     */
    data class Success<T>(val data: T) : AppResult<T>

    /**
     * The operation failed with [error].
     */
    data class Failure(val error: AppError) : AppResult<Nothing>
}

/**
 * Transforms the data of a successful result, keeping a failure as it is.
 */
inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(data = transform(data))
    is AppResult.Failure -> this
}

/**
 * The data of a successful result, or `null` when it failed.
 */
fun <T> AppResult<T>.dataOrNull(): T? = when (this) {
    is AppResult.Success -> data
    is AppResult.Failure -> null
}

/**
 * The error of a failed result, or `null` when it succeeded.
 */
fun <T> AppResult<T>.errorOrNull(): AppError? = when (this) {
    is AppResult.Success -> null
    is AppResult.Failure -> error
}
