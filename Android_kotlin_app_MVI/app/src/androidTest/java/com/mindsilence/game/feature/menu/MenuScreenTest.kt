package com.mindsilence.game.feature.menu

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mindsilence.game.ui.theme.MindSilenceTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MenuScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun trainingClickIsReported() {
        var trainingClicks = 0
        composeRule.setContent {
            MindSilenceTheme {
                MenuScreen(
                    state = MenuUiState(),
                    onTrainingClick = { trainingClicks++ },
                    onFibonacciTrainingClick = {},
                    onHowToTrainClick = {},
                    onHowToTrainPositiveClick = {},
                    onDismissHowToTrain = {},
                )
            }
        }

        composeRule.onNodeWithText("Mind Silence Training").performClick()
        assertEquals(1, trainingClicks)
    }

    @Test
    fun trainingButtonsStayCenteredWithInfoBesideThem() {
        composeRule.setContent {
            MindSilenceTheme {
                MenuScreen(
                    state = MenuUiState(),
                    onTrainingClick = {},
                    onFibonacciTrainingClick = {},
                    onHowToTrainClick = {},
                    onHowToTrainPositiveClick = {},
                    onDismissHowToTrain = {},
                )
            }
        }

        val root = composeRule.onRoot().getUnclippedBoundsInRoot()
        val silence = composeRule.onNodeWithText("Mind Silence Training").getUnclippedBoundsInRoot()
        val positive = composeRule.onNodeWithText("Mind Positive Training").getUnclippedBoundsInRoot()
        val silenceInfo = composeRule.onNodeWithContentDescription("How to train Mind Silence Training")
            .getUnclippedBoundsInRoot()
        val positiveInfo = composeRule.onNodeWithContentDescription("How to train Mind Positive Training")
            .getUnclippedBoundsInRoot()
        val rootCenterX = (root.left + root.right) / 2
        val silenceCenterX = (silence.left + silence.right) / 2
        val positiveCenterX = (positive.left + positive.right) / 2

        assertEquals(rootCenterX.value, silenceCenterX.value, 1f)
        assertEquals(rootCenterX.value, positiveCenterX.value, 1f)
        assertTrue(silenceInfo.left >= silence.right)
        assertTrue(positiveInfo.left >= positive.right)
    }

    @Test
    fun gapBetweenTrainingButtonsEqualsButtonWidth() {
        composeRule.setContent {
            MindSilenceTheme {
                MenuScreen(
                    state = MenuUiState(),
                    onTrainingClick = {},
                    onFibonacciTrainingClick = {},
                    onHowToTrainClick = {},
                    onHowToTrainPositiveClick = {},
                    onDismissHowToTrain = {},
                )
            }
        }

        val silence = composeRule.onNodeWithText("Mind Silence Training").getUnclippedBoundsInRoot()
        val positive = composeRule.onNodeWithText("Mind Positive Training").getUnclippedBoundsInRoot()
        val buttonWidth = silence.bottom - silence.top
        val gap = positive.top - silence.bottom

        assertEquals(buttonWidth.value, (positive.bottom - positive.top).value, 1f)
        assertEquals(buttonWidth.value, gap.value, 1f)
    }

    @Test
    fun fibonacciTrainingClickIsReported() {
        var fibonacciClicks = 0
        composeRule.setContent {
            MindSilenceTheme {
                MenuScreen(
                    state = MenuUiState(),
                    onTrainingClick = {},
                    onFibonacciTrainingClick = { fibonacciClicks++ },
                    onHowToTrainClick = {},
                    onHowToTrainPositiveClick = {},
                    onDismissHowToTrain = {},
                )
            }
        }

        composeRule.onNodeWithText("Mind Positive Training").assertIsDisplayed()
        composeRule.onNodeWithText("Mind Positive Training").performClick()
        assertEquals(1, fibonacciClicks)
    }

    @Test
    fun howToTrainOpensSilenceInfo() {
        var howToTrainClicks = 0
        composeRule.setContent {
            MindSilenceTheme {
                MenuScreen(
                    state = MenuUiState(),
                    onTrainingClick = {},
                    onFibonacciTrainingClick = {},
                    onHowToTrainClick = { howToTrainClicks++ },
                    onHowToTrainPositiveClick = {},
                    onDismissHowToTrain = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("How to train Mind Silence Training").performClick()
        assertEquals(1, howToTrainClicks)
    }

    @Test
    fun howToTrainOpensPositiveInfo() {
        var howToTrainPositiveClicks = 0
        composeRule.setContent {
            MindSilenceTheme {
                MenuScreen(
                    state = MenuUiState(),
                    onTrainingClick = {},
                    onFibonacciTrainingClick = {},
                    onHowToTrainClick = {},
                    onHowToTrainPositiveClick = { howToTrainPositiveClicks++ },
                    onDismissHowToTrain = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("How to train Mind Positive Training").performClick()
        assertEquals(1, howToTrainPositiveClicks)
    }

    @Test
    fun howToTrainDialogShowsSilenceCopyAndOk() {
        var dismissed = false
        composeRule.setContent {
            MindSilenceTheme {
                MenuScreen(
                    state = MenuUiState(howToTrainDialog = HowToTrainDialog.Silence),
                    onTrainingClick = {},
                    onFibonacciTrainingClick = {},
                    onHowToTrainClick = {},
                    onHowToTrainPositiveClick = {},
                    onDismissHowToTrain = { dismissed = true },
                )
            }
        }

        composeRule.onNodeWithText("How to train").assertIsDisplayed()
        composeRule.onNodeWithText("The goal is to stay in silence as long as possible.", substring = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("OK").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun howToTrainDialogShowsPositiveCopyAndOk() {
        var dismissed = false
        composeRule.setContent {
            MindSilenceTheme {
                MenuScreen(
                    state = MenuUiState(howToTrainDialog = HowToTrainDialog.Positive),
                    onTrainingClick = {},
                    onFibonacciTrainingClick = {},
                    onHowToTrainClick = {},
                    onHowToTrainPositiveClick = {},
                    onDismissHowToTrain = { dismissed = true },
                )
            }
        }

        composeRule.onNodeWithText("How to train").assertIsDisplayed()
        composeRule.onNodeWithText("This exercise trains positive thinking.", substring = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("When you want to finish — tap Stop.", substring = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("OK").performClick()
        assertTrue(dismissed)
    }
}
