package com.muffledcry.guitartrainer.domain

import kotlin.math.abs
import kotlin.math.roundToLong

/** One sounding pitch in a score frame. A sustained voice is not re-plucked. */
data class SheetPitch(
    val midi: Int,
    val label: String,
    val durationBeats: Float,
    val attack: Boolean = true,
    val stringIndex: Int? = null,
    val fret: Int? = null,
    /** Written note segment, distinct from a tied pitch's sounding length. */
    val notatedBeats: Float = durationBeats,
)

data class SheetNoteEvent(
    val midi: Int?, // compatibility: lowest active pitch, null for rest
    val durationBeats: Float, // quarter-note units until the next timeline boundary
    val label: String,
    val stringIndex: Int?,
    val fret: Int?,
    val pitches: List<SheetPitch> = midi?.let { listOf(SheetPitch(it, label, durationBeats, true, stringIndex, fret)) }.orEmpty(),
    val onsetBeats: Float = 0f,
    val measureNumber: Int = 1,
    val measureStart: Boolean = false,
    val tempoBpm: Float? = null,
) {
    val isRest: Boolean get() = pitches.isEmpty()
    val isChord: Boolean get() = pitches.size > 1
    val attacks: List<SheetPitch> get() = pitches.filter { it.attack }
    val rhythmLabel: String get() = SheetRhythm.describe(durationBeats)
}

data class SheetPiece(
    val id: String,
    val title: String,
    val composer: String,
    val era: String,
    val keySignature: KeySignature,
    val timeSignature: String,
    val defaultBpm: Int,
    val tuning: GuitarTuning = GuitarTuning.STANDARD,
    val notes: List<SheetNoteEvent>,
    val isImported: Boolean = false,
    val notices: List<String> = emptyList(),
) {
    /** Preserve exact pitches/timing while changing only guitar positions. */
    fun reFinger(tuning: GuitarTuning): SheetPiece =
        if (this.tuning == tuning) this else copy(tuning = tuning, notes = GuitarFingeringAssigner.assignFrames(notes, keySignature, tuning))

    fun effectiveBpm(eventIndex: Int, practiceBpm: Int): Double =
        (notes.getOrNull(eventIndex)?.tempoBpm?.toDouble() ?: defaultBpm.toDouble()) * practiceBpm.coerceIn(30, 180) / defaultBpm.coerceAtLeast(1)

    fun eventDurationMs(eventIndex: Int, practiceBpm: Int): Long =
        (60_000.0 / effectiveBpm(eventIndex, practiceBpm) * (notes.getOrNull(eventIndex)?.durationBeats ?: 0f)).roundToLong().coerceAtLeast(1)

    /** An attack can span several score frames (ties or a second voice). */
    fun attackDurationMs(eventIndex: Int, pitch: SheetPitch, practiceBpm: Int): Long {
        var remaining = pitch.durationBeats.toDouble()
        var total = 0.0
        for (index in eventIndex until notes.size) {
            if (remaining <= 0.000001) break
            val length = minOf(remaining, notes[index].durationBeats.toDouble())
            total += length * 60_000.0 / effectiveBpm(index, practiceBpm)
            remaining -= length
        }
        return total.roundToLong().coerceAtLeast(1)
    }

}

object SheetRhythm {
    data class Glyph(val baseBeats: Float, val dots: Int = 0, val triplet: Boolean = false)
    private val names = listOf(
        8f to "breve", 4f to "whole", 2f to "half", 1f to "quarter",
        0.5f to "eighth", 0.25f to "sixteenth", 0.125f to "thirty-second", 0.0625f to "sixty-fourth",
    )
    fun glyph(beats: Float): Glyph {
        for ((base, _) in names) for (dots in 0..3) {
            val duration = base * (2f - 1f / (1 shl dots))
            if (abs(beats - duration) < 0.0001f) return Glyph(base, dots)
        }
        for ((base, _) in names) if (abs(beats - base * 2f / 3f) < 0.0001f) return Glyph(base, triplet = true)
        return Glyph(beats)
    }
    fun describe(beats: Float): String {
        val glyph = glyph(beats)
        val base = names.firstOrNull { it.first == glyph.baseBeats }?.second
        if (base != null) {
            val prefix = when (glyph.dots) { 1 -> "dotted "; 2 -> "double-dotted "; 3 -> "triple-dotted "; else -> "" }
            return prefix + base + if (glyph.triplet) " triplet" else ""
        }
        return "%.3f".format(java.util.Locale.ROOT, beats).trimEnd('0').trimEnd('.') + " beats"
    }
}

