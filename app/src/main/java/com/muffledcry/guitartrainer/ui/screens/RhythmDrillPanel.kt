package com.muffledcry.guitartrainer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muffledcry.guitartrainer.domain.RhythmSubdivision
import com.muffledcry.guitartrainer.domain.RhythmTrainer
import com.muffledcry.guitartrainer.domain.SevenEightGrouping
import com.muffledcry.guitartrainer.domain.TempoUnit
import com.muffledcry.guitartrainer.domain.TimeSignature
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerUiState
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RhythmDrillPanel(state: GuitarTrainerUiState, viewModel: GuitarTrainerViewModel) {
    val activeUnit = RhythmTrainer.currentUnitNumber(
        state.rhythmCurrentStep,
        state.rhythmTimeSignature,
        state.rhythmSubdivision,
    )
    val groupAccents = RhythmTrainer.groupAccentUnits(
        state.rhythmTimeSignature,
        state.rhythmSevenEightGrouping,
    )
    val groupingLabel = state.rhythmTimeSignature
        .groupingFor(state.rhythmSevenEightGrouping)
        .joinToString("+")
    val measureMs = RhythmTrainer.measureDurationMs(
        state.rhythmBpm,
        state.rhythmTimeSignature,
        state.rhythmTempoUnit,
    )
    val onPulseAccuracy = if (state.rhythmTapCount > 0) {
        (state.rhythmOnBeatCount * 100) / state.rhythmTapCount
    } else 0

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KpiCard(
            title = "Tempo (${state.rhythmTempoUnit.symbol})",
            value = "${state.rhythmBpm} BPM",
            modifier = Modifier.weight(1f),
        )
        KpiCard(
            title = "On Pulse",
            value = if (state.rhythmTapCount > 0) "$onPulseAccuracy%" else "—",
            modifier = Modifier.weight(1f),
        )
        KpiCard(
            title = "Measures",
            value = state.rhythmMeasuresCompleted.toString(),
            modifier = Modifier.weight(1f),
        )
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
                "Written meter ${state.rhythmTimeSignature.label} (grouping $groupingLabel, ${state.rhythmTimeSignature.unitName}-note units, ${measureMs} ms/measure). " +
                    "Tap scoring measures timing relative to the scheduled pulse, not calibrated hardware audio latency.",
                style = MaterialTheme.typography.bodyMedium,
            )

            // Responsive beat/unit pulse indicators — wraps cleanly on narrow 320dp/360dp viewports
            val statusSummary = if (state.isPlayingRhythm) {
                "Measure ${state.rhythmMeasuresCompleted + 1} · Pulse $activeUnit of ${state.rhythmTimeSignature.beatsPerMeasure}"
            } else {
                "Stopped · ${state.rhythmTimeSignature.beatsPerMeasure} ${state.rhythmTimeSignature.unitName}-note pulses ($groupingLabel)"
            }
            Text(
                text = statusSummary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.semantics { contentDescription = statusSummary },
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (unit in 1..state.rhythmTimeSignature.beatsPerMeasure) {
                    val isCurrent = state.isPlayingRhythm && unit == activeUnit
                    val isAccent = state.rhythmAccentDownbeat && unit in groupAccents
                    val isDownbeat = unit == 1
                    val bgColor = when {
                        isCurrent && isDownbeat -> MaterialTheme.colorScheme.primary
                        isCurrent -> MaterialTheme.colorScheme.tertiary
                        isAccent -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                    val contentColor = when {
                        isCurrent && isDownbeat -> MaterialTheme.colorScheme.onPrimary
                        isCurrent -> MaterialTheme.colorScheme.onTertiary
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    val border = when {
                        isCurrent -> BorderStroke(2.5.dp, MaterialTheme.colorScheme.onSurface)
                        isAccent -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        else -> null
                    }
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = CircleShape,
                        color = bgColor,
                        border = border,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isAccent) "$unit•" else unit.toString(),
                                color = contentColor,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isCurrent || isAccent) FontWeight.Bold else FontWeight.Normal,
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

            // Compound tempo unit selector for 6/8
            if (state.rhythmTimeSignature.isCompound) {
                Text("Tempo Unit (6/8 compound)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TempoUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = state.rhythmTempoUnit == unit,
                            onClick = { viewModel.selectRhythmTempoUnit(unit) },
                            label = { Text("${unit.symbol} ${unit.label}", maxLines = 1, softWrap = false) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minHeight = 48.dp)
                                .pointerHoverIcon(PointerIcon.Hand),
                        )
                    }
                }
            }

            // Odd-meter grouping selector for 7/8
            if (state.rhythmTimeSignature == TimeSignature.SEVEN_EIGHT) {
                Text("7/8 Accent Grouping", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SevenEightGrouping.entries.forEach { group ->
                        FilterChip(
                            selected = state.rhythmSevenEightGrouping == group,
                            onClick = { viewModel.selectRhythmSevenEightGrouping(group) },
                            label = { Text(group.label, maxLines = 1, softWrap = false) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .pointerHoverIcon(PointerIcon.Hand),
                        )
                    }
                }
            }

            // Subdivision selector + group accent toggle
            Text("Subdivision (per ${state.rhythmTimeSignature.unitName}-note unit)", style = MaterialTheme.typography.labelLarge)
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
                    label = { Text("Accent groups", maxLines = 1, softWrap = false) },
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
                    Text("Tap on Pulse")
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
                    color = if (feedback.startsWith("On pulse")) {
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
