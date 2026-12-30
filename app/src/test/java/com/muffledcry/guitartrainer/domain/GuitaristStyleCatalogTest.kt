package com.muffledcry.guitartrainer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuitaristStyleCatalogTest {
    @Test
    fun preservesLegacyIdsAndAddsBroadStudyCoverage() {
        val profiles = GuitaristStyleCatalog.allProfiles
        val ids = profiles.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.containsAll(listOf(
            "jonny_greenwood", "khn_de_poitrine", "the_edge", "ani_difranco",
            "jimi_hendrix", "nile_rodgers", "robert_fripp", "joni_mitchell",
        )))
        assertTrue(ids.containsAll(listOf(
            "andres_segovia", "paco_de_lucia", "chet_atkins", "tommy_emmanuel",
            "elizabeth_cotten", "molly_tuttle", "wes_montgomery", "django_reinhardt",
            "joe_pass", "joao_gilberto", "bb_king", "bonnie_raitt", "john_lee_hooker",
            "sister_rosetta_tharpe", "mark_knopfler", "eddie_van_halen", "tony_iommi",
            "james_hetfield",
        )))
        assertEquals(26, ids.size)
        profiles.forEach { profile ->
            assertFalse(profile.summary.isBlank())
            assertFalse(profile.practiceTip.isBlank())
            assertTrue(profile.signatureScales.isNotEmpty())
            assertTrue(profile.signatureChords.isNotEmpty())
            assertTrue(profile.techniques.size >= 3)
        }
    }

    @Test
    fun searchIsAccentAndCaseInsensitiveAndMatchesAllWords() {
        assertEquals(
            listOf("paco_de_lucia"),
            GuitaristStyleCatalog.filterProfiles("  PACO   lucia ").map { it.id },
        )
        assertEquals(
            listOf("joao_gilberto"),
            GuitaristStyleCatalog.filterProfiles("Joao gilberto").map { it.id },
        )
        assertTrue(GuitaristStyleCatalog.filterProfiles("jazz octave").any { it.id == "wes_montgomery" })
        assertTrue(GuitaristStyleCatalog.filterProfiles("slide blues").any { it.id == "bonnie_raitt" })
        assertTrue(GuitaristStyleCatalog.filterProfiles("needle_not_in_catalog").isEmpty())
        assertEquals(GuitaristStyleCatalog.allProfiles, GuitaristStyleCatalog.filterProfiles("  "))
    }

    @Test
    fun everyPresetResolvesToPlayablePitchCorrectNotesInItsOwnTuning() {
        for (profile in GuitaristStyleCatalog.allProfiles) {
            val p = profile.preset
            val root = p.keySignature.rootPitchClass
            when (p.mode) {
                WorkbenchMode.CHORDS -> {
                    val voicings = ChordCatalog.generateVoicings(root, p.chordQuality, profile.preferredTuning)
                    assertTrue("No voicing for ${profile.name}", voicings.isNotEmpty())
                    val expected = p.chordQuality.intervals.map { (root + it) % 12 }.toSet()
                    voicings.forEach { voicing ->
                        val notes = voicing.soundedNotes(profile.preferredTuning)
                        assertEquals(profile.name, expected, notes.map { it.pitchClass }.toSet())
                        assertTrue(notes.all { profile.preferredTuning.midiAt(it.stringIndex, it.fret) == it.midi })
                    }
                }
                WorkbenchMode.SCALES -> {
                    val positions = ScaleCatalog.generatePositions(root, p.scaleType, profile.preferredTuning)
                    val selected = positions.getOrNull(p.positionIndex)
                    assertTrue("No selected position for ${profile.name}", selected != null && selected.notes.isNotEmpty())
                    val expected = p.scaleType.intervals.map { (root + it) % 12 }.toSet()
                    selected!!.notes.forEach { note ->
                        assertTrue("${profile.name}: ${note.midi}", note.pitchClass in expected)
                        assertEquals(profile.preferredTuning.midiAt(note.stringIndex, note.fret), note.midi)
                    }
                }
                else -> throw AssertionError("Unexpected style preset mode for ${profile.name}")
            }
        }
    }
}
