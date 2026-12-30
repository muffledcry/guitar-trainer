package com.muffledcry.guitartrainer.domain

enum class ChordQuality(
    val displayName: String,
    val symbolSuffix: String,
    val intervals: List<Int>,
    val formula: String,
) {
    MAJOR("Major", "", listOf(0, 4, 7), "1 – 3 – 5"),
    MINOR("Minor", "m", listOf(0, 3, 7), "1 – b3 – 5"),
    DOMINANT_7("Dominant 7th", "7", listOf(0, 4, 7, 10), "1 – 3 – 5 – b7"),
    MAJOR_7("Major 7th", "maj7", listOf(0, 4, 7, 11), "1 – 3 – 5 – 7"),
    MINOR_7("Minor 7th", "m7", listOf(0, 3, 7, 10), "1 – b3 – 5 – b7"),
    DIMINISHED("Diminished", "dim", listOf(0, 3, 6), "1 – b3 – b5"),
    AUGMENTED("Augmented", "aug", listOf(0, 4, 8), "1 – 3 – #5"),
    SUS2("Suspended 2nd", "sus2", listOf(0, 2, 7), "1 – 2 – 5"),
    SUS4("Suspended 4th", "sus4", listOf(0, 5, 7), "1 – 4 – 5"),
    POWER_5("Power Chord (5)", "5", listOf(0, 7), "1 – 5"),
    ADD9("Add 9", "add9", listOf(0, 2, 4, 7), "1 – 3 – 5 – 9");
}

data class ChordVoicing(
    val id: String,
    val name: String,
    val cagedShape: String,
    val rootPitchClass: Int,
    val quality: ChordQuality,
    /** 6 entries (string 0 = low E .. string 5 = high E); null = muted (X), 0 = open, >0 = fret */
    val frets: List<Int?>,
    /** Optional fingerings 1..4 per string */
    val fingers: List<Int?>,
    val barreFret: Int? = null,
) {
    val baseFret: Int
        get() = frets.filterNotNull().filter { it > 0 }.minOrNull() ?: 0

    val maxFret: Int
        get() = frets.filterNotNull().maxOrNull() ?: 0

    fun symbol(keySignature: KeySignature = KeySignature.forRootPitchClass(rootPitchClass)): String =
        NoteSpelling.spellPitchClass(rootPitchClass, keySignature) + quality.symbolSuffix

    fun soundedNotes(
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        keySignature: KeySignature = KeySignature.forRootPitchClass(rootPitchClass),
    ): List<FretNote> {
        return frets.mapIndexedNotNull { sIdx, fret ->
            if (fret == null) return@mapIndexedNotNull null
            val midi = tuning.midiAt(sIdx, fret)
            val pc = midi % 12
            val semi = ((pc - rootPitchClass) + 12) % 12
            FretNote(
                stringIndex = sIdx,
                fret = fret,
                midi = midi,
                pitchClass = pc,
                noteName = NoteSpelling.spellPitchClass(pc, keySignature),
                degreeLabel = NoteSpelling.intervalLabel(semi),
                intervalLabel = NoteSpelling.intervalLabel(semi),
                isRoot = pc == rootPitchClass,
                isChordTone = true,
                finger = fingers.getOrNull(sIdx),
            )
        }
    }

    fun staffNotes(
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        keySignature: KeySignature = KeySignature.forRootPitchClass(rootPitchClass),
    ): List<StaffNote> {
        return soundedNotes(tuning, keySignature)
            .sortedBy { it.midi }
            .map { fn ->
                StaffMapper.mapMidiToStaff(
                    soundingMidi = fn.midi,
                    keySignature = keySignature,
                    isRoot = fn.isRoot,
                    degreeLabel = fn.degreeLabel,
                )
            }
    }
}

private data class MovableShapeTemplate(
    val shapeName: String,
    val cagedLabel: String,
    val rootStringIndex: Int, // 0=low E, 1=A, 2=D
    val relativeFrets: List<Int?>, // relative to root fret on rootStringIndex
    val fingers: List<Int?>,
    val usesBarreAtRoot: Boolean = false,
)

object ChordCatalog {

