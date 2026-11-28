package com.example.myapplication.ui.platform.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * The base of every ViewModel of the app, organised around unidirectional data flow.
 *
 * A screen holds one [State], reports every interaction as an [Event], and receives one-shot
 * [Effect]s. The ViewModel is the only place the state changes, and it changes it in one of two
 * ways:
 *
 * - Through a [Reducer], when the state has several branches and its transitions are worth testing
 *   on their own. The reducer is a pure function, so all of the state's transitions are in one
 *   place.
 * - Directly, with [updateState], when the state is simple enough that a reducer would be a
 *   wrapper around a single `copy`.
 *
 * Work that has to wait — a request, a download — is started with [launch], and the result is
 * applied with [updateState] or [sendEffect] once it arrives.
 *
 * State is written from whichever thread the work reports on, which is why [updateState] assigns
 * through the [MutableStateFlow] rather than through a plain field: the flow is safe to write from
 * any thread, so a caller that reports progress from a background thread — a download reading its
 * bytes on an IO dispatcher, for instance — does not have to hop back to the main thread first.
 *
 * @param S the state of the screen.
 * @param E the events the screen reports.
 * @param F the one-shot effects the screen emits.
 */
abstract class MviViewModel<S : UiState, E : UiEvent, F : UiEffect>(
    initialState: S,
) : ViewModel() {

    private val mutableState: MutableStateFlow<S> = MutableStateFlow(initialState)

    private val effectChannel: Channel<F> = Channel(
        capacity = Channel.BUFFERED,
        onBufferOverflow = BufferOverflow.SUSPEND,
    )

    /**
     * The state of the screen, as the latest value the screen should render.
     */
    protected val state: S get() = mutableState.value

    /**
     * The state of the screen, as a flow the screen collects for as long as it is on screen.
     */
    val stateFlow: StateFlow<S> = mutableState.asStateFlow()

    /**
     * The one-shot effects of the screen. Each effect is delivered to a single collector.
     */
    val effectFlow: Flow<F> = effectChannel.receiveAsFlow()

    /**
     * Handles a single [event].
     *
     * Called on the main thread for every event the screen reports, in the order they arrive.
     */
    protected abstract fun handleEvent(event: E)

    /**
     * Applies [event] as a state transition. The screen calls this to report what happened.
     */
    fun onEvent(event: E) {
        handleEvent(event)
    }

    /**
     * Replaces the state with the result of [transform], applied to the state as it is now.
     *
     * [transform] is expected to be pure; work that has to wait belongs in [launch].
     */
    protected fun updateState(transform: (S) -> S) {
        mutableState.value = transform(mutableState.value)
    }

    /**
     * Replaces the state with the one [reducer] computes for [event].
     */
    protected fun reduce(reducer: Reducer<S, E>, event: E) {
        updateState { current -> reducer.reduce(state = current, event = event) }
    }

    /**
     * Sends [effect] to the screen. An effect is delivered once, and only to a screen that is
     * collecting it.
     */
    protected fun sendEffect(effect: F) {
        effectChannel.trySend(effect)
    }

    /**
     * Runs [block] as a piece of work of the ViewModel.
     */
    protected fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}
