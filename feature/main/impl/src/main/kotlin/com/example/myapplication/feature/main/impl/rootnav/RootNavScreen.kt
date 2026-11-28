package com.example.myapplication.feature.main.impl.rootnav

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.feature.main.impl.onboarding.OnboardingScreen
import com.example.myapplication.ui.platform.mvi.CollectEffects
import com.example.myapplication.ui.platform.theme.MyApplicationTheme

/**
 * The root-level screen of the app, responsible for state-based navigation between top-level
 * screens.
 *
 * On a first launch it shows the introduction. When that is finished the state moves to
 * [RootNavState.Home] and the effect it sends tells the host to swap this screen for the home
 * screen, so the introduction is not left on the back stack.
 *
 * Before the answer is known it draws the app's background and nothing else, which is what the
 * user sees for the moment the first launch takes to be read. Drawing the background rather than
 * nothing is what makes that moment look like the app starting rather than the screen failing.
 */
@Composable
fun RootNavScreen(
    onNavigateToHomeScreen: () -> Unit,
    viewModel: RootNavViewModel = hiltViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    CollectEffects(viewModel = viewModel) { effect ->
        when (effect) {
            RootNavUiEffect.NavigateToHome -> onNavigateToHomeScreen()
        }
    }

    when (state) {
        RootNavState.Loading -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MyApplicationTheme.colorScheme.background,
            ) {}
        }

        RootNavState.Onboarding -> {
            OnboardingScreen(
                onFinished = { viewModel.onEvent(RootNavUiEvent.OnboardingFinished) },
            )
        }

        // The host is replacing this destination with the home screen; there is nothing to draw
        // here in the meantime.
        RootNavState.Home -> Unit
    }
}
