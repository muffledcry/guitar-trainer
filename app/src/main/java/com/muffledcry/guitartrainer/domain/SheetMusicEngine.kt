package com.muffledcry.guitartrainer.domain

import kotlin.math.abs

data class SheetNoteEvent(
    val midi: Int?, // null represents a rest
    val durationBeats: Float,
    val label: String,
    val stringIndex: Int?,
    val fret: Int?,
)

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
)

object GuitarFingeringAssigner {
    fun assignFingerings(
        rawNotes: List<Pair<Int?, Float>>,
        keySignature: KeySignature,
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        maxFret: Int = 15,
    ): List<SheetNoteEvent> {
        var lastFret = 2
        var lastString = 3
        return rawNotes.map { (midi, beats) ->
            if (midi == null) {
                SheetNoteEvent(null, beats, "Rest", null, null)
            } else {
                // Clamp into standard playable guitar range (E2=40 .. G5=79) by octave shift if needed
                var playableMidi = midi
                while (playableMidi < tuning.openStringMidi.first()) playableMidi += 12
                while (playableMidi > tuning.openStringMidi.last() + maxFret) playableMidi -= 12

                val candidates = tuning.findPositionsForMidi(playableMidi, maxFret)
                val best = candidates.minByOrNull { pos ->
                    val fretDist = if (pos.fret == 0) 1 else abs(pos.fret - lastFret)
                    val stringDist = abs(pos.stringIndex - lastString)
                    fretDist * 2 + stringDist + (pos.fret / 5)
                }
                if (best != null) {
                    lastFret = if (best.fret == 0) lastFret else best.fret
                    lastString = best.stringIndex
                }
                SheetNoteEvent(
                    midi = playableMidi,
                    durationBeats = beats,
                    label = NoteSpelling.spellPitchClassWithOctave(playableMidi, keySignature),
                    stringIndex = best?.stringIndex,
                    fret = best?.fret,
                )
            }
        }
    }
}

/**
 * Pure Kotlin ABC Notation parser (https://abcnotation.com/) supporting headers (T, C, M, L, Q, K)
 * and standard melodic bodies (accidentals ^ _ =, octaves , ', durations, rests z).
 * Guitar sounding pitches are mapped one octave below treble notation (8vb) so melodies sit naturally on guitar.
 */
object AbcNotationParser {

    private val LETTER_BASE_PC = mapOf(
        'C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11
    )

    fun parse(
        abcText: String,
        id: String = "imported_${System.currentTimeMillis()}",
        fallbackTitle: String = "Imported ABC Sheet",
        era: String = "Imported",
        isImported: Boolean = true,
    ): SheetPiece {
        var title = fallbackTitle
        var composer = "Unknown"
        var meter = "4/4"
        var defaultUnitBeats = 0.5f // L:1/8 -> 0.5 quarter-note beats
        var bpm = 96
        var keySig = KeySignature.C_MAJOR
        val bodyBuilder = StringBuilder()

        abcText.lines().forEach { raw ->
            val line = raw.substringBefore('%').trim()
            if (line.isEmpty()) return@forEach
            when {
                line.startsWith("T:") -> title = line.drop(2).trim().ifEmpty { title }
                line.startsWith("C:") -> composer = line.drop(2).trim().ifEmpty { composer }
                line.startsWith("M:") -> meter = line.drop(2).trim().ifEmpty { meter }
                line.startsWith("L:") -> {
                    val parts = line.drop(2).trim().split("/")
                    val num = parts.getOrNull(0)?.toFloatOrNull() ?: 1f
                    val den = parts.getOrNull(1)?.toFloatOrNull() ?: 8f
                    defaultUnitBeats = (num / den) * 4f
                }
                line.startsWith("Q:") -> {
                    val numStr = line.drop(2).substringAfter('=', line.drop(2)).trim()
                    bpm = numStr.toIntOrNull()?.coerceIn(30, 200) ?: bpm
                }
                line.startsWith("K:") -> keySig = parseKeySignature(line.drop(2).trim())
                line.length >= 2 && line[1] == ':' && line[0].isLetter() -> Unit // ignore X:, R:, etc.
                else -> bodyBuilder.append(' ').append(line)
            }
        }

        val rawNotes = parseBody(bodyBuilder.toString(), keySig, defaultUnitBeats)
        val assigned = GuitarFingeringAssigner.assignFingerings(rawNotes, keySig)

        return SheetPiece(
            id = id,
            title = title,
            composer = composer,
            era = era,
            keySignature = keySig,
            timeSignature = meter,
            defaultBpm = bpm,
            notes = assigned,
            isImported = isImported,
        )
    }

