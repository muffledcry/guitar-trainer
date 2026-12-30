package com.muffledcry.guitartrainer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.muffledcry.guitartrainer.domain.FretNote
import com.muffledcry.guitartrainer.domain.FretPosition
import com.muffledcry.guitartrainer.domain.GuitarTuning
import com.muffledcry.guitartrainer.domain.KeySignature
import com.muffledcry.guitartrainer.domain.MasteryConfig
import com.muffledcry.guitartrainer.domain.MasteryMode
import com.muffledcry.guitartrainer.domain.MasteryOutcome
import com.muffledcry.guitartrainer.domain.NoteSpelling
import com.muffledcry.guitartrainer.domain.StaffMapper
import com.muffledcry.guitartrainer.ui.components.InteractiveFretboard
import com.muffledcry.guitartrainer.ui.components.MusicalStaffView
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerUiState
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel
import com.muffledcry.guitartrainer.viewmodel.NoteLabelMode

@Composable
private fun <T> MasteryChoice(
    title: String, value: T, choices: List<T>, label: (T) -> String,
    onSelect: (T) -> Unit, modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(
            onClick = { open = true },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
        ) { Text("$title: ${label(value)}") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            choices.forEach { choice ->
                DropdownMenuItem(
                    text = { Text(label(choice)) },
                    onClick = { open = false; onSelect(choice) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
            }
        }
    }
}

private fun positionLabel(pos: FretPosition): String = "String ${6 - pos.stringIndex}, fret ${pos.fret}"

@Composable
fun FretboardMasteryPanel(state: GuitarTrainerUiState, viewModel: GuitarTrainerViewModel) {
    val round = state.masteryRound ?: return
    val config = round.config
    var setupOpen by rememberSaveable { mutableStateOf(false) }
    var modeName by rememberSaveable { mutableStateOf(config.mode.name) }
    var tuningName by rememberSaveable { mutableStateOf(config.tuning.name) }
    var keyName by rememberSaveable { mutableStateOf(config.keySignature.name) }
    var firstFret by rememberSaveable { mutableStateOf(config.firstFret) }
    var lastFret by rememberSaveable { mutableStateOf(config.lastFret) }
    var mask by rememberSaveable { mutableStateOf(config.stringMask) }
    var naturals by rememberSaveable { mutableStateOf(config.naturalsOnly) }
    var adaptive by rememberSaveable { mutableStateOf(config.adaptive) }
    var count by rememberSaveable { mutableStateOf(config.questionCount) }
    var setupError by rememberSaveable { mutableStateOf<String?>(null) }
    val mode = MasteryMode.valueOf(modeName)
    val tuning = GuitarTuning.valueOf(tuningName)
    val key = KeySignature.valueOf(keyName)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Fretboard Mastery", style = MaterialTheme.typography.headlineSmall)
            Text("Practice individual sounding pitches at your own pace. Every matching location in the chosen range is valid.",
                style = MaterialTheme.typography.bodyMedium)
            Text("${config.mode.label} · ${config.tuning.displayName} · key ${config.keySignature.displayName} · frets ${config.firstFret}–${config.lastFret}")
            val dueCount = state.masteryDueCount
            Text(
                if (dueCount > 0) "$dueCount due for review in this scope" else "All caught up in this scope",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            OutlinedButton(onClick = { setupOpen = !setupOpen }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(if (setupOpen) "Hide practice setup" else "Practice setup")
            }
            if (setupOpen) {
                Text("New settings apply only when you start a fresh round. Completed rounds remain in practice history.")
                MasteryChoice("Mode", mode, MasteryMode.entries, { it.label }, { modeName = it.name })
                MasteryChoice("Tuning", tuning, GuitarTuning.entries, { it.displayName }, { tuningName = it.name })
                MasteryChoice("Key", key, KeySignature.entries, { it.displayName }, { keyName = it.name })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MasteryChoice("From fret", firstFret, (0..lastFret).toList(), { it.toString() }, { firstFret = it }, Modifier.weight(1f))
                    MasteryChoice("To fret", lastFret, (firstFret..15).toList(), { it.toString() }, { lastFret = it }, Modifier.weight(1f))
                }
                Text("Strings (1 = highest)")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((5 downTo 0).toList()) { index ->
                        val bit = 1 shl index
                        FilterChip(
                            selected = (mask and bit) != 0,
                            onClick = { mask = mask xor bit },
                            label = { Text((6 - index).toString()) },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = naturals, onClick = { naturals = !naturals },
                        label = { Text("Naturals only") }, modifier = Modifier.minimumInteractiveComponentSize())
                    FilterChip(selected = adaptive, onClick = { adaptive = !adaptive },
                        label = { Text("Adaptive review") }, modifier = Modifier.minimumInteractiveComponentSize())
                }
                MasteryChoice("Questions", count, listOf(5, 10, 20, 30, 50), { it.toString() }, { count = it })
                Button(onClick = {
                    try {
                        val next = MasteryConfig(tuning, key, mode, firstFret, lastFret, mask, naturals, count, adaptive)
                        if (viewModel.startMastery(next)) {
                            setupError = null
                            setupOpen = false
                        }
                    } catch (error: IllegalArgumentException) {
                        setupError = error.message
                    }
                }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Start new round") }
                setupError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            Text("Correct ${round.correct}/${round.answered} · accuracy ${round.accuracy}% · streak ${round.streak} · revealed ${round.revealed}")
            LinearProgressIndicator(
                progress = { round.answered.toFloat() / config.questionCount },
                modifier = Modifier.fillMaxWidth(),
            )
            Text("${round.answered} of ${config.questionCount} questions answered",
                style = MaterialTheme.typography.labelMedium)
        }
    }

    val q = round.question
    val feedback = round.feedback
    if (q == null) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Round complete", style = MaterialTheme.typography.headlineSmall)
                Text("${round.correct}/${round.answered} correct · ${round.accuracy}% · best streak ${round.bestStreak}")
                Text("Completed rounds are recorded in local practice history.")
                Button(onClick = { viewModel.startMastery(config) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Text("Practice this scope again")
                }
            }
        }
    } else {
        val pitchLabel = NoteSpelling.spellPitchClassWithOctave(q.midi, config.keySignature)
        val enabled = feedback == null
        Text(
            when (config.mode) {
                MasteryMode.STAFF_TO_FRET -> "Read the written note. Find its sounding pitch on the fretboard."
                MasteryMode.NAME_TO_FRET -> "Find sounding $pitchLabel on the fretboard."
                MasteryMode.FRET_TO_NAME -> "Name the sounding pitch at ${positionLabel(q.position!!)}."
                MasteryMode.STAFF_TO_NAME -> "Name the sounding pitch (including octave)."
            },
            style = MaterialTheme.typography.titleMedium,
        )
        if (config.mode.usesStaff || feedback != null) {
            Text("Guitar notation sounds one octave below the written staff note.", style = MaterialTheme.typography.bodySmall)
            MusicalStaffView(
                keySignature = config.keySignature,
                staffNotes = listOf(StaffMapper.mapMidiToStaff(q.midi, config.keySignature)),
                isStackedChord = false,
                selectedMidi = null,
                onNoteTapped = {},
                showNoteLabels = feedback != null,
                interactive = false,
            )
        }
        if (config.mode.expectsPosition || q.position != null || feedback != null) {
            val positions = if (feedback != null) config.locations(q.midi) else listOfNotNull(q.position)
            val notes = positions.map { pos ->
                FretNote(pos.stringIndex, pos.fret, q.midi, q.midi % 12,
                    if (feedback == null) "?" else NoteSpelling.spellPitchClass(q.midi, config.keySignature), isRoot = true)
            }
            InteractiveFretboard(
                tuning = config.tuning, notes = notes, activeFretWindow = config.firstFret..config.lastFret,
                selectedMidi = null, noteLabelMode = NoteLabelMode.NOTE_NAME,
                onFretTapped = { string, fret -> viewModel.answerMasteryPosition(FretPosition(string, fret)) },
                fretCount = maxOf(1, config.lastFret), interactive = enabled && config.mode.expectsPosition,
            )
        }
        if (enabled && config.mode.expectsPosition) {
            val strings = config.tuning.openStringMidi.indices.filter { (config.stringMask and (1 shl it)) != 0 }.reversed()
            var string by remember(config, q, round.answered) { mutableStateOf(strings.first()) }
            var fret by remember(config, q, round.answered) { mutableStateOf(config.firstFret) }
            Text("Or choose string and fret using these keyboard-friendly controls.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MasteryChoice("String", string, strings, { (6 - it).toString() }, { string = it }, Modifier.weight(1f))
                MasteryChoice("Fret", fret, (config.firstFret..config.lastFret).toList(), { it.toString() }, { fret = it }, Modifier.weight(1f))
            }
            Button(onClick = { viewModel.answerMasteryPosition(FretPosition(string, fret)) },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Check position") }
        } else if (enabled) {
            q.options.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { midi ->
                        OutlinedButton(onClick = { viewModel.answerMasteryPitch(midi) },
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp)) {
                            Text(NoteSpelling.spellPitchClassWithOctave(midi, config.keySignature))
                        }
                    }
                }
            }
        }
        if (feedback != null) {
            val success = feedback.outcome == MasteryOutcome.CORRECT
            Surface(
                Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
                color = if (success) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(when (feedback.outcome) {
                        MasteryOutcome.CORRECT -> "Correct: $pitchLabel"
                        MasteryOutcome.INCORRECT -> "Not quite. The sounding pitch is $pitchLabel."
                        MasteryOutcome.REVEALED -> "Revealed: $pitchLabel"
                    }, style = MaterialTheme.typography.titleMedium)
                    feedback.chosenPosition?.let {
                        val heard = config.midiAt(it)?.let { midi -> NoteSpelling.spellPitchClassWithOctave(midi, config.keySignature) }
                        Text("Your position: ${positionLabel(it)} ($heard)")
                    }
                    if (!config.mode.expectsPosition) feedback.chosenMidi?.let {
                        Text("Your answer: ${NoteSpelling.spellPitchClassWithOctave(it, config.keySignature)}")
                    }
                    Text("Matching positions: ${config.locations(q.midi).joinToString("; ", transform = ::positionLabel)}")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = viewModel::advanceMastery, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Text(if (round.complete) "Finish round" else "Next question")
                }
                OutlinedButton(onClick = viewModel::hearMasteryAnswer, enabled = state.audioEnabled,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Hear pitch") }
            }
        } else {
            OutlinedButton(onClick = viewModel::revealMastery, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text("Reveal / skip")
            }
        }
    }
    if (round.weakNotes.isNotEmpty()) {
        Text("Review these pitches", style = MaterialTheme.typography.titleMedium)
        Text(round.weakNotes.take(6).joinToString(" · ") { (midi, review) ->
            "${NoteSpelling.spellPitchClassWithOctave(midi, config.keySignature)} ${review.correct}/${review.attempts}"
        })
        Text("Adaptive review favors missed and unfamiliar pitches within this round.", style = MaterialTheme.typography.bodySmall)
    }
}
