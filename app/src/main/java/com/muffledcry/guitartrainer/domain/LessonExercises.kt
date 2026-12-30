package com.muffledcry.guitartrainer.domain

import kotlin.math.abs

enum class RightHandStyle(val displayName: String) {
    PICK("Plectrum"), FINGERSTYLE("Fingerstyle"),
}

data class LessonExerciseTone(
    val midi: Int,
    val stringIndex: Int,
    val fret: Int,
    val label: String,
    /** ↓/↑ stroke or P/I/M/A; a dash with articulation denotes no new attack. */
    val rightHand: String,
)

data class LessonExerciseStep(
    /** Quarter-note beats. An empty tone group is a timed rest. */
    val durationBeats: Float,
    val tones: List<LessonExerciseTone>,
)

data class LessonExercise(
    val title: String,
    val instructions: String,
    val bpm: Int,
    val steps: List<LessonExerciseStep>,
    val tuning: GuitarTuning,
    val meter: String = "4/4",
)

/**
 * Small original studies and basic scale/chord patterns. Every displayed pitch
 * is the exact sounding MIDI pitch at its assigned string and fret in the
 * lesson tuning. Backing studies are deliberately not song transcriptions.
 */
object LessonExercises {
    private data class Step(
        val positions: List<FretPosition>,
        val beats: Float = 1f,
        val articulation: String? = null,
        val assignedFinger: String? = null,
    )
    private data class Study(
        val name: String,
        val steps: List<Step>,
        val instructions: String,
        val meter: String = "4/4",
        val speed: Int? = null,
        /** For continuous strumming, rest subdivisions still count for direction. */
        val pickGrid: Float? = null,
        val fixedTrebleFingers: Boolean = false,
    )

    private fun note(string: Int, fret: Int, beats: Float = 1f, articulation: String? = null, finger: String? = null) =
        Step(listOf(FretPosition(string, fret)), beats, articulation, finger)
    private fun rest(beats: Float = 1f) = Step(emptyList(), beats)
    private fun chord(vararg notes: Pair<Int, Int>, beats: Float = 1f) =
        Step(notes.map { (string, fret) -> FretPosition(string, fret) }, beats)

