package com.muffledcry.guitartrainer.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import com.muffledcry.guitartrainer.domain.RhythmSubdivision
import com.muffledcry.guitartrainer.domain.RhythmTrainer
import com.muffledcry.guitartrainer.domain.TimeSignature
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerUiState
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel

@Composable
fun RhythmDrillPanel(state: GuitarTrainerUiState, viewModel: GuitarTrainerViewModel) {
    val activeBeat = RhythmTrainer.currentBeatNumber(
        state.rhythmCurrentStep,
        state.rhythmTimeSignature,
        state.rhythmSubdivision,
    )
    val onBeatAccuracy = if (state.rhythmTapCount > 0) {
        (state.rhythmOnBeatCount * 100) / state.rhythmTapCount
    } else 0

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KpiCard(title = "Tempo", value = "${state.rhythmBpm} BPM", modifier = Modifier.weight(1f))
        KpiCard(title = "On-Beat", value = if (state.rhythmTapCount > 0) "$onBeatAccuracy%" else "—", modifier = Modifier.weight(1f))
        KpiCard(title = "Measures", value = state.rhythmMeasuresCompleted.toString(), modifier = Modifier.weight(1f))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Rhythm & Metronome Drill", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Lock in your internal pulse using acoustic click tones. Use Tap Tempo to set BPM or Tap on Beat while running to check timing.",
                style = MaterialTheme.typography.bodyMedium,
            )

            // Beat pulse indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (beat in 1..state.rhythmTimeSignature.beatsPerMeasure) {
                    val isCurrent = state.isPlayingRhythm && beat == activeBeat
                    val isDownbeat = beat == 1 && state.rhythmAccentDownbeat
                    val bgColor = when {
                        isCurrent && isDownbeat -> MaterialTheme.colorScheme.primary
                        isCurrent -> MaterialTheme.colorScheme.tertiary
                        isDownbeat -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                    val contentColor = when {
                        isCurrent && isDownbeat -> MaterialTheme.colorScheme.onPrimary
                        isCurrent -> MaterialTheme.colorScheme.onTertiary
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    Surface(
                        modifier = Modifier.size(if (isCurrent) 48.dp else 40.dp),
                        shape = CircleShape,
                        color = bgColor,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = beat.toString(),
                                color = contentColor,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }

            // Tempo controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { viewModel.selectRhythmBpm(state.rhythmBpm - 5) },
                    modifier = Modifier.defaultMinSize(minWidth = 52.dp, minHeight = 48.dp),
                ) { Text("−5") }
                Slider(
                    value = state.rhythmBpm.toFloat(),
                    onValueChange = { viewModel.selectRhythmBpm(it.toInt()) },
                    valueRange = RhythmTrainer.MIN_BPM.toFloat()..RhythmTrainer.MAX_BPM.toFloat(),
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = { viewModel.selectRhythmBpm(state.rhythmBpm + 5) },
                    modifier = Modifier.defaultMinSize(minWidth = 52.dp, minHeight = 48.dp),
                ) { Text("+5") }
            }

            // Time signature selector
            Text("Time Signature", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TimeSignature.entries.forEach { sig ->
                    FilterChip(
                        selected = state.rhythmTimeSignature == sig,
                        onClick = { viewModel.selectRhythmTimeSignature(sig) },
                        label = { Text(sig.label, maxLines = 1, softWrap = false) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .pointerHoverIcon(PointerIcon.Hand),
                    )
                }
            }

            // Subdivision selector + downbeat accent
            Text("Subdivision", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RhythmSubdivision.entries.forEach { sub ->
                    FilterChip(
                        selected = state.rhythmSubdivision == sub,
                        onClick = { viewModel.selectRhythmSubdivision(sub) },
                        label = { Text(sub.label, maxLines = 1, softWrap = false) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .pointerHoverIcon(PointerIcon.Hand),
                    )
                }
                FilterChip(
                    selected = state.rhythmAccentDownbeat,
                    onClick = { viewModel.toggleRhythmAccentDownbeat() },
                    label = { Text("Accent beat 1", maxLines = 1, softWrap = false) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
                )
            }

            // Primary controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { viewModel.toggleRhythmPlayback() },
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(if (state.isPlayingRhythm) "Stop Metronome" else "Start Metronome")
                }
                OutlinedButton(
                    onClick = { viewModel.tapRhythmTempo() },
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                ) {
                    Text("Tap Tempo")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { viewModel.tapRhythmBeat() },
                    enabled = state.isPlayingRhythm,
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                ) {
                    Text("Tap on Beat")
                }
                OutlinedButton(
                    onClick = { viewModel.resetRhythmDrill() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text("Reset")
                }
            }

            state.rhythmTapFeedback?.let { feedback ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = if (feedback.startsWith("On beat")) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                ) {
                    Text(
                        text = feedback,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}
