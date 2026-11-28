package com.example.myapplication.domain.error

/**
 * The one error model of the app.
 *
 * The data layer turns the exceptions of the libraries it wraps into one of these, the domain layer
 * passes them on inside an [AppResult], and the presentation layer decides how each kind is shown.
 * Nothing above the data layer has to know which library failed, or read an exception.
 */
sealed class AppError(
    /**
     * What is known about the failure, for the log and, where it is meaningful, for the user.
     */
    open val detail: String? = null,
) {
    /**
     * A request could not reach its server, or the server could not answer it.
     */
    data class Network(override val detail: String? = null) : AppError(detail = detail)

    /**
     * The request was refused because the user is not, or is no longer, signed in.
     */
    data class Authentication(override val detail: String? = null) : AppError(detail = detail)

    /**
     * A value the user supplied did not pass the rules of the business.
     */
    data class Validation(override val detail: String? = null) : AppError(detail = detail)

    /**
     * Data could not be read from, or written to, the local store.
     */
    data class Database(override val detail: String? = null) : AppError(detail = detail)

    /**
     * The business refused the operation for a reason that is not about the transport or the
     * storage, such as there being no newer build to download.
     */
    data class Business(override val detail: String) : AppError(detail = detail)

    /**
     * A failure that does not fall into any of the kinds above.
     */
    data class Unknown(override val detail: String? = null) : AppError(detail = detail)
}
