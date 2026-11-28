package com.example.myapplication.feature.settings.impl

import app.cash.turbine.test
import com.example.myapplication.testing.MainDispatcherExtension
import com.example.myapplication.domain.error.AppError
import com.example.myapplication.domain.error.AppResult
import com.example.myapplication.domain.model.AppLanguage
import com.example.myapplication.domain.model.AppTheme
import com.example.myapplication.domain.model.AppUpdateInfo
import com.example.myapplication.domain.repository.AppLanguageRepository
import com.example.myapplication.domain.repository.AppUpdateRepository
import com.example.myapplication.domain.repository.UserPreferencesRepository
import com.example.myapplication.domain.usecase.CheckForAppUpdateUseCase
import com.example.myapplication.domain.usecase.DownloadAppUpdateUseCase
import com.example.myapplication.domain.usecase.OpenReleasePageUseCase
import com.example.myapplication.feature.settings.impl.update.UpdateState
import com.example.myapplication.feature.settings.impl.update.UpdateStateHolder
import com.example.myapplication.feature.settings.impl.update.UpdateUiEvent
import com.example.myapplication.feature.settings.impl.update.updateReducer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @RegisterExtension
    @JvmField
    val mainDispatcher = MainDispatcherExtension()

    private val preferences = FakeUserPreferencesRepository()
    private val updateRepository = FakeAppUpdateRepository()

    private val languages = FakeAppLanguageRepository()

    private fun viewModel(): SettingsViewModel = SettingsViewModel(
        userPreferencesRepository = preferences,
        appLanguageRepository = languages,
        checkForAppUpdate = CheckForAppUpdateUseCase(updateRepository),
        downloadAppUpdate = DownloadAppUpdateUseCase(updateRepository),
        openReleasePage = OpenReleasePageUseCase(updateRepository),
        updateState = UpdateStateHolder(),
    )

    @Test
    fun `initial state should reflect the stored theme`() = runTest {
        viewModel().stateFlow.test {
            assertEquals(AppTheme.DEFAULT, awaitItem().appTheme)
        }
    }

    @Test
    fun `ThemeSelected should persist the theme and update the state`() = runTest {
        val viewModel = viewModel()

        viewModel.stateFlow.test {
            assertEquals(AppTheme.DEFAULT, awaitItem().appTheme)

            viewModel.onEvent(SettingsUiEvent.ThemeSelected(appTheme = AppTheme.DARK))

            assertEquals(AppTheme.DARK, expectMostRecentItem().appTheme)
            assertEquals(AppTheme.DARK, preferences.appTheme)
        }
    }

    @Test
    fun `CheckRequested should put the release the check found into the state`() = runTest {
        val viewModel = viewModel()

        viewModel.stateFlow.test {
            skipItems(1)
            viewModel.onEvent(SettingsUiEvent.Update(UpdateUiEvent.CheckRequested))

            val state = expectMostRecentItem()
            assertEquals(updateRepository.latestRelease, state.update.info)
        }
    }

    @Test
    fun `a failed check should put the error into the update state`() = runTest {
        val failingRepository = FakeAppUpdateRepository(
            releaseResult = AppResult.Failure(AppError.Network(detail = "offline")),
        )
        val viewModel = SettingsViewModel(
            userPreferencesRepository = preferences,
            appLanguageRepository = languages,
            checkForAppUpdate = CheckForAppUpdateUseCase(failingRepository),
            downloadAppUpdate = DownloadAppUpdateUseCase(failingRepository),
            openReleasePage = OpenReleasePageUseCase(failingRepository),
            updateState = UpdateStateHolder(),
        )

        viewModel.stateFlow.test {
            skipItems(1)
            viewModel.onEvent(SettingsUiEvent.Update(UpdateUiEvent.CheckRequested))

            assertEquals(
                AppError.Network(detail = "offline"),
                expectMostRecentItem().update.error,
            )
        }
    }
}