object GuitarFingeringAssigner {
    fun assignFingerings(
        rawNotes: List<Pair<Int?, Float>>,
        keySignature: KeySignature,
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        maxFret: Int = 15,
    ): List<SheetNoteEvent> {
        var onset = 0f
        val frames = rawNotes.map { (midi, beats) ->
            SheetNoteEvent(midi, beats, midi?.let { NoteSpelling.spellPitchClassWithOctave(it, keySignature) } ?: "Rest", null, null,
                onsetBeats = onset).also { onset += beats }
        }
        return assignFrames(frames, keySignature, tuning, maxFret)
    }

    fun assignFrames(
        frames: List<SheetNoteEvent>, keySignature: KeySignature,
        tuning: GuitarTuning = GuitarTuning.STANDARD, maxFret: Int = 15,
    ): List<SheetNoteEvent> {
        var lastFret = 2
        var lastString = 3
        var previous = emptyMap<Int, FretPosition>()
        return frames.map { frame ->
            val notes = frame.pitches.sortedBy { it.midi }
            // Keep fingers on the same strings for continuing voices.
            val held = notes.filterNot { it.attack }.mapNotNull { n -> previous[n.midi]?.let { n.midi to it } }.toMap()
            val occupied = held.values.map { it.stringIndex }.toSet()
            val new = notes.filter { it.midi !in held }.distinctBy { it.midi }
            val candidates = new.associate { n -> n.midi to tuning.findPositionsForMidi(n.midi, maxFret).sortedBy {
                abs(it.fret - lastFret) * 2 + abs(it.stringIndex - lastString) + it.fret / 5
            } }
            // At most six strings. Bound search: never transpose a score to fake playability.
            var best = emptyMap<Int, FretPosition>()
            var bestCost = Int.MAX_VALUE
            var visited = 0
            val chosen = mutableMapOf<Int, FretPosition>()
            fun search(index: Int, used: Set<Int>, cost: Int) {
                if (++visited > 30_000 || cost >= bestCost) return
                if (index == new.size || used.size == 6) {
                    val finalCost = cost + (new.size - chosen.size) * 1000
                    val fretted = (held.values + chosen.values).map { it.fret }.filter { it > 0 }
                    val span = if (fretted.isEmpty()) 0 else fretted.max() - fretted.min()
                    val total = finalCost + span * span
                    if (total < bestCost) { bestCost = total; best = chosen.toMap() }
                    return
                }
                val midi = new[index].midi
                for (pos in candidates.getValue(midi).filter { it.stringIndex !in used }) {
                    chosen[midi] = pos
                    search(index + 1, used + pos.stringIndex, cost + abs(pos.fret - lastFret) + abs(pos.stringIndex - lastString))
                    chosen.remove(midi)
                }
                search(index + 1, used, cost)
            }
            // Limit combinatorial depth for dense orchestral chords, retaining all pitches.
            if (new.size <= 12) search(0, occupied, 0)
            val mapped = held + best
            previous = mapped
            mapped.values.lastOrNull()?.let { lastString = it.stringIndex; if (it.fret > 0) lastFret = it.fret }
            val pitches = notes.map { n ->
                val pos = mapped[n.midi]
                n.copy(label = NoteSpelling.spellPitchClassWithOctave(n.midi, keySignature), stringIndex = pos?.stringIndex, fret = pos?.fret)
            }
            val first = pitches.firstOrNull()
            frame.copy(midi = first?.midi, label = pitches.joinToString(" + ") { it.label }.ifEmpty { "Rest" },
                stringIndex = first?.stringIndex, fret = first?.fret, pitches = pitches)
        }
    }
}

