package com.example.myapplication.feature.settings.impl

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.platform.components.ImmersiveTopBar
import com.example.myapplication.ui.platform.components.ImmersiveTopBarIconButton
import com.example.myapplication.ui.platform.components.reel.ParticleReel
import com.example.myapplication.ui.platform.theme.MyApplicationTheme

/**
 * The screen that plays the particle text reel, opened from the settings: the reel, the way back,
 * and the hint that a tap starts it over.
 *
 * The reel itself belongs to the design system, so that the screen the settings opens and the reel
 * the app opens with draw the same one.
 */
@Composable
fun ParticleTextScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        ParticleReel()

        ImmersiveTopBar(
            leadingContent = { ParticleBackButton(onClick = onNavigateBack) },
        )

        Text(
            text = stringResource(id = R.string.particle_text_hint),
            style = MyApplicationTheme.typography.bodySmall,
            color = MyApplicationTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            modifier = Modifier
                .align(alignment = Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp),
        )
    }
}

@Composable
private fun ParticleBackButton(onClick: () -> Unit) {
    ImmersiveTopBarIconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(id = R.string.settings_navigate_back),
        )
    }
}
