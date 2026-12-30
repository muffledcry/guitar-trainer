package com.muffledcry.guitartrainer.domain

enum class LessonTier(val displayName: String, val order: Int) {
    BEGINNER("Tier 1 · Beginner", 1),
    EARLY_INTERMEDIATE("Tier 2 · Navigation", 2),
    INTERMEDIATE("Tier 3 · CAGED Positions", 3),
    ADVANCED("Tier 4 · Harmony & Modes", 4),
    MASTERY("Tier 5 · Mastery", 5),
}

enum class WorkbenchMode(val displayName: String) {
    SCALES("Scales"),
    CHORDS("Chords"),
    PROGRESSIONS("Progressions"),
}

data class LessonPreset(
    val mode: WorkbenchMode,
    val keySignature: KeySignature,
    val scaleType: ScaleType = ScaleType.MAJOR,
    val positionIndex: Int = 0,
    val chordQuality: ChordQuality = ChordQuality.MAJOR,
    val progressionId: String = "pop_axis",
    /** Teaching examples use this explicit tuning, never a previous workspace tuning. */
    val tuning: GuitarTuning = GuitarTuning.STANDARD,
    /** Optional inclusive fret window for open-position teaching. */
    val fretRange: IntRange? = null,
)

data class LessonQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val highlightMidi: Int? = null,
)

enum class LessonFocus(val displayName: String) {
    TECHNIQUE("Technique"), THEORY("Theory"), RHYTHM("Rhythm"),
    SIGHT_READING("Sight Reading"), EAR_TRAINING("Ear Training"), INTEGRATION("Integrated Practice"),
}

data class Lesson(
    val id: String,
    val number: Int,
    val tier: LessonTier,
    val title: String,
    val summary: String,
    val theoryContent: String,
    val practiceGoal: String,
    val preset: LessonPreset,
    val quizQuestions: List<LessonQuizQuestion>,
    val focus: LessonFocus = LessonFocus.THEORY,
    val earMode: EarTrainingMode? = null,
)

