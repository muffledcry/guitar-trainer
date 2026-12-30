package com.muffledcry.guitartrainer.ui

import android.app.Application
import android.view.KeyEvent
import android.view.KeyboardShortcutGroup
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.muffledcry.guitartrainer.MainActivity
import com.muffledcry.guitartrainer.ui.components.PracticeSheetPrinter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class MainActivityAndPrinterTest {

    @Test
    fun mainActivity_providesExpectedKeyboardShortcutGroup() {
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        val activity = controller.get()
        val groups = mutableListOf<KeyboardShortcutGroup>()
        activity.onProvideKeyboardShortcuts(groups, null, 0)

        assertEquals(1, groups.size)
        val group = groups.single()
        assertEquals("Guitar Trainer", group.label.toString())
        val keycodes = group.items.map { it.keycode }.toSet()
        assertTrue(keycodes.contains(KeyEvent.KEYCODE_R))
        assertTrue(keycodes.contains(KeyEvent.KEYCODE_P))
        assertTrue(keycodes.contains(KeyEvent.KEYCODE_F1))
        assertTrue(keycodes.contains(KeyEvent.KEYCODE_ESCAPE))
    }

    @Test
    fun practiceSheetPrinter_createsAdapterAndDeterministicLayout() {
        val title = "C Major Scale"
        val subtitle = "Standard Tuning · Open Position"
        val lines = listOf("C - D - E - F - G - A - B - C", "Frets: 0-3")

        val adapter = PracticeSheetPrinter.createAdapter(title, subtitle, lines)
        assertNotNull(adapter)

        val layout = PracticeSheetPrinter.buildPrintLayout(title, subtitle, lines)
        assertEquals(4, layout.size)
        assertEquals(title, layout[0].text)
        assertTrue(layout[0].bold)
        assertEquals(subtitle, layout[1].text)
        assertEquals("C - D - E - F - G - A - B - C", layout[2].text)
        assertEquals(128f, layout[2].y, 0.01f)
        assertEquals("Frets: 0-3", layout[3].text)
        assertEquals(150f, layout[3].y, 0.01f)
        assertTrue(layout.zipWithNext().all { (a, b) -> b.y > a.y })
    }
}
