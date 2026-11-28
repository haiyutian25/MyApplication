package com.example.myapplication.feature.main.impl.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.feature.main.impl.R
import com.example.myapplication.ui.platform.components.ImmersiveTopBar
import com.example.myapplication.ui.platform.components.ImmersiveTopBarIconButton
import com.example.myapplication.ui.platform.components.immersiveTopBarContentPadding
import com.example.myapplication.ui.platform.mvi.CollectEffects

/**
 * The home screen of the application: a count, and the entry that opens the settings.
 *
 * The screen draws [HomeState] and reports what the user does as [HomeUiEvent]; it never changes
 * the state itself. The one thing it does besides drawing — going back when the count is done — is
 * an effect, so it is collected and handled here.
 *
 * The layout is immersive: the content extends to the top of the screen, and the settings entry
 * floats over it.
 */
@Composable
fun HomeScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSettingsScreen: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    CollectEffects(viewModel = viewModel) { effect ->
        when (effect) {
            HomeUiEffect.NavigateBack -> onNavigateBack()
        }
    }

    HomeContent(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateToSettingsScreen = onNavigateToSettingsScreen,
    )
}

/**
 * The layout of the home screen, without the ViewModel around it, so that it can be drawn from a
 * state alone: a preview, or a UI test of what a given state looks like.
 */
@Composable
internal fun HomeContent(
    state: HomeState,
    onEvent: (HomeUiEvent) -> Unit,
    onNavigateToSettingsScreen: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = immersiveTopBarContentPadding())
                .navigationBarsPadding()
                .padding(all = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = stringResource(id = R.string.home_count, state.count))
            Button(onClick = { onEvent(HomeUiEvent.IncrementClicked) }) {
                Text(text = stringResource(id = R.string.home_increment))
            }
        }

        ImmersiveTopBar(
            trailingContent = {
                ImmersiveTopBarIconButton(onClick = onNavigateToSettingsScreen) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(id = R.string.home_open_settings),
                    )
                }
            },
        )
    }
}
