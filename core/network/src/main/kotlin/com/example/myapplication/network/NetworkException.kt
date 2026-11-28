package com.example.myapplication.network

/**
 * A request to the publishing service that did not succeed.
 *
 * The network layer raises this instead of letting the HTTP library's own exception through, so
 * that the layer above does not have to know which library made the request in order to tell what
 * went wrong.
 */
class NetworkException(
    val statusCode: Int? = null,
    override val message: String? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {

    /**
     * Whether the request was refused for being unauthenticated, or for being made too often with
     * no credentials.
     */
    val isRefused: Boolean
        get() = statusCode == STATUS_UNAUTHORIZED || statusCode == STATUS_FORBIDDEN

    /**
     * The HTTP status codes the app tells apart when a request fails.
     */
    companion object {
        /**
         * The request was not authenticated.
         */
        const val STATUS_UNAUTHORIZED = 401

        /**
         * The request was refused, for being unauthenticated or for coming too often.
         */
        const val STATUS_FORBIDDEN = 403

        /**
         * The resource the request asked for does not exist.
         */
        const val STATUS_NOT_FOUND = 404
    }
}
