package com.example.myapplication.feature.main.impl.onboarding

import com.example.myapplication.domain.model.AppTheme
import com.example.myapplication.ui.platform.mvi.UiEvent
import com.example.myapplication.ui.platform.mvi.UiState

/**
 * The state of the introduction: which step is being shown and the theme picked so far.
 */
data class OnboardingState(
    val currentStepIndex: Int = 0,
    val appTheme: AppTheme = AppTheme.DEFAULT,
) : UiState {
    /**
     * Whether [currentStepIndex] is the last step of [stepCount] steps.
     */
    fun isLastStep(stepCount: Int): Boolean = currentStepIndex >= stepCount - 1
}

/**
 * What can happen on the introduction.
 */
sealed interface OnboardingUiEvent : UiEvent {
    /**
     * The user has moved on to the next step.
     */
    data object NextStepClicked : OnboardingUiEvent

    /**
     * The user has moved back to the previous step.
     */
    data object PreviousStepClicked : OnboardingUiEvent

    /**
     * The user has picked the theme the app should be drawn in.
     */
    data class ThemeSelected(val appTheme: AppTheme) : OnboardingUiEvent

    /**
     * The user has left the introduction, by finishing it or by skipping it.
     */
    data object Finished : OnboardingUiEvent

    /**
     * The theme has changed in the data layer, so the step that offers it is drawn with the new
     * one.
     */
    data class ThemeChanged(val appTheme: AppTheme) : OnboardingUiEvent
}
