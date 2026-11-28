package com.example.myapplication.feature.main.impl.onboarding

import com.example.myapplication.domain.repository.UserPreferencesRepository
import com.example.myapplication.ui.platform.mvi.MviViewModel
import com.example.myapplication.ui.platform.mvi.NoEffect
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Holds the choices the introduction writes: the theme it offers, and the flag that says the app
 * has been introduced and should not be introduced again.
 *
 * The steps themselves are content, not state: they are read from resources and never change, so
 * only how far the flow has come is state.
 *
 * The theme is written through the repository that owns it rather than through a case of its own,
 * because there is no rule between the two but the storage.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) : MviViewModel<OnboardingState, OnboardingUiEvent, NoEffect>(
    initialState = OnboardingState(appTheme = userPreferencesRepository.appTheme),
) {
    /**
     * The steps the flow walks through, in order.
     */
    internal val steps: List<OnboardingStep> = onboardingSteps()

    private val reducer = onboardingReducer(stepCount = steps.size)

    init {
        launch {
            userPreferencesRepository.appThemeFlow.collect { appTheme ->
                onEvent(OnboardingUiEvent.ThemeChanged(appTheme = appTheme))
            }
        }
    }

    override fun handleEvent(event: OnboardingUiEvent) {
        when (event) {
            OnboardingUiEvent.Finished -> handleFinished()
            is OnboardingUiEvent.ThemeSelected -> handleThemeSelected(event)
            else -> reduce(reducer = reducer, event = event)
        }
    }

    private fun handleThemeSelected(event: OnboardingUiEvent.ThemeSelected) {
        // The repository publishes the new theme back to every screen, so the state follows from
        // the same flow the rest of the app reads.
        userPreferencesRepository.setAppTheme(appTheme = event.appTheme)
        reduce(reducer = reducer, event = event)
    }

    private fun handleFinished() {
        userPreferencesRepository.markFirstLaunchComplete()
    }
}
