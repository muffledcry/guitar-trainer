package com.muffledcry.guitartrainer.domain

import org.junit.Assert.*
import org.junit.Test

class SheetPolyphonyTest {
    @Test fun abcChordRestsAndBrokenRhythmUseQuarterBeatUnits() {
        val piece = AbcNotationParser.parse("""
            T:Rhythm test
            M:4/4
            L:1/8
            Q:1/8=144
            K:C
            [CEG]2 z E>F G2 |
        """.trimIndent())
        assertEquals(72, piece.defaultBpm)
        assertEquals(listOf(1f, .5f, .75f, .25f, 1f), piece.notes.map { it.durationBeats })
        assertEquals(listOf(48, 52, 55), piece.notes.first().pitches.map { it.midi })
        assertEquals(3, piece.notes.first().pitches.mapNotNull { it.stringIndex }.distinct().size)
        assertTrue(piece.notes[1].isRest)
        assertEquals("dotted eighth", piece.notes[2].rhythmLabel)
        assertEquals(833L, piece.eventDurationMs(0, 72))
    }

    @Test fun abcMeasureAccidentalsTupletsAndTiesAreNotFlattened() {
        val piece = AbcNotationParser.parse("""
            M:4/4
            L:1/4
            K:G
            =F F | F (3GAB | G-G |
        """.trimIndent())
        assertEquals(listOf(53, 53, 54), piece.notes.take(3).map { it.midi })
        assertEquals(2f / 3, piece.notes[3].durationBeats, 0.00001f)
        val tieStart = piece.notes[piece.notes.lastIndex - 1]
        assertEquals(2f, tieStart.attacks.single().durationBeats, 0.00001f)
        assertEquals(1f, tieStart.attacks.single().notatedBeats, 0.00001f)
        assertEquals("double-dotted quarter", SheetRhythm.describe(1.75f))
        assertEquals(1f, SheetRhythm.glyph(2f / 3).baseBeats, .00001f)
        assertTrue(piece.notes.last().attacks.isEmpty())
        assertFalse(piece.notes.last().isRest)
    }

    @Test fun musicXmlChordAndParallelVoicesRetainAttacksAndTempo() {
        val piece = MusicXmlParser.parse("""
            <score-partwise>
              <part id="P1">
                <measure number="1">
                  <attributes><divisions>4</divisions><time><beats>4</beats><beat-type>4</beat-type></time></attributes>
                  <direction><sound tempo="120"/></direction>
                  <note><pitch><step>C</step><octave>4</octave></pitch><duration>8</duration><voice>1</voice></note>
                  <note><chord/><pitch><step>E</step><octave>4</octave></pitch><duration>4</duration><voice>1</voice></note>
                  <note><rest/><duration>8</duration><voice>1</voice></note>
                  <backup><duration>16</duration></backup>
                  <forward><duration>4</duration></forward>
                  <note><pitch><step>G</step><octave>4</octave></pitch><duration>4</duration><voice>2</voice></note>
                  <forward><duration>8</duration></forward>
                </measure>
                <measure number="2">
                  <attributes><divisions>8</divisions></attributes>
                  <direction><sound tempo="60"/></direction>
                  <note><pitch><step>D</step><octave>4</octave></pitch><duration>12</duration><tie type="start"/></note>
                  <note><pitch><step>D</step><octave>4</octave></pitch><duration>4</duration><tie type="stop"/></note>
                  <note><rest/><duration>16</duration></note>
                </measure>
              </part>
            </score-partwise>
        """.trimIndent())
        assertEquals(120, piece.defaultBpm)
        assertEquals(listOf(60, 64), piece.notes[0].attacks.map { it.midi })
        assertEquals(listOf(60, 67), piece.notes[1].pitches.map { it.midi })
        assertEquals(listOf(67), piece.notes[1].attacks.map { it.midi })
        assertEquals(1000L, piece.attackDurationMs(0, piece.notes[0].attacks[0], 120))
        assertTrue(piece.notes[2].isRest)
        val second = piece.notes.first { it.measureNumber == 2 }
        val index = piece.notes.indexOf(second)
        assertEquals(1.5f, second.durationBeats, .0001f)
        assertEquals(2f, second.attacks.single().durationBeats, .0001f)
        assertEquals(1500L, piece.eventDurationMs(index, 120))
        assertEquals(2000L, piece.attackDurationMs(index, second.attacks.single(), 120))
        assertTrue(piece.notes[index + 1].attacks.isEmpty())
        assertEquals(8f, piece.notes.sumOf { it.durationBeats.toDouble() }.toFloat(), .0001f)
    }

