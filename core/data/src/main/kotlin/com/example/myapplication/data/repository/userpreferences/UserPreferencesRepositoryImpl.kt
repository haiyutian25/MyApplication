package com.example.myapplication.data.repository.userpreferences

import com.example.myapplication.data.datasource.disk.UserPreferencesDiskSource
import com.example.myapplication.domain.model.AppTheme
import com.example.myapplication.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The default implementation of the domain's [UserPreferencesRepository]: it keeps the values on
 * disk and republishes them as state so that every screen follows a change at once.
 *
 * The first value is handed in rather than read here. The store is read from a coroutine, which is
 * what the platform requires, so this class cannot know the stored value at the moment it is
 * constructed; the graph that builds it reads the store once, on the way in, and passes the answer
 * here. That is what lets the launch draw itself in the stored theme on its very first frame
 * instead of drawing itself in a default and then switching.
 *
 * A write is started on the repository's own scope rather than on the caller's. A preference is
 * often written as the screen that changed it goes away — finishing the introduction navigates
 * before the write would have completed — and a write tied to that screen's coroutine would be
 * cancelled halfway through. The repository outlives every screen, so the write always completes.
 */
class UserPreferencesRepositoryImpl @Inject constructor(
    private val userPreferencesDiskSource: UserPreferencesDiskSource,
    initialAppTheme: AppTheme,
    initialIsFirstLaunch: Boolean,
) : UserPreferencesRepository {

    // A repository outlives every screen, so its scope is not tied to one of them.
    private val scope = CoroutineScope(context = Dispatchers.Default + SupervisorJob())

    override val isFirstLaunchFlow: StateFlow<Boolean> = userPreferencesDiskSource.isFirstLaunch
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = initialIsFirstLaunch,
        )

    override val appThemeFlow: StateFlow<AppTheme> = userPreferencesDiskSource.appTheme
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = initialAppTheme,
        )

    override val isFirstLaunch: Boolean
        get() = isFirstLaunchFlow.value

    override val appTheme: AppTheme
        get() = appThemeFlow.value

    override fun markFirstLaunchComplete() {
        scope.launch { userPreferencesDiskSource.markFirstLaunchComplete() }
    }

    override fun setAppTheme(appTheme: AppTheme) {
        scope.launch { userPreferencesDiskSource.setAppTheme(appTheme = appTheme) }
    }
}
