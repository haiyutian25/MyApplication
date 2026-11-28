package com.example.myapplication.core.navigation

import androidx.navigation3.runtime.NavKey

/**
 * The navigation a feature is given by the app shell.
 *
 * A feature navigates within itself through this interface: it adds the routes it owns and pops
 * them again. It is deliberately narrow — there is no way to replace the whole stack — because
 * deciding where the app goes when a feature's own flow ends belongs to the app, not to the
 * feature. A feature that needs that asks for it as a callback instead.
 */
interface FeatureNavigator {
    /**
     * Pushes [key] onto the back stack.
     */
    fun navigate(key: NavKey)

    /**
     * Pops the top destination from the back stack.
     *
     * @return `true` when there was a destination to pop, `false` when this was the last one, in
     * which case the app decides what going back means.
     */
    fun goBack(): Boolean
}