    @Test fun musicXmlFallbackUsesDotsTupletsAndDoesNotFetchExternalEntity() {
        val xml = """
            <score-partwise><part id="P1"><measure number="1">
              <note><pitch><step>C</step><octave>4</octave></pitch><type>quarter</type><dot/></note>
              <note><pitch><step>D</step><octave>4</octave></pitch><type>eighth</type><time-modification><actual-notes>3</actual-notes><normal-notes>2</normal-notes></time-modification></note>
            </measure></part></score-partwise>
        """.trimIndent()
        val piece = MusicXmlParser.parse(xml)
        assertEquals(1.5f, piece.notes[0].durationBeats, .00001f)
        assertEquals(1f / 3, piece.notes[1].durationBeats, .00001f)
        assertThrows(IllegalArgumentException::class.java) {
            MusicXmlParser.parse("""<!DOCTYPE score-partwise [<!ENTITY leak SYSTEM "file:///etc/passwd">]>$xml""")
        }
    }

    @Test fun sheetImporterRejectsOversizedInputAndStripsBom() {
        val withBom = "\uFEFFT:BOM Study\nM:4/4\nL:1/4\nK:C\nC D E F |"
        val parsed = SheetMusicImporter.parseAuto(withBom, "bom.abc")
        assertEquals("BOM Study", parsed.title)
        assertEquals(4, parsed.notes.size)

        val oversized = "C ".repeat(1_050_000)
        assertThrows(IllegalArgumentException::class.java) {
            SheetMusicImporter.parseAuto(oversized, "huge.abc")
        }
    }

    @Test fun tuningRemapsPositionsWithoutTransposingUnplayablePitches() {
        val abc = "T:Test\nL:1/4\nK:C\n[D, A, D]2 | C,,2 |"
        val standard = AbcNotationParser.parse(abc)
        val dropped = standard.reFinger(GuitarTuning.DROP_D)
        assertEquals(standard.notes.map { it.pitches.map { pitch -> pitch.midi } }, dropped.notes.map { it.pitches.map { pitch -> pitch.midi } })
        assertEquals(standard.notes.map { it.durationBeats }, dropped.notes.map { it.durationBeats })
        dropped.notes.flatMap { it.pitches }.forEach { pitch ->
            if (pitch.stringIndex != null && pitch.fret != null) assertEquals(pitch.midi, dropped.tuning.midiAt(pitch.stringIndex, pitch.fret))
        }
        assertTrue(dropped.notes.last().pitches.all { it.stringIndex == null })
        val chord = dropped.notes.first()
        assertEquals(3, chord.pitches.mapNotNull { it.stringIndex }.distinct().size)
        assertEquals(0, chord.pitches.first().fret)
    }

    @Test fun suppliedOdeExerciseRetainsDottedPhraseEndingsAndHalfNotes() {
        val ode = PublicDomainSheetLibrary.all.first { it.id == "pd_ode_to_joy" }
        assertEquals(1.5f, ode.notes[12].durationBeats, .0001f)
        assertEquals(.5f, ode.notes[13].durationBeats, .0001f)
        assertEquals(2f, ode.notes[14].durationBeats, .0001f)
        assertEquals(32f, ode.notes.sumOf { it.durationBeats.toDouble() }.toFloat(), .0001f)
        assertEquals("dotted quarter", ode.notes[12].rhythmLabel)
        assertEquals("half", ode.notes[14].rhythmLabel)
    }
}
