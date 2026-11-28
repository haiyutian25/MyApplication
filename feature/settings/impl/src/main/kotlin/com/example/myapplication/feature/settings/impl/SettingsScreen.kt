package com.example.myapplication.feature.settings.impl

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.rememberCoroutineScope
import com.example.myapplication.ui.platform.util.isDarkMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.domain.model.AppTheme
import com.example.myapplication.ui.platform.components.DismissOnScreenPause
import com.example.myapplication.ui.platform.components.ImmersiveTopBar
import com.example.myapplication.ui.platform.components.ImmersiveTopBarIconButton
import com.example.myapplication.ui.platform.components.SettingsGroup
import com.example.myapplication.ui.platform.components.SettingsGroupDivider
import com.example.myapplication.ui.platform.components.SettingsGroupRow
import com.example.myapplication.ui.platform.components.immersiveTopBarContentPadding
import com.example.myapplication.ui.platform.theme.MyApplicationTheme

/**
 * The vertical gap between two groups of settings, so that the page background separates them.
 */
private val SettingsGroupSpacing: Dp = 22.dp

/**
 * The extra space between the floating top bar and the first group of settings, so that the first
 * card does not sit directly against the floating buttons.
 */
private val SettingsContentTopSpacing: Dp = 32.dp

/**
 * The rotation of the chevron of a menu row while the menu is closed.
 */
private const val CHEVRON_COLLAPSED_ROTATION = 0f

/**
 * The rotation of the chevron of a menu row while the menu is open: the chevron points up.
 */
private const val CHEVRON_EXPANDED_ROTATION = 180f

/**
 * The settings screen, which provides the entry points into the app's settings.
 *
 * The entries are laid out as groups of labelled raised cards rather than as a flat list: one group
 * holds the entries of one topic, and the gap between the groups exposes the page background. The
 * screen uses an immersive top layout as well, so the cards scroll all the way to the top of the
 * screen and pass beneath the floating back button.
 *
 * A setting that only has a handful of mutually exclusive values is changed in place, from a menu
 * that opens on its own row, rather than on a screen of its own.
 */
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAboutScreen: () -> Unit,
    onNavigateToMascotsScreen: () -> Unit,
    onNavigateToParticleTextScreen: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    SettingsContent(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = onNavigateBack,
        onNavigateToAboutScreen = onNavigateToAboutScreen,
        onNavigateToMascotsScreen = onNavigateToMascotsScreen,
        onNavigateToParticleTextScreen = onNavigateToParticleTextScreen,
    )
}

/**
 * The layout of the settings, without the ViewModel around it, so that it can be drawn from a state
 * alone: a preview, or a UI test of what a given state looks like.
 *
 * What the screen remembers for itself is only which menu is open, because that is a property of
 * this page and of nothing else: the theme and the language are in the state, which is what the
 * ViewModel publishes and what the host applies.
 */