    private fun parseKeySignature(token: String): KeySignature {
        val clean = token.trim().replace("maj", "", ignoreCase = true)
        return when (clean) {
            "G", "Em" -> KeySignature.G_MAJOR
            "D", "Bm" -> KeySignature.D_MAJOR
            "A", "F#m" -> KeySignature.A_MAJOR
            "E", "C#m" -> KeySignature.E_MAJOR
            "B", "G#m" -> KeySignature.B_MAJOR
            "F#", "D#m" -> KeySignature.F_SHARP_MAJOR
            "F", "Dm" -> KeySignature.F_MAJOR
            "Bb", "Gm" -> KeySignature.BB_MAJOR
            "Eb", "Cm" -> KeySignature.EB_MAJOR
            "Ab", "Fm" -> KeySignature.AB_MAJOR
            "Db", "Bbm" -> KeySignature.DB_MAJOR
            else -> KeySignature.C_MAJOR
        }
    }

    private fun parseBody(body: String, keySig: KeySignature, unitBeats: Float): List<Pair<Int?, Float>> {
        val out = mutableListOf<Pair<Int?, Float>>()
        var i = 0
        val n = body.length
        while (i < n) {
            val ch = body[i]
            if (ch == 'z' || ch == 'Z') {
                i++
                val (mult, nextIdx) = parseDurationMultiplier(body, i)
                i = nextIdx
                out += null to (unitBeats * mult)
                continue
            }
            // Accidental prefix
            var explicitAlter: Int? = null
            if (ch == '^' || ch == '_' || ch == '=') {
                explicitAlter = when (ch) {
                    '^' -> 1
                    '_' -> -1
                    else -> 0
                }
                i++
                if (i >= n) break
            }
            val noteChar = body[i]
            val upper = noteChar.uppercaseChar()
            val basePc = LETTER_BASE_PC[upper]
            if (basePc == null) {
                i++
                continue
            }
            i++
            // ABC octave: C..B = written octave 4 (sounding guitar octave 3 = MIDI 48..59); c..b = written 5 (sounding 4 = 60..71)
            var soundingOctave = if (noteChar.isLowerCase()) 4 else 3
            while (i < n && (body[i] == '\'' || body[i] == ',')) {
                if (body[i] == '\'') soundingOctave++
                if (body[i] == ',') soundingOctave--
                i++
            }
            val (mult, nextIdx) = parseDurationMultiplier(body, i)
            i = nextIdx

            val letterIdx = when (upper) {
                'C' -> 0; 'D' -> 1; 'E' -> 2; 'F' -> 3; 'G' -> 4; 'A' -> 5; else -> 6
            }
            val alter = explicitAlter ?: when (keySig.alteredLetterAccidental[letterIdx]) {
                Accidental.SHARP -> 1
                Accidental.FLAT -> -1
                else -> 0
            }
            val midi = (soundingOctave + 1) * 12 + basePc + alter
            out += midi to (unitBeats * mult)
        }
        return out
    }

