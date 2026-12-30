package com.muffledcry.guitartrainer.domain

import kotlin.math.pow

enum class Accidental(val symbol: String) {
    NONE(""),
    SHARP("♯"),
    FLAT("♭"),
    NATURAL("♮"),
}

enum class KeySignature(
    val displayName: String,
    val rootPitchClass: Int,
    val sharpCount: Int, // positive = sharps, negative = flats
    val relativeMinorName: String,
) {
    C_MAJOR("C", 0, 0, "Am"),
    G_MAJOR("G", 7, 1, "Em"),
    D_MAJOR("D", 2, 2, "Bm"),
    A_MAJOR("A", 9, 3, "F#m"),
    E_MAJOR("E", 4, 4, "C#m"),
    B_MAJOR("B", 11, 5, "G#m"),
    F_SHARP_MAJOR("F#", 6, 6, "D#m"),
    DB_MAJOR("Db", 1, -5, "Bbm"),
    AB_MAJOR("Ab", 8, -4, "Fm"),
    EB_MAJOR("Eb", 3, -3, "Cm"),
    BB_MAJOR("Bb", 10, -2, "Gm"),
    F_MAJOR("F", 5, -1, "Dm");

    val preferFlats: Boolean get() = sharpCount < 0

    /** Order of sharps on treble staff: F5, C5, G5, D5, A4, E5, B4 (diatonic steps from E4) */
    val keySignatureSteps: List<Int>
        get() = when {
            sharpCount > 0 -> listOf(8, 5, 9, 6, 3, 7, 4).take(sharpCount)
            sharpCount < 0 -> listOf(4, 7, 3, 6, 2, 5, 1).take(-sharpCount)
            else -> emptyList()
        }

    /** Pitch classes altered by the key signature, keyed by diatonic letter index (C=0..B=6). */
    val alteredLetterAccidental: Map<Int, Accidental>
        get() {
            val map = mutableMapOf<Int, Accidental>()
            if (sharpCount > 0) {
                val sharpLetters = listOf(3, 0, 4, 1, 5, 2, 6) // F C G D A E B
                for (i in 0 until sharpCount) map[sharpLetters[i]] = Accidental.SHARP
            } else if (sharpCount < 0) {
                val flatLetters = listOf(6, 2, 5, 1, 4, 0, 3) // B E A D G C F
                for (i in 0 until -sharpCount) map[flatLetters[i]] = Accidental.FLAT
            }
            return map
        }

    companion object {
        fun forRootPitchClass(pitchClass: Int): KeySignature {
            val pc = ((pitchClass % 12) + 12) % 12
            return entries.first { it.rootPitchClass == pc }
        }
    }
}

data class FretPosition(
    val stringIndex: Int, // 0 = low E (6th string), 5 = high E (1st string)
    val fret: Int,
)

data class FretNote(
    val stringIndex: Int,
    val fret: Int,
    val midi: Int,
    val pitchClass: Int,
    val noteName: String,
    val degreeLabel: String = "",
    val intervalLabel: String = "",
    val isRoot: Boolean = false,
    val isChordTone: Boolean = false,
    val finger: Int? = null,
)

enum class GuitarTuning(
    val displayName: String,
    val openStringMidi: List<Int>, // index 0 = 6th string (lowest), index 5 = 1st string (highest)
    val stringLabels: List<String>,
) {
    STANDARD(
        displayName = "Standard (E A D G B e)",
        openStringMidi = listOf(40, 45, 50, 55, 59, 64),
        stringLabels = listOf("E", "A", "D", "G", "B", "e"),
    ),
    DROP_D(
        displayName = "Drop D (D A D G B e)",
        openStringMidi = listOf(38, 45, 50, 55, 59, 64),
        stringLabels = listOf("D", "A", "D", "G", "B", "e"),
    ),
    DADGAD(
        displayName = "DADGAD (D A D G A D)",
        openStringMidi = listOf(38, 45, 50, 55, 57, 62),
        stringLabels = listOf("D", "A", "D", "G", "A", "d"),
    );

    fun midiAt(stringIndex: Int, fret: Int): Int = openStringMidi[stringIndex] + fret

    fun findPositionsForMidi(midi: Int, maxFret: Int = 15): List<FretPosition> {
        val result = mutableListOf<FretPosition>()
        for (s in openStringMidi.indices) {
            val fret = midi - openStringMidi[s]
            if (fret in 0..maxFret) {
                result += FretPosition(stringIndex = s, fret = fret)
            }
        }
        return result
    }
}

