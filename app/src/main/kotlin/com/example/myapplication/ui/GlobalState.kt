package com.example.myapplication.ui

import com.example.myapplication.domain.model.AppTheme
import com.example.myapplication.ui.platform.mvi.UiState

/**
 * The state that belongs to the whole app rather than to one screen: the theme every screen is
 * drawn in.
 *
 * Screens do not keep their own copy of it. A screen that needs it reads it from the app, and a
 * screen that changes it does so through the repository that owns it, so that every screen follows
 * the change at once.
 *
 * Whether this is a first launch is not here: it decides what the app shows before anything else
 * runs, so it belongs to the root of the app, which is the one place that has to know it.
 */
data class GlobalState(
    val appTheme: AppTheme,
) : UiState