    private val templatesByQuality: Map<ChordQuality, List<MovableShapeTemplate>> = mapOf(
        ChordQuality.MAJOR to listOf(
            MovableShapeTemplate("E-Shape", "E", 0, listOf(0, 2, 2, 1, 0, 0), listOf(1, 3, 4, 2, 1, 1), true),
            MovableShapeTemplate("A-Shape", "A", 1, listOf(null, 0, 2, 2, 2, 0), listOf(null, 1, 2, 3, 4, 1), true),
            MovableShapeTemplate("C-Shape", "C", 1, listOf(null, 0, -1, -3, -2, -3), listOf(null, 4, 3, 1, 2, 1), false),
            MovableShapeTemplate("D-Shape", "D", 2, listOf(null, null, 0, 2, 3, 2), listOf(null, null, 1, 2, 4, 3), false),
            MovableShapeTemplate("G-Shape Triad", "G", 0, listOf(0, -1, -3, -3, -3, 0), listOf(3, 2, 1, 1, 1, 4), false),
        ),
        ChordQuality.MINOR to listOf(
            MovableShapeTemplate("Em-Shape", "E", 0, listOf(0, 2, 2, 0, 0, 0), listOf(1, 3, 4, 1, 1, 1), true),
            MovableShapeTemplate("Am-Shape", "A", 1, listOf(null, 0, 2, 2, 1, 0), listOf(null, 1, 3, 4, 2, 1), true),
            MovableShapeTemplate("Dm-Shape", "D", 2, listOf(null, null, 0, 2, 3, 1), listOf(null, null, 1, 3, 4, 2), false),
            MovableShapeTemplate("Upper Triad", "C", 2, listOf(null, null, 0, -2, -2, -2), listOf(null, null, 3, 1, 1, 1), false),
        ),
        ChordQuality.DOMINANT_7 to listOf(
            MovableShapeTemplate("E7-Shape", "E", 0, listOf(0, 2, 0, 1, 0, 0), listOf(1, 3, 1, 2, 1, 1), true),
            MovableShapeTemplate("A7-Shape", "A", 1, listOf(null, 0, 2, 0, 2, 0), listOf(null, 1, 3, 1, 4, 1), true),
            MovableShapeTemplate("C7-Shape", "C", 1, listOf(null, 0, -1, 0, -2, null), listOf(null, 3, 2, 4, 1, null), false),
            MovableShapeTemplate("D7-Shape", "D", 2, listOf(null, null, 0, 2, 1, 2), listOf(null, null, 1, 3, 2, 4), false),
        ),
        ChordQuality.MAJOR_7 to listOf(
            MovableShapeTemplate("Emaj7-Shape", "E", 0, listOf(0, null, 1, 1, 0, null), listOf(1, null, 3, 4, 2, null), false),
            MovableShapeTemplate("Amaj7-Shape", "A", 1, listOf(null, 0, 2, 1, 2, 0), listOf(null, 1, 3, 2, 4, 1), true),
            MovableShapeTemplate("Dmaj7-Shape", "D", 2, listOf(null, null, 0, 2, 2, 2), listOf(null, null, 1, 2, 3, 4), false),
            MovableShapeTemplate("Cmaj7-Shape", "C", 1, listOf(null, 0, -1, -3, -3, -3), listOf(null, 4, 3, 1, 1, 1), false),
        ),
        ChordQuality.MINOR_7 to listOf(
            MovableShapeTemplate("Em7-Shape", "E", 0, listOf(0, 2, 0, 0, 0, 0), listOf(1, 3, 1, 1, 1, 1), true),
            MovableShapeTemplate("Am7-Shape", "A", 1, listOf(null, 0, 2, 0, 1, 0), listOf(null, 1, 3, 1, 2, 1), true),
            MovableShapeTemplate("Dm7-Shape", "D", 2, listOf(null, null, 0, 2, 1, 1), listOf(null, null, 1, 3, 2, 2), false),
            MovableShapeTemplate("Jazz Shell", "E", 0, listOf(0, null, 0, 0, 0, null), listOf(2, null, 3, 3, 3, null), false),
        ),
        ChordQuality.DIMINISHED to listOf(
            MovableShapeTemplate("Root-6 Dim", "E", 0, listOf(0, 1, 2, 0, null, null), listOf(1, 2, 4, 1, null, null), false),
            MovableShapeTemplate("Root-5 Dim", "A", 1, listOf(null, 0, 1, 2, 1, null), listOf(null, 1, 2, 4, 3, null), false),
            MovableShapeTemplate("Root-4 Dim", "D", 2, listOf(null, null, 0, 1, 3, 1), listOf(null, null, 1, 2, 4, 2), false),
        ),
        ChordQuality.AUGMENTED to listOf(
            MovableShapeTemplate("Root-6 Aug", "E", 0, listOf(0, null, 2, 1, 1, null), listOf(1, null, 4, 2, 3, null), false),
            MovableShapeTemplate("Root-5 Aug", "A", 1, listOf(null, 0, -1, -2, -2, null), listOf(null, 4, 3, 1, 2, null), false),
            MovableShapeTemplate("Root-4 Aug", "D", 2, listOf(null, null, 0, 3, 3, 2), listOf(null, null, 1, 3, 4, 2), false),
        ),
        ChordQuality.SUS2 to listOf(
            MovableShapeTemplate("Asus2-Shape", "A", 1, listOf(null, 0, 2, 2, 0, 0), listOf(null, 1, 3, 4, 1, 1), true),
            MovableShapeTemplate("Dsus2-Shape", "D", 2, listOf(null, null, 0, 2, 3, 0), listOf(null, null, 1, 2, 4, 1), false),
            MovableShapeTemplate("Esus2-Shape", "E", 0, listOf(0, 2, 4, 4, null, null), listOf(1, 2, 3, 4, null, null), false),
        ),
        ChordQuality.SUS4 to listOf(
            MovableShapeTemplate("Esus4-Shape", "E", 0, listOf(0, 2, 2, 2, 0, 0), listOf(1, 2, 3, 4, 1, 1), true),
            MovableShapeTemplate("Asus4-Shape", "A", 1, listOf(null, 0, 2, 2, 3, 0), listOf(null, 1, 2, 3, 4, 1), true),
            MovableShapeTemplate("Dsus4-Shape", "D", 2, listOf(null, null, 0, 2, 3, 3), listOf(null, null, 1, 2, 3, 4), false),
        ),
        ChordQuality.POWER_5 to listOf(
            MovableShapeTemplate("Root-6 Power", "E", 0, listOf(0, 2, 2, null, null, null), listOf(1, 3, 4, null, null, null), false),
            MovableShapeTemplate("Root-5 Power", "A", 1, listOf(null, 0, 2, 2, null, null), listOf(null, 1, 3, 4, null, null), false),
            MovableShapeTemplate("Root-4 Power", "D", 2, listOf(null, null, 0, 2, 3, null), listOf(null, null, 1, 3, 4, null), false),
        ),
        ChordQuality.ADD9 to listOf(
            MovableShapeTemplate("Cadd9-Shape", "C", 1, listOf(null, 0, -1, -3, 0, -3), listOf(null, 3, 2, 1, 4, 1), false),
            MovableShapeTemplate("Eadd9-Shape", "E", 0, listOf(0, 2, 4, 1, 0, 0), listOf(1, 2, 4, 1, 1, 1), true),
            MovableShapeTemplate("Dadd9-Shape", "D", 2, listOf(null, null, 0, -1, -2, 0), listOf(null, null, 3, 2, 1, 4), false),
        ),
    )

