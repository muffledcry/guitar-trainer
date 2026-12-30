package com.muffledcry.guitartrainer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicTheoryTest {

    @Test
    fun standardTuning_openStringsMatchMidiPitches() {
        val tuning = GuitarTuning.STANDARD
        assertEquals(6, tuning.openStringMidi.size)
        // String 6 (low E) -> index 0 = E2 (40) ... String 1 (high E) -> index 5 = E4 (64)
        assertEquals(listOf(40, 45, 50, 55, 59, 64), tuning.openStringMidi)
        assertEquals(40, tuning.midiAt(stringIndex = 0, fret = 0))
        assertEquals(45, tuning.midiAt(stringIndex = 0, fret = 5))
        assertEquals(64, tuning.midiAt(stringIndex = 5, fret = 0))
        assertEquals(76, tuning.midiAt(stringIndex = 5, fret = 12))
    }

    @Test
    fun enharmonicSpelling_usesKeySignatureAccidentals() {
        // F Major uses flats -> Bb, not A#
        assertEquals("Bb", NoteSpelling.spellPitchClass(10, KeySignature.F_MAJOR))
        // G Major uses sharps -> F#, not Gb
        assertEquals("F#", NoteSpelling.spellPitchClass(6, KeySignature.G_MAJOR))
        // Eb Major uses flats -> Eb, Ab, Bb
        assertEquals("Eb", NoteSpelling.spellPitchClass(3, KeySignature.EB_MAJOR))
        assertEquals("Ab", NoteSpelling.spellPitchClass(8, KeySignature.EB_MAJOR))
        // D Major uses sharps -> F#, C#
        assertEquals("C#", NoteSpelling.spellPitchClass(1, KeySignature.D_MAJOR))
    }

    @Test
    fun staffPosition_guitarTreble8vb_mapsMiddleCAndOpenStringsAccurately() {
        // Guitar sounds 1 octave lower than written on treble clef:
        // Sounding C3 (MIDI 48, 5th string 3rd fret) is written as C4 (first ledger line below treble staff).
        // Bottom line of treble staff is written E4 (sounding E3, MIDI 52, 4th string 2nd fret) -> diatonicStep = 0.
        val e3WrittenE4 = StaffMapper.mapMidiToStaff(52, KeySignature.C_MAJOR)
        assertEquals(0, e3WrittenE4.diatonicStepFromE4)
        assertEquals(Accidental.NONE, e3WrittenE4.displayedAccidental)

        val c3WrittenC4 = StaffMapper.mapMidiToStaff(48, KeySignature.C_MAJOR)
        assertEquals(-2, c3WrittenC4.diatonicStepFromE4)
        assertEquals("C3", c3WrittenC4.fullNoteName)

        // Open low E2 (MIDI 40) -> written E3 -> 7 steps below E4 (-7)
        val lowE = StaffMapper.mapMidiToStaff(40, KeySignature.C_MAJOR)
        assertEquals(-7, lowE.diatonicStepFromE4)

        // Open high E4 (MIDI 64) -> written E5 (top space of treble staff) -> +7 steps above E4
        val highE = StaffMapper.mapMidiToStaff(64, KeySignature.C_MAJOR)
        assertEquals(7, highE.diatonicStepFromE4)

        // F# in G major needs NO displayed accidental because F# is already in the key signature
        val fSharpInG = StaffMapper.mapMidiToStaff(54, KeySignature.G_MAJOR)
        assertEquals(Accidental.NONE, fSharpInG.displayedAccidental)

        // F natural in G major needs a NATURAL accidental
        val fNaturalInG = StaffMapper.mapMidiToStaff(53, KeySignature.G_MAJOR)
        assertEquals(Accidental.NATURAL, fNaturalInG.displayedAccidental)
    }

    @Test
    fun scaleCatalog_generatesAllNotesAndFiveCagedPositions() {
        val cMajor = ScaleCatalog.buildScale(rootPitchClass = 0, scaleType = ScaleType.MAJOR)
        assertEquals(listOf(0, 2, 4, 5, 7, 9, 11), cMajor.pitchClasses)

        val positions = ScaleCatalog.generatePositions(
            rootPitchClass = 0,
            scaleType = ScaleType.MAJOR,
            tuning = GuitarTuning.STANDARD,
            maxFret = 15,
        )
        // Full neck + 5 CAGED positions + 3NPS positions
        assertTrue(positions.any { it.system == PositionSystem.FULL_NECK })
        val caged = positions.filter { it.system == PositionSystem.CAGED }
        assertEquals(5, caged.size)
        caged.forEach { pos ->
            assertTrue("Position ${pos.name} should have notes", pos.notes.size >= 12)
            assertTrue("Position ${pos.name} should include root", pos.notes.any { it.isRoot })
        }

        val threeNps = positions.filter { it.system == PositionSystem.THREE_NPS }
        assertEquals(7, threeNps.size)
    }

    @Test
    fun chordCatalog_generatesMultiplePlayablePositionsForAnyRootAndQuality() {
        for (root in 0..11) {
            for (quality in ChordQuality.entries) {
                val voicings = ChordCatalog.generateVoicings(root, quality)
                assertTrue("Expected >= 2 voicings for root=$root quality=$quality", voicings.size >= 2)
                voicings.forEach { voicing ->
                    val sounded = voicing.soundedNotes(GuitarTuning.STANDARD)
                    assertTrue("Voicing ${voicing.name} should sound at least 3 strings", sounded.size >= 3)
                    // Every sounded pitch class must belong to the chord
                    val chordPcs = quality.intervals.map { (root + it) % 12 }.toSet()
                    sounded.forEach { note ->
                        assertTrue(
                            "Voicing ${voicing.name} ($quality root=$root) had unexpected pitch class ${note.pitchClass}",
                            note.pitchClass in chordPcs
                        )
                    }
                }
            }
        }
    }

    @Test
    fun progressionCatalog_transposesIntoKeyWithPositionMatchedVoicings() {
        val axisInG = ProgressionCatalog.resolveProgression(
            progression = ProgressionCatalog.all.first { it.id == "pop_axis" },
            keySignature = KeySignature.G_MAJOR,
            positionZone = PositionZone.OPEN,
        )
        assertEquals(4, axisInG.chords.size)
        assertEquals("G", axisInG.chords[0].symbol)
        assertEquals("D", axisInG.chords[1].symbol)
        assertEquals("Em", axisInG.chords[2].symbol)
        assertEquals("C", axisInG.chords[3].symbol)

        val jazzInC = ProgressionCatalog.resolveProgression(
            progression = ProgressionCatalog.all.first { it.id == "jazz_251" },
            keySignature = KeySignature.C_MAJOR,
            positionZone = PositionZone.MID_NECK,
        )
        assertEquals(listOf("Dm7", "G7", "Cmaj7"), jazzInC.chords.map { it.symbol })
        jazzInC.chords.forEach { chord ->
            assertNotNull(chord.voicing)
            assertTrue(chord.voicing.baseFret >= 2)
        }
    }

    @Test
    fun unisonFinder_locatesAllFretboardPositionsForMidiPitch() {
        // E4 (MIDI 64): open 1st string (5,0), 2nd string fret 5 (4,5), 3rd string fret 9 (3,9), 4th string fret 14 (2,14)
        val unisons = GuitarTuning.STANDARD.findPositionsForMidi(64, maxFret = 15)
        assertEquals(4, unisons.size)
        assertTrue(unisons.contains(FretPosition(stringIndex = 5, fret = 0)))
        assertTrue(unisons.contains(FretPosition(stringIndex = 4, fret = 5)))
        assertTrue(unisons.contains(FretPosition(stringIndex = 3, fret = 9)))
        assertTrue(unisons.contains(FretPosition(stringIndex = 2, fret = 14)))
    }

    @Test
    fun lessonCatalog_coversBeginnerThroughMastery() {
        val lessons = LessonCatalog.allLessons
        assertEquals(24, lessons.size)
        assertEquals(LessonTier.entries.toSet(), lessons.map { it.tier }.toSet())
        lessons.forEach { lesson ->
            assertFalse(lesson.title.isBlank())
            assertFalse(lesson.summary.isBlank())
            assertTrue(lesson.quizQuestions.isNotEmpty())
        }
    }

    @Test
    fun guitaristStyleCatalog_includesRequestedArtistsWithValidPresets() {
        val names = GuitaristStyleCatalog.allProfiles.map { it.name }
        assertTrue(names.contains("Jonny Greenwood"))
        assertTrue(names.contains("Khn de Poitrine"))
        assertTrue(names.contains("The Edge"))
        assertTrue(names.contains("Ani DiFranco"))
        assertTrue(names.contains("Jimi Hendrix"))
        GuitaristStyleCatalog.allProfiles.forEach { p ->
            assertTrue(p.signatureScales.isNotEmpty())
            assertTrue(p.signatureChords.isNotEmpty())
            assertTrue(p.techniques.isNotEmpty())
        }
    }

    @Test
    fun sheetMusicParsers_parseAbcMusicXmlAndPublicDomainLibrary() {
        val library = PublicDomainSheetLibrary.all
        assertTrue(library.size >= 6)
        library.forEach { piece ->
            assertTrue("Piece ${piece.title} must have notes", piece.notes.size >= 12)
            assertTrue(
                "Piece ${piece.title} should assign playable guitar frets",
                piece.notes.filter { it.midi != null }.all { it.stringIndex != null && it.fret != null }
            )
        }

        val customAbc = """
            T:Test Etude
            C:Test Composer
            M:4/4
            L:1/4
            Q:100
            K:G
            G A B c | d2 z2 |
        """.trimIndent()
        val parsedAbc = SheetMusicImporter.parseAuto(customAbc, "etude.abc")
        assertEquals("Test Etude", parsedAbc.title)
        assertEquals(KeySignature.G_MAJOR, parsedAbc.keySignature)
        assertEquals(6, parsedAbc.notes.size)
        assertEquals(null, parsedAbc.notes.last().midi) // Rest

        val customXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <score-partwise>
              <work><work-title>XML Melody</work-title></work>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions><key><fifths>0</fifths></key><time><beats>4</beats><beat-type>4</beat-type></time></attributes>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>1</duration></note>
                <note><pitch><step>E</step><octave>4</octave></pitch><duration>1</duration></note>
                <note><pitch><step>G</step><octave>4</octave></pitch><duration>2</duration></note>
              </measure></part>
            </score-partwise>
        """.trimIndent()
        val parsedXml = SheetMusicImporter.parseAuto(customXml, "melody.musicxml")
        assertEquals("XML Melody", parsedXml.title)
        assertEquals(3, parsedXml.notes.size)
    }

    @Test
    fun earTrainingEngine_generatesChordAndMelodyQuestions() {
        val chordQ = EarTrainingEngine.generateQuestion(EarTrainingMode.CHORD, KeySignature.G_MAJOR, random = kotlin.random.Random(1))
        assertTrue(chordQ.isChord)
        assertEquals(4, chordQ.options.size)
        assertTrue(chordQ.options.contains(chordQ.correctAnswer))
        assertTrue(chordQ.midiSequence.size >= 3)

        val melodyQ = EarTrainingEngine.generateQuestion(EarTrainingMode.MELODY, KeySignature.E_MAJOR, random = kotlin.random.Random(2))
        assertFalse(melodyQ.isChord)
        assertEquals(4, melodyQ.options.size)
        assertTrue(melodyQ.options.contains(melodyQ.correctAnswer))
        assertTrue(melodyQ.midiSequence.size >= 5)
    }
}
