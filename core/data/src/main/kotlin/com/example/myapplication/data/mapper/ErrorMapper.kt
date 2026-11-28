package com.example.myapplication.data.mapper

import com.example.myapplication.core.logger.AppLogger
import com.example.myapplication.domain.error.AppError
import com.example.myapplication.network.NetworkException
import com.example.myapplication.network.NetworkException.Companion.STATUS_NOT_FOUND
import java.io.IOException
import javax.inject.Inject

/**
 * Turns the failures of the libraries the data layer wraps into the app's one error model.
 *
 * This is the only place that knows which library failed: everything above the data layer reads an
 * [AppError], and the presentation layer decides how each kind of failure is shown.
 *
 * A failure it cannot classify is also the one failure nobody can act on, so that is where it is
 * written to the log: a kind the app understands can be shown to the user, an unknown one has to be
 * found afterwards.
 */
class ErrorMapper @Inject constructor(
    private val logger: AppLogger,
) {

    /**
     * The [AppError] that describes [throwable].
     */
    fun toAppError(throwable: Throwable): AppError = when (throwable) {
        is NetworkException -> when {
            throwable.isRefused -> AppError.Authentication(detail = throwable.message)
            throwable.statusCode == STATUS_NOT_FOUND -> AppError.Business(
                detail = throwable.message ?: "The published build could not be found",
            )
            else -> AppError.Network(detail = throwable.message)
        }
        is IOException -> AppError.Network(detail = throwable.message)
        is IllegalArgumentException -> AppError.Validation(detail = throwable.message)
        else -> {
            logger.error(throwable, "Unclassified failure while reading the published releases")
            AppError.Unknown(detail = throwable.message)
        }
    }
}
