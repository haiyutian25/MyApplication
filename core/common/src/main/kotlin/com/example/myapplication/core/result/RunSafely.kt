package com.example.myapplication.core.result

import kotlinx.coroutines.CancellationException

/**
 * Runs [block] and returns its outcome as a [Result], without swallowing cancellation.
 *
 * The standard library's `runCatching` catches everything, `CancellationException` included. That
 * is wrong in a coroutine: a cancelled coroutine is being torn down on purpose, and turning that
 * into a failed `Result` makes the caller report an error for work that was simply stopped. This
 * runs the block the same way but rethrows cancellation, so it propagates the way the coroutine
 * machinery expects.
 *
 * Use this instead of `runCatching` anywhere the block can suspend.
 */
inline fun <T> runSafely(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (@Suppress("TooGenericExceptionCaught") error: Throwable) {
    // Catching everything is the point: the outcome of any failure is what the caller reads, and a
    // failure nobody classified is still a failure rather than a crash.
    Result.failure(error)
}
