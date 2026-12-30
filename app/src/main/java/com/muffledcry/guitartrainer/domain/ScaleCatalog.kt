package com.muffledcry.guitartrainer.domain

enum class ScaleType(
    val displayName: String,
    val intervals: List<Int>,
    val degreeLabels: List<String>,
    val characterDescription: String,
) {
    MAJOR(
        displayName = "Major (Ionian)",
        intervals = listOf(0, 2, 4, 5, 7, 9, 11),
        degreeLabels = listOf("1", "2", "3", "4", "5", "6", "7"),
        characterDescription = "Bright, resolved foundation of Western harmony.",
    ),
    NATURAL_MINOR(
        displayName = "Natural Minor (Aeolian)",
        intervals = listOf(0, 2, 3, 5, 7, 8, 10),
        degreeLabels = listOf("1", "2", "b3", "4", "5", "b6", "b7"),
        characterDescription = "Expressive minor scale with flat 3rd, 6th, and 7th.",
    ),
    MAJOR_PENTATONIC(
        displayName = "Major Pentatonic",
        intervals = listOf(0, 2, 4, 7, 9),
        degreeLabels = listOf("1", "2", "3", "5", "6"),
        characterDescription = "Open, lyrical 5-note scale ideal for country, pop, and rock.",
    ),
    MINOR_PENTATONIC(
        displayName = "Minor Pentatonic",
        intervals = listOf(0, 3, 5, 7, 10),
        degreeLabels = listOf("1", "b3", "4", "5", "b7"),
        characterDescription = "Essential 5-note guitar improvisation scale across rock and blues.",
    ),
    BLUES(
        displayName = "Blues Scale",
        intervals = listOf(0, 3, 5, 6, 7, 10),
        degreeLabels = listOf("1", "b3", "4", "b5", "5", "b7"),
        characterDescription = "Minor pentatonic plus the expressive flat-5 blue note.",
    ),
    DORIAN(
        displayName = "Dorian Mode",
        intervals = listOf(0, 2, 3, 5, 7, 9, 10),
        degreeLabels = listOf("1", "2", "b3", "4", "5", "6", "b7"),
        characterDescription = "Minor mode with a bright natural 6th; staple of funk, jazz, and fusion.",
    ),
    PHRYGIAN(
        displayName = "Phrygian Mode",
        intervals = listOf(0, 1, 3, 5, 7, 8, 10),
        degreeLabels = listOf("1", "b2", "b3", "4", "5", "b6", "b7"),
        characterDescription = "Dark Spanish and metal color driven by the flat 2nd.",
    ),
    PHRYGIAN_DOMINANT(
        displayName = "Phrygian Dominant",
        intervals = listOf(0, 1, 4, 5, 7, 8, 10),
        degreeLabels = listOf("1", "b2", "3", "4", "5", "b6", "b7"),
        characterDescription = "Exotic 5th mode of harmonic minor with a flat 2nd and major 3rd.",
    ),
    LYDIAN(
        displayName = "Lydian Mode",
        intervals = listOf(0, 2, 4, 6, 7, 9, 11),
        degreeLabels = listOf("1", "2", "3", "#4", "5", "6", "7"),
        characterDescription = "Dreamy, floating major mode with a raised #4th.",
    ),
    MIXOLYDIAN(
        displayName = "Mixolydian Mode",
        intervals = listOf(0, 2, 4, 5, 7, 9, 10),
        degreeLabels = listOf("1", "2", "3", "4", "5", "6", "b7"),
        characterDescription = "Major mode with a flat 7th; ideal over dominant 7th chords.",
    ),
    HARMONIC_MINOR(
        displayName = "Harmonic Minor",
        intervals = listOf(0, 2, 3, 5, 7, 8, 11),
        degreeLabels = listOf("1", "2", "b3", "4", "5", "b6", "7"),
        characterDescription = "Dramatic minor scale with a raised leading tone (major 7th).",
    ),
    MELODIC_MINOR(
        displayName = "Melodic Minor",
        intervals = listOf(0, 2, 3, 5, 7, 9, 11),
        degreeLabels = listOf("1", "2", "b3", "4", "5", "6", "7"),
        characterDescription = "Jazz minor scale combining a minor 3rd with major 6th and 7th.",
    );
}

enum class PositionSystem(val displayName: String) {
    FULL_NECK("Full Neck"),
    CAGED("5 CAGED Positions"),
    THREE_NPS("3-Notes-Per-String"),
}

data class BuiltScale(
    val rootPitchClass: Int,
    val scaleType: ScaleType,
    val pitchClasses: List<Int>,
    val noteNames: List<String>,
)

data class ScalePosition(
    val id: String,
    val name: String,
    val system: PositionSystem,
    val startFret: Int,
    val endFret: Int,
    val notes: List<FretNote>,
)

object ScaleCatalog {

    fun buildScale(rootPitchClass: Int, scaleType: ScaleType): BuiltScale {
        val root = ((rootPitchClass % 12) + 12) % 12
        val keySig = KeySignature.forRootPitchClass(root)
        val pcs = scaleType.intervals.map { (root + it) % 12 }
        val names = pcs.map { NoteSpelling.spellPitchClass(it, keySig) }
        return BuiltScale(root, scaleType, pcs, names)
    }