object NoteSpelling {
    private val SHARP_NAMES = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    private val FLAT_NAMES = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

    private val INTERVAL_NAMES = listOf(
        "R", "b2", "2", "b3", "3", "4", "b5", "5", "b6", "6", "b7", "7"
    )

    fun spellPitchClass(pitchClass: Int, keySignature: KeySignature): String {
        val pc = ((pitchClass % 12) + 12) % 12
        return if (keySignature.preferFlats) FLAT_NAMES[pc] else SHARP_NAMES[pc]
    }

    fun spellPitchClassWithOctave(midi: Int, keySignature: KeySignature): String {
        val name = spellPitchClass(midi % 12, keySignature)
        val octave = (midi / 12) - 1
        return "$name$octave"
    }

    fun intervalLabel(semitonesFromRoot: Int): String {
        val s = ((semitonesFromRoot % 12) + 12) % 12
        return INTERVAL_NAMES[s]
    }

    fun midiToFrequencyHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)
}

data class StaffNote(
    val midi: Int,
    val noteName: String,
    val fullNoteName: String,
    /** Diatonic step relative to E4 (bottom line of treble clef = 0). G4 = 2, B4 = 4, D5 = 6, F5 = 8. */
    val diatonicStepFromE4: Int,
    val displayedAccidental: Accidental,
    val isRoot: Boolean = false,
    val degreeLabel: String = "",
)

object StaffMapper {
    // Letter indices: C=0, D=1, E=2, F=3, G=4, A=5, B=6
    private val SHARP_LETTER_INDEX = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6)
    private val SHARP_ACCIDENTAL = arrayOf(
        Accidental.NONE, Accidental.SHARP, Accidental.NONE, Accidental.SHARP,
        Accidental.NONE, Accidental.NONE, Accidental.SHARP, Accidental.NONE,
        Accidental.SHARP, Accidental.NONE, Accidental.SHARP, Accidental.NONE,
    )
    private val FLAT_LETTER_INDEX = intArrayOf(0, 1, 1, 2, 2, 3, 4, 4, 5, 5, 6, 6)
    private val FLAT_ACCIDENTAL = arrayOf(
        Accidental.NONE, Accidental.FLAT, Accidental.NONE, Accidental.FLAT,
        Accidental.NONE, Accidental.NONE, Accidental.FLAT, Accidental.NONE,
        Accidental.FLAT, Accidental.NONE, Accidental.FLAT, Accidental.NONE,
    )

    /**
     * Maps a sounding guitar MIDI note onto the standard 8vb treble staff.
     * Guitar is a transposing instrument written 1 octave higher than it sounds,
     * so writtenMidi = soundingMidi + 12.
     */
    fun mapMidiToStaff(
        soundingMidi: Int,
        keySignature: KeySignature,
        isRoot: Boolean = false,
        degreeLabel: String = "",
    ): StaffNote {
        val pc = ((soundingMidi % 12) + 12) % 12
        val soundingOctave = (soundingMidi / 12) - 1
        val writtenOctave = soundingOctave + 1

        val letterIdx = if (keySignature.preferFlats) FLAT_LETTER_INDEX[pc] else SHARP_LETTER_INDEX[pc]
        val intrinsicAcc = if (keySignature.preferFlats) FLAT_ACCIDENTAL[pc] else SHARP_ACCIDENTAL[pc]

        // E4 has letterIdx = 2 and writtenOctave = 4 -> absolute diatonic index = 4 * 7 + 2 = 30
        val absoluteDiatonic = writtenOctave * 7 + letterIdx
        val stepFromE4 = absoluteDiatonic - (4 * 7 + 2)

        val keyAcc = keySignature.alteredLetterAccidental[letterIdx] ?: Accidental.NONE
        val displayedAcc = when {
            intrinsicAcc == keyAcc -> Accidental.NONE
            intrinsicAcc == Accidental.NONE && keyAcc != Accidental.NONE -> Accidental.NATURAL
            else -> intrinsicAcc
        }

        val name = NoteSpelling.spellPitchClass(pc, keySignature)
        return StaffNote(
            midi = soundingMidi,
            noteName = name,
            fullNoteName = "$name$soundingOctave",
            diatonicStepFromE4 = stepFromE4,
            displayedAccidental = displayedAcc,
            isRoot = isRoot,
            degreeLabel = degreeLabel,
        )
    }
}