    fun forLesson(lesson: Lesson, style: RightHandStyle): LessonExercise {
        val tuning = lesson.preset.tuning
        val study = studyFor(lesson, style)
        // These drills use ordinary written measures. Complete the final
        // partial bar with an explicit timed rest, not an implicit pause.
        val meterParts = study.meter.split("/").map(String::toInt)
        val measureBeats = meterParts[0] * 4f / meterParts[1]
        val totalBeats = study.steps.sumOf { it.beats.toDouble() }.toFloat()
        val remainder = totalBeats % measureBeats
        val studySteps = if (remainder > .001f && measureBeats - remainder > .001f)
            study.steps + rest(measureBeats - remainder) else study.steps
        var attack = 0
        var fingerAttack = 0
        var beats = 0f
        val steps = studySteps.map { source ->
            check(source.positions.all { it.stringIndex in 0..5 && it.fret in 0..15 })
            check(source.positions.map { it.stringIndex }.distinct().size == source.positions.size)
            val direction = if (study.pickGrid != null) {
                if (Math.round(beats / study.pickGrid) % 2 == 0) "↓" else "↑"
            } else if (attack % 2 == 0) "↓" else "↑"
            // A pick-only stroke cannot sound isolated noncontiguous strings
            // simultaneously. Convert those meaningful voicings into a
            // compact broken chord of identical total duration.
            val sorted = source.positions.sortedBy { it.stringIndex }
            val pickNeedsBreak = style == RightHandStyle.PICK && sorted.size > 1 &&
                sorted.zipWithNext().any { (a, b) -> b.stringIndex != a.stringIndex + 1 }
            val positions = if (style == RightHandStyle.FINGERSTYLE && sorted.size > 4) fourFingerVoicing(sorted, tuning) else sorted
            val groups = if (pickNeedsBreak) positions.map { listOf(it) } else listOf(positions)
            // Split notes into conventional binary subdivisions. For
            // example a three-note broken chord over two beats becomes
            // quarter + eighth + eighth, not an unmarked ^2/3-beat tuplet.
            val durations = mutableListOf(source.beats)
            while (durations.size < groups.size) {
                val index = durations.indices.maxBy { durations[it] }
                val half = durations[index] / 2f
                durations[index] = half
                durations.add(index + 1, half)
            }
            val rendered = groups.mapIndexed { groupIndex, group ->
                val multipleFingers = if (group.size > 1) simultaneousFingers(group) else emptyList()
                val stroke = if (groupIndex % 2 == 0) direction else if (direction == "↓") "↑" else "↓"
                val tones = group.mapIndexed { index, pos ->
                    val midi = tuning.midiAt(pos.stringIndex, pos.fret)
                    val mark = when {
                        source.articulation != null -> "— (${source.articulation})"
                        style == RightHandStyle.PICK -> stroke
                        group.size > 1 -> multipleFingers[index]
                        source.assignedFinger != null -> source.assignedFinger
                        pos.stringIndex <= 2 -> "P"
                        study.fixedTrebleFingers -> listOf("I", "M", "A")[pos.stringIndex - 3]
                        else -> if (fingerAttack++ % 2 == 0) "I" else "M"
                    }
                    LessonExerciseTone(midi, pos.stringIndex, pos.fret,
                        NoteSpelling.spellPitchClassWithOctave(midi, lesson.preset.keySignature), mark)
                }
                LessonExerciseStep(durations[groupIndex], tones)
            }
            if (source.positions.isNotEmpty() && source.articulation == null) attack += groups.size
            beats += source.beats
            rendered
        }.flatten()
        val handInstructions = when (style) {
            RightHandStyle.PICK -> "↓ = downstroke (toward the floor), ↑ = upstroke. Follow the assigned attacks; use small, relaxed motions."
            RightHandStyle.FINGERSTYLE -> "P = thumb, I = index, M = middle, A = ring. Read the finger under each sounding pitch; let the wrist stay relaxed."
        }
        val defaultBpm = when (lesson.tier) {
            LessonTier.BEGINNER -> 56
            LessonTier.EARLY_INTERMEDIATE -> 64
            LessonTier.INTERMEDIATE -> 72
            LessonTier.ADVANCED -> 76
            LessonTier.MASTERY -> 84
        }
        return LessonExercise(study.name, "${study.instructions} $handInstructions", study.speed ?: defaultBpm, steps, tuning, study.meter)
    }

    private fun simultaneousFingers(positions: List<FretPosition>): List<String> =
        if (positions.size == 4 || positions.first().stringIndex <= 2) listOf("P", "I", "M", "A").take(positions.size)
        else listOf("I", "M", "A").take(positions.size)

    /** Keep bass and the largest possible pitch-class set with distinct fingers. */
    private fun fourFingerVoicing(notes: List<FretPosition>, tuning: GuitarTuning): List<FretPosition> {
        val bass = notes.first()
        val upper = notes.drop(1)
        val candidates = buildList {
            for (a in upper.indices)
                for (b in a + 1 until upper.size)
                    for (c in b + 1 until upper.size) add(listOf(bass, upper[a], upper[b], upper[c]))
        }
        return candidates.maxWithOrNull(compareBy<List<FretPosition>> {
            it.map { p -> tuning.midiAt(p.stringIndex, p.fret) % 12 }.distinct().size
        }.thenBy { it.last().stringIndex }) ?: notes.take(4)
    }