@Suppress("LongMethod") // One layout: the groups of entries, and the dialog they open.
@Composable
internal fun SettingsContent(
    state: SettingsState,
    onEvent: (SettingsUiEvent) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToAboutScreen: () -> Unit,
    onNavigateToMascotsScreen: () -> Unit,
    onNavigateToParticleTextScreen: () -> Unit,
) {
    // One menu of a group is open at a time, so which one it is is the whole of what the screen
    // has to remember about them: opening a menu is what closes the other.
    var expandedMenu by rememberSaveable { mutableStateOf<SettingsMenu?>(null) }
    val isSystemDark = isSystemInDarkTheme()
    val scope = rememberCoroutineScope()
    val outsidePressSource = remember { MutableInteractionSource() }

    // The menu lives in a pop-up window of its own, so it would otherwise outlive this screen for
    // as long as the navigation transition keeps the screen composed, floating over the screen
    // being revealed. Navigation 3 gives every destination its own lifecycle, so closing the menu
    // when the screen pauses dismisses it before it can leak into the next screen.
    DismissOnScreenPause(isExpanded = expandedMenu != null) { expandedMenu = null }

    // While a menu is open, a press anywhere outside the row closes it. The row handles its own
    // presses because it is nested deeper: Compose delivers a press to the innermost handler first
    // and stops there once it is consumed, so this layer only ever receives the presses that land
    // on the page behind the panel. It draws no ripple, so the feedback stays on the chevron.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (expandedMenu != null) {
                    Modifier.clickable(
                        interactionSource = outsidePressSource,
                        indication = null,
                        onClick = { expandedMenu = null },
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = immersiveTopBarContentPadding(extraTop = SettingsContentTopSpacing),
            verticalArrangement = Arrangement.spacedBy(space = SettingsGroupSpacing),
        ) {
            item {
                SettingsGroup(title = stringResource(id = R.string.settings_appearance)) {
                    ThemeEntry(
                        appTheme = state.appTheme,
                        isMenuExpanded = expandedMenu == SettingsMenu.THEME,
                        onEntryClick = {
                            expandedMenu = if (expandedMenu == SettingsMenu.THEME) {
                                null
                            } else {
                                SettingsMenu.THEME
                            }
                        },
                        onThemeSelect = { appTheme ->
                            expandedMenu = null
                            val isSameLook = appTheme.isDarkMode(isSystemDark) ==
                                state.appTheme.isDarkMode(isSystemDark)
                            if (isSameLook) {
                                // The app is already shown this way, so there is nothing for a
                                // reveal to uncover: only the choice has to be recorded.
                                onEvent(
                                    SettingsUiEvent.ThemeSelected(appTheme = appTheme),
                                )
                            } else {
                                // The mode itself is switched above this screen, by the host that
                                // applies the theme and opens the reveal for every switch. All
                                // this has to do is ask for it once the row's menu is out of the
                                // way: the chevron rotates back over the next few frames after it
                                // closes, and the reveal takes the page as it is when the mode
                                // changes, so a switch asked for before that would freeze the
                                // chevron pointing up with no menu under it.
                                scope.launch {
                                    delay(MENU_CLOSE_SETTLE_MILLIS)
                                    onEvent(
                                        SettingsUiEvent.ThemeSelected(appTheme = appTheme),
                                    )
                                }
                            }
                        },
                    )
                    SettingsGroupDivider()
                    LanguageEntry(
                        appLanguage = state.appLanguage,
                        isMenuExpanded = expandedMenu == SettingsMenu.LANGUAGE,
                        onEntryClick = {
                            expandedMenu = if (expandedMenu == SettingsMenu.LANGUAGE) {
                                null
                            } else {
                                SettingsMenu.LANGUAGE
                            }
                        },
                        onLanguageSelect = { language ->
                            onEvent(
                                SettingsUiEvent.LanguageSelected(appLanguage = language),
                            )
                            expandedMenu = null
                        },
                    )
                    SettingsGroupDivider()
                    NavigateEntry(
                        icon = Icons.Outlined.Face,
                        title = stringResource(id = R.string.settings_mascots),
                        onClick = onNavigateToMascotsScreen,
                    )
                    SettingsGroupDivider()
                    NavigateEntry(
                        icon = Icons.Outlined.PlayArrow,
                        title = stringResource(id = R.string.settings_particle_text),
                        onClick = onNavigateToParticleTextScreen,
                    )
                }
            }

            item {
                SettingsGroup(title = stringResource(id = R.string.settings_about)) {
                    NavigateEntry(
                        icon = Icons.Outlined.Info,
                        title = stringResource(id = R.string.settings_about_entry),
                        onClick = onNavigateToAboutScreen,
                    )
                }
            }
        }

        ImmersiveTopBar(
            leadingContent = { NavigateBackButton(onClick = onNavigateBack) },
        )
    }
}

/**
 * The entry of a group whose menu is open.
 *
 * Only one menu is open at a time, so which one it is is the whole of the state the screen keeps
 * for them, and opening one is what closes the other.
 */
private enum class SettingsMenu {
    /**
     * The menu of the theme entry.
     */
    THEME,

    /**
     * The menu of the language entry.
     */
    LANGUAGE,
}

/**
 * The theme entry of the appearance group: a row that shows the current theme and opens the menu
 * that changes it.
 *
 * The row is only a large tap target; the visible press feedback belongs to the chevron at its end,
 * so the panel itself does not flash when the menu is opened.
 */
