package com.example.myapplication.feature.main.impl.onboarding

import com.example.myapplication.ui.platform.mvi.Reducer

/**
 * The state transitions of the introduction.
 *
 * The step index is bounded by the number of steps, so the reducer needs to know it: it is passed
 * in rather than read from the resource list, so that the transition can be tested with any number
 * of steps.
 *
 * @param stepCount how many steps the introduction has.
 */
internal fun onboardingReducer(stepCount: Int): Reducer<OnboardingState, OnboardingUiEvent> =
    Reducer { state, event ->
        when (event) {
            OnboardingUiEvent.NextStepClicked -> state.copy(
                currentStepIndex = (state.currentStepIndex + 1).coerceAtMost(stepCount - 1),
            )
            OnboardingUiEvent.PreviousStepClicked -> state.copy(
                currentStepIndex = (state.currentStepIndex - 1).coerceAtLeast(0),
            )
            is OnboardingUiEvent.ThemeSelected -> state.copy(appTheme = event.appTheme)
            is OnboardingUiEvent.ThemeChanged -> state.copy(appTheme = event.appTheme)
            // Leaving the introduction is not a state change of its own: it is the end of the
            // flow, and the screen that hosts it is replaced.
            OnboardingUiEvent.Finished -> state
        }
    }