    fun generateVoicings(
        rootPitchClass: Int,
        quality: ChordQuality,
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        maxFret: Int = 15,
    ): List<ChordVoicing> {
        val root = ((rootPitchClass % 12) + 12) % 12
        val templates = templatesByQuality[quality].orEmpty()
        val results = mutableListOf<ChordVoicing>()

        templates.forEachIndexed { idx, template ->
            val openPc = tuning.openStringMidi[template.rootStringIndex] % 12
            val baseRootFret = ((root - openPc) + 12) % 12
            val minRel = template.relativeFrets.filterNotNull().minOrNull() ?: 0

            // Try low octave and +12 octave if low doesn't fit or if upper position is within maxFret
            val candidateRoots = listOf(baseRootFret, baseRootFret + 12).distinct()
            for (rootFret in candidateRoots) {
                if (rootFret + minRel < 0) continue
                val computedFrets = template.relativeFrets.map { rel -> rel?.let { it + rootFret } }
                val highest = computedFrets.filterNotNull().maxOrNull() ?: 0
                if (highest > maxFret) continue

                val lowest = computedFrets.filterNotNull().minOrNull() ?: 0
                val isOpen = computedFrets.any { it == 0 }
                val posLabel = if (isOpen) {
                    "Open ${template.shapeName}"
                } else {
                    "${template.shapeName} · Fret $lowest"
                }

                results += ChordVoicing(
                    id = "${root}_${quality.name}_${idx}_$rootFret",
                    name = posLabel,
                    cagedShape = template.cagedLabel,
                    rootPitchClass = root,
                    quality = quality,
                    frets = computedFrets,
                    fingers = if (isOpen) {
                        computedFrets.mapIndexed { sIdx, f -> if (f == 0) null else template.fingers[sIdx] }
                    } else {
                        template.fingers
                    },
                    barreFret = if (!isOpen && template.usesBarreAtRoot && rootFret > 0) rootFret else null,
                )
            }
        }

        return results.sortedWith(compareBy<ChordVoicing> { it.baseFret }.thenBy { it.name })
            .distinctBy { it.frets }
    }
}
