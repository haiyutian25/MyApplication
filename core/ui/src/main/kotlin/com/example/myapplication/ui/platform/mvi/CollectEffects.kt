package com.example.myapplication.ui.platform.mvi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * Collects the one-shot effects of [viewModel] and hands each of them to [handler].
 *
 * By default an effect is only handled while the screen is resumed, so that a navigation cannot be
 * triggered from a screen that is on its way out and push the same destination twice. An effect can
 * opt out by implementing [BackgroundEffect], and can be deferred until the screen is resumed by
 * implementing [DeferredBackgroundEffect].
 */
@Composable
fun <F : UiEffect> CollectEffects(
    viewModel: MviViewModel<*, *, F>,
    lifecycleOwner: Lifecycle = LocalLifecycleOwner.current.lifecycle,
    handler: (F) -> Unit,
) {
    LaunchedEffect(key1 = Unit) {
        viewModel
            .effectFlow
            .filter { effect ->
                effect is BackgroundEffect ||
                    lifecycleOwner.currentState.isAtLeast(Lifecycle.State.RESUMED)
            }
            .onEach { effect ->
                if (effect is DeferredBackgroundEffect) {
                    // Held until the screen is resumed, in its own coroutine so that the effects
                    // behind it are not delayed.
                    launch {
                        lifecycleOwner.currentStateFlow
                            .first { it.isAtLeast(Lifecycle.State.RESUMED) }
                        handler(effect)
                    }
                } else {
                    handler(effect)
                }
            }
            .launchIn(this)
    }
}
