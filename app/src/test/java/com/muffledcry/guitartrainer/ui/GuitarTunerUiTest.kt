package com.muffledcry.guitartrainer.ui

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.muffledcry.guitartrainer.domain.GuitarTuning
import com.muffledcry.guitartrainer.ui.screens.GuitarTunerWorkspace
import com.muffledcry.guitartrainer.ui.theme.GuitarTrainerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "w360dp-h800dp")
class GuitarTunerUiTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun opensWithoutRecordingAndManualTargetFollowsTuningChanges() {
        val tuning = mutableStateOf(GuitarTuning.DROP_D)
        composeRule.setContent { GuitarTrainerTheme { GuitarTunerWorkspace(tuning.value) } }
        composeRule.onNodeWithText("Microphone is off").assertIsDisplayed()
        composeRule.onNodeWithTag("tuner-listen").performScrollTo().assertIsEnabled()
        composeRule.onNodeWithTag("tuner-reference").performScrollTo().assertIsNotEnabled()

        composeRule.onNodeWithTag("tuner-string-6").performScrollTo().performClick()
        composeRule.onNodeWithText("String 6: D2 · 73.4 Hz").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tuner-reference").performScrollTo().assertIsEnabled()

        composeRule.runOnIdle { tuning.value = GuitarTuning.STANDARD }
        composeRule.onNodeWithText("String 6: E2 · 82.4 Hz").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Increase concert A").performScrollTo().performClick()
        composeRule.onNodeWithText("441 Hz").assertIsDisplayed()
        composeRule.onNodeWithText("Microphone is off").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tuner-auto").performScrollTo().performClick()
        composeRule.onNodeWithTag("tuner-reference").performScrollTo().assertIsNotEnabled()
    }
}