    private fun parseDurationMultiplier(s: String, start: Int): Pair<Float, Int> {
        var i = start
        val numStr = StringBuilder()
        while (i < s.length && s[i].isDigit()) {
            numStr.append(s[i])
            i++
        }
        val num = numStr.toString().toFloatOrNull() ?: 1f
        if (i < s.length && s[i] == '/') {
            i++
            val denStr = StringBuilder()
            while (i < s.length && s[i].isDigit()) {
                denStr.append(s[i])
                i++
            }
            val den = denStr.toString().toFloatOrNull() ?: 2f
            return (num / den) to i
        }
        return num to i
    }
}

/**
 * Pure Kotlin MusicXML parser supporting standard <score-partwise> files (.musicxml / .xml).
 */
object MusicXmlParser {

    private val STEP_PC = mapOf("C" to 0, "D" to 2, "E" to 4, "F" to 5, "G" to 7, "A" to 9, "B" to 11)

    fun parse(
        xmlText: String,
        id: String = "xml_${System.currentTimeMillis()}",
        fallbackTitle: String = "Imported MusicXML",
    ): SheetPiece {
        val title = extractTag(xmlText, "movement-title")
            ?: extractTag(xmlText, "work-title")
            ?: fallbackTitle
        val composer = Regex("""<creator[^>]*type="composer"[^>]*>([^<]+)</creator>""")
            .find(xmlText)?.groupValues?.getOrNull(1)?.trim() ?: "Unknown"
        val fifths = extractTag(xmlText, "fifths")?.toIntOrNull() ?: 0
        val keySig = KeySignature.entries.firstOrNull { it.sharpCount == fifths } ?: KeySignature.C_MAJOR
        val beats = extractTag(xmlText, "beats") ?: "4"
        val beatType = extractTag(xmlText, "beat-type") ?: "4"
        val divisions = extractTag(xmlText, "divisions")?.toFloatOrNull()?.coerceAtLeast(1f) ?: 1f

        val rawNotes = mutableListOf<Pair<Int?, Float>>()
        val noteBlocks = Regex("""<note\b[^>]*>(.*?)</note>""", RegexOption.DOT_MATCHES_ALL).findAll(xmlText)
        for (match in noteBlocks) {
            val block = match.groupValues[1]
            // Skip secondary chord-stacked notes so melody stream stays linear for play-along
            if (block.contains("<chord")) continue
            val dur = (extractTag(block, "duration")?.toFloatOrNull() ?: divisions) / divisions
            if (block.contains("<rest")) {
                rawNotes += null to dur.coerceAtLeast(0.25f)
            } else {
                val step = extractTag(block, "step")?.uppercase() ?: continue
                val alter = extractTag(block, "alter")?.toIntOrNull() ?: 0
                val writtenOctave = extractTag(block, "octave")?.toIntOrNull() ?: 4
                val soundingOctave = (writtenOctave - 1).coerceIn(2, 5) // Guitar 8vb
                val pc = STEP_PC[step] ?: continue
                val midi = (soundingOctave + 1) * 12 + pc + alter
                rawNotes += midi to dur.coerceAtLeast(0.25f)
            }
        }

        val assigned = GuitarFingeringAssigner.assignFingerings(rawNotes, keySig)
        return SheetPiece(
            id = id,
            title = title,
            composer = composer,
            era = "Imported MusicXML",
            keySignature = keySig,
            timeSignature = "$beats/$beatType",
            defaultBpm = 92,
            notes = assigned,
            isImported = true,
        )
    }

    private fun extractTag(xml: String, tag: String): String? {
        return Regex("""<$tag[^>]*>([^<]+)</$tag>""").find(xml)?.groupValues?.getOrNull(1)?.trim()
    }
}

object SheetMusicImporter {
    fun parseAuto(content: String, fileName: String = "Imported Sheet"): SheetPiece {
        val trimmed = content.trim()
        val cleanName = fileName.substringBeforeLast('.').ifBlank { "Imported Sheet" }
        return if (trimmed.startsWith("<?xml") || trimmed.contains("<score-partwise") || trimmed.contains("<note")) {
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
