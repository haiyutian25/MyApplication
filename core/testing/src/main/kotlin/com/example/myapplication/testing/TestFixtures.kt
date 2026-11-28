package com.example.myapplication.testing

import com.example.myapplication.core.logger.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext

/**
 * Puts a test dispatcher in place of Android's main dispatcher, and takes it away afterwards.
 *
 * A ViewModel starts its work on `Dispatchers.Main`, which does not exist outside an Android app,
 * so a test that constructs one fails before it can assert anything. Registering this as a JUnit
 * extension puts an [UnconfinedTestDispatcher] there — one that runs immediately rather than
 * scheduling — so a test can send an event and read the state it produced on the next line.
 *
 * Usage:
 * ```
 * class SomeTest {
 *     @RegisterExtension
 *     val mainDispatcher = MainDispatcherExtension()
 * }
 * ```
 *
 * It is a JUnit 5 extension rather than a base class, so a test class stays free to extend whatever
 * it needs and only what it uses is pulled in.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherExtension(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : BeforeEachCallback, AfterEachCallback {

    override fun beforeEach(context: ExtensionContext) {
        Dispatchers.setMain(dispatcher)
    }

    override fun afterEach(context: ExtensionContext) {
        Dispatchers.resetMain()
    }
}

/**
 * A logger that writes nothing.
 *
 * What a test asserts is the error a mapper produced or the state a ViewModel reached, not whether
 * it was also written down. Using this keeps the test from depending on a logging backend.
 */
object SilentAppLogger : AppLogger {
    override fun error(throwable: Throwable, message: String) = Unit

    override fun error(message: String) = Unit

    override fun warn(message: String) = Unit

    override fun info(message: String) = Unit
}
