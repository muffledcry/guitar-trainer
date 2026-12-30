package com.muffledcry.guitartrainer.domain

import java.text.Normalizer
import java.util.Locale

data class GuitaristStyleProfile(
    val id: String,
    val name: String,
    val bandOrEra: String,
    val summary: String,
    val preferredTuning: GuitarTuning,
    val signatureScales: List<String>,
    val signatureChords: List<String>,
    val techniques: List<String>,
    val toneAndGear: String,
    val practiceTip: String,
    val preset: LessonPreset,
)

object GuitaristStyleCatalog {
    val allProfiles: List<GuitaristStyleProfile> = listOf(
        GuitaristStyleProfile(
            id = "jonny_greenwood",
            name = "Jonny Greenwood",
            bandOrEra = "Radiohead · The Smile",
            summary = "Blends angular chromaticism, modal tension, classical orchestration, and ferocious rhythmic attack into unmistakable art-rock guitar architecture.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Dorian & Mixolydian (ambiguous major/minor modal pivots)",
                "Phrygian & Chromatic passing cells",
                "Lydian (#4 floating orchestral color)",
            ),
            signatureChords = listOf(
                "Add9 & Sus2 voicings with ringing open-string pedal drones",
                "Minor 7th & Major 7th wide-interval voicings",
                "Chromatic power-chord stabs & dissonant minor-2nd rubs",
            ),
            techniques = listOf(
                "Aggressive down-stroke palm muting & percussive 'ka-chunk' dead notes",
                "Killswitch / stutter rhythmic gating and abrupt dynamic leaps",
                "Odd-meter interlocking arpeggio ostinatos (5/4, 7/8, 15/8)",
                "Playing guitar as a textural orchestra alongside analog synth & Ondes Martenot",
            ),
            toneAndGear = "Fender Telecaster Plus (Lace Sensor Red/Blue), Vox AC30 & Fender Eighty-Five, Marshall ShredMaster, Roland Space Echo RE-201.",
            practiceTip = "Practice alternating a clean, hypnotic Dorian arpeggio in 7/8 with sudden, tightly palm-muted chromatic stabs.",
            preset = LessonPreset(
                mode = WorkbenchMode.SCALES,
                keySignature = KeySignature.D_MAJOR,
                scaleType = ScaleType.DORIAN,
                positionIndex = 1,
            ),
        ),
        GuitaristStyleProfile(
            id = "khn_de_poitrine",
            name = "Khn de Poitrine",
            bandOrEra = "Angine de Poitrine (Quebec)",
            summary = "Pioneers 'dada pythago-cubist mantra-rock' using a custom microtonal double-neck guitar/bass, live looping, and hypnotic non-Western interval cells.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Phrygian Dominant (1 – b2 – 3 – 4 – 5 – b6 – b7)",
                "24-TET Quarter-Tone microtonal passing intervals ('notes between notes')",
                "Chromatic & asymmetrical math-rock ostinato cells",
            ),
            signatureChords = listOf(
                "Sparse dyads & tritone/minor-2nd tension intervals",
                "Drone-anchored power chords & octave bass/guitar unisons",
                "Layered live-looped contrapuntal polyrhythms",
            ),
            techniques = listOf(
                "Custom 24-TET microtonal fretting (~30 quarter-tone frets per neck)",
                "Standard-guitar workaround: deliberate quarter-tone micro-bends (+50 cents) on b2 and 3rd degrees",
                "Real-time floor-looper layering of interlocking basslines and angular guitar mantras",
                "Interval-first improvisation rather than conventional box patterns",
            ),
            toneAndGear = "Custom Lutherie Le Breton microtonal double-neck guitar/bass, complex multi-track live looper floor pedalboard.",
            practiceTip = "Load E Phrygian Dominant below and practice tight, repeating 5- and 7-note cells—adding subtle quarter-tone micro-bends on the F (b2) and G# (3).",
            preset = LessonPreset(
                mode = WorkbenchMode.SCALES,
                keySignature = KeySignature.E_MAJOR,
                scaleType = ScaleType.PHRYGIAN_DOMINANT,
                positionIndex = 1,
            ),
        ),
        GuitaristStyleProfile(
            id = "the_edge",
            name = "The Edge",
            bandOrEra = "U2",
            summary = "Turns minimalist upper-register triads and synchronized dotted-eighth delay into towering, shimmering rhythmic landscapes.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Major (Ionian) & Major Pentatonic",
                "Mixolydian (anthemic major with b7)",
                "Natural Minor (Aeolian) pedal-tone melodies",
            ),
            signatureChords = listOf(
                "Sus2 and Add9 open-string chiming voicings (D, A, E)",
                "2- and 3-note upper-neck triads (strings 1–3) moving over a static bass",
                "Suspended fourth (sus4 -> major) resolutions",
            ),
            techniques = listOf(
                "Dotted-eighth note delay synced tightly to tempo (turning 8th notes into galloping 16th pulses)",
                "Using the dimpled grip edge of a Herdim pick for crystalline harmonic chime",
                "Pedal-point ostinatos: repeating one high string while changing chord roots underneath",
            ),
            toneAndGear = "Fender Stratocaster / Gibson Explorer, Vox AC30 Top Boost, Korg SDD-3000 & TC 2290 digital delays.",
            practiceTip = "Hold a Dsus2 or Cadd9 voicing on the top 4 strings and arpeggiate steady eighth notes cleanly at 110–126 BPM.",
            preset = LessonPreset(
                mode = WorkbenchMode.CHORDS,
                keySignature = KeySignature.D_MAJOR,
                chordQuality = ChordQuality.SUS2,
            ),
        ),
        GuitaristStyleProfile(
            id = "ani_difranco",
            name = "Ani DiFranco",
            bandOrEra = "Righteous Babe · Solo Folk-Punk",
            summary = "Reinvents acoustic guitar as a ferocious, funk-driven percussion-and-harmony instrument powered by dozens of alternate tunings.",
            preferredTuning = GuitarTuning.DADGAD,
            signatureScales = listOf(
                "Dorian & Mixolydian open-string modal runs",
                "Natural Minor & Major Pentatonic across open drones",
                "Syncopated chromatic bassline walk-ups",
            ),
            signatureChords = listOf(
                "Open-string extended voicings (sus2, sus4, add9, m7) in DADGAD & Open D/C variants",
                "Two-finger movable shapes letting unfretted strings ring as lush extensions",
                "Percussive muted funk-folk chord stabs",
            ),
            techniques = listOf(
                "Rapid-fire index-finger strumming & flicks (often reinforced with fake nails/tape)",
                "Percussive thumb slap against the low strings & soundboard",
                "Independent bass thumb alternating against syncopated treble chords",
                "Writing songs around bespoke open tunings so chords ring effortlessly",
            ),
            toneAndGear = "Alvarez-Yairi WY1 acoustic-electric, dual-source piezo/magnetic pickups, wide array of custom open tunings.",
            practiceTip = "Switch to DADGAD tuning and slide simple 2-finger shapes up the D and G strings while letting the outer strings drone.",
            preset = LessonPreset(
                mode = WorkbenchMode.SCALES,
                keySignature = KeySignature.D_MAJOR,
                scaleType = ScaleType.MIXOLYDIAN,
                positionIndex = 0,
            ),
        ),
        GuitaristStyleProfile(
            id = "jimi_hendrix",
            name = "Jimi Hendrix",
            bandOrEra = "The Jimi Hendrix Experience · Band of Gypsys",
            summary = "Fused R&B double-stop chord-melody with psychedelic blues-rock fire, turning rhythm and lead guitar into a single living voice.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Minor Pentatonic & Blues Scale (with expressive micro-bends)",
                "Major Pentatonic blended over major chord changes",
                "Dorian Mode for lyrical ballads (Little Wing, Wind Cries Mary)",
            ),
            signatureChords = listOf(
                "Dominant 7th & 7#9 ('Hendrix chord' tension)",
                "Thumb-over E-shape & C-shape triads freeing pinky/ring finger for hammer-on fills",
                "Add9 & Sus4 R&B chord embellishments",
            ),
            techniques = listOf(
                "Thumb fretting the 6th-string root while embellishing 3rds, 4ths, and 6ths on strings 2–4",
                "Double-stop hammer-ons and pull-offs inside CAGED shapes",
                "Wide vocal string bends, unison bends, and controlled amplifier feedback",
            ),
            toneAndGear = "Fender Stratocaster (often tuned Eb standard), Marshall Super Lead 100W, Dallas Arbiter Fuzz Face, Uni-Vibe, Vox Wah.",
            practiceTip = "Grab an E-shape barre or thumb-over major chord and practice hammering on the major 2nd and 4th degrees on the G and B strings.",
            preset = LessonPreset(
                mode = WorkbenchMode.SCALES,
                keySignature = KeySignature.E_MAJOR,
                scaleType = ScaleType.BLUES,
                positionIndex = 1,
            ),
        ),
        GuitaristStyleProfile(
            id = "nile_rodgers",
            name = "Nile Rodgers",
            bandOrEra = "Chic · Bowie · Daft Punk",
            summary = "Master of 'chucking'—relentless 16th-note right-hand funk rhythm paired with razor-sharp upper-neck jazz-funk triads and 7th voicings.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Dorian Mode (the quintessential funk scale)",
                "Mixolydian & Major Pentatonic",
            ),
            signatureChords = listOf(
                "Compact m7, maj7, and dominant 9th voicings on strings 1–4",
                "Upper-neck CAGED triads (Frets 7–12) that stay out of the bass player's register",
            ),
            techniques = listOf(
                "Constant 16th-note pendulum right-hand motion ('chucking') with left-hand fret-release muting",
                "Micro-syncopated ghost strums creating an infectious dance pocket",
                "Voice-leading top-string melodies across tight 3- and 4-note voicings",
            ),
            toneAndGear = "1960 Fender Stratocaster ('The Hitmaker'), clean high-headroom tube amp (Fender Twin/DeVille), direct studio DI.",
            practiceTip = "Select Mid-Neck or Upper-Neck in Progressions and keep your right hand moving in steady 16th notes while muting between accents.",
            preset = LessonPreset(
                mode = WorkbenchMode.CHORDS,
                keySignature = KeySignature.A_MAJOR,
                chordQuality = ChordQuality.MINOR_7,
            ),
        ),
        GuitaristStyleProfile(
            id = "robert_fripp",
            name = "Robert Fripp",
            bandOrEra = "King Crimson",
            summary = "Precision-engineered cross-picking, angular wide-interval counterpoint, and symmetrical scales that redefined progressive rock guitar.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Harmonic Minor & Melodic Minor",
                "Diminished & Whole-Tone symmetrical patterns",
                "Chromatic angular sequences",
            ),
            signatureChords = listOf(
                "Diminished & Augmented tension voicings",
                "Wide-interval 5ths and compound 9ths (inspired by New Standard Tuning C-G-D-A-E-G)",
            ),
            techniques = listOf(
                "Strict alternate picking & cross-picking across non-adjacent strings",
                "Polyrhythmic interlocking ostinatos against odd time signatures",
                "Long Frippertronics tape-loop sustain and violin-like volume swells",
            ),
            toneAndGear = "Gibson Les Paul Custom (neck humbucker for singing sustain), Roland JC-120 / Hiwatt, dual tape-delay Frippertronics.",
            practiceTip = "Practice 3-Notes-Per-String Harmonic Minor patterns slowly at 65 BPM with strict down-up alternate picking and zero tension.",
            preset = LessonPreset(
                mode = WorkbenchMode.SCALES,
                keySignature = KeySignature.E_MAJOR,
                scaleType = ScaleType.HARMONIC_MINOR,
                positionIndex = 6,
            ),
        ),
        GuitaristStyleProfile(
            id = "joni_mitchell",
            name = "Joni Mitchell",
            bandOrEra = "Blue · Court and Spark · Hejira",
            summary = "Pioneered orchestral folk-jazz guitar using over 50 custom open tunings to unlock piano-like harmonic richness and shimmering bass drones.",
            preferredTuning = GuitarTuning.DADGAD,
            signatureScales = listOf(
                "Lydian & Major (Ionian) modal folk melodies",
                "Mixolydian & Dorian jazz-inflected phrasing",
            ),
            signatureChords = listOf(
                "Lush Maj7, Add9, and Sus4 voicings with open-string drones",
                "Parallel movable shapes gliding over an unchanging low root",
            ),
            techniques = listOf(
                "Syncopated thumb-and-finger folk-jazz strumming with sweeping dynamics",
                "Using open tunings (DADGAD, Open D, Open G, Open C) to voice wide piano intervals",
                "Harmonic chimes at the 12th and 7th frets to punctuate vocal phrases",
            ),
            toneAndGear = "Martin D-28, Parker Fly / Roland VG-8 for instant multi-tuning recall.",
            practiceTip = "Explore Major 7th and Add9 voicings in DADGAD and let the open strings resonate as you move two fingers up the neck.",
            preset = LessonPreset(
                mode = WorkbenchMode.CHORDS,
                keySignature = KeySignature.D_MAJOR,
                chordQuality = ChordQuality.ADD9,
            ),
        ),
        // These additions are independent educational technique studies, not
        // transcriptions, artist-endorsed settings, or recreations of recordings.
        // Tuning/presets intentionally use the app's supported six-string setup.
        GuitaristStyleProfile(
            id = "andres_segovia",
            name = "Andrés Segovia",
            bandOrEra = "Classical · Concert guitar",
            summary = "Treats the nylon-string guitar as a concert instrument, with singing upper voices, controlled bass lines, and expressive changes in timbre and dynamics.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Major and melodic minor scales for expressive position shifts",
                "Harmonic minor for cadences and voice-leading",
            ),
            signatureChords = listOf(
                "Root-position and inverted major/minor triads",
                "Dominant sevenths resolving to a tonic, with independent bass",
            ),
            techniques = listOf(
                "Alternate index and middle fingers (I–M) using apoyando (rest stroke) and tirando (free stroke)",
                "P–I–M–A arpeggios with the melody louder than accompanying notes",
                "Move the plucking point toward the bridge for brightness or toward the soundhole for warmth",
            ),
            toneAndGear = "Practice on a nylon-string classical guitar with a relaxed plucking hand; vary contact point instead of relying on effects.",
            practiceTip = "Load C major. At 60 BPM, play four freely chosen scale notes with I–M alternation; repeat quietly. Then hold a C triad and use P–I–M–A, bringing out the highest note.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.C_MAJOR, ScaleType.MAJOR, positionIndex = 0),
        ),
        // Andalusian tourism authority: https://www.andalucia.org/actividades-y-atracciones/flamenco/historia/guitarra/
        GuitaristStyleProfile(
            id = "paco_de_lucia",
            name = "Paco de Lucía",
            bandOrEra = "Flamenco · Flamenco-jazz fusion",
            summary = "A rhythmic flamenco virtuoso combining driving compás, rapid single-note lines, thumb work and harmonically adventurous ensemble playing.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "E Phrygian (flat second) and Phrygian dominant (major third)",
                "Harmonic minor and chromatic approach notes",
            ),
            signatureChords = listOf(
                "Open E major and neighboring F major sonorities",
                "Minor and major triads with open-string resonance and semitone movement",
            ),
            techniques = listOf(
                "Picado: alternate I–M rest strokes with a light, precise attack",
                "Rasgueado: controlled outward finger rolls, with rhythm more important than speed",
                "Alzapúa: thumb-led bass articulation combining strokes and single notes",
                "Count a twelve-pulse compás and establish its chosen accent pattern before improvising",
            ),
            toneAndGear = "Nylon-string flamenco guitar is ideal for crisp, dry articulation; standard tuning is a starting point, not a limit on flamenco tunings.",
            practiceTip = "At 60 BPM, play a one-octave E Phrygian scale with even I–M strokes. Separately count a soleá-style cycle of 12, marking accents on 3, 6, 8, 10 and 12; add quiet chord strums only after the pulse feels stable.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.E_MAJOR, ScaleType.PHRYGIAN, positionIndex = 0),
        ),
        // Country Music Hall of Fame: https://www.countrymusichalloffame.org/hall-of-fame/chet-atkins
        GuitaristStyleProfile(
            id = "chet_atkins",
            name = "Chet Atkins",
            bandOrEra = "Country · Nashville fingerstyle",
            summary = "Makes one guitar sound like a small ensemble: a dependable alternating bass under light, agile melody and harmonized upper voices.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Major pentatonic for vocal-like treble phrases",
                "Mixolydian and chromatic approaches to chord tones",
            ),
            signatureChords = listOf(
                "Open major triads with independent root/fifth bass",
                "Dominant sevenths and harmonized thirds or sixths",
            ),
            techniques = listOf(
                "Thumbpick or bare thumb (P) maintains a steady alternating bass",
                "Index and middle fingers add melody in between the bass beats",
                "Light palm muting separates the low bass from sustained treble notes",
            ),
            toneAndGear = "Clean electric or acoustic guitar; a thumbpick can sharpen the bass attack, but begin with a bare thumb if more comfortable.",
            practiceTip = "Hold a C major chord. Alternate its C and G bass notes on quarter-note beats using P. Add single treble chord tones with I and M on freely chosen upbeats; keep bass volume and tempo unchanged.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.C_MAJOR, chordQuality = ChordQuality.MAJOR),
        ),
        // Artist demonstration and testimony at the Country Music Hall of Fame:
        // https://watch.countrymusichalloffame.org/chet-atkins-certified-guitar-player/videos/tommy-emmanuel-honors-chet-atkins-in-story-and-song
        GuitaristStyleProfile(
            id = "tommy_emmanuel",
            name = "Tommy Emmanuel",
            bandOrEra = "Acoustic · Contemporary fingerstyle",
            summary = "Expands alternating-bass fingerstyle into a dynamic solo acoustic sound, balancing percussive grooves, bass, melody, harmonics and chordal textures.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Major and major pentatonic for melodic independence",
                "Blues and Mixolydian for syncopated fills",
            ),
            signatureChords = listOf(
                "Open triads with bass-note substitutions",
                "Add9 and suspended chords with sustained upper-string color",
            ),
            techniques = listOf(
                "P maintains bass while I–M–A pick melody and harmony",
                "Alternate short muted sounds and fully ringing notes",
                "Harp-style natural/artificial harmonics; add them only after bass and melody are independent",
            ),
            toneAndGear = "Steel-string acoustic; clean amplified acoustic sound or none; make dynamics with the hands before adding processing.",
            practiceTip = "Choose a D major voicing and play eight steady bass beats. Add any two treble chord tones on offbeats. Once stable, replace one bass beat with a gentle muted-string tap; don't strike the body hard.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.D_MAJOR, chordQuality = ChordQuality.MAJOR),
        ),
        // Library of Congress, National Recording Registry essay:
        // https://lcweb2.loc.gov/static/programs/national-recording-preservation-board/documents/FreightTrain.pdf
        GuitaristStyleProfile(
            id = "elizabeth_cotten",
            name = "Elizabeth Cotten",
            bandOrEra = "Folk · Piedmont blues · Cotten picking",
            summary = "A quietly intricate two-part fingerpicking approach combining steady alternating low notes and agile ragtime-influenced melody. Her reversed string layout put bass and melody in unusual fingers.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Major pentatonic and blues scales",
                "Major scale chord tones with chromatic connecting notes",
            ),
            signatureChords = listOf(
                "Open C, G, D and E-family major triads",
                "Dominant sevenths with independent bass motion",
            ),
            techniques = listOf(
                "Keep an alternating bass moving while the melody varies rhythmically",
                "Practice a soft two-finger attack and relaxed independent voices",
                "Cotten played a right-handed guitar upside down; on a conventional string layout use P for bass and fingers for treble",
            ),
            toneAndGear = "Unprocessed acoustic guitar and gentle fingerpicking; the exercise approximates the musical independence rather than requiring reversed strings.",
            practiceTip = "On a G chord, alternate the low root and fifth. Let each treble note ring while the bass changes underneath. Invent a two-bar response and keep the bass pulse uninterrupted.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.G_MAJOR, chordQuality = ChordQuality.MAJOR),
        ),
        // Artist biography: https://www.mollytuttlemusic.com/bio
        GuitaristStyleProfile(
            id = "molly_tuttle",
            name = "Molly Tuttle",
            bandOrEra = "Bluegrass · Acoustic flatpicking",
            summary = "A modern flatpicker whose precise acoustic attack and fluent string crossing connect bluegrass melody, crosspicked accompaniment, and contemporary songwriting.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Major and major pentatonic open-position scale runs",
                "Mixolydian and chromatic passing notes around chord tones",
            ),
            signatureChords = listOf(
                "Open G/C/D-family triads with bass-note walk-ups",
                "Arpeggiated major and minor triads across adjacent strings",
            ),
            techniques = listOf(
                "Alternating down/up flatpicking with economical string crossing",
                "Crosspick a three-string arpeggio while maintaining an even four-beat pulse",
                "Clawhammer-influenced strumming and clean separation of bass and strum",
            ),
            toneAndGear = "Steel-string acoustic and a comfortable flatpick; choose consistent pick depth and attack before pursuing speed.",
            practiceTip = "Hold a G triad, choose three adjacent strings and repeat a crosspicking exercise for eight eighth notes. Alternate down/up strokes; count continuously even as the three-note pattern moves against the four-beat measure.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.G_MAJOR, chordQuality = ChordQuality.MAJOR),
        ),
        // NEA first-person interview with Pat Metheny on Montgomery's influence:
        // https://www.arts.gov/stories/podcast/pat-metheny
        GuitaristStyleProfile(
            id = "wes_montgomery",
            name = "Wes Montgomery",
            bandOrEra = "Jazz · Hard bop · Octave melody",
            summary = "Warm thumb-plucked melody, smoothly swinging single-note lines and octave doubling that expands a tune into fuller chordal textures.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Dorian over minor sevenths and Mixolydian over dominants",
                "Major scale, arpeggios and chromatic bebop approaches",
            ),
            signatureChords = listOf(
                "Octave dyads with the intervening string muted",
                "Compact minor 7th, major 7th and dominant 7th voicings",
            ),
            techniques = listOf(
                "Thumb-plucked downstrokes produce a rounded, gentle transient",
                "Play melody in octaves, muting unused strings with the fretting hand",
                "Swing eighths and target the next chord's third or seventh",
            ),
            toneAndGear = "Clean neck-pickup jazz guitar or a softened electric tone; practice thumb articulation before increasing amplifier volume.",
            practiceTip = "Choose a few notes from A Dorian. Play them first as single notes, then as octave pairs (for example, string 5 fret 3 and string 3 fret 5). Swing gently and check the two sounded pitches are an octave apart.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.A_MAJOR, ScaleType.DORIAN, positionIndex = 1),
        ),
        GuitaristStyleProfile(
            id = "django_reinhardt",
            name = "Django Reinhardt",
            bandOrEra = "Jazz manouche · Swing",
            summary = "A highly articulate swing approach built around arpeggio shapes, confident melodic leaps and chromatic decoration of changing harmony.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Major, harmonic minor and chromatic approach notes",
                "Chord-tone arpeggios rather than one scale over an entire progression",
            ),
            signatureChords = listOf(
                "Major/minor triads and sixth-chord colors",
                "Dominant seventh and diminished arpeggios at cadences",
            ),
            techniques = listOf(
                "Rest-stroke plectrum attack: start string changes with a controlled downstroke",
                "Compact arpeggio shapes and purposeful position shifts",
                "Four-to-the-bar la pompe accompaniment with crisp release and a stable swing pulse",
            ),
            toneAndGear = "Selmer-style acoustic jazz guitar is characteristic; any acoustic or clean electric guitar can teach the decisive attack and short chord release.",
            practiceTip = "Play a G major arpeggio slowly, then add a chromatic approach to any chord tone. Keep the extra note short and resolve it clearly; alternate with four crisp rhythm-chord strokes.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.G_MAJOR, chordQuality = ChordQuality.MAJOR),
        ),
        // Concord artist biography: https://concord.com/artist/joe-pass/
        GuitaristStyleProfile(
            id = "joe_pass",
            name = "Joe Pass",
            bandOrEra = "Jazz · Solo chord melody",
            summary = "Integrates melody, bass and changing chord voicings so the guitar can function as a self-contained jazz trio, without sacrificing clear improvised phrasing.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Dorian, Mixolydian and major over their corresponding chord functions",
                "Chromatic approaches to thirds and sevenths rather than indiscriminate scale runs",
            ),
            signatureChords = listOf(
                "Minor 7th, dominant 7th and major 7th ii–V–I harmony",
                "Rootless shell voicings, inversions and compact upper-string voice-leading",
            ),
            techniques = listOf(
                "Thumb-played walking bass with finger-plucked chord accents",
                "Keep the upper melody clear while changing lower chord notes",
                "Alternate single-note picked lines with harmonized fingerstyle phrases",
            ),
            toneAndGear = "Clean archtop or clean neck pickup; let the separation of bass, harmony and melody be audible.",
            practiceTip = "Load Dm7, then explore G7 and Cmaj7. Move between voicings with minimal motion. Add a slow bass note before each change, and create a new single-note response using only the next chord's tones.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.D_MAJOR, chordQuality = ChordQuality.MINOR_7),
        ),
        // Los Angeles Philharmonic artist biography: https://www.laphil.com/es/people/joao-gilberto
        GuitaristStyleProfile(
            id = "joao_gilberto",
            name = "João Gilberto",
            bandOrEra = "Brazilian · Bossa nova",
            summary = "Condenses samba's rhythmic interplay into understated nylon-string accompaniment, contrasting a dependable bass pulse with soft syncopated chord attacks.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Major and Dorian colors for melodic accompaniment",
                "Chromatic voice-leading between jazz-influenced chords",
            ),
            signatureChords = listOf(
                "Major 7th, minor 7th and dominant 7th voicings",
                "Small inversions and close upper voices that change smoothly",
            ),
            techniques = listOf(
                "P maintains a measured bass pulse while I–M–A pluck upper notes together",
                "Place chord accents between bass beats and preserve the bass timing",
                "Use a soft touch and compact chord changes; do not over-strum",
            ),
            toneAndGear = "Nylon-string guitar with a warm, quiet sound and minimal processing; practice at conversational volume.",
            practiceTip = "Hold Cmaj7. Play a thumb bass note on beats 1 and 3 of a slow 4/4 bar. Experiment with two quiet chord plucks on other subdivisions, then change to Dm7 without disrupting the bass pulse.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.C_MAJOR, chordQuality = ChordQuality.MAJOR_7),
        ),
        // B.B. King Museum biography:
        // https://bbkingmuseum.org/wp-content/uploads/2020/10/BBK-Biography-Website.pdf
        GuitaristStyleProfile(
            id = "bb_king",
            name = "B.B. King",
            bandOrEra = "Blues · Electric lead guitar",
            summary = "Economical, singer-like electric guitar phrasing. Precisely judged bends, expressive vibrato and deliberately placed silence make individual notes speak.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Minor and major pentatonic over blues harmony",
                "Blues scale with bends into nearby major-chord tones",
            ),
            signatureChords = listOf(
                "Dominant seventh chords of a blues progression",
                "Short single-note responses to accompaniment rather than constant chord strumming",
            ),
            techniques = listOf(
                "Prehear a bend target and check it against the unbent pitch",
                "Use controlled fretting-hand vibrato after the note has reached its pitch",
                "Play short questions and answers, leaving genuine silence between them",
            ),
            toneAndGear = "Clean to mildly overdriven electric tone; a semi-hollow guitar evokes the warm Lucille sound, but pitch and phrasing matter more than the instrument.",
            practiceTip = "At 60 BPM choose only three A minor pentatonic pitches. Play a two-beat question and leave two beats of silence; answer with a newly invented rhythm. Check a whole-tone bend against the fret two semitones higher.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.A_MAJOR, ScaleType.MINOR_PENTATONIC, positionIndex = 1),
        ),
        // Rock & Roll Hall of Fame: https://rockhall.com/inductees/bonnie-raitt/
        GuitaristStyleProfile(
            id = "bonnie_raitt",
            name = "Bonnie Raitt",
            bandOrEra = "Blues · Soul · Slide guitar",
            summary = "A lyrical slide voice that moves between blues, soul and roots music, combining accurately pitched glides with space, dynamics and song-sensitive responses.",
            preferredTuning = GuitarTuning.OPEN_G,
            signatureScales = listOf(
                "Major pentatonic and blues vocabulary",
                "Chord tones approached by measured slides rather than fretted bends",
            ),
            signatureChords = listOf(
                "Open-tuning major chord tones at a single slide position",
                "Single-string responses and two-string harmony",
            ),
            techniques = listOf(
                "Place a slide over the fret wire, not in the middle of the fret",
                "Damp behind the slide and silence unplayed strings with picking-hand fingers",
                "Use controlled glissando and vocal-like vibrato without overshooting the target",
            ),
            toneAndGear = "A slide and a clean, lightly driven electric guitar; this preset uses open G, a convenient lower-pitched relative of open A, as a practice setup.",
            practiceTip = "Tune to the displayed open G pitches. On one string, slide gently toward the 5th, 7th and 12th fret one at a time; stop accurately at each target and let unrelated strings remain silent. Retune before using normal fretted lessons.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.G_MAJOR, ScaleType.MAJOR_PENTATONIC, positionIndex = 0),
        ),
        // Rock & Roll Hall of Fame: https://rockhall.com/inductees/john-lee-hooker/
        GuitaristStyleProfile(
            id = "john_lee_hooker",
            name = "John Lee Hooker",
            bandOrEra = "Electric blues · Boogie",
            summary = "Blues built from a deep, repeated drone and insistent pulse, where small rhythmic changes and call-and-response matter more than elaborate chord changes.",
            preferredTuning = GuitarTuning.OPEN_G,
            signatureScales = listOf(
                "Blues and minor pentatonic",
                "Major chord tones against a repeated tonic bass",
            ),
            signatureChords = listOf(
                "Open G drone with sparse neighboring dyads",
                "Tonic power chord and occasional dominant-seventh color",
            ),
            techniques = listOf(
                "Thumb-led repeated low string pulse",
                "Let a pedal note continue beneath short treble responses",
                "Change accent placement and note length without disturbing the underlying beat",
            ),
            toneAndGear = "Warm electric blues tone with modest distortion; a simple clean acoustic approximation works too.",
            practiceTip = "In open G, sound the open fifth string on each beat for one measure. Keep that pulse while adding brief responses from the loaded blues scale on a higher string. Invent different rhythms each pass.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.G_MAJOR, ScaleType.BLUES, positionIndex = 0),
        ),
        // Smithsonian feature: https://www.smithsonianmag.com/smithsonian-institution/why-womens-music-embraces-the-voices-of-past-generations-180980298/
        GuitaristStyleProfile(
            id = "sister_rosetta_tharpe",
            name = "Sister Rosetta Tharpe",
            bandOrEra = "Gospel · Early electric rock and blues",
            summary = "Brings gospel melody and jubilation to a sharply articulated electric swing, with energetic vocal responses and confident blues-inflected single-note playing.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Major pentatonic combined with blues inflections",
                "Mixolydian over dominant chords",
            ),
            signatureChords = listOf(
                "Major triads and short dominant seventh punches",
                "Harmonized thirds, sixths and blues double-stops",
            ),
            techniques = listOf(
                "Use a resilient swung groove with strong accents and clipped chord releases",
                "Answer a sung or hummed phrase with an improvised guitar response",
                "Combine slides, double-stops, and small bends with clear articulation",
            ),
            toneAndGear = "Electric guitar with a lively, slightly driven sound; prioritize rhythmic clarity rather than added saturation.",
            practiceTip = "Use E major pentatonic. Hum a short phrase of your own, then answer on the guitar with different pitches from the same scale. Alternate the responses with crisp E7 chord attacks on the beat.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.E_MAJOR, ScaleType.MAJOR_PENTATONIC, positionIndex = 0),
        ),
        // First-person interview published by Guitar Player:
        // https://www.guitarplayer.com/players/i-was-doing-things-with-my-fingers-that-i-couldnt-do-with-a-pick-mark-knopfler-on-his-world-famous-picking-technique
        GuitaristStyleProfile(
            id = "mark_knopfler",
            name = "Mark Knopfler",
            bandOrEra = "Roots rock · Dire Straits",
            summary = "A highly dynamic electric fingerstyle voice blending country, blues and folk with concise fills, snappy attacks and rounded melodic passages.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Major and minor pentatonic with blues inflections",
                "Natural minor notes used to connect chord tones",
            ),
            signatureChords = listOf(
                "Upper-string triads that keep bass space open",
                "Minor and dominant seventh shapes supporting chord-tone fills",
            ),
            techniques = listOf(
                "P, I and M plucks instead of the flatpick for distinct articulation",
                "Thumb/finger alternation followed by simultaneous two-note pinches",
                "Left-hand muting and selective release to contrast staccato and sustained notes",
            ),
            toneAndGear = "Clean or lightly compressed electric guitar, with a bright single-coil tone as an optional starting point.",
            practiceTip = "Pick any three notes in D minor pentatonic with P, I and M. Alternate soft and accented attacks, then add a two-string pinch from a nearby Dm chord. Keep the pattern original and avoid unnecessary anchoring tension.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.D_MAJOR, ScaleType.MINOR_PENTATONIC, positionIndex = 0),
        ),
        // Rock & Roll Hall of Fame: https://rockhall.com/inductees/van-halen/
        GuitaristStyleProfile(
            id = "eddie_van_halen",
            name = "Eddie Van Halen",
            bandOrEra = "Hard rock · Lead technique",
            summary = "A rhythmically playful hard-rock vocabulary in which fluid legato, two-hand tapping, harmonics and expressive pitch movement work with sharply defined chord attacks.",
            preferredTuning = GuitarTuning.HALF_STEP_DOWN,
            signatureScales = listOf(
                "Minor pentatonic, blues and major pentatonic contrasts",
                "Natural minor and movable triad arpeggios",
            ),
            signatureChords = listOf(
                "Power chords, suspended shapes and ringing open-string triads",
                "Displaced triad tones used for tapping and legato studies",
            ),
            techniques = listOf(
                "Hammer-ons and pull-offs with matched loudness",
                "A tapping-hand finger adds a distant chord tone; mute all other strings",
                "Natural harmonics and controlled vibrato arm, where available",
            ),
            toneAndGear = "A moderately driven humbucking electric tone and optional tremolo bridge; distortion should not mask unwanted string noise.",
            practiceTip = "In the loaded half-step-down tuning, choose three chord tones on one string from the displayed scale. Pick the lowest, hammer the middle and gently tap the highest; release cleanly. Change the pitches and rhythm yourself.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.EB_MAJOR, ScaleType.NATURAL_MINOR, positionIndex = 0),
        ),
        // Artist biography: https://www.iommi.com/biography/ and equipment overview:
        // https://www.iommi.com/tonys-equipment/
        GuitaristStyleProfile(
            id = "tony_iommi",
            name = "Tony Iommi",
            bandOrEra = "Heavy metal · Black Sabbath",
            summary = "Heavy, suspenseful guitar writing that draws on blues and darker intervals, using contrasting open and stopped sounds, detuning and dramatic rhythmic space.",
            preferredTuning = GuitarTuning.HALF_STEP_DOWN,
            signatureScales = listOf(
                "Minor pentatonic and blues (especially flat fifth tension)",
                "Natural minor and chromatic approaches",
            ),
            signatureChords = listOf(
                "Low-register root-fifth power chords",
                "Tritone dyads contrasting with perfect fifths",
            ),
            techniques = listOf(
                "Let heavy chord attacks ring, then damp sharply",
                "Use slides and restrained bends for contrast between consonance and dissonance",
                "Vary spacing and accent placement instead of repeating a recorded riff",
            ),
            toneAndGear = "A low-to-moderate gain electric setup with clear bass and attack. Half-step down is an accessible app preset; Iommi also used lower tunings not represented here.",
            practiceTip = "Load Eb blues and select any three fretted notes near the low root. Alternate a long ringing note, a rest, and two short muted notes. Then transpose your own pattern, retaining the rhythmic contrast.",
            preset = LessonPreset(WorkbenchMode.SCALES, KeySignature.EB_MAJOR, ScaleType.BLUES, positionIndex = 0),
        ),
        // First-person artist interview on gear: https://www.metallica.com/so-what/2023-04-10-james-hetfield-the-72-seasons-interview.html
        GuitaristStyleProfile(
            id = "james_hetfield",
            name = "James Hetfield",
            bandOrEra = "Thrash metal · Metallica rhythm guitar",
            summary = "Precision-oriented heavy rhythm guitar where tight right-hand damping, forceful attack and subdivided accents lock the guitar to the drums.",
            preferredTuning = GuitarTuning.STANDARD,
            signatureScales = listOf(
                "Natural minor and chromatic connecting notes",
                "Phrygian color for low-register tension",
            ),
            signatureChords = listOf(
                "Two- and three-string root-fifth power chords",
                "Neighboring chromatic power-chord movement",
            ),
            techniques = listOf(
                "Controlled repeated downstrokes; alternate picking where speed requires it",
                "Palm mute near the bridge with consistent pressure",
                "Release the mute for accented chords and return to quiet muted notes precisely",
            ),
            toneAndGear = "Bridge humbucker, focused overdrive and modest bass; use low gain while learning to hear timing and unwanted noise.",
            practiceTip = "At a comfortable 65 BPM, play eighth-note downstrokes on a low E5 chord. Choose a different accent in each bar, release the palm mute for that accent, and stop if your wrist tightens. Increase tempo gradually.",
            preset = LessonPreset(WorkbenchMode.CHORDS, KeySignature.E_MAJOR, chordQuality = ChordQuality.POWER_5),
        ),
    )

    /** Case- and accent-insensitive search across the educational catalogue. */
    fun filterProfiles(query: String): List<GuitaristStyleProfile> {
        val terms = normalize(query).trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (terms.isEmpty()) return allProfiles
        return allProfiles.filter { profile ->
            val searchable = normalize(
                (listOf(profile.name, profile.id, profile.bandOrEra, profile.summary,
                    profile.preferredTuning.displayName, profile.practiceTip, profile.toneAndGear) +
                    profile.signatureScales + profile.signatureChords + profile.techniques)
                    .joinToString(" ")
            )
            terms.all { it in searchable }
        }
    }

    private fun normalize(value: String) =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase(Locale.ROOT)
}
