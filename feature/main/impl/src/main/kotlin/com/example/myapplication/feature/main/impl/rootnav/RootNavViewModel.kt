package com.example.myapplication.feature.main.impl.rootnav

import com.example.myapplication.domain.repository.UserPreferencesRepository
import com.example.myapplication.ui.platform.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Decides what the root of the app shows: the introduction on a first launch, and the home screen
 * after it.
 *
 * It only decides; recording that the introduction was seen belongs to the introduction itself, so
 * exactly one place writes that flag. When the root settles on [RootNavState.Home] — because the
 * introduction was finished, or because it was never going to be shown — this asks the host to
 * swap this destination for the home screen rather than pushing the home screen on top of it, so
 * the introduction is not left behind on the back stack.
 *
 * Whether this is the first launch is read from disk, which happens off the main thread, so the
 * state cannot know the answer when it is constructed. It starts in [RootNavState.Loading] rather
 * than assuming an answer: assuming the introduction would show it to a returning user, and
 * assuming the home screen would show nothing at all until the answer arrived, which is what the
 * root does before it is swapped away.
 */
@HiltViewModel
class RootNavViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository,
) : MviViewModel<RootNavState, RootNavUiEvent, RootNavUiEffect>(
    initialState = RootNavState.Loading,
) {
    init {
        launch {
            userPreferencesRepository.isFirstLaunchFlow.collect { isFirstLaunch ->
                if (isFirstLaunch) {
                    updateState { RootNavState.Onboarding }
                } else {
                    settleOnHome()
                }
            }
        }
    }

    override fun handleEvent(event: RootNavUiEvent) {
        when (event) {
            RootNavUiEvent.OnboardingFinished -> settleOnHome()
        }
    }

    /**
     * Moves the root to the home screen, and asks the host to replace this destination with it.
     *
     * The effect is what actually shows the home screen: this destination draws nothing once it is
     * settled, so the swap is what the user sees rather than a consequence of it.
     */
    private fun settleOnHome() {
        if (state == RootNavState.Home) return

        updateState { RootNavState.Home }
        sendEffect(effect = RootNavUiEffect.NavigateToHome)
    }
}
