package com.example.myapplication.data.repository.userpreferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.myapplication.data.datasource.disk.UserPreferencesDiskSourceImpl
import com.example.myapplication.domain.model.AppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The preferences the app keeps between launches, against a real store.
 *
 * This is the persistence half of the integration tests: the repository is joined to DataStore's
 * own file rather than to a fake, so what it checks is that a value written through the domain
 * interface is still there when the file is read again — the thing a fake cannot tell you, because
 * a fake is whatever the test made it.
 *
 * DataStore allows one live instance per file, so a test that wants to see "the next launch" reads
 * the file back through another source over the same store rather than opening a second one.
 */
@RunWith(RobolectricTestRunner::class)
class UserPreferencesPersistenceTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val openScopes = mutableListOf<CoroutineScope>()
    private val stores = mutableMapOf<String, DataStore<Preferences>>()

    @After
    fun closeStores() {
        // DataStore holds a lock over its file for as long as its scope is alive.
        openScopes.forEach { scope -> scope.cancel() }
    }

    private fun storeNamed(name: String): DataStore<Preferences> = stores.getOrPut(key = name) {
        val file = temporaryFolder.root.resolve("$name.preferences_pb")
        val scope = CoroutineScope(UnconfinedTestDispatcher() + Job())
        openScopes += scope
        PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { file },
        )
    }

    private fun newDiskSource(name: String) = UserPreferencesDiskSourceImpl(
        dataStore = storeNamed(name),
    )

    /**
     * A repository over the store [name] names, built the way the dependency graph builds it: the
     * stored values are read once on the way in and handed over as its starting state.
     */
    private suspend fun repositoryOver(name: String): UserPreferencesRepositoryImpl {
        val diskSource = newDiskSource(name)
        return UserPreferencesRepositoryImpl(
            userPreferencesDiskSource = diskSource,
            initialAppTheme = diskSource.appTheme.first(),
            initialIsFirstLaunch = diskSource.isFirstLaunch.first(),
        )
    }

    @Test
    fun `a stored theme is what a later read returns`() = runTest {
        val name = "theme_round_trip"

        newDiskSource(name).setAppTheme(appTheme = AppTheme.DARK)

        // A second source over the same file stands in for the next launch.
        assertEquals(AppTheme.DARK, newDiskSource(name).appTheme.first())
    }

    @Test
    fun `a store that has never been written to reads as the default theme`() = runTest {
        assertEquals(AppTheme.DEFAULT, newDiskSource("theme_unwritten").appTheme.first())
    }

    @Test
    fun `the first launch flag starts true and stays false once cleared`() = runTest {
        val name = "first_launch"

        assertEquals(true, newDiskSource(name).isFirstLaunch.first())

        newDiskSource(name).markFirstLaunchComplete()

        assertEquals(false, newDiskSource(name).isFirstLaunch.first())
    }

    @Test
    fun `a value the app no longer knows falls back to the default theme`() = runTest {
        // A build that offered a theme this one does not must not leave the app unable to start.
        storeNamed("theme_unknown").edit { preferences ->
            preferences[stringPreferencesKey("appTheme")] = "SEPIA"
        }

        assertEquals(AppTheme.DEFAULT, newDiskSource("theme_unknown").appTheme.first())
    }

    @Test
    fun `a theme written through the repository reaches the store`() = runTest {
        val name = "repository_writes"
        val repository = repositoryOver(name)

        repository.setAppTheme(appTheme = AppTheme.DARK)

        // The write is started on the repository's own scope, so there is no call to wait on.
        // The flow is fed by the store itself, so waiting for it to report the new value is
        // waiting for the write to have landed.
        repository.appThemeFlow.first { it == AppTheme.DARK }

        assertEquals(AppTheme.DARK, newDiskSource(name).appTheme.first())
    }

    @Test
    fun `a theme written through the repository reaches the flow it publishes`() = runTest {
        val repository = repositoryOver("repository_flow")

        repository.setAppTheme(appTheme = AppTheme.DARK)

        assertEquals(AppTheme.DARK, repository.appThemeFlow.first { it == AppTheme.DARK })
    }

    @Test
    fun `completing the introduction reaches both the store and the flow`() = runTest {
        val name = "first_launch_repository"
        val repository = repositoryOver(name)

        repository.markFirstLaunchComplete()

        assertEquals(false, repository.isFirstLaunchFlow.first { !it })
        // And the value is on disk, so a source that reads it again sees the same thing.
        assertEquals(false, newDiskSource(name).isFirstLaunch.first())
    }
}
