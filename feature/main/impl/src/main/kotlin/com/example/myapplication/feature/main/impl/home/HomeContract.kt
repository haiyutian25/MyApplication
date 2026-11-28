package com.example.myapplication.feature.main.impl.home

import com.example.myapplication.ui.platform.mvi.UiEffect
import com.example.myapplication.ui.platform.mvi.UiEvent

/**
 * What can happen on the home screen.
 */
sealed interface HomeUiEvent : UiEvent {
    /**
     * The user has asked for the count to go up by one.
     */
    data object IncrementClicked : HomeUiEvent
}

/**
 * What the home screen asks its host to do, beyond drawing itself.
 */
sealed interface HomeUiEffect : UiEffect {
    /**
     * The count has reached the point at which the screen is done, so its host should go back.
     */
    data object NavigateBack : HomeUiEffect
}
