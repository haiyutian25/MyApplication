package com.example.myapplication.ui.platform.mvi

/**
 * Pure state transition of a screen: [reduce] takes the state as it is and an event, and returns
 * the state that event leads to.
 *
 * A reducer performs no side effects — it does not call a network, a database, or a navigation —
 * which is what makes it the one place a screen's state changes, and what makes it testable by
 * calling it with a state and an event and comparing the result.
 *
 * A screen whose state is simple enough to change directly in the ViewModel does not need one.
 */
fun interface Reducer<S : UiState, E : UiEvent> {
    /**
     * The state that follows [state] when [event] arrives.
     */
    fun reduce(state: S, event: E): S
}
