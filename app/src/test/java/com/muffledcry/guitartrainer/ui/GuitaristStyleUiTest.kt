package com.muffledcry.guitartrainer.ui

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.muffledcry.guitartrainer.audio.NoOpGuitarAudioPlayer
import com.muffledcry.guitartrainer.data.InMemoryGuitarTrainerRepository
import com.muffledcry.guitartrainer.domain.GuitarTuning
import com.muffledcry.guitartrainer.domain.ScaleType
import com.muffledcry.guitartrainer.ui.screens.GuitarTrainerApp
import com.muffledcry.guitartrainer.ui.theme.GuitarTrainerTheme
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class GuitaristStyleUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = "w860dp-h800dp")
    fun filterSelectAndLoadAlternateTuningStyle() {
        val vm = GuitarTrainerViewModel(
            repository = InMemoryGuitarTrainerRepository(),
            audioPlayer = NoOpGuitarAudioPlayer(),
        )
        composeRule.setContent {
            GuitarTrainerTheme { GuitarTrainerApp(viewModel = vm) }
        }

        composeRule.onNodeWithText("Lessons").performClick()
        composeRule.onNodeWithText("Style Of").performClick()
        composeRule.onNodeWithTag("styleSearch").performClick()
        composeRule.onNodeWithTag("styleSearch").performTextInput("bonnie raitt")
        composeRule.onNodeWithText("1 of 26 studies").assertIsDisplayed()
        composeRule.onNodeWithText("Bonnie Raitt").performClick()
        composeRule.onNodeWithText("In the Style of Bonnie Raitt").assertIsDisplayed()
        composeRule.onNodeWithText("Load Practice Setup").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(GuitarTuning.OPEN_G, vm.uiState.value.tuning)
        assertEquals(ScaleType.MAJOR_PENTATONIC, vm.uiState.value.scaleType)
    }
}
