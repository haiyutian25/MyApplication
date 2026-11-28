package com.example.myapplication.ui

import com.example.myapplication.domain.repository.UserPreferencesRepository
import com.example.myapplication.ui.platform.mvi.MviViewModel
import com.example.myapplication.ui.platform.mvi.NoEffect
import com.example.myapplication.ui.platform.mvi.NoEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Holds the app-wide state: the theme, which every screen is drawn in.
 *
 * It is deliberately small. A screen's own state — what it is loading, what it has selected — stays
 * with that screen's ViewModel; only state that outlives a screen and is read by more than one of
 * them belongs here.
 *
 * It takes no events at all, because nothing is reported to it: its value is followed from the
 * data layer, which is where it changes. A screen that changes the theme calls the repository that
 * owns it, and the change reaches this state through the same flow the screens read, so there is
 * one place the value is written and no path that could disagree with it.
 */
@HiltViewModel
class AppViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository,
) : MviViewModel<GlobalState, NoEvent, NoEffect>(
    initialState = GlobalState(appTheme = userPreferencesRepository.appTheme),
) {
    init {
        launch {
            userPreferencesRepository.appThemeFlow.collect { appTheme ->
                updateState { current -> current.copy(appTheme = appTheme) }
            }
        }
    }

    /**
     * There is no event to handle: every value of the app-wide state is followed from the data
     * layer, and nothing reports to it from a screen.
     */
    override fun handleEvent(event: NoEvent) = Unit
}
