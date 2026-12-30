package com.muffledcry.guitartrainer.domain

import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.math.roundToInt

private data class ScoreNote(val midi: Int, val start: Double, var end: Double, val voice: String,
    val segments: MutableList<Pair<Double, Double>> = mutableListOf(start to end))
private data class Tempo(val beat: Double, val bpm: Float)
private data class MeasureStart(val beat: Double, val number: Int)
private const val MAX_NOTES = 20_000
private const val MAX_BEATS = 100_000.0
private const val EPSILON = 0.000001
private fun tick(beat: Double): Long = (beat * 1_000_000.0).roundToLong()
private fun beat(tick: Long): Double = tick / 1_000_000.0

private class ScoreTimeline {
    val notes = mutableListOf<ScoreNote>()
    val marks = mutableListOf(MeasureStart(0.0, 1))
    val tempos = mutableListOf<Tempo>()
    val explicitBoundaries = mutableListOf<Double>()
    val notices = linkedSetOf<String>()
    var end = 0.0
    private val ties = mutableMapOf<Pair<String, Int>, ScoreNote>()

    fun add(midi: Int, start: Double, duration: Double, voice: String = "", tieIn: Boolean = false, tieOut: Boolean = false) {
        require(midi in 0..127) { "A pitch is outside MIDI range." }
        require(start >= -EPSILON && duration > 0.0 && start + duration <= MAX_BEATS) { "Invalid or oversized score duration." }
        val key = voice to midi
        val prior = if (tieIn) ties[key] else null
        val note = if (prior != null && abs(prior.end - start) < EPSILON * 10) {
            prior.end = start + duration
            prior.segments += start to (start + duration)
            prior
        } else {
            require(notes.size < MAX_NOTES) { "Too many notes in the score." }
            ScoreNote(midi, start.coerceAtLeast(0.0), start + duration, voice).also { notes += it }
        }
        if (tieOut) ties[key] = note else ties.remove(key)
        end = maxOf(end, note.end)
    }

    fun frames(key: KeySignature, defaultTempo: Float): List<SheetNoteEvent> {
        if (end <= 0) return emptyList()
        require(end <= MAX_BEATS) { "Score is too long." }
        val starts = notes.groupBy { tick(it.start) }
        val ends = notes.groupBy { tick(it.end) }
        val markerMap = marks.associate { tick(it.beat) to it.number }
        val tempoMap = tempos.filter { it.bpm > 0f }.associate { tick(it.beat) to it.bpm }
        val boundaries = (starts.keys + ends.keys + markerMap.keys + tempoMap.keys + explicitBoundaries.map(::tick) + listOf(0L, tick(end)))
            .filter { it in 0L..tick(end) }.distinct().sorted()
        require(boundaries.size <= MAX_NOTES * 3) { "Too many score events." }
        val active = mutableListOf<ScoreNote>()
        var measure = 1
        var tempo = defaultTempo
        val frames = boundaries.zipWithNext().map { (from, to) ->
            active.removeAll(ends[from].orEmpty().toSet())
            active += starts[from].orEmpty()
            markerMap[from]?.let { measure = it }
            tempoMap[from]?.let { tempo = it }
            require(active.map { it.midi }.distinct().size <= 32) { "Too many simultaneous pitches." }
            val pitches = active.groupBy { it.midi }.toSortedMap().map { (midi, voices) ->
                val begun = voices.filter { tick(it.start) == from }
                val duration = (if (begun.isNotEmpty()) begun.maxOf { it.end } else voices.maxOf { it.end }) - beat(from)
                val notation = voices.flatMap { it.segments }.filter { tick(it.first) == from }
                    .maxOfOrNull { it.second - it.first } ?: beat(to - from)
                SheetPitch(midi, NoteSpelling.spellPitchClassWithOctave(midi, key), duration.toFloat(), begun.isNotEmpty(),
                    notatedBeats = notation.toFloat())
            }
            SheetNoteEvent(pitches.firstOrNull()?.midi, beat(to - from).toFloat(),
                pitches.joinToString(" + ") { it.label }.ifEmpty { "Rest" }, null, null, pitches,
                onsetBeats = beat(from).toFloat(), measureNumber = measure, measureStart = from in markerMap, tempoBpm = tempo)
        }
        return GuitarFingeringAssigner.assignFrames(frames, key)
    }
}

