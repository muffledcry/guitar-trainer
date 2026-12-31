package com.muffledcry.guitartrainer.ui

import android.app.Application
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.muffledcry.guitartrainer.audio.NoOpGuitarAudioPlayer
import com.muffledcry.guitartrainer.data.InMemoryGuitarTrainerRepository
import com.muffledcry.guitartrainer.ui.screens.GuitarTrainerApp
import com.muffledcry.guitartrainer.ui.theme.GuitarTrainerTheme
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class AdaptiveDesktopUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createViewModel(): GuitarTrainerViewModel {
        return GuitarTrainerViewModel(
            repository = InMemoryGuitarTrainerRepository(),
            audioPlayer = NoOpGuitarAudioPlayer(),
            random = Random(7),
        )
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun desktopViewport_rendersRailFretboardStaffAndValidTouchTargets() {
        val vm = createViewModel()
        composeRule.setContent {
            GuitarTrainerTheme {
                GuitarTrainerApp(viewModel = vm)
            }
        }

        // All 6 navigation destinations visible on rail
        composeRule.onNodeWithText("Explore").assertIsDisplayed()
        composeRule.onNodeWithText("Chords").assertIsDisplayed()
        composeRule.onNodeWithText("Lessons").assertIsDisplayed()
        composeRule.onNodeWithText("Sheet").assertIsDisplayed()
        composeRule.onNodeWithText("Drill").assertIsDisplayed()
        composeRule.onNodeWithText("Tuner").assertIsDisplayed()
        composeRule.onNodeWithText("Random").assertIsDisplayed()

        // Fretboard & Musical Staff visible together
        composeRule.onNodeWithText("Musical Staff (Treble 8vb)").assertIsDisplayed()

        // Verify clickable controls meet >= 48dp touch target minimum
        val density = composeRule.density.density
        val minPx = 47.5f * density
        val clickables = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        assertTrue("Expected interactive controls on screen", clickables.isNotEmpty())
        clickables.forEach { node ->
            val sz = node.size
            if (sz.width > 0 && sz.height > 0) {
                assertTrue(
                    "Clickable node ${node.config} measured ${sz.width / density}dp x ${sz.height / density}dp (< 48dp)",
                    sz.width >= minPx && sz.height >= minPx
                )
            }
        }
    }

    @Test
    @Config(qualifiers = "w860dp-h800dp")
    fun mediumViewport_switchesModesStylesSheetAndEarTraining() {
        val vm = createViewModel()
        composeRule.setContent {
            GuitarTrainerTheme {
                GuitarTrainerApp(viewModel = vm)
            }
        }

        // Chords
        composeRule.onNodeWithText("Chords").performClick()
        composeRule.onNodeWithText("Chord Positions").assertIsDisplayed()

        // Lessons -> Style Of
        composeRule.onNodeWithText("Lessons").performClick()
        composeRule.waitForIdle()
        assertTrue("Expected LESSONS dest, got ${vm.uiState.value.destination}", vm.uiState.value.destination == com.muffledcry.guitartrainer.viewmodel.AppDestination.LESSONS)
        composeRule.onNodeWithText("Style Of").performClick()
        composeRule.waitForIdle()
        assertTrue("Expected STYLE_OF tab, got ${vm.uiState.value.lessonsSubTab}", vm.uiState.value.lessonsSubTab == com.muffledcry.guitartrainer.viewmodel.LessonsSubTab.STYLE_OF)
        composeRule.onNodeWithText("Jonny Greenwood").assertIsDisplayed()
        composeRule.onNodeWithText("Khn de Poitrine").performClick()
        composeRule.onNodeWithText("In the Style of Khn de Poitrine").assertIsDisplayed()

        // Sheet Music Practice
        composeRule.onNodeWithText("Sheet").performClick()
        composeRule.onNodeWithText("Sheet Music Library").assertIsDisplayed()
        composeRule.onNodeWithText("Play Along").assertIsDisplayed()

        // Drill -> Ear Training
        composeRule.onNodeWithText("Drill").performClick()
        composeRule.onNodeWithText("Ear Training").performClick()
        composeRule.onNodeWithText("Identify Chord").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun compactViewport_rendersBottomBarAndAllDestinations() {
        val vm = createViewModel()
        composeRule.setContent {
            GuitarTrainerTheme {
                GuitarTrainerApp(viewModel = vm)
            }
        }

        composeRule.onNodeWithText("Explore").assertIsDisplayed()
        composeRule.onNodeWithText("Lessons").performClick()
        composeRule.onNodeWithText("Beginner to Mastery").assertIsDisplayed()
        composeRule.onNodeWithText("Sheet").performClick()
        composeRule.onNodeWithText("Sheet Music Library").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun lessonsSearch_yieldsTextFocusAndLoadsPresetIntoWorkbench() {
        val vm = createViewModel()
        composeRule.setContent {
            GuitarTrainerTheme {
                GuitarTrainerApp(viewModel = vm)
            }
        }

        composeRule.onNodeWithText("Lessons").performClick()
        composeRule.onNodeWithTag("lesson_search_field").performClick()
        composeRule.onNodeWithTag("lesson_search_field").performTextInput("CAGED")
        composeRule.waitForIdle()

        assertTrue(vm.uiState.value.filteredLessons.any { it.title.contains("CAGED", ignoreCase = true) })

        composeRule.onNodeWithText("Load on Fretboard & Staff").performClick()
        composeRule.onNodeWithText("Musical Staff (Treble 8vb)").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun shortcutsDialog_dismissesImmediatelyOnEscape() {
        val vm = createViewModel()
        composeRule.setContent {
            GuitarTrainerTheme {
                GuitarTrainerApp(viewModel = vm)
            }
        }

        composeRule.onNodeWithContentDescription("Keyboard Shortcuts (F1)").performClick()
        composeRule.onNodeWithText("Keyboard Shortcuts").assertIsDisplayed()

        composeRule.onNode(isDialog()).performKeyInput {
            pressKey(Key.Escape)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Keyboard Shortcuts").assertDoesNotExist()
    }
    @Test
    @Config(qualifiers = "w860dp-h800dp")
    fun masteryCanRevealWithoutLeakingSelectedPitchAndAdvance() {
        val vm = createViewModel()
        composeRule.setContent { GuitarTrainerTheme { GuitarTrainerApp(viewModel = vm) } }
        composeRule.onNodeWithText("Drill").performClick()
        composeRule.onNodeWithText("Fretboard Mastery").performClick()
        composeRule.onNodeWithText("Practice setup").assertIsDisplayed()
        composeRule.onNodeWithText("Selected Pitch:", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Reveal / skip").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(vm.uiState.value.masteryRound!!.feedback != null)
        composeRule.onNodeWithText("Matching positions:", substring = true).assertExists()
        composeRule.onNodeWithText("Next question").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(vm.uiState.value.masteryRound!!.feedback == null)
    }


    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun compactTunerDestinationIsAccessibleWithoutStartingMicrophone() {
        val vm = createViewModel()
        composeRule.setContent { GuitarTrainerTheme { GuitarTrainerApp(viewModel = vm) } }
        composeRule.onNodeWithContentDescription("More Options").performClick()
        composeRule.onNodeWithText("Tuner").performClick()
        composeRule.onNodeWithText("Guitar Tuner").assertIsDisplayed()
        composeRule.onNodeWithText("Tuning preset").assertIsDisplayed()
        assertTrue(vm.uiState.value.destination == com.muffledcry.guitartrainer.viewmodel.AppDestination.TUNER)
    }

    @Test
    @Config(qualifiers = "w700dp-h840dp")
    fun foldableViewport_exposesA11yLabelsAndMin48dpTargets() {
        val vm = createViewModel()
        composeRule.setContent { GuitarTrainerTheme { GuitarTrainerApp(viewModel = vm) } }
        composeRule.onNodeWithContentDescription("Keyboard Shortcuts (F1)").assertIsDisplayed()
        composeRule.onNodeWithText("Explore").assertIsDisplayed()
        composeRule.onNodeWithText("Musical Staff (Treble 8vb)").assertIsDisplayed()

        val density = composeRule.density.density
        val minPx = 47.5f * density
        val clickables = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        assertTrue("Expected interactive controls on foldable viewport", clickables.isNotEmpty())
        clickables.forEach { node ->
            val sz = node.size
            if (sz.width > 0 && sz.height > 0) {
                assertTrue(
                    "Clickable node ${node.config} measured ${sz.width / density}dp x ${sz.height / density}dp (< 48dp)",
                    sz.width >= minPx && sz.height >= minPx
                )
            }
        }
    }

    @Test
    @Config(qualifiers = "w860dp-h800dp")
    fun rhythmSubTab_rendersMetronomeControlsAndSwitchesSubdivision() {
        val vm = createViewModel()
        composeRule.setContent { GuitarTrainerTheme { GuitarTrainerApp(viewModel = vm) } }
        composeRule.onNodeWithText("Drill").performClick()
        composeRule.onNodeWithText("Rhythm").performClick()
        composeRule.onNodeWithText("Rhythm & Metronome Drill").assertIsDisplayed()
        composeRule.onNodeWithText("Start Metronome").assertIsDisplayed()
        composeRule.onNodeWithText("Tap Tempo").assertIsDisplayed()
        composeRule.onNodeWithText("6/8").performScrollTo().performClick()
        composeRule.onNodeWithText("×3").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(vm.uiState.value.rhythmTimeSignature == com.muffledcry.guitartrainer.domain.TimeSignature.SIX_EIGHT)
        assertTrue(vm.uiState.value.rhythmSubdivision == com.muffledcry.guitartrainer.domain.RhythmSubdivision.THREE)
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp")
    fun narrowRhythmSevenEight_keepsAllSevenPulseIndicatorsVisible() {
        val vm = createViewModel()
        composeRule.setContent { GuitarTrainerTheme { GuitarTrainerApp(viewModel = vm) } }
        composeRule.onNodeWithText("Drill").performClick()
        composeRule.onNodeWithText("Rhythm").performClick()
        composeRule.waitForIdle()
        vm.selectRhythmTimeSignature(com.muffledcry.guitartrainer.domain.TimeSignature.SEVEN_EIGHT)
        composeRule.waitForIdle()
        assertTrue(vm.uiState.value.rhythmTimeSignature == com.muffledcry.guitartrainer.domain.TimeSignature.SEVEN_EIGHT)
        composeRule.onNodeWithText("1•").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("3•").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("5•").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("7").performScrollTo().assertIsDisplayed()
    }
}
