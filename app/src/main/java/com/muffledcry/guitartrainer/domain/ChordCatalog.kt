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
        require(maxFret in 0..24)
        val root = Math.floorMod(rootPitchClass, 12)
        val wanted = quality.intervals.map { (root + it) % 12 }.toSet()
        val standard = GuitarTuning.STANDARD.openStringMidi
        val results = mutableListOf<ChordVoicing>()
        fun isExact(frets: List<Int?>): Boolean {
            if (frets.any { it != null && it !in 0..maxFret }) return false
            val actual = frets.mapIndexedNotNull { string, fret -> fret?.let { tuning.midiAt(string, it) % 12 } }.toSet()
            if (actual != wanted) return false
            val stopped = frets.filterNotNull().filter { it > 0 }
            return stopped.isEmpty() || stopped.max() - stopped.min() <= 4
        }

        templatesByQuality[quality].orEmpty().forEachIndexed { idx, template ->
            // Templates describe standard-tuning sounding pitches. Translate
            // those pitches into the actual tuning, not just the root fret.
            val rootBase = Math.floorMod(root - standard[template.rootStringIndex], 12)
            for (rootFret in listOf(rootBase - 12, rootBase, rootBase + 12, rootBase + 24).distinct()) {
                val frets = template.relativeFrets.mapIndexed { string, rel ->
                    rel?.let { standard[string] + rootFret + it - tuning.openStringMidi[string] }
                }
                if (!isExact(frets)) continue
                val deltas = template.relativeFrets.indices.filter { template.relativeFrets[it] != null }
                    .map { standard[it] - tuning.openStringMidi[it] }.distinct()
                val unchangedShape = deltas.size == 1
                val actualRoot = rootFret + (standard[template.rootStringIndex] - tuning.openStringMidi[template.rootStringIndex])
                val shape = if (unchangedShape) template.shapeName else "Retuned ${template.shapeName}"
                val isOpen = frets.any { it == 0 }
                val lowest = frets.filterNotNull().filter { it > 0 }.minOrNull() ?: 0
                results += ChordVoicing(
                    id = "${root}_${quality.name}_${idx}_$rootFret",
                    name = if (isOpen) "Open $shape" else "$shape · Fret $lowest",
                    cagedShape = if (unchangedShape) template.cagedLabel else "Retuned",
                    rootPitchClass = root,
                    quality = quality,
                    frets = frets,
                    fingers = if (unchangedShape) frets.mapIndexed { string, fret ->
                        if (fret == null || fret == 0) null else template.fingers[string]
                    } else List(6) { null },
                    barreFret = if (unchangedShape && !isOpen && template.usesBarreAtRoot && actualRoot > 0) actualRoot else null,
                )
            }
        }

        // Some qualities/tunings have no intact standard shape. Find a few
        // exact alternatives within four frets; never label a chord whose
        // sounded pitch classes disagree with its quality.
        val distinct = results.distinctBy { it.frets }.toMutableList()
        if (distinct.size < 3) {
            val seen = distinct.map { it.frets }.toMutableSet()
            for (anchor in 1..maxFret.coerceAtLeast(1)) {
                if (distinct.size >= 5) break
                val choices = tuning.openStringMidi.indices.map { string ->
                    (listOf(0) + (anchor..minOf(anchor + 4, maxFret)).toList())
                        .distinct().filter { it in 0..maxFret && tuning.midiAt(string, it) % 12 in wanted } + listOf<Int?>(null)
                }
                fun search(string: Int, frets: List<Int?>, heard: Set<Int>) {
                    if (distinct.size >= 5 || wanted.size - heard.size > choices.size - string) return
                    if (string == choices.size) {
                        if (heard != wanted || !isExact(frets) || !seen.add(frets)) return
                        val base = frets.filterNotNull().filter { it > 0 }.minOrNull() ?: 0
                        distinct += ChordVoicing(
                            id = "${root}_${quality.name}_exact_${frets.joinToString("_") { it?.toString() ?: "x" }}",
                            name = "Exact voicing · Fret $base", cagedShape = "Alternate",
                            rootPitchClass = root, quality = quality, frets = frets,
                            fingers = List(6) { null },
                        )
                        return
                    }
                    for (fret in choices[string]) {
                        search(string + 1, frets + fret, if (fret == null) heard else heard + (tuning.midiAt(string, fret) % 12))
                        if (distinct.size >= 5) break
                    }
                }
                search(0, emptyList(), emptySet())
            }
        }
        return distinct.sortedWith(compareBy<ChordVoicing> { it.baseFret }.thenBy { it.name })

    }
}
