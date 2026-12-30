package com.muffledcry.guitartrainer.domain

import org.junit.Assert.*
import org.junit.Test

class SheetRightHandGuideTest {
    @Test
    fun chordsAssignUniqueFingersAndAvoidInventingPickStrokesAcrossSkippedStrings() {
        val pitches = listOf(
            SheetPitch(40, "E2", 1f, stringIndex = 0, fret = 0),
            SheetPitch(55, "G3", 1f, stringIndex = 3, fret = 0),
            SheetPitch(59, "B3", 1f, stringIndex = 4, fret = 0),
            SheetPitch(64, "E4", 1f, stringIndex = 5, fret = 0),
        )
        val event = SheetNoteEvent(40, 1f, "Chord", 0, 0, pitches)
        val piece = SheetPiece("test", "Test", "", "", KeySignature.C_MAJOR, "4/4", 80, notes = listOf(event))
        assertEquals(listOf("P", "I", "M", "A"),
            SheetRightHandGuide.forFrame(piece, 0, RightHandStyle.FINGERSTYLE).marks.map { it.mark })
        assertTrue(SheetRightHandGuide.forFrame(piece, 0, RightHandStyle.PICK).marks.all { it.mark == "Roll" })
    }
}
