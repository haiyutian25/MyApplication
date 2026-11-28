package com.example.myapplication.testing

import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtensionContext

/**
 * The fixtures themselves.
 *
 * They are test code that other tests depend on, so a mistake here would surface as a confusing
 * failure elsewhere. What is worth checking is the behaviour every ViewModel test relies on: work
 * started on the main dispatcher actually runs, and a checked dispatcher does not run it until the
 * test asks it to.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TestFixturesTest {

    // The extension reads nothing from the context; it only has to be a valid instance.
    private val context: ExtensionContext = mockk(relaxed = true)

    @Test
    fun `work started on the main dispatcher runs once the extension is in place`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val extension = MainDispatcherExtension(dispatcher = dispatcher)
        var ran = false

        try {
            extension.beforeEach(context)
            launch(Dispatchers.Main) { ran = true }
        } finally {
            extension.afterEach(context)
        }

        assertTrue(ran, "work on Dispatchers.Main did not run")
    }

    @Test
    fun `a controlled dispatcher holds work back until the test advances it`() = runTest {
        val controlled = StandardTestDispatcher(testScheduler)
        val extension = MainDispatcherExtension(dispatcher = controlled)
        var ran = false

        try {
            extension.beforeEach(context)
            launch(Dispatchers.Main) { ran = true }

            assertEquals(false, ran, "work ran before the test advanced the dispatcher")

            controlled.scheduler.advanceUntilIdle()
        } finally {
            extension.afterEach(context)
        }

        assertTrue(ran, "work did not run after the dispatcher was advanced")
    }

    @Test
    fun `the silent logger accepts every level without writing anything`() {
        SilentAppLogger.error(IllegalStateException("boom"), "message")
        SilentAppLogger.error("message")
        SilentAppLogger.warn("message")
        SilentAppLogger.info("message")
    }
}