@Composable
private fun ThemeEntry(
    appTheme: AppTheme,
    isMenuExpanded: Boolean,
    onEntryClick: () -> Unit,
    onThemeSelect: (AppTheme) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box {
        SettingsGroupRow(
            icon = Icons.Outlined.Settings,
            title = stringResource(id = R.string.appearance_theme),
            onClick = onEntryClick,
            interactionSource = interactionSource,
            showRipple = false,
            trailingContent = {
                SettingsMenuValue(
                    text = appTheme.label(),
                    isExpanded = isMenuExpanded,
                    interactionSource = interactionSource,
                )
            },
        )

        // A menu unfolds from the anchor it is placed in. Anchoring it to the trailing bottom
        // corner of the row makes it open towards the right edge of the screen, not the left.
        Box(
            modifier = Modifier
                .align(alignment = Alignment.BottomEnd)
                .size(size = 0.dp),
        ) {
            DropdownMenu(
                expanded = isMenuExpanded,
                // A focusable menu puts an invisible full-screen layer over the screen to catch
                // outside presses, which would swallow the presses on the row itself and leave its
                // chevron without a ripple. Keeping the menu non-focusable lets the row keep
                // receiving presses, so it can toggle the menu closed the same way it opens it.
                //
                // Closing is therefore driven by the row alone. An empty dismiss handler keeps the
                // pop-up from writing to the same state a second time during the same press, which
                // would turn one tap into a close followed by an immediate reopen.
                onDismissRequest = {},
                properties = PopupProperties(focusable = false),
            ) {
                AppTheme.entries.forEach { theme ->
                    DropdownMenuItem(
                        text = { Text(text = theme.label()) },
                        onClick = { onThemeSelect(theme) },
                    )
                }
            }
        }
    }
}

/**
 * An entry that opens a screen of its own: the same row as the rest of its group, with an arrow at
 * its end that shows that it leads somewhere rather than expanding in place.
 */
@Composable
private fun NavigateEntry(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
) {
    SettingsGroupRow(
        icon = icon,
        title = title,
        onClick = onClick,
        trailingContent = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MyApplicationTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

@Composable
internal fun NavigateBackButton(onClick: () -> Unit) {
    ImmersiveTopBarIconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(id = R.string.settings_navigate_back),
        )
    }
}

/**
 * The trailing content of a row that opens a menu: the current value of the setting, followed by a
 * chevron that points down while the menu is closed and rotates to point up while it is open.
 *
 * The chevron is the only part that reacts to a press. It observes the interaction source of the
 * row through `Modifier.indication` and is clipped to a circle, so the ripple is a circle around
 * the icon itself while neither the value next to it nor the panel behind them draws one. The
 * press itself is still handled by the row, which keeps the whole panel clickable.
 */
/**
 * How long the chevron of a row takes to rotate back once its menu has closed, plus a frame. The
 * page that a theme switch is about to draw is taken after it, so that the page is frozen as it
 * really looks rather than part way through closing its menu.
 */
private const val MENU_CLOSE_SETTLE_MILLIS = 400L

@Composable
internal fun SettingsMenuValue(
    text: String,
    isExpanded: Boolean,
    interactionSource: MutableInteractionSource,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) CHEVRON_EXPANDED_ROTATION else CHEVRON_COLLAPSED_ROTATION,
        label = "menuChevronRotation",
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MyApplicationTheme.typography.bodyMedium,
            color = MyApplicationTheme.colorScheme.onSurfaceVariant,
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            modifier = Modifier
                .padding(start = 4.dp)
                .clip(shape = CircleShape)
                .indication(interactionSource = interactionSource, indication = ripple())
                .rotate(degrees = rotation),
        )
    }
}

@Composable
@ReadOnlyComposable
private fun AppTheme.label(): String = stringResource(
    id = when (this) {
        AppTheme.DEFAULT -> R.string.appearance_theme_system
        AppTheme.LIGHT -> R.string.appearance_theme_light
        AppTheme.DARK -> R.string.appearance_theme_dark
    },
)

/**
 * The language entry lives in its own file: it is the same row and menu as the theme entry, and
 * keeping it apart keeps this file to the screen itself.
 */
