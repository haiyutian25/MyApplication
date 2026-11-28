package com.example.myapplication.feature.main.impl.rootnav

import com.example.myapplication.ui.platform.mvi.UiEffect
import com.example.myapplication.ui.platform.mvi.UiEvent
import com.example.myapplication.ui.platform.mvi.UiState

/**
 * What the root of the app should currently show.
 */
sealed interface RootNavState : UiState {
    /**
     * The first launch has not been read from disk yet.
     *
     * It is a state of its own rather than an assumed answer, so that the root does not show the
     * introduction to a returning user or the home screen to a new one before it knows which.
     */
    data object Loading : RootNavState

    /**
     * The app is showing the introduction, because this is the first launch.
     */
    data object Onboarding : RootNavState

    /**
     * The app has been introduced, and is showing the home screen.
     */
    data object Home : RootNavState
}

/**
 * What can happen to the root of the app.
 */
sealed interface RootNavUiEvent : UiEvent {
    /**
     * The user has finished the introduction.
     */
    data object OnboardingFinished : RootNavUiEvent
}

/**
 * What the root of the app asks its host to do.
 */
sealed interface RootNavUiEffect : UiEffect {
    /**
     * The introduction is over, so the host should replace it with the home screen.
     */
    data object NavigateToHome : RootNavUiEffect
}
