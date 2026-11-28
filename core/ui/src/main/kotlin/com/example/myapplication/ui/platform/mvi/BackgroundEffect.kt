package com.example.myapplication.ui.platform.mvi

/**
 * An effect that must be handled even when its screen is not currently resumed.
 *
 * Nearly every effect of the app is a navigation, and navigating while the screen is not visible is
 * what causes a destination to be pushed twice. Effects are therefore dropped by default unless the
 * screen is resumed; an effect that has to get through anyway — a work result that must be shown
 * whatever the screen is doing — implements this.
 */
interface BackgroundEffect : UiEffect

/**
 * A [BackgroundEffect] that is not dropped, but held until its screen is resumed and handled then.
 */
interface DeferredBackgroundEffect : BackgroundEffect
