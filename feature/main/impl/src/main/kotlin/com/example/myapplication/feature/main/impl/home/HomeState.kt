package com.example.myapplication.feature.main.impl.home

import com.example.myapplication.ui.platform.mvi.UiState

/**
 * The state of the home screen.
 */
data class HomeState(
    val count: Int = 0,
) : UiState
