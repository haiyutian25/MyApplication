package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.error.AppResult
import com.example.myapplication.domain.model.AppUpdateInfo
import com.example.myapplication.domain.repository.AppUpdateRepository
import com.example.myapplication.domain.rule.isVersionNewer
import javax.inject.Inject

/**
 * Checks whether a newer build of the app has been published.
 *
 * The comparison against the installed version is a business rule, so it is applied here, on top of
 * whatever the repository read: the repository says what the newest published version is, and this
 * use case decides whether that is an update.
 */
class CheckForAppUpdateUseCase @Inject constructor(
    private val appUpdateRepository: AppUpdateRepository,
) {
    /**
     * The version name of the installed build.
     */
    fun currentVersionName(): String = appUpdateRepository.currentVersionName()

    /**
     * The newest published build, with [AppUpdateInfo.hasUpdate] decided against the installed one.
     */
    suspend operator fun invoke(): AppResult<AppUpdateInfo> {
        val currentVersionName = currentVersionName()
        return when (val result = appUpdateRepository.fetchLatestRelease(currentVersionName)) {
            is AppResult.Success -> {
                val info = result.data
                AppResult.Success(
                    data = info.copy(
                        hasUpdate = isVersionNewer(
                            latest = info.latestVersion,
                            current = currentVersionName,
                        ),
                    ),
                )
            }
            is AppResult.Failure -> result
        }
    }
}
