import io.gitlab.arturbosch.detekt.Detekt

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.detekt) apply true
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.kotlin.compose.compiler) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlinx.kover) apply true
    alias(libs.plugins.ksp) apply false
}

buildscript {
    dependencies {
        // AGP 9 uses built-in Kotlin; the KGP version on the buildscript classpath determines the
        // Kotlin compiler version used for the project sources.
        classpath(libs.kotlin.gradle.plugin)
    }
    dependencyLocking {
        lockAllConfigurations()
        lockMode.set(LockMode.STRICT)
    }
}

dependencyLocking {
    lockAllConfigurations()
    lockMode.set(LockMode.STRICT)
}

configurations.configureEach {
    resolutionStrategy {
        force(libs.kotlin.metadata)
    }
}

dependencies {
    detektPlugins(libs.detekt.detekt.formatting)
    detektPlugins(libs.detekt.detekt.rules)

    kover(project(":app"))
    kover(project(":core:annotation"))
    kover(project(":core:common"))
    kover(project(":core:data"))
    kover(project(":core:domain"))
    kover(project(":core:logger"))
    kover(project(":core:navigation"))
    kover(project(":core:network"))
    kover(project(":core:testing"))
    kover(project(":core:ui"))
    kover(project(":feature:main:impl"))
    kover(project(":feature:settings:impl"))
}

detekt {
    autoCorrect = true
    config.from(files("detekt-config.yml"))
    source.from(
        "app/src",
        "core/annotation/src",
        "core/common/src",
        "core/data/src",
        "core/domain/src",
        "core/logger/src",
        "core/navigation/src",
        "core/network/src",
        "core/testing/src",
        "core/ui/src",
        "feature/main/api/src",
        "feature/main/impl/src",
        "feature/settings/api/src",
        "feature/settings/impl/src",
    )
}

kover {
    merge {
        allProjects()
        createVariant("mergedCoverage") {
            // Only run tests on the `debug` variants in all other modules.
            add("debug", optional = true)
        }
    }
    currentProject {
        sources {
            excludeJava = true
        }
    }
    reports {
        filters {
            excludes {
                androidGeneratedClasses()
                annotatedBy(
                    // Compose previews
                    "androidx.compose.ui.tooling.preview.Preview",
                    "androidx.compose.ui.tooling.preview.PreviewScreenSizes",
                    // Manually excluded classes/files/etc.
                    "com.example.myapplication.annotation.OmitFromCoverage",
                    // Dagger modules
                    "dagger.Module",
                )
                files(
                    // Navigation helpers
                    "*.*Navigation.kt",
                )
                classes(
                    // Composable singletons
                    "*.*ComposableSingletons*",
                    // Generated classes related to interfaces with default values
                    "*.*DefaultImpls*",
                    // Dagger Hilt
                    "dagger.hilt.*",
                    "hilt_aggregated_deps.*",
                    "*_Factory",
                    "*_Factory\$*",
                    "*_*Factory",
                    "*_*Factory\$*",
                    "*.Hilt_*",
                    "*_HiltModules",
                    "*_HiltModules\$*",
                    "*_Impl",
                    "*_Impl\$*",
                    "*_MembersInjector",
                )
                packages(
                    // Dependency injection
                    "*.di",
                    // Models
                    "*.model",
                    // Custom UI components
                    "*.ui.platform.components",
                    // Theme-related code
                    "*.ui.platform.theme",
                )
            }
        }
    }
}

tasks {
    withType<Detekt>().configureEach {
        jvmTarget = libs.versions.jvmTarget.get()
        // If run as a precommit hook, only run on staged files.
        // This can be manually trigger by adding `-Pprecommit=true` to the gradle command.
        if (project.hasProperty("precommit")) {
            val rootDir = project.rootDir
            val projectDir = projectDir

            val fileCollection = files()

            setSource(
                getGitStagedFiles(rootDir)
                    .map { stagedFiles ->
                        val stagedFilesFromThisProject = stagedFiles
                            .filter { it.startsWith(projectDir) }

                        fileCollection.setFrom(*stagedFilesFromThisProject.toTypedArray())

                        fileCollection.asFileTree
                    },
            )
        }
    }
    withType<io.gitlab.arturbosch.detekt.DetektCreateBaselineTask>().configureEach {
        jvmTarget = libs.versions.jvmTarget.get()
    }
}

/**
 * Gets the staged files in the current Git repository.
 */
fun Project.getGitStagedFiles(rootDir: File): Provider<List<File>> {
    return providers
        .exec { commandLine("git", "--no-pager", "diff", "--name-only", "--cached") }
        .standardOutput.asText
        .map { outputText ->
            outputText
                .trim()
                .split("\n")
                .filter { it.isNotBlank() }
                .map { File(rootDir, it) }
        }
}

subprojects {
    tasks.withType<JavaCompile>().configureEach {
        options.isFork = true
    }
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        @Suppress("MagicNumber")
        forkEvery = 500
        maxHeapSize = "2g"
        maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
        @Suppress("UselessCallOnNotNull")
        jvmArgs = jvmArgs.orEmpty() + "-XX:+UseParallelGC" +
            // Explicitly setting the user Country and Language because tests assume en-US
            "-Duser.country=US" +
            "-Duser.language=en" +
            // Robolectric reaches into FileDescriptor internals through SharedSecrets, which the
            // JDK has refused to export since 17. Without this, every Robolectric test fails while
            // the application state is being set up, before the test body runs.
            "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED"
    }
}

afterEvaluate {
    tasks.withType(Detekt::class.java).configureEach {
        val typeResolutionEnabled = !classpath.isEmpty
        if (typeResolutionEnabled && project.hasProperty("precommit")) {
            // We must exclude kts files from pre-commit hook to prevent detekt from crashing
            // This is a workaround for the https://github.com/detekt/detekt/issues/5501
            exclude("*.gradle.kts")
        }
    }
}
