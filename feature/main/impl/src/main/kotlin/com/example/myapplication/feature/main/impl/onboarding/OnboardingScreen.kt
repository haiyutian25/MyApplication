package com.example.myapplication.feature.main.impl.onboarding

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The introduction: one flow of steps, where the statements glide past and the panel under them
 * asks for the choice that the current step belongs to.
 *
 * The screen draws [OnboardingState] and reports what the user does as [OnboardingUiEvent].
 * Whether the current step is the last one is a fact about the content, so the screen works it out
 * once, and the three ways of leaving — the skip, the swipe and the button — all report the same
 * event.
 */
@Composable
internal fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val steps = viewModel.steps
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    val currentStep = steps[state.currentStepIndex]
    val isLastStep = state.isLastStep(stepCount = steps.size)

    // Leaving the introduction is recorded by the ViewModel, in one place, whichever way the user
    // leaves it: the host is only told that it is over so it can show the app.
    fun finish() {
        viewModel.onEvent(OnboardingUiEvent.Finished)
        onFinished()
    }

    fun goForward() {
        if (isLastStep) finish() else viewModel.onEvent(OnboardingUiEvent.NextStepClicked)
    }

    OnboardingFlowScaffold(
        statements = steps,
        currentStepIndex = state.currentStepIndex,
        showSkip = !isLastStep,
        onSkip = ::finish,
        onSwipeForward = ::goForward,
        onSwipeBackward = { viewModel.onEvent(OnboardingUiEvent.PreviousStepClicked) },
        panel = {
            OnboardingChoicePanel(
                choice = currentStep.choice,
                state = state,
                onEvent = viewModel::onEvent,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        bottomBar = {
            OnboardingFlowBottomBar(
                label = stringResource(id = currentStep.buttonLabelRes),
                showBack = state.currentStepIndex > 0,
                onBack = { viewModel.onEvent(OnboardingUiEvent.PreviousStepClicked) },
                onNext = ::goForward,
            )
        },
        showOnboardingMascot = true,
    )
}
