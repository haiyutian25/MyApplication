package com.example.myapplication.core.logger

/**
 * The one place the app writes logs.
 *
 * Everything above the data layer logs through this rather than through a logging library directly,
 * so that what is logged, and how, is a decision of the app rather than of whichever library
 * happened to be at hand. A screen never writes to it: logging is how the app records a failure
 * nobody is there to see, not another way to report one.
 */
interface AppLogger {
    /**
     * Records something that will matter when the app is looked at after the fact.
     */
    fun error(throwable: Throwable, message: String)

    /**
     * Records a failure that has no exception behind it, such as a business rule refusing an
     * operation.
     */
    fun error(message: String)

    /**
     * Records something worth following while the app is being worked on.
     */
    fun warn(message: String)

    /**
     * Records the ordinary course of the app, for when a sequence of events matters.
     */
    fun info(message: String)
}