object SheetMusicImporter {
    fun parseAuto(content: String, fileName: String = "Imported Sheet"): SheetPiece {
        require(content.length <= 2_000_000) { "Sheet is too large (2 million character limit)." }
        val trimmed = content.trim().trimStart('\uFEFF')
        val cleanName = fileName.substringBeforeLast('.').ifBlank { "Imported Sheet" }
        return if (trimmed.startsWith("<")) {
            MusicXmlParser.parse(trimmed, fallbackTitle = cleanName)
        } else {
            AbcNotationParser.parse(trimmed, fallbackTitle = cleanName)
        }
    }
}

object PublicDomainSheetLibrary {
    val all: List<SheetPiece> by lazy {
        listOf(
            AbcNotationParser.parse(
                id = "pd_ode_to_joy",
                era = "Classical (1824) · Public Domain",
                isImported = false,
                abcText = """
                    T:Ode to Joy (Symphony No. 9)
                    C:Ludwig van Beethoven
                    M:4/4
                    L:1/4
                    Q:104
                    K:C
                    E E F G | G F E D | C C D E | E3/2 D/2 D2 |
                    E E F G | G F E D | C C D E | D3/2 C/2 C2 |
                """.trimIndent(),
            ),
            AbcNotationParser.parse(
                id = "pd_greensleeves",
                era = "Renaissance Folk (~1580) · Public Domain",
                isImported = false,
                abcText = """
                    T:Greensleeves
                    C:Traditional English Folk
                    M:6/8
                    L:1/8
                    Q:84
                    K:Am
                    A | c2 d e3/2 f/2 e | d2 B G3/2 A/2 B | c2 A A3/2 ^G/2 A | B2 ^G E2 A |
                    c2 d e3/2 f/2 e | d2 B G3/2 A/2 B | c3/2 B/2 A ^G3/2 ^F/2 ^G | A3 A2 |
                """.trimIndent(),
            ),
            AbcNotationParser.parse(
                id = "pd_spanish_romance",
                era = "19th-Century Classical Guitar · Public Domain",
                isImported = false,
                abcText = """
                    T:Romance Anónimo (Spanish Romance)
                    C:Traditional
                    M:3/4
                    L:1/8
                    Q:88
                    K:Em
                    b g e b g e | b g e b g e | b g e a g e | g f e f e d |
                    e B G e B G | e B G g B G | b g e b g e | e' b g e' b g |
                """.trimIndent(),
            ),
            AbcNotationParser.parse(
                id = "pd_bach_bourree",
                era = "Baroque (~1715) · Public Domain",
                isImported = false,
                abcText = """
                    T:Bourrée in E Minor (BWV 996)
                    C:Johann Sebastian Bach
                    M:4/4
                    L:1/8
                    Q:96
                    K:Em
                    e f | g2 f2 e2 ^d2 | e2 B2 c2 d2 | c2 B2 A2 G2 | F4 B2 e f |
                    g2 f2 e2 ^d2 | e2 g2 f2 a2 | g2 f2 e2 ^d2 | e4 |
                """.trimIndent(),
            ),
            AbcNotationParser.parse(
                id = "pd_minuet_in_g",
                era = "Baroque (1725) · Public Domain",
                isImported = false,
                abcText = """
                    T:Minuet in G Major (BWV Anh. 114)
                    C:Christian Petzold / J.S. Bach Notebook
                    M:3/4
                    L:1/8
                    Q:100
                    K:G
                    d2 G A B c | d2 G2 G2 | e2 c d e f | g2 G2 G2 |
                    c2 d c B A | B2 c B A G | A2 B A G F | G6 |
                """.trimIndent(),
            ),
            AbcNotationParser.parse(
                id = "pd_malaguena",
                era = "Spanish Flamenco Folk · Public Domain",
                isImported = false,
                abcText = """
                    T:Malagueña (Traditional Motif)
                    C:Traditional Spanish Folk
                    M:3/4
                    L:1/8
                    Q:92
                    K:E
                    E B E c E B | E B E ^G E B | E A E c E A | E ^G E B E ^G |
                    F c F d F c | E B E ^G E B |
                """.trimIndent(),
            ),
        )
    }
}
