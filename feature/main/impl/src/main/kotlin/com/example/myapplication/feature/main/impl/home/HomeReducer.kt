package com.example.myapplication.feature.main.impl.home

import com.example.myapplication.ui.platform.mvi.Reducer

/**
 * The largest count the home screen keeps before it is done.
 */
internal const val MAX_COUNT = 3

/**
 * The state transitions of the home screen.
 *
 * There is only one thing that can happen to the count, but it is written as a reducer so that the
 * rule — how far the count can go — is in one place and can be tested by calling it.
 */
internal val homeReducer = Reducer<HomeState, HomeUiEvent> { state, event ->
    when (event) {
        HomeUiEvent.IncrementClicked -> state.copy(count = state.count + 1)
    }
}

/**
 * Whether [HomeState] has counted as far as it goes.
 */
internal fun HomeState.isComplete(): Boolean = count >= MAX_COUNT
