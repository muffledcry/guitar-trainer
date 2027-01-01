package com.muffledcry.guitartrainer.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.muffledcry.guitartrainer.domain.CycleStepOutcome
import com.muffledcry.guitartrainer.domain.LearnerGoal
import com.muffledcry.guitartrainer.domain.LearningCycleStage
import com.muffledcry.guitartrainer.domain.PersonalSongCard
import com.muffledcry.guitartrainer.domain.PracticeReminderScheduler
import com.muffledcry.guitartrainer.domain.SessionStatus
import com.muffledcry.guitartrainer.domain.SkillGraph
import com.muffledcry.guitartrainer.domain.StarterTaskMode
import com.muffledcry.guitartrainer.domain.TodayPracticePlanner
import com.muffledcry.guitartrainer.reminders.PracticeReminderPlatform
import com.muffledcry.guitartrainer.ui.components.InstrumentContextHeader
import com.muffledcry.guitartrainer.ui.components.StudioPrimaryAction
import com.muffledcry.guitartrainer.ui.components.StudioStatusBanner
import com.muffledcry.guitartrainer.ui.components.StudioStatusTone
import com.muffledcry.guitartrainer.ui.components.StudioTaskCard
import com.muffledcry.guitartrainer.ui.theme.StudioSpacing
import com.muffledcry.guitartrainer.viewmodel.AppDestination
import com.muffledcry.guitartrainer.viewmodel.DrillSubTab
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerUiState
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isExpanded: Boolean,
) {
    val summary = TodayPracticePlanner.summarizeActiveVsReview(
        steps = state.todayPlanSteps,
        actualElapsedSeconds = state.todayElapsedSeconds,
    )
    val selectedTask = state.activeStarterTask
    val recommendation = state.todayRecommendation

    var showSongForm by rememberSaveable { mutableStateOf(false) }
    var songTitle by rememberSaveable { mutableStateOf("") }
    var songArtist by rememberSaveable { mutableStateOf("") }
    var songChords by rememberSaveable { mutableStateOf("") }
    var songNotes by rememberSaveable { mutableStateOf("") }

    val focusAndPlayColumn: @Composable (Modifier) -> Unit = { colMod ->
        Column(modifier = colMod, verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)) {
            state.todayPersistenceError?.let { err ->
                StudioStatusBanner(
                    tone = StudioStatusTone.ERROR,
                    message = err,
                    actionLabel = if (state.hasPendingCompletionSave) "Retry save" else null,
                    onAction = if (state.hasPendingCompletionSave) viewModel::retryPendingCompletion else null,
                )
            }
            if (state.todayRestoredNotice) {
                StudioStatusBanner(
                    tone = StudioStatusTone.CAUTION,
                    message = "Interrupted session restored (${state.todaySessionStatus.label}). Playback stays paused until you press Play.",
                    actionLabel = "Dismiss",
                    onAction = viewModel::dismissTodayRestoredNotice,
                )
            }

            // Evidence-driven recommendation + Hero Play Now card (aligned or explicitly distinguished!)
            val isRecommendedSelected = selectedTask.id == recommendation.taskId
            val heroBadge = if (isRecommendedSelected) {
                "RECOMMENDED · ${state.starterPlayMode.label}"
            } else {
                "SELECTED · ${state.starterPlayMode.label}"
            }
            val heroSubtitle = if (isRecommendedSelected) {
                "${selectedTask.description}\nWhy now: ${recommendation.rationale}\nEvidence: ${recommendation.evidenceBasis}"
            } else {
                "${selectedTask.description}\nFocus: ${selectedTask.focusHint}\n(Recommended instead: ${recommendation.headline} · ${recommendation.evidenceBasis})"
            }
            StudioTaskCard(
                badge = heroBadge,
                title = selectedTask.title,
                subtitle = heroSubtitle,
                durationLabel = "${selectedTask.durationSeconds}s · ${selectedTask.timeSignature.label}",
                highlighted = true,
                footer = {
                    Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                        if (!isRecommendedSelected) {
                            OutlinedButton(
                                onClick = viewModel::applyRecommendedTask,
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                            ) { Text("Use recommended: ${recommendation.headline}") }
                        }
                        // Mode selector: Free Explore / Guided / Perform
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                        ) {
                            StarterTaskMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.starterPlayMode == mode,
                                    onClick = { viewModel.selectStarterPlayMode(mode) },
                                    label = { Text(mode.label, maxLines = 1, softWrap = false) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .defaultMinSize(minWidth = StudioSpacing.minTouchTarget, minHeight = StudioSpacing.minTouchTarget),
                                )
                            }
                        }
                        Text(
                            text = state.starterPlayMode.guidanceNote,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )

                        // Live playable transport progress & cue
                        if (state.isPlayingStarterTask || state.starterCurrentCue != null) {
                            val progress = if (selectedTask.totalBeats > 0f && state.starterCountInRemaining == 0) {
                                (state.starterCurrentBeat / selectedTask.totalBeats).coerceIn(0f, 1f)
                            } else 0f
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = state.starterCurrentCue ?: selectedTask.chordCue.orEmpty(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }

                        // Tempo control within task bounds
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.updateStarterPlayBpm(state.starterPlayBpm - 4) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            ) { Text("−4") }
                            Slider(
                                value = state.starterPlayBpm.toFloat(),
                                onValueChange = { viewModel.updateStarterPlayBpm(it.toInt()) },
                                valueRange = selectedTask.minBpm.toFloat()..selectedTask.maxBpm.toFloat(),
                                modifier = Modifier.weight(1f),
                            )
                            Text("${state.starterPlayBpm} BPM", style = MaterialTheme.typography.labelLarge)
                            OutlinedButton(
                                onClick = { viewModel.updateStarterPlayBpm(state.starterPlayBpm + 4) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            ) { Text("+4") }
                        }

                        // Mix & cue-withdrawal toggles
                        val mix = state.starterMix
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                        ) {
                            FilterChip(
                                selected = mix.backingEnabled,
                                onClick = { viewModel.updateStarterMix { it.copy(backingEnabled = !it.backingEnabled) } },
                                label = { Text("Backing", maxLines = 1, softWrap = false) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            )
                            FilterChip(
                                selected = mix.guideEnabled,
                                onClick = { viewModel.updateStarterMix { it.copy(guideEnabled = !it.guideEnabled) } },
                                label = { Text("Guide", maxLines = 1, softWrap = false) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            )
                            FilterChip(
                                selected = mix.clickEnabled,
                                onClick = { viewModel.updateStarterMix { it.copy(clickEnabled = !it.clickEnabled) } },
                                label = { Text("Click", maxLines = 1, softWrap = false) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            )
                            FilterChip(
                                selected = mix.loopEnabled,
                                onClick = { viewModel.updateStarterMix { it.copy(loopEnabled = !it.loopEnabled) } },
                                label = { Text("Loop", maxLines = 1, softWrap = false) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            )
                            FilterChip(
                                selected = mix.hideHints,
                                onClick = { viewModel.updateStarterMix { it.copy(hideHints = !it.hideHints) } },
                                label = { Text("Hide hints", maxLines = 1, softWrap = false) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                        ) {
                            StudioPrimaryAction(
                                label = if (state.isPlayingStarterTask) "Stop" else "Play now",
                                onClick = viewModel::toggleStarterTaskPlayback,
                            )
                            OutlinedButton(
                                onClick = { viewModel.selectDestination(AppDestination.LESSONS) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                            ) { Text("Learn") }
                            OutlinedButton(
                                onClick = {
                                    viewModel.selectDestination(AppDestination.DRILL)
                                    viewModel.selectDrillSubTab(DrillSubTab.MASTERY)
                                },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                            ) { Text("Review") }
                        }
                    }
                },
            )

            state.starterCompletedMessage?.let { completed ->
                StudioStatusBanner(tone = StudioStatusTone.POSITIVE, message = completed)
            }

            // Deliberate-practice tempo ladder & consecutive clean-rep readiness
            val dp = state.todayDeliberateSession
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                Column(
                    modifier = Modifier.padding(StudioSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                ) {
                    Text("Deliberate Practice Ladder", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Active: ${dp.activeBpm} BPM · Consecutive clean here: ${dp.consecutiveCleanAtCurrentLevel}/${dp.cleanRepsGoal} · Total clean: ${dp.cleanRepsCompleted}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        "Evidence: ${dp.evidenceSource.label} (no mic evaluation implied)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    ) {
                        dp.ladderBpms.forEachIndexed { idx, bpm ->
                            FilterChip(
                                selected = idx == dp.currentLadderIndex,
                                onClick = { viewModel.selectTodayLadderIndex(idx) },
                                label = { Text("$bpm BPM", maxLines = 1, softWrap = false) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .defaultMinSize(minWidth = StudioSpacing.minTouchTarget, minHeight = StudioSpacing.minTouchTarget),
                            )
                        }
                    }
                    StudioStatusBanner(
                        tone = if (dp.isReadyToRejoinPhrase) StudioStatusTone.POSITIVE else StudioStatusTone.NEUTRAL,
                        message = dp.coachingNote,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                    ) {
                        Button(
                            onClick = { viewModel.recordTodayRepetitionOutcome(clean = true) },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                        ) { Text("Clean rep") }
                        OutlinedButton(
                            onClick = { viewModel.recordTodayRepetitionOutcome(clean = false) },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                        ) { Text("Missed / reset") }
                    }
                    val stageOutcome = state.todayLearningCycleOutcomes[state.todayLearningCycleStage]
                    Text(
                        text = "Cycle stage: ${state.todayLearningCycleStage.label}" +
                            (stageOutcome?.let { " · Last: ${it.label}" } ?: ""),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.advanceLearningCycleStage(CycleStepOutcome.LEARNER_CONFIRMED) },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                        ) { Text("Confirm step") }
                        OutlinedButton(
                            onClick = { viewModel.advanceLearningCycleStage(CycleStepOutcome.REPEATED) },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                        ) { Text("Repeat") }
                        OutlinedButton(
                            onClick = { viewModel.advanceLearningCycleStage(CycleStepOutcome.SKIPPED) },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                        ) { Text("Skip") }
                        OutlinedButton(
                            onClick = { viewModel.advanceLearningCycleStage(CycleStepOutcome.DEFERRED) },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                        ) { Text("Defer") }
                    }
                }
            }
        }
    }

    val planAndLibraryColumn: @Composable (Modifier) -> Unit = { colMod ->
        Column(modifier = colMod, verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)) {
            // Honest metrics separating planned allocations from actual elapsed time
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
            ) {
                KpiCard(title = "Play (plan)", value = "${summary.plannedActivePlayMinutes}m", modifier = Modifier.weight(1f))
                KpiCard(title = "Review (plan)", value = "${summary.plannedReviewMinutes}m", modifier = Modifier.weight(1f))
                KpiCard(title = "Ear/Read", value = "${summary.plannedEarReadingMinutes}m", modifier = Modifier.weight(1f))
                KpiCard(title = "Elapsed", value = "${summary.actualElapsedSeconds}s", modifier = Modifier.weight(1f))
            }

            // Session setup & lifecycle controls
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                Column(
                    modifier = Modifier.padding(StudioSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Session (${state.todaySessionStatus.label})", style = MaterialTheme.typography.titleLarge)
                        Text("${summary.completedSteps}/${state.todayPlanSteps.size} done", style = MaterialTheme.typography.labelLarge)
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    ) {
                        if (state.todaySessionStatus != SessionStatus.ACTIVE) {
                            StudioPrimaryAction(label = if (state.todaySessionStatus == SessionStatus.PAUSED) "Resume" else "Start session", onClick = viewModel::startTodaySession)
                        } else {
                            OutlinedButton(
                                onClick = viewModel::pauseTodaySession,
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                            ) { Text("Pause") }
                        }
                        OutlinedButton(
                            onClick = viewModel::completeTodaySession,
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                        ) { Text("Finish") }
                        OutlinedButton(
                            onClick = viewModel::discardTodaySession,
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                        ) { Text("New plan") }
                    }
                    Text("Duration (${state.todaySessionMinutes} min planned)", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    ) {
                        TodayPracticePlanner.presetDurationsMinutes.forEach { mins ->
                            FilterChip(
                                selected = state.todaySessionMinutes == mins,
                                onClick = { viewModel.selectTodayDuration(mins) },
                                label = { Text("$mins min", maxLines = 1, softWrap = false) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .defaultMinSize(minWidth = StudioSpacing.minTouchTarget, minHeight = StudioSpacing.minTouchTarget)
                                    .pointerHoverIcon(PointerIcon.Hand),
                            )
                        }
                    }
                    Text("Goal", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    ) {
                        LearnerGoal.entries.forEach { goal ->
                            FilterChip(
                                selected = state.todayGoal == goal,
                                onClick = { viewModel.selectTodayGoal(goal) },
                                label = { Text(goal.label, maxLines = 1, softWrap = false) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .defaultMinSize(minWidth = StudioSpacing.minTouchTarget, minHeight = StudioSpacing.minTouchTarget)
                                    .pointerHoverIcon(PointerIcon.Hand),
                            )
                        }
                    }
                    OutlinedTextField(
                        value = state.todayReflectionNote,
                        onValueChange = viewModel::updateTodayReflection,
                        label = { Text("Session reflection (saved locally)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Editable plan steps (reorder / skip / done)
            Text("Today's Editable Plan", style = MaterialTheme.typography.headlineSmall)
            state.todayPlanSteps.forEachIndexed { index, step ->
                val badgeText = when {
                    step.completed -> "✓ DONE · ${step.phase.label}"
                    step.skipped -> "SKIPPED · ${step.phase.label}"
                    else -> step.phase.label.uppercase()
                }
                StudioTaskCard(
                    badge = badgeText,
                    title = step.title,
                    subtitle = step.prescription,
                    durationLabel = "${step.minutes} min plan",
                    footer = {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.toggleTodayStepCompleted(step.id) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                            ) { Text(if (step.completed) "Undo" else "Done") }
                            OutlinedButton(
                                onClick = { viewModel.skipTodayStep(step.id) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                            ) { Text(if (step.skipped) "Resume" else "Skip") }
                            if (index > 0) {
                                OutlinedButton(
                                    onClick = { viewModel.moveTodayStep(index, index - 1) },
                                    modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                ) { Text("↑") }
                            }
                            if (index < state.todayPlanSteps.lastIndex) {
                                OutlinedButton(
                                    onClick = { viewModel.moveTodayStep(index, index + 1) },
                                    modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                ) { Text("↓") }
                            }
                        }
                    },
                )
            }

            // 6 Original Playable Starter Tasks
            Text("Starter Play Library (6 original tasks)", style = MaterialTheme.typography.headlineSmall)
            TodayPracticePlanner.starterTasks.forEach { task ->
                StudioTaskCard(
                    badge = "${task.mode.label} · ${task.timeSignature.label}",
                    title = task.title,
                    subtitle = task.chordCue?.let { "$it — ${task.description}" } ?: task.description,
                    durationLabel = "${task.defaultBpm} BPM",
                    highlighted = task.id == state.todaySelectedStarterTaskId,
                    footer = {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.selectStarterPlayTask(task.id) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                            ) { Text(if (task.id == state.todaySelectedStarterTaskId) "Selected" else "Queue task") }
                            OutlinedButton(
                                onClick = { viewModel.launchStarterPlayTask(task) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                            ) { Text("Play task") }
                        }
                    },
                )
            }

            // Bring Your Song (durable Room-backed private local song cards)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                Column(
                    modifier = Modifier.padding(StudioSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Bring Your Song (Local)", style = MaterialTheme.typography.titleLarge)
                        OutlinedButton(
                            onClick = { showSongForm = !showSongForm },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                        ) { Text(if (showSongForm) "Hide" else "Add card") }
                    }
                    Text(
                        "Private local references stored in Room. Never fetches or distributes copyrighted scores.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (showSongForm) {
                        OutlinedTextField(value = songTitle, onValueChange = { songTitle = it }, label = { Text("Song title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = songArtist, onValueChange = { songArtist = it }, label = { Text("Artist (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = songChords, onValueChange = { songChords = it }, label = { Text("Your section / chord cues") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = songNotes, onValueChange = { songNotes = it }, label = { Text("Personal practice note") }, modifier = Modifier.fillMaxWidth())
                        StudioPrimaryAction(
                            label = "Save song card",
                            enabled = songTitle.isNotBlank(),
                            onClick = {
                                viewModel.savePersonalSongCard(
                                    PersonalSongCard(
                                        id = "song_${System.currentTimeMillis()}",
                                        title = songTitle.trim(),
                                        artist = songArtist.trim(),
                                        chordNotes = songChords.trim(),
                                        personalNotes = songNotes.trim(),
                                    )
                                )
                                songTitle = ""; songArtist = ""; songChords = ""; songNotes = ""
                                showSongForm = false
                            },
                        )
                    }
                    if (state.personalSongCards.isEmpty() && !showSongForm) {
                        StudioStatusBanner(
                            tone = StudioStatusTone.NEUTRAL,
                            message = "No private song cards yet. Add your own section notes or chord cues anytime.",
                        )
                    }
                    state.personalSongCards.forEach { card ->
                        StudioTaskCard(
                            badge = "PRIVATE SONG CARD",
                            title = if (card.artist.isNotBlank()) "${card.title} — ${card.artist}" else card.title,
                            subtitle = listOf(card.chordNotes, card.personalNotes).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Manual section practice card" },
                            durationLabel = "${card.targetBpm} BPM",
                            footer = {
                                OutlinedButton(
                                    onClick = { viewModel.removePersonalSongCard(card.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                                ) { Text("Remove") }
                            },
                        )
                    }
                }
            }

            OptionalPlacementAndProgressCard(
                completedLessonIds = state.completedLessonIds,
                evidenceBySkill = state.skillEvidenceBySkill,
                currentGoal = state.todayGoal,
                currentStage = state.todayLearningCycleStage,
                onLaunchTransfer = viewModel::launchTransferTask,
                onApplyPlacement = { probes -> viewModel.applySkillPlacement(probes) },
                onLaunchProbe = { subTab ->
                    viewModel.selectDestination(AppDestination.DRILL)
                    viewModel.selectDrillSubTab(subTab)
                },
            )
            OptionalReminderCard()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.md),
    ) {
        InstrumentContextHeader(
            tuningLabel = state.tuning.displayName,
            keyLabel = state.keySignature.displayName,
            bpm = state.starterPlayBpm,
            onTuneClick = { viewModel.selectDestination(AppDestination.TUNER) },
            onMetronomeClick = {
                viewModel.selectDestination(AppDestination.DRILL)
                viewModel.selectDrillSubTab(DrillSubTab.RHYTHM)
            },
        )

        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.lg),
                verticalAlignment = Alignment.Top,
            ) {
                focusAndPlayColumn(Modifier.weight(1f))
                planAndLibraryColumn(Modifier.weight(1f))
            }
        } else {
            focusAndPlayColumn(Modifier.fillMaxWidth())
            planAndLibraryColumn(Modifier.fillMaxWidth())
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionalReminderCard() {
    val context = LocalContext.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    var settings by remember { mutableStateOf(PracticeReminderPlatform.load(context)) }
    var scheduleOk by remember { mutableStateOf(true) }

    val applySettings: (com.muffledcry.guitartrainer.domain.PracticeReminderSettings) -> Unit = { updated ->
        val normalized = updated.normalized().copy(
            permissionGranted = PracticeReminderPlatform.hasNotificationPermission(context),
            appNotificationsEnabled = PracticeReminderPlatform.areAppNotificationsEnabled(context),
            channelEnabled = PracticeReminderPlatform.isChannelEnabled(context),
        )
        settings = normalized
        PracticeReminderPlatform.save(context, normalized)
        scheduleOk = PracticeReminderPlatform.syncSchedule(context, normalized)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val next = settings.copy(enabled = true, permissionGranted = granted)
        settings = next
        PracticeReminderPlatform.save(context, next)
        scheduleOk = if (granted) PracticeReminderPlatform.syncSchedule(context, next) else {
            PracticeReminderPlatform.cancel(context)
            true
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(StudioSpacing.md),
            verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Local reminder (optional)", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = PracticeReminderScheduler.statusSummary(settings, scheduleOk),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(if (expanded) "Hide" else "Configure")
                }
            }
            if (expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Enable gentle local reminder", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.enabled,
                        onCheckedChange = { wantEnabled ->
                            if (wantEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !PracticeReminderPlatform.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                applySettings(settings.copy(enabled = wantEnabled))
                            }
                        },
                    )
                }
                Text("Preferred time", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                ) {
                    listOf(8, 12, 17, 19, 20).forEach { hr ->
                        FilterChip(
                            selected = settings.hour == hr,
                            onClick = { applySettings(settings.copy(hour = hr, minute = 0)) },
                            label = { Text("%02d:00".format(hr)) },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                Text("Days", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                ) {
                    (1..7).forEach { isoDay ->
                        val selected = isoDay in settings.daysOfWeek
                        FilterChip(
                            selected = selected,
                            onClick = {
                                val nextDays = if (selected) settings.daysOfWeek - isoDay else settings.daysOfWeek + isoDay
                                applySettings(settings.copy(daysOfWeek = nextDays))
                            },
                            label = { Text(PracticeReminderScheduler.dayLabel(isoDay)) },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                Text("Quiet hours", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                ) {
                    listOf(21 to 7, 22 to 8, 23 to 9).forEach { (qs, qe) ->
                        FilterChip(
                            selected = settings.quietStartHour == qs && settings.quietEndHour == qe,
                            onClick = { applySettings(settings.copy(quietStartHour = qs, quietEndHour = qe)) },
                            label = { Text("%02d:00–%02d:00".format(qs, qe)) },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionalPlacementAndProgressCard(
    completedLessonIds: Set<String>,
    evidenceBySkill: Map<String, com.muffledcry.guitartrainer.domain.SkillEvidence>,
    currentGoal: LearnerGoal,
    currentStage: LearningCycleStage,
    onLaunchTransfer: () -> Unit,
    onApplyPlacement: (Map<String, Boolean>) -> Unit,
    onLaunchProbe: (DrillSubTab) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var tuneFamiliar by rememberSaveable { mutableStateOf(false) }
    var chordsFamiliar by rememberSaveable { mutableStateOf(false) }
    var readFamiliar by rememberSaveable { mutableStateOf(false) }
    var rhythmFamiliar by rememberSaveable { mutableStateOf(false) }
    val totalLessonsCount = com.muffledcry.guitartrainer.domain.LessonCatalog.allLessons.size

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(StudioSpacing.md),
            verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Skill path & placement (optional)", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${completedLessonIds.size}/$totalLessonsCount lessons · ${SkillGraph.nodes.size} competencies · Step: ${currentStage.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(if (expanded) "Hide" else "Open")
                }
            }
            if (expanded) {
                Text(
                    text = "Run a quick diagnostic probe (assessed) or check off self-report familiarity (guides starting point only for ${currentGoal.label} — never records mastery).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                ) {
                    OutlinedButton(
                        onClick = { onLaunchProbe(DrillSubTab.EAR_TRAINING) },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                    ) { Text("Ear probe") }
                    OutlinedButton(
                        onClick = { onLaunchProbe(DrillSubTab.SIGHT_READING) },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                    ) { Text("Reading probe") }
                    OutlinedButton(
                        onClick = { onLaunchProbe(DrillSubTab.MASTERY) },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                    ) { Text("Fretboard probe") }
                    OutlinedButton(
                        onClick = { onLaunchProbe(DrillSubTab.RHYTHM) },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                    ) { Text("Rhythm probe") }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                ) {
                    FilterChip(
                        selected = tuneFamiliar,
                        onClick = { tuneFamiliar = !tuneFamiliar },
                        label = { Text("Tune & open strings") },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                    )
                    FilterChip(
                        selected = chordsFamiliar,
                        onClick = { chordsFamiliar = !chordsFamiliar },
                        label = { Text("Open chords") },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                    )
                    FilterChip(
                        selected = readFamiliar,
                        onClick = { readFamiliar = !readFamiliar },
                        label = { Text("Basic staff reading") },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                    )
                    FilterChip(
                        selected = rhythmFamiliar,
                        onClick = { rhythmFamiliar = !rhythmFamiliar },
                        label = { Text("Steady pulse & 6/8") },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                ) {
                    OutlinedButton(
                        onClick = {
                            onApplyPlacement(
                                mapOf(
                                    "INST.TUNE" to tuneFamiliar,
                                    "HARM.CHORD.OPEN" to chordsFamiliar,
                                    "READ.POS1" to readFamiliar,
                                    "TIME.PULSE" to rhythmFamiliar,
                                )
                            )
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                    ) { Text("Update starting point") }
                    OutlinedButton(
                        onClick = onLaunchTransfer,
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                    ) { Text("Try transfer task") }
                }
                Text("Competency progress (12 areas)", style = MaterialTheme.typography.labelLarge)
                SkillGraph.topologicalOrder().forEach { node ->
                    val doneLessons = node.lessonIds.count { it in completedLessonIds }
                    val ev = evidenceBySkill[node.id]
                    val statusLabel = when {
                        ev?.source?.startsWith("sr_due:") == true -> "Due for review"
                        ev?.status == com.muffledcry.guitartrainer.domain.SkillEvidenceStatus.RETAINED -> "Retained"
                        ev?.status == com.muffledcry.guitartrainer.domain.SkillEvidenceStatus.DEMONSTRATED -> "Demonstrated"
                        ev?.status == com.muffledcry.guitartrainer.domain.SkillEvidenceStatus.NEEDS_WORK -> "Needs practice"
                        ev?.status == com.muffledcry.guitartrainer.domain.SkillEvidenceStatus.STALE -> "Review soon"
                        ev?.status == com.muffledcry.guitartrainer.domain.SkillEvidenceStatus.AMBIGUOUS -> "Needs fresh check"
                        ev?.status == com.muffledcry.guitartrainer.domain.SkillEvidenceStatus.LESSON_ONLY -> "Encountered"
                        ev?.status == com.muffledcry.guitartrainer.domain.SkillEvidenceStatus.SELF_REPORTED -> "Self-reported"
                        SkillGraph.missingPrerequisites(node, evidenceBySkill).isEmpty() -> "Ready next"
                        else -> "Locked by prereqs"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(node.title, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${node.domain} · $doneLessons/${node.lessonIds.size} lessons",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
