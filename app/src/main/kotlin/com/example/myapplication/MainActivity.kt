package com.example.myapplication

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.navigation.AppNavigation
import com.example.myapplication.ui.AppViewModel
import com.example.myapplication.ui.platform.components.reel.ParticleLaunchReel
import com.example.myapplication.ui.platform.theme.ThemeSwitchHost
import dagger.hilt.android.AndroidEntryPoint

/**
 * The main [AppCompatActivity] for the app, responsible for hosting the Compose hierarchy.
 *
 * It holds nothing of its own: the app-wide state comes from [AppViewModel], the theme is applied
 * around everything the app draws, and the destinations come from [AppNavigation].
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by appViewModel.stateFlow.collectAsStateWithLifecycle()

            // The app opens with the reel, on every launch: the particles gather into the name, the
            // word lands, and the app is shown under it. The state survives a configuration change,
            // so turning the phone over does not play it a second time.
            var isLaunching by rememberSaveable { mutableStateOf(true) }

            // The theme is applied above every screen, so that no change of it can bypass the
            // reveal, whether the change came from a setting or from the system.
            ThemeSwitchHost(isDarkMode = state.appTheme.isDarkMode(isSystemInDarkTheme())) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()

                    if (isLaunching) {
                        ParticleLaunchReel(onFinished = { isLaunching = false })
                    }
                }
            }
        }
    }
}
