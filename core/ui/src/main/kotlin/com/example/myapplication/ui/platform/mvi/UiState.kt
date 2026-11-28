package com.example.myapplication.ui.platform.mvi

/**
 * The complete state of one screen, as the screen renders it.
 *
 * A [UiState] is immutable: the ViewModel replaces it rather than changing it, so that a screen
 * always renders one value that was true at a single moment, and so that a change can be compared
 * with the state before it.
 */
interface UiState

/**
 * Something the user, or the UI itself, did.
 *
 * Every interaction of a screen is one of these: the screen never changes its own state, it reports
 * what happened and lets the ViewModel decide what that means.
 */
interface UiEvent

/**
 * A one-shot side effect, such as a toast or a navigation, that is not part of the state.
 *
 * Effects are consumed exactly once, and are never replayed when the screen is recreated, which is
 * what separates them from state. Leave the screen's effect type as [NoEffect] when it has none.
 */
interface UiEffect

/**
 * The effect type of a screen that has no one-shot effects.
 */
sealed interface NoEffect : UiEffect

/**
 * The event type of a ViewModel that the user never interacts with directly, such as the one that
 * holds the app-wide state: it follows the data layer and has nothing to report back.
 *
 * Having no subtypes is what makes it honest — there is no event that could be sent to it.
 */
sealed interface NoEvent : UiEvent