    /** Select exact MIDI pitches in the declared fret window, never octave-shift silently. */
    private fun phrase(lesson: Lesson, midis: List<Int?>, durations: List<Float> = List(midis.size) { 1f }): List<Step> {
        require(midis.size == durations.size)
        val tuning = lesson.preset.tuning
        val window = lesson.preset.fretRange ?: 0..15
        var previous = FretPosition(3, window.first)
        return midis.zip(durations).map { (midi, beats) ->
            if (midi == null) rest(beats) else {
                val available = tuning.findPositionsForMidi(midi, maxFret = 15).filter { it.fret in window }
                val position = available.minByOrNull { abs(it.fret - previous.fret) * 2 + abs(it.stringIndex - previous.stringIndex) }
                    ?: error("Exercise ${lesson.id} has no position for MIDI $midi in $window under $tuning")
                previous = position
                note(position.stringIndex, position.fret, beats)
            }
        }
    }

    private fun scale(lesson: Lesson, beats: Float = 1f, descending: Boolean = true): List<Step> {
        val root = 48 + lesson.preset.keySignature.rootPitchClass
        val intervals = lesson.preset.scaleType.intervals + 12
        val midis = intervals.map { root + it }
        val sequence = if (descending) midis + midis.dropLast(1).asReversed() else midis
        return phrase(lesson, sequence, List(sequence.size) { beats })
    }

    private fun chordNotes(lesson: Lesson, root: Int = lesson.preset.keySignature.rootPitchClass,
                           quality: ChordQuality = lesson.preset.chordQuality): List<FretPosition> {
        val voicing = ChordCatalog.generateVoicings(root, quality, lesson.preset.tuning).minWithOrNull(
            compareBy<ChordVoicing> { it.baseFret }.thenByDescending { it.frets.count { f -> f != null } }
        ) ?: error("No voicing for ${lesson.id}, $root, $quality")
        return voicing.frets.mapIndexedNotNull { string, fret -> fret?.let { FretPosition(string, it) } }
    }

    private fun chords(lesson: Lesson, values: List<Pair<Int, ChordQuality>>, beats: Float = 2f): List<Step> =
        values.map { (root, quality) -> Step(chordNotes(lesson, root, quality), beats) }

    private fun progression(lesson: Lesson, strum: Boolean = false, arpeggio: Boolean = false): List<Step> {
        val template = ProgressionCatalog.all.first { it.id == lesson.preset.progressionId }
        val chords = ProgressionCatalog.resolveProgression(template, lesson.preset.keySignature, PositionZone.OPEN, lesson.preset.tuning)
        return chords.chords.flatMap { item ->
            val positions = item.voicing.frets.mapIndexedNotNull { string, fret -> fret?.let { FretPosition(string, it) } }
            when {
                arpeggio -> List(item.beats * 2) { Step(listOf(positions[it % positions.size]), .5f) }
                strum -> List(item.beats * 2) { Step(positions, .5f) }
                else -> listOf(Step(positions, item.beats.toFloat()))
            }
        }
    }

