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
    ),
    HALF_STEP_DOWN("Half-step down (Eb Ab Db Gb Bb eb)", listOf(39, 44, 49, 54, 58, 63), listOf("Eb", "Ab", "Db", "Gb", "Bb", "eb")),
    OPEN_G("Open G (D G D G B D)", listOf(38, 43, 50, 55, 59, 62), listOf("D", "G", "D", "G", "B", "d")),
    OPEN_D("Open D (D A D F# A D)", listOf(38, 45, 50, 54, 57, 62), listOf("D", "A", "D", "F#", "A", "d"));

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

    private val letterNames = listOf("C", "D", "E", "F", "G", "A", "B")
    private val naturalPitchClasses = listOf(0, 2, 4, 5, 7, 9, 11)

    /** Prefer the actual diatonic spelling of this key (e.g. E# in F# major). */
    fun spellPitchClass(pitchClass: Int, keySignature: KeySignature): String {
        val pc = Math.floorMod(pitchClass, 12)
        val altered = keySignature.alteredLetterAccidental
        for (letter in letterNames.indices) {
            val accidental = altered[letter] ?: Accidental.NONE
            val offset = when (accidental) { Accidental.SHARP -> 1; Accidental.FLAT -> -1; else -> 0 }
            if (Math.floorMod(naturalPitchClasses[letter] + offset, 12) == pc) {
                return letterNames[letter] + when (accidental) { Accidental.SHARP -> "#"; Accidental.FLAT -> "b"; else -> "" }
            }
        }
        return if (keySignature.preferFlats) FLAT_NAMES[pc] else SHARP_NAMES[pc]
    }

    internal data class SpelledPitch(val name: String, val letter: Int, val accidental: Accidental, val octave: Int)

    internal fun spellMidi(midi: Int, keySignature: KeySignature): SpelledPitch {
        val name = spellPitchClass(midi, keySignature)
        val letter = letterNames.indexOf(name.take(1))
        val accidental = when { name.endsWith("#") -> Accidental.SHARP; name.endsWith("b") -> Accidental.FLAT; else -> Accidental.NONE }
        val offset = when (accidental) { Accidental.SHARP -> 1; Accidental.FLAT -> -1; else -> 0 }
        val octave = Math.floorDiv(midi - naturalPitchClasses[letter] - offset, 12) - 1
        return SpelledPitch(name, letter, accidental, octave)
    }

    fun spellPitchClassWithOctave(midi: Int, keySignature: KeySignature): String {
        val spelled = spellMidi(midi, keySignature)
        return "${spelled.name}${spelled.octave}"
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
        val spelled = NoteSpelling.spellMidi(soundingMidi, keySignature)
        val soundingOctave = spelled.octave
        val writtenOctave = soundingOctave + 1
        val letterIdx = spelled.letter
        val intrinsicAcc = spelled.accidental

        // E4 has letterIdx = 2 and writtenOctave = 4 -> absolute diatonic index = 4 * 7 + 2 = 30
        val absoluteDiatonic = writtenOctave * 7 + letterIdx
        val stepFromE4 = absoluteDiatonic - (4 * 7 + 2)

        val keyAcc = keySignature.alteredLetterAccidental[letterIdx] ?: Accidental.NONE
        val displayedAcc = when {
            intrinsicAcc == keyAcc -> Accidental.NONE
            intrinsicAcc == Accidental.NONE && keyAcc != Accidental.NONE -> Accidental.NATURAL
            else -> intrinsicAcc
        }

        val name = spelled.name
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
