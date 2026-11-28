package com.example.myapplication.feature.main.impl.home

import com.example.myapplication.ui.platform.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Manages the state and behavior of the home screen.
 *
 * The count is changed only by [homeReducer], and the one-shot navigation is sent as an effect
 * rather than kept in the state: it happens once and is not something the screen is drawn from.
 */
@HiltViewModel
class HomeViewModel @Inject constructor() : MviViewModel<HomeState, HomeUiEvent, HomeUiEffect>(
    initialState = HomeState(),
) {
    override fun handleEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.IncrementClicked -> handleIncrementClicked()
        }
    }

    private fun handleIncrementClicked() {
        reduce(reducer = homeReducer, event = HomeUiEvent.IncrementClicked)
        if (state.isComplete()) {
            sendEffect(effect = HomeUiEffect.NavigateBack)
        }
    }
}