    private fun studyFor(l: Lesson, style: RightHandStyle): Study = when (l.id) {
        "lesson_01_open_strings" -> Study("Six open-string attacks", (0..5).map { note(it, 0) }, "Start low, read the pitch, play it, then move one string higher.")
        "lesson_02_natural_notes" -> Study("Open-position C to G", phrase(l, listOf(48,50,52,53,55,57,59,60,62,64,65,67,64,60,48)), "Use only frets 0–4. Name natural notes before you sound them; do not use a remote scale box.")
        "lesson_rh_foundations" -> Study("Relaxed P–I–M–A / down–up study",
            listOf(note(0,0,finger="P"),note(3,0,finger="I"),note(4,0,finger="M"),note(5,0,finger="A"),note(1,0,finger="P"),note(5,0,finger="A"),note(4,0,finger="M"),note(3,0,finger="I")),
            "Work slowly: every sound should be even. Watch your hand, then play without looking.")
        "lesson_read_top_strings" -> Study("Two-string reading phrase", phrase(l, listOf(59,60,64,62,65,64,67,65,62,60,59,64)), "Read the sounded notes in sequence and keep the hand relaxed.")
        "lesson_pulse_rests" -> Study("Two four-beat bars", phrase(l,listOf(64,null,65,67,64,62),listOf(1f,1f,2f,1f,1f,2f)), "Count four beats per bar; silence lasts one beat and long notes ring for two.")
        "lesson_ear_direction" -> Study("Listen: rising, falling, repeating",
            phrase(l,listOf(60,64,null,67,62,null,64,64,null,59,62),listOf(1f,1f,1f,1f,1f,1f,1f,1f,1f,1f,1f)),
            "Listen without viewing note names; hum both pitches in each pair, name their direction, and reproduce.")
        "lesson_accidentals" -> Study("Chromatic reading on B and E", phrase(l,listOf(59,60,61,62,64,65,66,67,66,65,64,62)), "Read the semitone movement and altered notes, then check the exact fret.")
        "lesson_read_open_register" -> Study("Bass and treble reading", phrase(l,listOf(40,43,45,50,52,55,59,64,67,64,55,48,null,43,40),
            listOf(2f,1f,1f,1f,1f,1f,1f,1f,1f,2f,1f,1f,1f,1f,2f)), "Read low ledger-line notes and then climb through the staff. Count rests.")
        "lesson_steady_eighths" -> Study("Eight-note crossing", listOf(note(4,1,.5f),note(4,3,.5f),note(4,1,.5f),note(4,0,.5f),note(5,0,.5f),note(5,1,.5f),note(5,3,.5f),note(5,0,.5f)), "Count 1-and-2-and; maintain even attacks.")
        "lesson_03_open_chords" -> Study("Major/minor open-chord changes", chords(l,listOf(0 to ChordQuality.MAJOR,7 to ChordQuality.MAJOR,2 to ChordQuality.MAJOR,4 to ChordQuality.MAJOR,4 to ChordQuality.MINOR,9 to ChordQuality.MINOR)), "Let each chord ring for two beats. Listen to the difference between E major and E minor.")
        "lesson_15_power_chords_palm_muting" -> Study("Movable power chords", (0..3).flatMap { f -> List(4) { chord(0 to f, 1 to f+2, beats=.5f) } }, "Touch the bridge lightly to mute; compare muted and unmuted attacks.", pickGrid=.5f)
        "lesson_16_rhythm_subdivisions" -> Study("I–IV–V–I eighth-note groove", progression(l,strum=true), "Count eighths; keep attacks in time without halting the pulse.", pickGrid=.5f)
        "lesson_04_octaves_unisons" -> Study("Same pitch, two strings",
            listOf(note(0,5),note(1,0),note(1,5),note(2,0),note(2,5),note(3,0),note(3,4),note(4,0),note(4,5),note(5,0)),
            "Each consecutive pair sounds the same pitch. Listen rather than relying on the string label.")
        "lesson_ear_intervals" -> Study("Interval pairs", phrase(l,listOf(60,62,null,60,63,null,60,64,null,60,67,null,60,72)), "Listen to each pair and identify its distance; say the interval before revealing the frets.")
        "lesson_string_crossing" -> Study("Crossing and skipping strings", listOf(note(3,0,.5f),note(4,0,.5f),note(3,2,.5f),note(4,1,.5f),note(3,0,.5f),note(5,0,.5f),note(3,2,.5f),note(5,1,.5f)), "Keep attacks compact and clear when moving across or skipping strings.")
        "lesson_05_key_signatures", "lesson_read_g_f" -> Study("G major reading line", phrase(l,listOf(55,57,59,60,62,64,66,67,62,66,67),listOf(1f,1f,1f,1f,1f,1f,1f,2f,1f,1f,2f)), "Notice the F sharp and keep a constant pulse.")
        "lesson_eighth_rests" -> Study("Offbeat subdivision study", listOf(rest(.5f),note(4,1,.5f),note(4,3,.5f),rest(.5f),note(5,0,.5f),note(5,1,.5f),rest(.5f),note(4,1,.5f)), "Count every number and 'and' even through the rests.",pickGrid=.5f)
        "lesson_relative_minor" -> Study("A-minor tonal center", phrase(l,listOf(45,47,48,50,52,53,55,57,55,52,48,45)), "Listen for the final A as home.")
        "lesson_ear_major_minor" -> Study("Same-root triad contrast", chords(l,listOf(0 to ChordQuality.MAJOR,0 to ChordQuality.MINOR,0 to ChordQuality.MAJOR,0 to ChordQuality.MINOR)), "Listen before reading the notes; focus on the third.")
        "lesson_arpeggio_basics" -> Study("Four-string broken C chord", List(2) {
            listOf(note(1,3,.5f,finger="P"),note(3,0,.5f,finger="I"),note(4,1,.5f,finger="M"),note(5,0,.5f,finger="A"),note(4,1,.5f,finger="M"),note(3,0,.5f,finger="I"),note(2,2,.5f,finger="P"),note(3,0,.5f,finger="I"))
        }.flatten(),"Let the bass and chord tones ring, keeping attacks even.",fixedTrebleFingers=true)
        "lesson_06_pentatonic_blues" -> Study("A blues scale & return", scale(l,.5f), "Play the flat fifth naturally and alternate clean attacks.")
        "lesson_17_triads_inversions" -> Study("G major upper-string inversions", listOf(chord(3 to 4,4 to 3,5 to 3,beats=2f),chord(3 to 7,4 to 8,5 to 7,beats=2f),chord(3 to 12,4 to 12,5 to 10,beats=2f)),
            "These compact voicings change the lowest chord tone. Hear the common harmony.")
        "lesson_18_legato_techniques" -> Study("G-minor pentatonic legato", listOf(note(5,3,.5f),note(5,6,.5f,articulation="H"),note(5,3,.5f,articulation="P-off"),note(4,3,.5f),note(4,6,.5f,articulation="H"),note(4,3,.5f,articulation="P-off")), "Only pick/pluck the first note of each group; H = hammer-on; P-off = pull-off.")
        "lesson_position_shifts" -> Study("Mid-neck reading", phrase(l,listOf(57,59,60,62,null,64,65,67,69,67,64,60)), "Prepare the shift at the rest; choose the shown mid-neck locations.")
        "lesson_07_caged_chords" -> {
            val voicings = ChordCatalog.generateVoicings(2,ChordQuality.MAJOR,l.preset.tuning)
            Study("D major voicing tour",voicings.take(5).map { v -> Step(v.frets.mapIndexedNotNull { s,f -> f?.let { FretPosition(s,it) } },2f) }, "Find the shared D-major pitch-class set across the different registers.")
        }
        "lesson_08_caged_scales" -> Study("E-major position transitions",scale(l,.5f),"Read the scale, then play it in another nearby position while preserving pitch.")
        "lesson_dotted_tied" -> Study("Dotted rhythm & held notes",phrase(l,listOf(60,62,64,65,67,null,64),listOf(1.5f,.5f,2f,1.5f,.5f,1f,1f)),"Count the half-beat subdivisions; the two-beat note is held with one attack.")
        "lesson_09_progressions_in_position" -> Study("G-major progression",progression(l),"Keep chord-to-chord movement smooth; compare voice leading.")
        "lesson_ear_inversions" -> Study("C-major three inversions",listOf(chord(1 to 3,2 to 2,3 to 0,beats=2f),chord(2 to 2,3 to 0,4 to 1,beats=2f),chord(3 to 0,4 to 1,5 to 0,beats=2f)), "Identify the lowest pitch of each voicing without looking.")
        "lesson_independent_bass" -> Study("Bass and upper-note alternation",listOf(note(1,3,.5f),note(4,1,.5f),note(2,2,.5f),note(5,0,.5f),note(1,3,.5f),note(3,0,.5f),note(2,2,.5f),note(4,1,.5f)), "Make bass notes steady; keep upper attacks independent.",fixedTrebleFingers=true)
        "lesson_19_bends_double_stops" -> Study("A minor upper-voice double-stops",listOf(chord(3 to 5,4 to 5,beats=1f),chord(3 to 7,4 to 5,beats=1f),chord(3 to 5,4 to 8,beats=2f),note(4,8,2f)), "Play the double-stops cleanly first; add gentle vibrato on the final single note. Bends are practiced separately against the target pitch.")
        "lesson_20_alternate_tunings" -> Study("Drop D drone",listOf(note(0,0),note(1,0),note(2,0),note(0,0),chord(0 to 3,1 to 3,2 to 3,beats=2f),chord(0 to 5,1 to 5,2 to 5,beats=2f)), "Confirm string 6 is tuned to D2; a single fretting finger can move the low three strings.")
        "lesson_dadgad_drone" -> Study("DADGAD resonant drone",listOf(note(0,0),note(4,0),note(5,0),note(5,2),note(0,0),note(5,3),note(4,0),note(5,0)), "Check open D, A and altered treble strings before playing.",fixedTrebleFingers=true)
        "lesson_read_minor" -> Study("A-minor raised seventh",phrase(l,listOf(57,60,62,64,65,68,69,68,65,64,60,57)), "Find the G sharp leading tone and resolve it to A.")
        "lesson_chord_melody_intro" -> Study("Chord melody dialogue",listOf(chord(1 to 3,2 to 2,3 to 0,4 to 1,beats=2f),note(5,0),note(5,1),chord(2 to 3,3 to 2,4 to 1,5 to 1,beats=2f),note(5,3),note(5,0)), "Keep the top voice a little clearer than the other chord tones.")
        "lesson_10_seventh_chords", "lesson_ear_sevenths" -> Study("Seventh-chord colors",chords(l,listOf(0 to ChordQuality.MAJOR_7,0 to ChordQuality.DOMINANT_7,0 to ChordQuality.MINOR_7)), "Listen to the third and seventh of each chord; compare major and minor intervals.")
        "lesson_extended_harmony" -> Study("Altered triad colors",chords(l,listOf(0 to ChordQuality.MAJOR,0 to ChordQuality.DIMINISHED,0 to ChordQuality.AUGMENTED,0 to ChordQuality.SUS4,0 to ChordQuality.MAJOR)), "Notice altered fifths and the suspension resolving to the third.")
        "lesson_11_modes" -> Study("Dorian modal color",scale(l,.5f),"Hear the natural sixth of Dorian against the minor third.")
        "lesson_advanced_arpeggio_crossings" -> Study("Cmaj7 wide arpeggio", List(2) { listOf(note(1,3,.5f,finger="P"),note(4,0,.5f,finger="M"),note(2,2,.5f,finger="P"),note(5,0,.5f,finger="A"),note(3,0,.5f,finger="I"),note(4,0,.5f,finger="M"),note(1,3,.5f,finger="P"),note(5,0,.5f,finger="A")) }.flatten(), "Maintain even attacks across every skip and listen for C, E, G and B.",fixedTrebleFingers=true)
        "lesson_sixteenths" -> Study("Sixteenth-note syncopation", listOf(note(4,1,.25f),rest(.25f),note(4,1,.5f),note(4,3,.25f),note(4,1,.25f),rest(.5f),note(4,0,.5f),note(4,1,.25f),note(4,3,.25f),note(4,1,1f)), "Count every 1-e-and-a subdivision; do not hurry the rests.",pickGrid=.25f)
        "lesson_compound_meter" -> Study("Two bars of 6/8",phrase(l,listOf(60,64,67,65,64,62,60,62,64,67,64,60),List(12){.5f}), "Accent the first and fourth eighth of each six-eighth bar.",meter="6/8")
        "lesson_12_jazz_251" -> Study("Jazz turnaround",progression(l),"Sound the ii7–V7–Imaj7 voicings slowly and listen to their guide tones.")
        "lesson_read_guide_tones" -> Study("Chromatic voice-leading line",phrase(l,listOf(60,59,53,52,62,61,55,54,64,63,57,56)), "Name the half-step resolutions before playing.")
        "lesson_21_phrygian_dominant" -> Study("Phrygian dominant scale",scale(l,.5f),"Hear the three-semitone leap between flat second and major third.")
        "lesson_22_modal_interchange" -> Study("Andalusian cadence",progression(l),"Keep each chord audible and hear the parallel-minor color.")
        "lesson_ear_transcription" -> Study("Original four-bar ear phrase",phrase(l,listOf(60,64,62,null,67,65,64,60,62,67,null,65,64,62,60),listOf(1f,1f,1f,1f,1.5f,.5f,1f,1f,1f,2f,1f,1f,1f,1f,1f)), "Hide pitches, clap durations, sing the phrase, then reconstruct it on guitar.")
        "lesson_13_three_nps" -> {
            val position = ScaleCatalog.generatePositions(l.preset.keySignature.rootPitchClass,l.preset.scaleType,l.preset.tuning)
                .first { it.system == PositionSystem.THREE_NPS }
            Study("Three-note-per-string passage",position.notes.sortedWith(compareBy<FretNote>{it.stringIndex}.thenBy{it.fret}).map { note(it.stringIndex,it.fret,.5f) },"Keep each three-note group even; use economical crossings.")
        }
        "lesson_23_arpeggios_chord_tones" -> Study("Guide-tone arpeggios",progression(l,arpeggio=true),"Hear the chord tones individually; aim for smooth changes.")
        "lesson_counterpoint" -> Study("Independent bass and upper voice", if(style==RightHandStyle.FINGERSTYLE)
            listOf(chord(1 to 3,5 to 0),note(4,3),chord(2 to 2,5 to 1),note(4,1),chord(1 to 3,5 to 3),note(5,1),chord(2 to 2,4 to 1),note(5,0))
            else listOf(note(1,3),note(5,0),note(2,2),note(4,3),note(1,3),note(5,1),note(2,2),note(4,1)),
            "Fingerstyle: pinch separated voices with thumb and finger. Pick: articulate separate bass and treble notes without losing their pulse.")
        "lesson_24_odd_meters_ear_mastery" -> Study("7/8 study (2+2+3)",phrase(l,listOf(62,65,64,67,69,65,62,62,64,65,67,69,67,62),List(14){.5f}),"Count 2+2+3 twice. Accent each group and keep the subdivisions even.",meter="7/8")
        "lesson_odd_meter_etude" -> Study("5/4 study (3+2)",phrase(l,listOf(60,64,62,67,65,64,62,60,62,60)), "Group the first three and last two beats of each bar.",meter="5/4")
        "lesson_ear_harmonic_function" -> Study("Listen to a ii–V–I resolution",progression(l), "Listen to the arrival on tonic, then try to sing a line across the chord changes.")
        "lesson_transposition_reading" -> Study("E-flat major transposition source",phrase(l,listOf(51,55,56,58,60,58,55,53,51)), "Read once, then transpose up two semitones while preserving rhythm.")
        "lesson_14_random_mastery" -> Study("E-flat melodic-minor reading",scale(l,.5f),"Read the unfamiliar key and altered sixth/seventh without using a memorized shape.")
        "lesson_chord_melody_advanced" -> Study("Cadence with melody accents",progression(l),"Project each voicing's top note above the accompaniment and embellish it after a clean pass.")
        "lesson_capstone" -> Study("Integrated original progression study",progression(l,arpeggio=true),"Read, listen, reproduce, then transpose some of the pattern. Check pulse and note identity.")
        else -> error("Lesson ${l.id} has no authored study")
    }
}