private val letterPc = mapOf('C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11)
private val letters = "CDEFGAB"
private fun keySignature(token: String): KeySignature {
    return when (token.trim().substringBefore(' ').replace("maj", "", ignoreCase = true)) {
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
private fun meterLength(meter: String): Double {
    val parts = meter.split('/')
    val numerator = parts.firstOrNull()?.toDoubleOrNull()
    val denominator = parts.getOrNull(1)?.toDoubleOrNull()
    return if (numerator != null && denominator != null && numerator > 0 && denominator > 0) numerator * 4 / denominator else 4.0
}
private fun tempoValue(text: String): Float? {
    val match = Regex("""(\d+)\s*/\s*(\d+)\s*=\s*(\d+(?:\.\d+)?)""").find(text)
    val bpm = if (match != null) {
        val (n, d, rate) = match.destructured
        if (d.toDouble() <= 0) return null
        (n.toDouble() / d.toDouble() * 4 * rate.toDouble()).toFloat()
    } else Regex("""\d+(?:\.\d+)?""").find(text.substringAfterLast('"'))?.value?.toFloatOrNull()
    return bpm?.takeIf { it in 10f..600f }
}

/** ABC guitar notation: bracketed chords, measure accidentals, exact fractional
 * units, broken rhythm, tuplets, rests and ties. Repeat signs are shown once;
 * quoted harmony names are labels, not fabricated accompaniment. */
object AbcNotationParser {
    private data class Token(val midi: Int?, val length: Double, val tie: Boolean = false)
    private data class Group(val tokens: List<Token>, var length: Double, var scale: Double, val measure: Int, val startMeasure: Boolean)

    fun parse(
        abcText: String, id: String = "imported_${System.currentTimeMillis()}",
        fallbackTitle: String = "Imported ABC Sheet", era: String = "Imported", isImported: Boolean = true,
    ): SheetPiece {
        require(abcText.length <= 2_000_000) { "ABC file is too large." }
        var title = fallbackTitle
        var composer = "Unknown"
        var meter = "4/4"
        var unit: Double? = null
        var bpm = 96f
        var key = KeySignature.C_MAJOR
        val body = StringBuilder()
        val voices = linkedSetOf<String>()
        abcText.lines().forEach { raw ->
            val line = raw.substringBefore('%').trim()
            if (line.isBlank()) return@forEach
            val value = line.drop(2).trim()
            when {
                line.startsWith("T:") -> title = value.ifEmpty { title }
                line.startsWith("C:") -> composer = value.ifEmpty { composer }
                line.startsWith("M:") -> meter = when(value) { "C" -> "4/4"; "C|" -> "2/2"; else -> value }
                line.startsWith("L:") -> unit = meterLength(value).takeIf { it > 0 }
                line.startsWith("Q:") -> tempoValue(value)?.let { bpm = it }
                line.startsWith("K:") -> key = keySignature(value)
                line.startsWith("V:") -> { voices += value.substringBefore(' '); require(voices.size <= 1) { "Multi-voice ABC is not supported; use MusicXML." } }
                line.length >= 2 && line[1] == ':' && line[0].isLetter() -> Unit
                else -> body.append(' ').append(line)
            }
        }
        val timeline = ScoreTimeline()
        val initialUnit = unit ?: if (meterLength(meter) < 3) 0.25 else 0.5
        require(initialUnit in 0.00001..16.0) { "Invalid ABC default note length." }
        var i = 0
        val text = body.toString()
        val groups = mutableListOf<Group>()
        var measure = 1
        var atMeasureStart = true
        val accidentals = mutableMapOf<Pair<Char, Int>, Int>()
        var pendingScale = 1.0
        var tupletScale = 1.0
        var tupletRemaining = 0
        var lastGroup: Group? = null

        fun duration(): Double {
            val start = i
            while (i < text.length && text[i].isDigit()) i++
            val numerator = text.substring(start, i).toDoubleOrNull() ?: 1.0
            var slashes = 0
            while (i < text.length && text[i] == '/') { slashes++; i++ }
            if (slashes == 0) {
                require(numerator > 0.0) { "Zero ABC duration." }
                return numerator
            }
            val denStart = i
            while (i < text.length && text[i].isDigit()) i++
            val den = text.substring(denStart, i).toDoubleOrNull() ?: 2.0
            require(den > 0.0 && numerator > 0.0 && slashes < 15) { "Invalid ABC fraction." }
            return numerator / (den * (1 shl (slashes - 1)))
        }

        fun token(): Token? {
            var explicit: Int? = null
            if (text.getOrNull(i) == '=') { explicit = 0; i++ }
            else if (text.getOrNull(i) == '^' || text.getOrNull(i) == '_') {
                val ch = text[i]
                var count = 0
                while (text.getOrNull(i) == ch) { count++; i++ }
                explicit = count * if (ch == '^') 1 else -1
            }
            val ch = text.getOrNull(i) ?: return null
            if (ch == 'z' || ch == 'x' || ch == 'Z' || ch == 'X') {
                i++
                val n = duration()
                return Token(null, if (ch.isUpperCase()) n * meterLength(meter) / initialUnit else n)
            }
            val upper = ch.uppercaseChar()
            val base = letterPc[upper] ?: return null
            i++
            // Compatibility with pasted "F#" (formal ABC uses ^F).
            if (text.getOrNull(i) == '#') { explicit = 1; i++ }
            var oct = if (ch.isLowerCase()) 4 else 3 // written guitar treble sounds 8vb
            while (text.getOrNull(i) == '\'' || text.getOrNull(i) == ',') { oct += if (text[i++] == '\'') 1 else -1 }
            val accKey = upper to oct
            if (explicit != null) accidentals[accKey] = explicit
            val alter = explicit ?: accidentals[accKey] ?: when (key.alteredLetterAccidental[letters.indexOf(upper)]) {
                Accidental.SHARP -> 1
                Accidental.FLAT -> -1
                else -> 0
            }
            val length = duration()
            val tie = text.getOrNull(i) == '-'
            if (tie) i++
            return Token((oct + 1) * 12 + base + alter, length, tie)
        }

        fun addGroup(tokens: List<Token>, multiplier: Double = 1.0, groupTie: Boolean = false) {
            if (tokens.isEmpty()) return
            require(groups.size < MAX_NOTES) { "Too many ABC events." }
            val scale = initialUnit * pendingScale * (if (tupletRemaining > 0) tupletScale else 1.0) * multiplier
            if (tupletRemaining > 0) tupletRemaining--
            val group = Group(if (groupTie) tokens.map { it.copy(tie = true) } else tokens,
                tokens.first().length * scale, scale, measure, atMeasureStart)
            groups += group
            lastGroup = group
            pendingScale = 1.0
            atMeasureStart = false
        }

        while (i < text.length) {
            when (val ch = text[i]) {
                '|', ':' -> {
                    val previous = i
                    while (text.getOrNull(i) in listOf('|', ':', ']')) i++
                    if (text.substring(previous, i).contains(':')) timeline.notices += "ABC repeat signs are played once in written order."
                    if (!atMeasureStart) measure++
                    atMeasureStart = true
                    accidentals.clear()
                }
                '"' -> { i++; while (i < text.length && text[i] != '"') i++; if (i < text.length) i++; timeline.notices += "Quoted ABC chord names are labels only; use [CEG] for sounding chords." }
                '!', '+' -> { i++; while (i < text.length && text[i] != ch) i++; if (i < text.length) i++ }
                '{' -> { i++; while (i < text.length && text[i] != '}') i++; if (i < text.length) i++; timeline.notices += "ABC grace notes are omitted." }
                '&' -> throw IllegalArgumentException("ABC voice overlays are not supported; use MusicXML.")
                '(' -> {
                    i++
                    val start = i
                    while (text.getOrNull(i)?.isDigit() == true || text.getOrNull(i) == ':') i++
                    val parts = text.substring(start, i).split(':')
                    val p = parts.firstOrNull()?.toIntOrNull()
                    if (p != null) {
                        require(p in 2..9) { "Unsupported ABC tuplet." }
                        val q = parts.getOrNull(1)?.toIntOrNull() ?: if (p in listOf(2, 4, 8)) 3 else 2
                        val r = parts.getOrNull(2)?.toIntOrNull() ?: p
                        require(q in 1..9 && r in 1..32)
                        tupletScale = q.toDouble() / p
                        tupletRemaining = r
                    }
                }
                '>', '<' -> {
                    var count = 0
                    while (text.getOrNull(i) == ch) { i++; count++ }
                    require(count < 8 && lastGroup != null) { "Invalid ABC broken rhythm." }
                    val short = 1.0 / (1 shl count)
                    val first = if (ch == '>') 2 - short else short
                    val second = 2 - first
                    lastGroup!!.length *= first
                    lastGroup!!.scale *= first
                    pendingScale *= second
                }
                '[' -> {
                    if (text.getOrNull(i + 1)?.isLetter() == true && text.getOrNull(i + 2) == ':') {
                        val close = text.indexOf(']', i + 3)
                        require(close >= 0) { "Unclosed ABC inline field." }
                        // Do not silently flatten a second voice or changing notation attributes.
                        val field = text.substring(i + 1, close)
                        require(field.first() !in "VKMLQ") { "Inline ABC voice/key/meter/length/tempo changes require MusicXML." }
                        i = close + 1
                    } else if (text.getOrNull(i + 1)?.isDigit() == true || text.getOrNull(i + 1) == '|') {
                        i += 2
                        while (text.getOrNull(i)?.isDigit() == true) i++
                        timeline.notices += "ABC alternate endings are played in written order."
                    } else {
                        i++
                        val tokens = mutableListOf<Token>()
                        while (i < text.length && text[i] != ']') {
                            val old = i
                            token()?.let { tokens += it } 
                            if (i == old) i++
                            require(tokens.size <= 32) { "ABC chord has too many pitches." }
                        }
                        require(text.getOrNull(i) == ']') { "Unclosed ABC chord." }
                        i++
                        val length = duration()
                        val tied = text.getOrNull(i) == '-'
                        if (tied) i++
                        addGroup(tokens, length, tied)
                    }
                }
                else -> {
                    val old = i
                    token()?.let { addGroup(listOf(it)) }
                    if (i == old) i++
                }
            }
        }
        var cursor = 0.0
        var priorTies = emptySet<Int>()
        val measureLengths = groups.groupBy { it.measure }.values.map { m -> m.sumOf { it.length } }
        if (measureLengths.drop(1).dropLast(1).any { abs(it - meterLength(meter)) > EPSILON * 10 }) {
            timeline.notices += "Some written bars differ from the meter; playback preserves entered durations without adding notes."
        }
        groups.forEach { group ->
            if (group.startMeasure) timeline.marks += MeasureStart(cursor, group.measure)
            timeline.explicitBoundaries += cursor
            group.tokens.forEach { n ->
                n.midi?.let {
                    timeline.add(it, cursor, n.length * group.scale, tieIn = it in priorTies, tieOut = n.tie)
                }
            }
            priorTies = group.tokens.filter { it.tie }.mapNotNull { it.midi }.toSet()
            cursor += group.length
            require(cursor <= MAX_BEATS) { "ABC score is too long." }
        }
        timeline.end = maxOf(timeline.end, cursor)
        val defaultBpm = bpm.roundToInt().coerceIn(30, 180)
        return SheetPiece(id, title, composer, era, key, meter, defaultBpm,
            notes = timeline.frames(key, bpm), isImported = isImported, notices = timeline.notices.toList())
    }
}

private fun Element.children(tag: String? = null): List<Element> =
    (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }.filter { tag == null || it.tagName.substringAfter(':') == tag }
private fun Element.child(tag: String): Element? = children(tag).firstOrNull()
private fun Element.value(tag: String): String? = child(tag)?.textContent?.trim()
private fun Element.descendants(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
}

private fun noteTypeBeats(type: String?): Double? = when (type) {
    "breve" -> 8.0; "whole" -> 4.0; "half" -> 2.0; "quarter" -> 1.0; "eighth" -> 0.5
    "16th" -> 0.25; "32nd" -> 0.125; "64th" -> 0.0625; "128th" -> 0.03125
    "256th" -> 0.015625; else -> null
}
private fun dotted(duration: Double, dots: Int): Double =
    duration * (2.0 - 1.0 / (1 shl dots.coerceIn(0, 8)))

/** Secure MusicXML score-partwise parser. Divisions are authoritative;
 * backup/forward position parallel voices; chord notes share an onset.
 * Ties extend the original attack; new pitches do not displace held voices. */
object MusicXmlParser {
    fun parse(xmlText: String, id: String = "xml_${System.currentTimeMillis()}", fallbackTitle: String = "Imported MusicXML"): SheetPiece {
        require(xmlText.length <= 2_000_000) { "MusicXML is too large." }
        require(!Regex("""<!ENTITY\b""", RegexOption.IGNORE_CASE).containsMatchIn(xmlText)) { "XML entity declarations are not permitted." }
        // Remove an ordinary external DTD declaration. Internal subsets are
        // deliberately unsupported; never permit entity expansion or fetching.
        val simpleDocType = Regex("""<!DOCTYPE\s+[^>\[]+>""", RegexOption.IGNORE_CASE)
        val withoutDtd = simpleDocType.replace(xmlText, "")
        require(!Regex("""<!DOCTYPE\b""", RegexOption.IGNORE_CASE).containsMatchIn(withoutDtd)) { "XML internal DTD subsets are not permitted." }
        val factory = DocumentBuilderFactory.newInstance()
        runCatching { factory.isExpandEntityReferences = false }
        runCatching { factory.setFeature("http://xml.org/sax/features/external-general-entities", false) }
        runCatching { factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
        runCatching { factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
        val builder = factory.newDocumentBuilder()
        // Ordinary MusicXML files may declare a standard external DTD; never fetch it.
        builder.setEntityResolver { _, _ -> InputSource(StringReader("")) }
        val root = builder.parse(InputSource(StringReader(withoutDtd))).documentElement
        require(root.tagName.substringAfter(':') == "score-partwise") { "Only partwise MusicXML is supported." }
        val title = root.value("movement-title") ?: root.child("work")?.value("work-title") ?: fallbackTitle
        val composer = root.descendants("creator").firstOrNull { it.getAttribute("type") == "composer" }?.textContent?.trim() ?: "Unknown"
        val parts = root.children("part")
        require(parts.isNotEmpty()) { "MusicXML contains no score parts." }
        val guitarIds = root.descendants("score-part").filter {
            (it.value("part-name").orEmpty() + " " + it.descendants("instrument-name").joinToString { n -> n.textContent })
                .contains("guitar", ignoreCase = true)
        }.map { it.getAttribute("id") }
        val part = parts.firstOrNull { it.getAttribute("id") in guitarIds } ?: parts.first()
        val timeline = ScoreTimeline()
        if (parts.size > 1) timeline.notices += "Only one part is practiced (guitar part when named); other instruments are omitted."
        var divisions = 1.0
        var key = KeySignature.C_MAJOR
        var meter = "4/4"
        var initialKey = key
        var initialMeter = meter
        var initialAttributes = true
        var transposition = if (part.getAttribute("id") in guitarIds) -12 else 0
        var cursor = 0.0
        part.children("measure").forEachIndexed { index, measure ->
            var position = cursor
            var greatest = position
            var previousOnset = position
            timeline.marks += MeasureStart(cursor, measure.getAttribute("number").toIntOrNull() ?: index + 1)
            for (element in measure.children()) {
                when (element.tagName.substringAfter(':')) {
                    "attributes" -> {
                        element.value("divisions")?.toDoubleOrNull()?.let { require(it > 0.0); divisions = it }
                        element.child("key")?.value("fifths")?.toIntOrNull()?.let { fifths ->
                            key = KeySignature.entries.firstOrNull { it.sharpCount == fifths } ?: KeySignature.C_MAJOR
                            if (!initialAttributes) timeline.notices += "Changing key signatures are shown with the initial key and explicit accidental spellings."
                        }
                        element.child("time")?.let { time ->
                            val beats = time.value("beats")
                            val beatType = time.value("beat-type")
                            if (beats != null && beatType != null) {
                                val updated = "$beats/$beatType"
                                if (!initialAttributes && updated != meter) timeline.notices += "Meter changes retain exact measure durations; the score header shows the initial meter."
                                meter = updated
                            }
                        }
                        val transpose = element.child("transpose")
                        if (transpose != null) {
                            transposition = (transpose.value("chromatic")?.toIntOrNull() ?: 0) +
                                12 * (transpose.value("octave-change")?.toIntOrNull() ?: 0)
                        } else element.child("clef")?.value("clef-octave-change")?.toIntOrNull()?.let { transposition = it * 12 }
                        if (initialAttributes) { initialKey = key; initialMeter = meter; initialAttributes = false }
                    }
                    "direction" -> {
                        val tempo = element.child("sound")?.getAttribute("tempo")?.toFloatOrNull()
                            ?: element.descendants("metronome").firstOrNull()?.let { mark ->
                                val unit = noteTypeBeats(mark.value("beat-unit")) ?: 1.0
                                val rate = mark.value("per-minute")?.toDoubleOrNull() ?: return@let null
                                (rate * dotted(unit, mark.children("beat-unit-dot").size)).toFloat()
                            }
                        if (tempo != null && tempo in 10f..600f) {
                            val offset = (element.value("offset")?.toDoubleOrNull() ?: 0.0) / divisions
                            timeline.tempos += Tempo((position + offset).coerceAtLeast(cursor), tempo)
                        }
                    }
                    "sound" -> element.getAttribute("tempo").toFloatOrNull()?.takeIf { it in 10f..600f }?.let { timeline.tempos += Tempo(position, it) }
                    "backup", "forward" -> {
                        val amount = (element.value("duration")?.toDoubleOrNull() ?: error("Missing MusicXML cursor duration.")) / divisions
                        require(amount > 0.0) { "Invalid MusicXML cursor duration." }
                        position += if (element.tagName.substringAfter(':') == "backup") -amount else amount
                        require(position >= cursor - EPSILON && position <= MAX_BEATS) { "MusicXML cursor leaves its measure." }
                        position = position.coerceAtLeast(cursor)
                        greatest = maxOf(greatest, position)
                    }
                    "note" -> {
                        if (element.child("grace") != null) {
                            timeline.notices += "Grace notes are omitted."
                            continue
                        }
                        val duration = element.value("duration")?.toDoubleOrNull()?.div(divisions) ?: run {
                            val base = noteTypeBeats(element.value("type")) ?: error("Missing MusicXML note duration.")
                            val tm = element.child("time-modification")
                            val actual = tm?.value("actual-notes")?.toDoubleOrNull() ?: 1.0
                            val normal = tm?.value("normal-notes")?.toDoubleOrNull() ?: 1.0
                            dotted(base, element.children("dot").size) * normal / actual
                        }
                        require(duration > 0.0 && duration.isFinite()) { "Invalid MusicXML note duration." }
                        val chord = element.child("chord") != null
                        val onset = if (chord) previousOnset else position
                        timeline.explicitBoundaries += onset
                        timeline.explicitBoundaries += onset + duration
                        if (!chord) { previousOnset = onset; position += duration }
                        greatest = maxOf(greatest, onset + duration, position)
                        require(greatest <= MAX_BEATS) { "MusicXML score is too long." }
                        if (element.child("rest") != null) continue
                        val pitch = element.child("pitch")
                        if (pitch == null) { timeline.notices += "Unpitched percussion is omitted."; continue }
                        val step = pitch.value("step")?.firstOrNull()?.uppercaseChar()
                        val pc = letterPc[step] ?: error("Invalid MusicXML pitch step.")
                        val alter = pitch.value("alter")?.toDoubleOrNull() ?: 0.0
                        require(abs(alter - alter.roundToInt()) < EPSILON) { "Microtonal MusicXML pitches are not supported." }
                        val octave = pitch.value("octave")?.toIntOrNull() ?: error("Missing MusicXML pitch octave.")
                        val midi = (octave + 1) * 12 + pc + alter.roundToInt() + transposition
                        val ties = element.children("tie").map { it.getAttribute("type") } + element.descendants("tied").map { it.getAttribute("type") }
                        val voice = (element.value("voice") ?: "1") + ":" + (element.value("staff") ?: "1")
                        timeline.add(midi, onset, duration, voice, tieIn = "stop" in ties, tieOut = "start" in ties)
                    }
                    "barline" -> if (element.child("repeat") != null) timeline.notices += "MusicXML repeat signs are played once in written order."
                }
            }
            cursor = greatest
        }
        timeline.end = maxOf(timeline.end, cursor)
        val initialTempo = timeline.tempos.filter { it.beat <= EPSILON }.lastOrNull()?.bpm ?: 92f
        val defaultBpm = initialTempo.roundToInt().coerceIn(30, 180)
        return SheetPiece(id, title, composer, "Imported MusicXML", initialKey, initialMeter, defaultBpm,
            notes = timeline.frames(initialKey, initialTempo), isImported = true, notices = timeline.notices.toList())
    }
}