    fun generatePositions(
        rootPitchClass: Int,
        scaleType: ScaleType,
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        maxFret: Int = 15,
    ): List<ScalePosition> {
        val root = ((rootPitchClass % 12) + 12) % 12
        val keySig = KeySignature.forRootPitchClass(root)
        val intervalToDegree = scaleType.intervals.zip(scaleType.degreeLabels).toMap()
        val scalePcSet = scaleType.intervals.map { (root + it) % 12 }.toSet()

        fun buildFretNote(stringIndex: Int, fret: Int): FretNote? {
            val midi = tuning.midiAt(stringIndex, fret)
            val pc = midi % 12
            if (pc !in scalePcSet) return null
            val semi = ((pc - root) + 12) % 12
            return FretNote(
                stringIndex = stringIndex,
                fret = fret,
                midi = midi,
                pitchClass = pc,
                noteName = NoteSpelling.spellPitchClass(pc, keySig),
                degreeLabel = intervalToDegree[semi] ?: "",
                intervalLabel = NoteSpelling.intervalLabel(semi),
                isRoot = pc == root,
                isChordTone = semi == 0 || semi == 3 || semi == 4 || semi == 7,
            )
        }

        val allNeckNotes = mutableListOf<FretNote>()
        for (s in 0..5) {
            for (f in 0..maxFret) {
                buildFretNote(s, f)?.let { allNeckNotes += it }
            }
        }

        val positions = mutableListOf<ScalePosition>()
        positions += ScalePosition(
            id = "full_neck",
            name = "Full Neck (0–$maxFret)",
            system = PositionSystem.FULL_NECK,
            startFret = 0,
            endFret = maxFret,
            notes = allNeckNotes,
        )

        // Generate 5 CAGED / Box Positions anchored across the octave from the lowest root on string 6
        val lowEStringPc = tuning.openStringMidi[0] % 12
        val baseRootFret = ((root - lowEStringPc) + 12) % 12
        val cagedOffsets = listOf(
            "Position 1 (E-Shape)" to (baseRootFret - 1),
            "Position 2 (D-Shape)" to (baseRootFret + 2),
            "Position 3 (C-Shape)" to (baseRootFret + 4),
            "Position 4 (A-Shape)" to (baseRootFret + 7),
            "Position 5 (G-Shape)" to (baseRootFret + 9),
        )

        cagedOffsets.forEachIndexed { idx, (label, rawStart) ->
            var start = ((rawStart % 12) + 12) % 12
            if (start > maxFret - 4) start = (start - 12).coerceAtLeast(0)
            val end = (start + 4).coerceAtMost(maxFret)
            val boxNotes = allNeckNotes.filter { it.fret in start..end }
            positions += ScalePosition(
                id = "caged_${idx + 1}",
                name = "$label · Frets $start–$end",
                system = PositionSystem.CAGED,
                startFret = start,
                endFret = end,
                notes = boxNotes,
            )
        }

        // Generate 7 Three-Notes-Per-String (3NPS) positions for 7-note scales
        if (scaleType.intervals.size == 7) {
            val scaleNotesOnLowE = (0..11).mapNotNull { f ->
                buildFretNote(0, f)?.let { f to it }
            }
            scaleNotesOnLowE.take(7).forEachIndexed { idx, (startFretOnE, startNote) ->
                val notes3nps = mutableListOf<FretNote>()
                var currentScaleIdx = scaleType.intervals.indexOf(((startNote.pitchClass - root) + 12) % 12)
                if (currentScaleIdx < 0) currentScaleIdx = 0

                var minMidiForString = startNote.midi
                var minFretUsed = startFretOnE
                var maxFretUsed = startFretOnE

                for (s in 0..5) {
                    var picked = 0
                    var f = (minMidiForString - tuning.openStringMidi[s]).coerceAtLeast(0)
                    // Ensure we find 3 consecutive scale tones on this string
                    while (picked < 3 && f <= maxFret + 4) {
                        val note = buildFretNote(s, f)
                        if (note != null && f <= maxFret) {
                            notes3nps += note
                            if (note.fret < minFretUsed) minFretUsed = note.fret
                            if (note.fret > maxFretUsed) maxFretUsed = note.fret
                            minMidiForString = note.midi + 1
                            picked++
                        } else if (note != null) {
                            break
                        }
                        f++
                    }
                }
                if (notes3nps.isNotEmpty()) {
                    positions += ScalePosition(
                        id = "3nps_${idx + 1}",
                        name = "3NPS Pattern ${idx + 1} (Degree ${scaleType.degreeLabels[currentScaleIdx]}) · Frets $minFretUsed–$maxFretUsed",
                        system = PositionSystem.THREE_NPS,
                        startFret = minFretUsed,
                        endFret = maxFretUsed,
                        notes = notes3nps,
                    )
                }
            }
        }

        return positions
    }

    /** Returns an ascending 1-octave scale starting around C3-B3 for crisp treble-clef staff display. */
    fun staffNotesForScale(rootPitchClass: Int, scaleType: ScaleType): List<StaffNote> {
        val root = ((rootPitchClass % 12) + 12) % 12
        val keySig = KeySignature.forRootPitchClass(root)
        val baseMidi = 48 + root // C3..B3 (written C4..B4 on guitar treble staff)
        val intervalsWithOctave = scaleType.intervals + 12
        val labelsWithOctave = scaleType.degreeLabels + "1"
        return intervalsWithOctave.mapIndexed { idx, semi ->
            val midi = baseMidi + semi
            StaffMapper.mapMidiToStaff(
                soundingMidi = midi,
                keySignature = keySig,
                isRoot = semi == 0 || semi == 12,
                degreeLabel = labelsWithOctave[idx],
            )
        }
    }
}
