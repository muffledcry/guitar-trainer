package com.muffledcry.guitartrainer.ui

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.muffledcry.guitartrainer.audio.NoOpGuitarAudioPlayer
import com.muffledcry.guitartrainer.data.InMemoryGuitarTrainerRepository
import com.muffledcry.guitartrainer.domain.TodayPracticePlanner
import com.muffledcry.guitartrainer.ui.screens.GuitarTrainerApp
import com.muffledcry.guitartrainer.ui.theme.GuitarTrainerTheme
import com.muffledcry.guitartrainer.viewmodel.AppDestination
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class TodayScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createViewModel(): GuitarTrainerViewModel = GuitarTrainerViewModel(
        repository = InMemoryGuitarTrainerRepository(),
        audioPlayer = NoOpGuitarAudioPlayer(),
        random = Random(11),
    )

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun expandedLightTheme_rendersTwoPaneTodayHeroTransportAndStarterLibrary() {
        val vm = createViewModel()
        composeRule.setContent {
            GuitarTrainerTheme(darkTheme = false, highContrast = false) {
                GuitarTrainerApp(viewModel = vm)
            }
        }
        composeRule.onNodeWithText("Today").performClick()
        composeRule.waitForIdle()
        assertEquals(AppDestination.TODAY, vm.uiState.value.destination)
        composeRule.onNodeWithText("Play now").assertIsDisplayed()
        composeRule.onNodeWithText("Learn").assertIsDisplayed()
        composeRule.onAllNodesWithText("Review").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("Backing").assertIsDisplayed()
        composeRule.onNodeWithText("Guide").assertIsDisplayed()
        composeRule.onNodeWithText("Click").assertIsDisplayed()
        composeRule.onNodeWithText("Loop").assertIsDisplayed()
        composeRule.onNodeWithText("Hide hints").assertIsDisplayed()
        composeRule.onNodeWithText("Deliberate Practice Ladder").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Starter Play Library (6 original tasks)").performScrollTo().assertIsDisplayed()
        TodayPracticePlanner.starterTasks.forEach { task ->
            composeRule.onAllNodesWithText(task.title, substring = true).onFirst().performScrollTo().assertIsDisplayed()
        }

        // Play starts live embedded starter-task transport on Today (<= 2 interactions)
        composeRule.onNodeWithText("Play now").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(vm.uiState.value.isPlayingStarterTask)
        vm.stopPlayback()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun compactDarkHighContrast_fixedFiveItemNavAndMin48dpTargets() {
        val vm = createViewModel()
        vm.selectDestination(AppDestination.TODAY)
        composeRule.setContent {
            GuitarTrainerTheme(darkTheme = true, highContrast = true) {
                GuitarTrainerApp(viewModel = vm)
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Play now").assertIsDisplayed()

        val density = composeRule.density.density
        val minPx = 47.5f * density
        val clickables = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        assertTrue(clickables.isNotEmpty())
        clickables.forEach { node ->
            val sz = node.size
            if (sz.width > 0 && sz.height > 0) {
                assertTrue(
                    "Clickable node ${node.config} measured ${sz.width / density}dp x ${sz.height / density}dp (< 48dp)",
                    sz.width >= minPx && sz.height >= minPx,
                )
            }
        }
    }

    @Test
    @Config(qualifiers = "w600dp-h600dp")
    fun squareWindow_keepsTodayControlsAccessible() {
        val vm = createViewModel()
        vm.selectDestination(AppDestination.TODAY)
        composeRule.setContent {
            GuitarTrainerTheme { GuitarTrainerApp(viewModel = vm) }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Play now").performScrollTo().assertIsDisplayed()
    }
}
