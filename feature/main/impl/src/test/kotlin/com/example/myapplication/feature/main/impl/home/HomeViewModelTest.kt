package com.example.myapplication.feature.main.impl.home

import app.cash.turbine.test
import com.example.myapplication.testing.MainDispatcherExtension
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @RegisterExtension
    @JvmField
    val mainDispatcher = MainDispatcherExtension()

    @Test
    fun `initial state should have a count of zero`() = runTest {
        val viewModel = HomeViewModel()

        viewModel.stateFlow.test {
            assertEquals(HomeState(count = 0), awaitItem())
        }
    }

    @Test
    fun `IncrementClicked should raise the count by one`() = runTest {
        val viewModel = HomeViewModel()

        viewModel.stateFlow.test {
            assertEquals(HomeState(count = 0), awaitItem())

            viewModel.onEvent(HomeUiEvent.IncrementClicked)
            assertEquals(HomeState(count = 1), awaitItem())

            viewModel.onEvent(HomeUiEvent.IncrementClicked)
            assertEquals(HomeState(count = 2), awaitItem())
        }
    }

    @Test
    fun `reaching the largest count should send a navigation effect`() = runTest {
        val viewModel = HomeViewModel()

        viewModel.effectFlow.test {
            repeat(3) { viewModel.onEvent(HomeUiEvent.IncrementClicked) }

            assertEquals(HomeUiEffect.NavigateBack, awaitItem())
        }
    }
}

/**
 * The reducer of the home screen, tested on its own: it is a pure function, so it can be checked
 * without a ViewModel and without a dispatcher.
 */
class HomeReducerTest {
    @Test
    fun `incrementing adds one to the count`() {
        val state = HomeState(count = 4)

        val result = homeReducer.reduce(state = state, event = HomeUiEvent.IncrementClicked)

        assertEquals(HomeState(count = 5), result)
    }
}