object LessonCatalog {
    private val originalLessons: List<Lesson> = listOf(
        Lesson(
            id = "lesson_01_open_strings",
            number = 1,
            tier = LessonTier.BEGINNER,
            title = "Open Strings & Treble Staff",
            summary = "Master the six open string names (E-A-D-G-B-e) and see where each lives on the musical staff.",
            theoryContent = "Standard guitar tuning from thickest (6th) to thinnest (1st) string is E2, A2, D3, G3, B3, E4. Guitar notation uses a treble clef sounding one octave lower than written (8vb), so open 6th string E2 sits three ledger lines below the staff while open 1st string E4 sits in the top space.",
            practiceGoal = "Pluck each open string on the fretboard and watch its exact pitch appear on the treble staff.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.C_MAJOR, ScaleType.MAJOR, 0, fretRange = 0..0),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Which open string sounds the pitch G3 (middle of the fretboard)?",
                    options = listOf("4th string", "3rd string", "2nd string", "5th string"),
                    correctIndex = 1,
                    explanation = "Counting from highest (1st=e, 2nd=B, 3rd=G), the 3rd string is open G3.",
                    highlightMidi = 55,
                ),
                LessonQuizQuestion(
                    prompt = "On guitar treble notation (8vb), where does the open 1st string (E4) appear?",
                    options = listOf("Bottom line", "Top space of the staff", "Middle line", "Two ledger lines below"),
                    correctIndex = 1,
                    explanation = "Written one octave higher as E5, the open 1st string sits in the top space of the treble staff.",
                    highlightMidi = 64,
                ),
            ),
        ),
        Lesson(
            id = "lesson_02_natural_notes",
            number = 2,
            tier = LessonTier.BEGINNER,
            title = "Natural Notes in Open Position",
            summary = "Learn all natural notes (C-D-E-F-G-A-B) across frets 0 to 4 without sharps or flats.",
            theoryContent = "Between B–C and E–F there is only 1 fret (half step). All other adjacent natural letters are 2 frets apart (whole step). Memorizing natural notes in frets 0–4 unlocks sight-reading in C major and A minor.",
            practiceGoal = "In standard tuning, read and play the natural notes from 5th string fret 3 (C3) through 1st string fret 3 (G4); use the open-position 0–4 fret window, not a remote CAGED shape.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.C_MAJOR, ScaleType.MAJOR, 0, fretRange = 0..4),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Which fret on the 5th (A) string produces Middle C (C3 sounding / written C4)?",
                    options = listOf("Fret 1", "Fret 2", "Fret 3", "Fret 5"),
                    correctIndex = 2,
                    explanation = "A (0) -> A# (1) -> B (2) -> C (3). Fret 3 on the A string is C3.",
                    highlightMidi = 48,
                ),
            ),
        ),
        Lesson(
            id = "lesson_03_open_chords",
            number = 3,
            tier = LessonTier.BEGINNER,
            title = "Essential Open Major & Minor Chords",
            summary = "Build triads (1–3–5) and compare how lowering the 3rd by one fret turns Major into Minor.",
            theoryContent = "A Major triad contains Root (1), Major 3rd (4 semitones), and Perfect 5th (7 semitones). Lowering the 3rd by one fret produces a Minor triad (1–b3–5). Notice how the staff stacks all sounded chord pitches vertically.",
            practiceGoal = "Switch between C, G, D, E, and A Major chords and inspect each chord's stacked notes on the staff.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.C_MAJOR, chordQuality = ChordQuality.MAJOR),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "What interval change turns an E Major chord into an E Minor chord?",
                    options = listOf("Raise the 5th", "Lower the 3rd by 1 fret", "Lower the root", "Add a flat 7th"),
                    correctIndex = 1,
                    explanation = "Lowering G# (3rd string fret 1) to open G transforms E Major into E Minor.",
                    highlightMidi = 55,
                ),
            ),
        ),
        Lesson(
            id = "lesson_04_octaves_unisons",
            number = 4,
            tier = LessonTier.EARLY_INTERMEDIATE,
            title = "Octaves & Unisons Across Strings",
            summary = "Find the exact same pitch in multiple fretboard locations using unison shapes.",
            theoryContent = "Because adjacent guitar strings are tuned a 4th apart (5 frets)—except G to B which is a major 3rd (4 frets)—the same pitch repeats 5 frets higher on the next lower string (4 frets when crossing G–B). Tap any note on the staff to see all its unison locations.",
            practiceGoal = "Tap notes on the musical staff and observe every matching unison fret highlighted across the neck.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.G_MAJOR, ScaleType.MAJOR, 0),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Which fret on the 2nd (B) string plays the exact same pitch as the open 1st (high e) string?",
                    options = listOf("Fret 4", "Fret 5", "Fret 7", "Fret 3"),
                    correctIndex = 1,
                    explanation = "B3 + 5 semitones = E4 (MIDI 64), matching the open high E string.",
                    highlightMidi = 64,
                ),
            ),
        ),
        Lesson(
            id = "lesson_05_key_signatures",
            number = 5,
            tier = LessonTier.EARLY_INTERMEDIATE,
            title = "Major Scale & Key Signatures",
            summary = "Understand the W-W-H-W-W-W-H formula and read sharps and flats on the treble staff.",
            theoryContent = "Every Major scale follows Whole–Whole–Half–Whole–Whole–Whole–Half. Moving clockwise around the Circle of Fifths adds sharps (F#, C#, G#, D#, A#); moving counter-clockwise adds flats (Bb, Eb, Ab, Db, Gb). The staff displays the key signature automatically.",
            practiceGoal = "Compare G Major (1 sharp) and F Major (1 flat) on both the fretboard and musical staff.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.G_MAJOR, ScaleType.MAJOR, 1),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Which accidental belongs to the key signature of F Major?",
                    options = listOf("F#", "Bb", "Eb", "C#"),
                    correctIndex = 1,
                    explanation = "F Major has one flat: Bb (F–G–A–Bb–C–D–E).",
                    highlightMidi = 58,
                ),
            ),
        ),
        Lesson(
            id = "lesson_06_pentatonic_blues",
            number = 6,
            tier = LessonTier.EARLY_INTERMEDIATE,
            title = "Minor Pentatonic & Blues Box 1",
            summary = "Unlock effortless soloing with the 5-note minor pentatonic box and the b5 blue note.",
            theoryContent = "The Minor Pentatonic scale (1–b3–4–5–b7) removes the half-step tensions of the natural minor scale, making every note consonant over minor and blues vamps. Adding the b5 creates the 6-note Blues scale.",
            practiceGoal = "Play A Minor Pentatonic and A Blues in Position 1 around Fret 5.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.A_MAJOR, ScaleType.BLUES, 1),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Which extra interval turns the Minor Pentatonic into the Blues scale?",
                    options = listOf("Major 7th", "Flat 5th (b5)", "Major 2nd", "Major 6th"),
                    correctIndex = 1,
                    explanation = "The b5 (tritone) is the signature blue note added to 1–b3–4–5–b7.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_07_caged_chords",
            number = 7,
            tier = LessonTier.INTERMEDIATE,
            title = "All 5 CAGED Major Chord Positions",
            summary = "Play any major chord anywhere on the neck by moving C, A, G, E, and D open shapes.",
            theoryContent = "The five open major chord shapes—C, A, G, E, and D—interlock up the entire fretboard in C-A-G-E-D order. Learning all five positions for one chord lets you choose the exact register and timbre a song needs.",
            practiceGoal = "Cycle through all 5 positions of D Major and listen to how the voicing rises on the staff.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.D_MAJOR, chordQuality = ChordQuality.MAJOR),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "An E-shape barre chord played at Fret 5 produces which chord?",
                    options = listOf("G Major", "A Major", "D Major", "C Major"),
                    correctIndex = 1,
                    explanation = "Fret 5 on the 6th (E) string is A, so an E-shape barre at Fret 5 is A Major.",
                    highlightMidi = 45,
                ),
            ),
        ),
        Lesson(
            id = "lesson_08_caged_scales",
            number = 8,
            tier = LessonTier.INTERMEDIATE,
            title = "All 5 CAGED Scale Positions",
            summary = "Connect all five overlapping scale boxes so you never feel trapped in one fret zone.",
            theoryContent = "Each CAGED chord shape is surrounded by a matching scale box. By linking Position 1 through Position 5, you gain complete horizontal and vertical freedom across all 15 frets in any key.",
            practiceGoal = "Step through CAGED Positions 1 to 5 in E Major and observe how roots anchor each box.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.E_MAJOR, ScaleType.MAJOR, 1),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "How many interlocking CAGED box positions span one full octave of the fretboard?",
                    options = listOf("3 positions", "4 positions", "5 positions", "7 positions"),
                    correctIndex = 2,
                    explanation = "The CAGED system maps the fretboard into 5 interlocking positions (C, A, G, E, D).",
                ),
            ),
        ),
        Lesson(
            id = "lesson_09_progressions_in_position",
            number = 9,
            tier = LessonTier.INTERMEDIATE,
            title = "Playing Progressions in One Position",
            summary = "Voice-lead I–V–vi–IV and 12-Bar Blues smoothly without jumping up and down the neck.",
            theoryContent = "Great rhythm guitarists keep their fretting hand inside a single 4–5 fret zone by combining E-shape, A-shape, and D-shape chords. Try switching the Position Zone from Open to Mid-Neck (Frets 5–8) in the Progressions tab.",
            practiceGoal = "Play I–V–vi–IV in G Major in both Open Position and Mid-Neck Position.",
            preset = LessonPreset(WorkbenchMode.PROGRESSIONS, KeySignature.G_MAJOR, progressionId = "pop_axis"),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "In the key of G Major, what are the four chords of I – V – vi – IV?",
                    options = listOf("G – C – D – Em", "G – D – Em – C", "G – Am – C – D", "G – Em – C – D"),
                    correctIndex = 1,
                    explanation = "In G Major: I=G, V=D, vi=Em, IV=C.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_10_seventh_chords",
            number = 10,
            tier = LessonTier.ADVANCED,
            title = "Seventh Chords (maj7, 7, m7)",
            summary = "Add lush four-note color with Major 7th, Dominant 7th, and Minor 7th voicings.",
            theoryContent = "Stacking one more third above a triad creates 7th chords: Major 7 (1-3-5-7) sounds warm and dreamy, Dominant 7 (1-3-5-b7) creates tension that resolves to I, and Minor 7 (1-b3-5-b7) gives smooth jazz and R&B harmony.",
            practiceGoal = "Explore all movable positions for Cmaj7, G7, and Dm7.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.C_MAJOR, chordQuality = ChordQuality.MAJOR_7),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Which intervals form a Dominant 7th chord?",
                    options = listOf("1 – 3 – 5 – 7", "1 – 3 – 5 – b7", "1 – b3 – 5 – b7", "1 – b3 – b5 – b7"),
                    correctIndex = 1,
                    explanation = "A Dominant 7th combines a Major triad (1–3–5) with a minor 7th (b7).",
                ),
            ),
        ),
        Lesson(
            id = "lesson_11_modes",
            number = 11,
            tier = LessonTier.ADVANCED,
            title = "Modes: Dorian, Lydian & Mixolydian",
            summary = "Hear the signature color tone of each mode and apply it over vamp progressions.",
            theoryContent = "Modes shift the tonal center and alter one characteristic note: Dorian raises the minor 6th (natural 6), Mixolydian lowers the major 7th (b7), and Lydian raises the 4th (#4). Compare their interval labels directly on the fretboard.",
            practiceGoal = "Switch between Dorian, Mixolydian, and Lydian in D and listen to their characteristic intervals.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.D_MAJOR, ScaleType.DORIAN, 1),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Which single interval distinguishes Lydian from a standard Major (Ionian) scale?",
                    options = listOf("b7", "#4", "b3", "b2"),
                    correctIndex = 1,
                    explanation = "Lydian is a Major scale with a raised 4th (#4).",
                ),
            ),
        ),
        Lesson(
            id = "lesson_12_jazz_251",
            number = 12,
            tier = LessonTier.ADVANCED,
            title = "Jazz ii7 – V7 – Imaj7 Voice Leading",
            summary = "Master the essential jazz turnaround with guide tones (3rds and 7ths) in any key.",
            theoryContent = "In a ii7–V7–Imaj7 cadence, the 7th of ii7 (C in Dm7) resolves down a half step to the 3rd of V7 (B in G7), and the 7th of V7 (F) resolves down a half step to the 3rd of Imaj7 (E). Practice this progression in Mid-Neck position across flat keys like Bb and Eb.",
            practiceGoal = "Play ii7–V7–Imaj7 in Bb Major and Eb Major in Mid-Neck position.",
            preset = LessonPreset(WorkbenchMode.PROGRESSIONS, KeySignature.BB_MAJOR, progressionId = "jazz_251"),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "What are the chords of a ii7 – V7 – Imaj7 progression in the key of C Major?",
                    options = listOf("Dm7 – G7 – Cmaj7", "Em7 – A7 – Cmaj7", "Am7 – D7 – Gmaj7", "Fm7 – Bb7 – Ebmaj7"),
                    correctIndex = 0,
                    explanation = "In C Major: ii7 is Dm7, V7 is G7, and Imaj7 is Cmaj7.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_13_three_nps",
            number = 13,
            tier = LessonTier.MASTERY,
            title = "3-Notes-Per-String Full-Neck Fluency",
            summary = "Unlock fast alternate picking, legato, and diagonal neck navigation with all 7 3NPS patterns.",
            theoryContent = "Three-Notes-Per-String (3NPS) patterns place exactly three scale tones on every string, creating consistent picking mechanics and wide diagonal reach across the fretboard. Starting on each of the 7 scale degrees yields 7 interlocking patterns.",
            practiceGoal = "Switch Position System to 3-Notes-Per-String in A Major and step through Patterns 1 to 7.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.A_MAJOR, ScaleType.MAJOR, 6),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "How many total notes are played across all 6 strings in a single 3-Notes-Per-String pattern?",
                    options = listOf("12 notes", "15 notes", "18 notes", "21 notes"),
                    correctIndex = 2,
                    explanation = "6 strings × 3 notes per string = 18 notes spanning over two octaves.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_14_random_mastery",
            number = 14,
            tier = LessonTier.MASTERY,
            title = "Random Key & Sight-Reading Mastery",
            summary = "Test complete fretboard and staff fluency by randomizing keys, scales, chords, and positions.",
            theoryContent = "True guitar mastery means instant recall in unfamiliar keys like Eb, Ab, F#, or Db—without relying on open-string muscle memory. Use the Randomize button (Ctrl+R) to generate daily fretboard and staff sight-reading challenges.",
            practiceGoal = "Run 5 randomized key + position drills in the Drill tab and score 100% on note identification.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.EB_MAJOR, ScaleType.MELODIC_MINOR, 2),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "How many flats are in the key signature of Eb Major?",
                    options = listOf("1 flat", "2 flats", "3 flats", "4 flats"),
                    correctIndex = 2,
                    explanation = "Eb Major has 3 flats: Bb, Eb, and Ab.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_15_power_chords_palm_muting",
            number = 15,
            tier = LessonTier.BEGINNER,
            title = "Power Chords & Palm Muting",
            summary = "Build rock-solid rhythm with movable 2-note 5th chords and crisp right-hand palm muting.",
            theoryContent = "A Power Chord (5) contains only the Root and Perfect 5th—no 3rd—so it works over both major and minor contexts and stays clear under overdrive. Rest the outer edge of your picking palm lightly on the bridge saddles for tight percussive chugs.",
            practiceGoal = "Move the E5 and A5 power chord shapes across frets 0 to 12 in steady eighth notes.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.E_MAJOR, chordQuality = ChordQuality.POWER_5),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Why do power chords (5) sound neither strictly major nor minor?",
                    options = listOf("They omit the root", "They omit the 3rd", "They add a flat 7th", "They use open strings only"),
                    correctIndex = 1,
                    explanation = "Power chords contain only Root (1) and Perfect 5th (5), omitting the major/minor 3rd.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_16_rhythm_subdivisions",
            number = 16,
            tier = LessonTier.BEGINNER,
            title = "Rhythm, Strumming & Subdivisions",
            summary = "Lock your strumming hand to quarter, eighth, and sixteenth-note grids with pendulum motion.",
            theoryContent = "Keep your strumming arm moving like a steady pendulum—down on the beat (1, 2, 3, 4) and up on the 'and' (&). Skipping a strum without stopping your arm creates effortless syncopation.",
            practiceGoal = "Play I–IV–V–I in C Major at 75 BPM, then 95 BPM, keeping constant down-up arm motion.",
            preset = LessonPreset(WorkbenchMode.PROGRESSIONS, KeySignature.C_MAJOR, progressionId = "classic_145"),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "In standard eighth-note strumming (1 & 2 & 3 & 4 &), which stroke direction falls on the '&' upbeats?",
                    options = listOf("Downstroke", "Upstroke", "Palm mute only", "Thumb slap"),
                    correctIndex = 1,
                    explanation = "Downstrokes land on numbered beats (1, 2, 3, 4) and upstrokes land on the '&' subdivisions.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_17_triads_inversions",
            number = 17,
            tier = LessonTier.EARLY_INTERMEDIATE,
            title = "Triads & Inversions on Top Strings",
            summary = "Master compact 3-note triads on strings 1–3 to cut through any band mix cleanly.",
            theoryContent = "Every major or minor chord can be played as a tight 3-note triad in Root Position (1-3-5), 1st Inversion (3-5-1), or 2nd Inversion (5-1-3). Upper-string triads let you create melodic rhythm parts like The Edge or Nile Rodgers.",
            practiceGoal = "Compare D-shape and G-shape upper triads for G Major across frets 3 to 12.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.G_MAJOR, chordQuality = ChordQuality.MAJOR),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Which chord tone sits in the bass of a First Inversion triad?",
                    options = listOf("Root", "3rd", "5th", "7th"),
                    correctIndex = 1,
                    explanation = "First inversion places the 3rd in the bass (3–5–1); second inversion places the 5th in the bass.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_18_legato_techniques",
            number = 18,
            tier = LessonTier.EARLY_INTERMEDIATE,
            title = "Hammer-Ons, Pull-Offs & Slides",
            summary = "Connect scale notes smoothly with fluid left-hand legato articulation.",
            theoryContent = "A hammer-on sounds a higher fret by snapping your fretting finger down crisply; a pull-off plucks the string slightly downward as your finger lifts to a lower fret. Combine both with slides to connect adjacent CAGED boxes.",
            practiceGoal = "Practice 3-note hammer-on and pull-off triplets in G Minor Pentatonic Box 1.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.G_MAJOR, ScaleType.MINOR_PENTATONIC, 1),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "What is the key to getting a clear, loud pull-off on guitar?",
                    options = listOf("Lift straight up gently", "Pluck slightly downward across the string as you release", "Mute with the palm", "Pick every note twice"),
                    correctIndex = 1,
                    explanation = "A slight downward flicking motion with the fretting finger sets the lower note vibrating clearly.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_19_bends_double_stops",
            number = 19,
            tier = LessonTier.INTERMEDIATE,
            title = "String Bending, Vibrato & Double-Stops",
            summary = "Bring vocal expression to solos with whole-step bends, quarter-tone inflections, and R&B double-stops.",
            theoryContent = "Support every whole-step bend with two or three fingers behind the bending finger and pivot from your wrist, not isolated finger joints. Double-stops (two notes hammered or bent together) are the heart of Hendrix-style chord-melody.",
            practiceGoal = "Play A Blues Position 1 and practice bending the 4th up to the 5th, plus subtle quarter-tone curls on the b3.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.A_MAJOR, ScaleType.BLUES, 1),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "A full 'whole-step bend' raises a note's pitch by how many frets?",
                    options = listOf("1 fret", "2 frets", "3 frets", "4 frets"),
                    correctIndex = 1,
                    explanation = "One whole step equals two semitones (two frets higher in pitch).",
                ),
            ),
        ),
        Lesson(
            id = "lesson_20_alternate_tunings",
            number = 20,
            tier = LessonTier.INTERMEDIATE,
            title = "Alternate Tunings: Drop D & DADGAD",
            summary = "Unlock resonant acoustic drones and effortless one-finger chords by retuning open strings.",
            theoryContent = "Drop D lowers the 6th string to D2 for instant one-finger power chords and deep acoustic bass. DADGAD tunes the guitar to a shimmering Dsus4 chord (D–A–D–G–A–D), beloved by Celtic players, Ani DiFranco, and Joni Mitchell.",
            practiceGoal = "Retune string 6 to D2, keeping standard tuning on strings 5–1. Play the D–A–D drone and explore D Mixolydian. Compare the separate DADGAD drone lesson after retuning all three affected strings.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.D_MAJOR, ScaleType.MIXOLYDIAN, 0, tuning = GuitarTuning.DROP_D),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "When you strum all six open strings in DADGAD tuning, what chord do they form?",
                    options = listOf("D Major", "D Minor", "Dsus4", "G Major"),
                    correctIndex = 2,
                    explanation = "D, A, and G are the Root (1), 5th (5), and 4th (4), forming a resonant Dsus4 chord.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_21_phrygian_dominant",
            number = 21,
            tier = LessonTier.ADVANCED,
            title = "Phrygian Dominant & Exotic Colors",
            summary = "Harness the dramatic b2–3 augmented-second interval used in flamenco, metal, and Angine de Poitrine.",
            theoryContent = "Phrygian Dominant (1–b2–3–4–5–b6–b7) is the 5th mode of Harmonic Minor. Its signature 3-semitone leap between b2 and Major 3rd creates instant tension over a dominant V chord or static pedal drone.",
            practiceGoal = "Explore E Phrygian Dominant over an E major / F major Andalusian drone.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.E_MAJOR, ScaleType.PHRYGIAN_DOMINANT, 1),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Phrygian Dominant is the 5th mode of which parent scale?",
                    options = listOf("Major Scale", "Harmonic Minor", "Major Pentatonic", "Dorian"),
                    correctIndex = 1,
                    explanation = "Starting on the 5th degree of A Harmonic Minor (E–F–G#–A–B–C–D) yields E Phrygian Dominant.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_22_modal_interchange",
            number = 22,
            tier = LessonTier.ADVANCED,
            title = "Modal Interchange & Borrowed Chords",
            summary = "Spice up diatonic progressions by borrowing bVI, bVII, and minor iv from the parallel minor key.",
            theoryContent = "In C Major, borrowing Ab (bVI), Bb (bVII), or Fm (iv) from C Natural Minor adds dramatic cinematic lift—a staple of Radiohead, The Beatles, and film scoring. Watch how accidentals appear on the musical staff when chords step outside the key signature.",
            practiceGoal = "Compare Andalusian (i–bVII–bVI–V) with Classic I–IV–V–I in the Progressions workbench.",
            preset = LessonPreset(WorkbenchMode.PROGRESSIONS, KeySignature.A_MAJOR, progressionId = "andalusian"),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "In the key of C Major, which borrowed chord is the minor subdominant (iv) from C Minor?",
                    options = listOf("F Major", "F Minor", "G Minor", "D Minor"),
                    correctIndex = 1,
                    explanation = "Borrowing the minor iv chord in C Major gives F Minor (F–Ab–C), creating a bittersweet resolution back to C.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_23_arpeggios_chord_tones",
            number = 23,
            tier = LessonTier.MASTERY,
            title = "Arpeggios & Chord-Tone Soloing",
            summary = "Outline chord changes melodically by targeting 3rds and 7ths across every neck position.",
            theoryContent = "Instead of running scales blindly over a progression, highlight the guide tones (3rd and 7th) of each chord as it arrives. Toggle Fretboard Labels to 'Intervals' to see every R, 3, 5, and 7 inside your scale box.",
            practiceGoal = "Arpeggiate Dm7 → G7 → Cmaj7 in Mid-Neck position and notice the half-step motion from C (b7 of Dm7) to B (3rd of G7), then F (b7 of G7) to E (3rd of Cmaj7).",
            preset = LessonPreset(WorkbenchMode.PROGRESSIONS, KeySignature.C_MAJOR, progressionId = "jazz_251"),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "Which two chord tones are called 'guide tones' because they define a chord's quality and voice-leading?",
                    options = listOf("Root and 5th", "3rd and 7th", "2nd and 6th", "Root and Octave"),
                    correctIndex = 1,
                    explanation = "The 3rd determines major vs. minor, and the 7th determines major 7 vs. dominant 7.",
                ),
            ),
        ),
        Lesson(
            id = "lesson_24_odd_meters_ear_mastery",
            number = 24,
            tier = LessonTier.MASTERY,
            title = "Odd Meters & Ear-Driven Fluency",
            summary = "Combine 5/4 and 7/8 rhythmic groupings with real-time ear recognition of chords and modes.",
            theoryContent = "Odd meters feel natural when subdivided into groups of 2 and 3 (e.g., 5/4 = 3+2; 7/8 = 2+2+3). Pair rhythmic fluency with daily Ear Training in the Drill tab so your fingers immediately find what your inner ear imagines.",
            practiceGoal = "Count the authored 7/8 pattern in groups of 2+2+3, then identify 5 chords or scales in Ear Training without looking at the fretboard.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.D_MAJOR, ScaleType.MELODIC_MINOR, 6),
            quizQuestions = listOf(
                LessonQuizQuestion(
                    prompt = "How is a 7/8 odd-meter groove most commonly subdivided for counting?",
                    options = listOf("4 + 4", "2 + 2 + 3 (or 3 + 2 + 2)", "3 + 3 + 3", "5 + 5"),
                    correctIndex = 1,
                    explanation = "7/8 groups naturally into uneven pulses of twos and threes such as 2+2+3 or 3+2+2.",
                ),
            ),
        ),
    )

    /** Existing IDs are persistence keys. Display ordinal follows the teaching sequence. */
    val allLessons: List<Lesson> by lazy {
        val extensions = IncrementalCurriculum.lessons
        val byId = (originalLessons.map(IncrementalCurriculum::refineLegacy) + extensions).associateBy { it.id }
        val orderedIds = IncrementalCurriculum.orderedIds
        check(orderedIds.size == byId.size && orderedIds.toSet() == byId.keys)
        orderedIds.mapIndexed { index, id -> byId.getValue(id).copy(number = index + 1) }
    }
}
