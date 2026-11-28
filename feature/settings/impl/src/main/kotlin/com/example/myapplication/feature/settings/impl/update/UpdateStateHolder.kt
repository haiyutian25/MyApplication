package com.example.myapplication.feature.settings.impl.update

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The one state of the in-app update flow, shared by the screens that can start it.
 *
 * The settings screen and the about screen are two ways into the same check, so they must not each
 * keep a copy of it: a check started on one is the check the other shows. This holder is where that
 * state lives. It holds nothing else — it starts no work and runs no coroutine — the ViewModels run
 * the checks and hand the results back through [reduce], so the state still only changes through
 * [updateReducer].
 */
@Singleton
class UpdateStateHolder @Inject constructor() {

    private val mutableState: MutableStateFlow<UpdateState> = MutableStateFlow(UpdateState())

    /**
     * The state of the flow, as it currently is.
     */
    val state: StateFlow<UpdateState> = mutableState.asStateFlow()

    /**
     * Applies [event] to the state through the reducer.
     */
    fun reduce(event: UpdateUiEvent) {
        mutableState.value = updateReducer.reduce(state = mutableState.value, event = event)
    }
}
