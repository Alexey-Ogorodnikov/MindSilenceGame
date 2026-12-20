package com.mindsilence.game.feature.menu

import app.cash.turbine.test
import com.mindsilence.game.feature.game.MainDispatcherRule
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MenuViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `open how to train shows silence dialog`() = runTest {
        val viewModel = MenuViewModel()

        viewModel.onEvent(MenuUiEvent.OpenHowToTrain)
        runCurrent()

        assertEquals(HowToTrainDialog.Silence, viewModel.state.value.howToTrainDialog)
    }

    @Test
    fun `open how to train positive shows positive dialog`() = runTest {
        val viewModel = MenuViewModel()

        viewModel.onEvent(MenuUiEvent.OpenHowToTrainPositive)
        runCurrent()

        assertEquals(HowToTrainDialog.Positive, viewModel.state.value.howToTrainDialog)
    }

    @Test
    fun `dismiss how to train hides dialog`() = runTest {
        val viewModel = MenuViewModel()
        viewModel.onEvent(MenuUiEvent.OpenHowToTrain)
        runCurrent()

        viewModel.onEvent(MenuUiEvent.DismissHowToTrain)
        runCurrent()

        assertEquals(HowToTrainDialog.Hidden, viewModel.state.value.howToTrainDialog)
    }

    @Test
    fun `dismiss how to train when already hidden is no-op`() = runTest {
        val viewModel = MenuViewModel()

        viewModel.onEvent(MenuUiEvent.DismissHowToTrain)
        runCurrent()

        assertEquals(HowToTrainDialog.Hidden, viewModel.state.value.howToTrainDialog)
    }

    @Test
    fun `open training emits navigate effect`() = runTest {
        val viewModel = MenuViewModel()

        viewModel.effects.test {
            viewModel.onEvent(MenuUiEvent.OpenTraining)
            runCurrent()

            assertEquals(MenuUiEffect.NavigateToTraining, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `open fibonacci training emits navigate effect`() = runTest {
        val viewModel = MenuViewModel()

        viewModel.effects.test {
            viewModel.onEvent(MenuUiEvent.OpenFibonacciTraining)
            runCurrent()

            assertEquals(MenuUiEffect.NavigateToFibonacciTraining, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
