package com.example.myapplication.core.logger

import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The app's logger, written through Timber.
 *
 * Timber is planted once, by the `Application`, and is silent until it is: the release build does
 * not plant a tree at all, so nothing written here reaches the device.
 */
@Singleton
class TimberAppLogger @Inject constructor() : AppLogger {
    override fun error(throwable: Throwable, message: String) {
        Timber.e(throwable, message)
    }

    override fun error(message: String) {
        Timber.e(message)
    }

    override fun warn(message: String) {
        Timber.w(message)
    }

    override fun info(message: String) {
        Timber.i(message)
    }
}
