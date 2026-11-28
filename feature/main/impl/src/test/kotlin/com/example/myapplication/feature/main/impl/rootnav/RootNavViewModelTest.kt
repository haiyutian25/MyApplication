package com.example.myapplication.feature.main.impl.rootnav

import app.cash.turbine.test
import com.example.myapplication.testing.MainDispatcherExtension
import com.example.myapplication.domain.model.AppTheme
import com.example.myapplication.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class RootNavViewModelTest {
    @RegisterExtension
    @JvmField
    val mainDispatcher = MainDispatcherExtension()

    @Test
    fun `initial state should be Onboarding when isFirstLaunch is true`() = runTest {
        val viewModel = RootNavViewModel(userPreferencesRepository = FakeRepo(true))

        viewModel.stateFlow.test {
            assertEquals(RootNavState.Onboarding, awaitItem())
        }
    }

    @Test
    fun `initial state should be Home when isFirstLaunch is false`() = runTest {
        val viewModel = RootNavViewModel(userPreferencesRepository = FakeRepo(false))

        viewModel.stateFlow.test {
            assertEquals(RootNavState.Home, awaitItem())
        }
    }

    @Test
    fun `OnboardingFinished should move to Home and ask the host to navigate`() = runTest {
        val viewModel = RootNavViewModel(userPreferencesRepository = FakeRepo(true))

        viewModel.effectFlow.test {
            viewModel.onEvent(RootNavUiEvent.OnboardingFinished)

            assertEquals(RootNavUiEffect.NavigateToHome, awaitItem())
        }

        assertEquals(RootNavState.Home, viewModel.stateFlow.value)
    }

    @Test
    fun `finishing twice asks the host to navigate once`() = runTest {
        val viewModel = RootNavViewModel(userPreferencesRepository = FakeRepo(true))

        viewModel.effectFlow.test {
            viewModel.onEvent(RootNavUiEvent.OnboardingFinished)
            assertEquals(RootNavUiEffect.NavigateToHome, awaitItem())

            viewModel.onEvent(RootNavUiEvent.OnboardingFinished)
            expectNoEvents()
        }
    }
}

private class FakeRepo(initialIsFirstLaunch: Boolean) : UserPreferencesRepository {
    private val theme = MutableStateFlow(AppTheme.DEFAULT)
    private val firstLaunch = MutableStateFlow(initialIsFirstLaunch)

    override val isFirstLaunch: Boolean get() = firstLaunch.value
    override val isFirstLaunchFlow: Flow<Boolean> = firstLaunch.asStateFlow()
    override val appTheme: AppTheme get() = theme.value
    override val appThemeFlow: Flow<AppTheme> = theme.asStateFlow()

    override fun markFirstLaunchComplete() {
        firstLaunch.value = false
    }

    override fun setAppTheme(appTheme: AppTheme) {
        theme.value = appTheme
    }
}