/**
 * The reducer of the update flow, tested on its own: every transition of the flow is a pure
 * function, so none of this needs a network or a ViewModel.
 */
class UpdateReducerTest {
    @Test
    fun `a starting check marks the flow as checking and clears the last error`() {
        val state = UpdateState(error = AppError.Network())

        val result = updateReducer.reduce(state = state, event = UpdateUiEvent.CheckStarted)

        assertEquals(UpdateState(isChecking = true, error = null), result)
    }

    @Test
    fun `a found release is kept and stops the check`() {
        val info = AppUpdateInfo(
            currentVersion = "1.0.0",
            latestVersion = "1.1.0",
            hasUpdate = true,
            releaseTitle = "v1.1.0",
            releaseNotes = "",
            releaseUrl = "",
        )

        val result = updateReducer.reduce(
            state = UpdateState(isChecking = true),
            event = UpdateUiEvent.CheckSucceeded(info = info),
        )

        assertEquals(UpdateState(isChecking = false, info = info), result)
    }

    @Test
    fun `a failure stops both the check and the download`() {
        val error = AppError.Network()

        val result = updateReducer.reduce(
            state = UpdateState(isChecking = true, isDownloading = true, downloadProgress = 0.4f),
            event = UpdateUiEvent.UpdateFailed(error = error),
        )

        assertEquals(UpdateState(error = error), result)
    }

    @Test
    fun `dismissing clears what the check found but keeps the installed version`() {
        val result = updateReducer.reduce(
            state = UpdateState(currentVersion = "1.0.0", error = AppError.Network()),
            event = UpdateUiEvent.Dismissed,
        )

        assertEquals(UpdateState(currentVersion = "1.0.0"), result)
    }

    @Test
    fun `asking for a check does not change the state by itself`() {
        val state = UpdateState(currentVersion = "1.0.0")

        val result = updateReducer.reduce(state = state, event = UpdateUiEvent.CheckRequested)

        assertEquals(state, result)
    }
}

private class FakeUserPreferencesRepository : UserPreferencesRepository {
    private val theme = MutableStateFlow(AppTheme.DEFAULT)

    override val isFirstLaunch: Boolean = false
    override val isFirstLaunchFlow: Flow<Boolean> = MutableStateFlow(false).asStateFlow()
    override val appTheme: AppTheme get() = theme.value
    override val appThemeFlow: Flow<AppTheme> = theme.asStateFlow()

    override fun markFirstLaunchComplete() = Unit

    override fun setAppTheme(appTheme: AppTheme) {
        theme.value = appTheme
    }
}

private class FakeAppLanguageRepository : AppLanguageRepository {
    private val language = MutableStateFlow(AppLanguage.SYSTEM)

    override val appLanguage: AppLanguage get() = language.value
    override val appLanguageFlow: Flow<AppLanguage> = language.asStateFlow()

    override fun setAppLanguage(appLanguage: AppLanguage) {
        language.value = appLanguage
    }
}

private class FakeAppUpdateRepository(
    private val releaseResult: AppResult<AppUpdateInfo> = AppResult.Success(DEFAULT_RELEASE),
) : AppUpdateRepository {
    val latestRelease: AppUpdateInfo = DEFAULT_RELEASE

    override fun currentVersionName(): String = "1.0.0"

    override suspend fun fetchLatestRelease(currentVersionName: String): AppResult<AppUpdateInfo> =
        releaseResult

    override suspend fun downloadUpdate(
        downloadUrl: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): AppResult<File> = AppResult.Success(data = File("app.apk"))

    override fun installUpdate(apkFile: File) = Unit

    override fun openUrl(url: String) = Unit
}

private val DEFAULT_RELEASE = AppUpdateInfo(
    currentVersion = "1.0.0",
    latestVersion = "1.1.0",
    hasUpdate = true,
    releaseTitle = "v1.1.0",
    releaseNotes = "",
    releaseUrl = "https://example.com/release",
    apkDownloadUrl = "https://example.com/app.apk",
)
