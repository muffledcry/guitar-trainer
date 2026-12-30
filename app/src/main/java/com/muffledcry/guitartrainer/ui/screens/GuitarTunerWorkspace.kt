package com.muffledcry.guitartrainer.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.muffledcry.guitartrainer.audio.TunerAudio
import com.muffledcry.guitartrainer.domain.GuitarTuner
import com.muffledcry.guitartrainer.domain.GuitarTuning
import com.muffledcry.guitartrainer.domain.TunerPitchSmoother
import com.muffledcry.guitartrainer.domain.TunerReading
import kotlinx.coroutines.CancellationException
import java.util.Locale
import kotlin.math.abs

/**
 * Tuner has its own foreground mic lifetime; it does not record while the
 * user is on another screen, play reference audio while listening, or ask
 * for permission until the user explicitly starts listening.
 */
@Composable
fun GuitarTunerWorkspace(tuning: GuitarTuning, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val audio = remember { TunerAudio() }
    var listening by remember { mutableStateOf(false) }
    var resumed by remember(owner) { mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    var stableFrequency by remember { mutableStateOf<Double?>(null) }
    var referenceTone by remember { mutableStateOf<Double?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var manualString by rememberSaveable { mutableStateOf<Int?>(null) }
    var aHz by rememberSaveable { mutableStateOf(440) }

    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> resumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP, Lifecycle.Event.ON_DESTROY -> {
                    resumed = false
                    listening = false
                    referenceTone = null
                    stableFrequency = null
                }
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (allowed) {
            message = null
            listening = owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        } else {
            listening = false
            message = "Microphone permission was not granted. Reference tones still work. To enable listening, allow Microphone in Android app settings or try again."
        }
    }

    LaunchedEffect(listening, resumed) {
        stableFrequency = null
        if (!listening || !resumed) return@LaunchedEffect
        val smoother = TunerPitchSmoother()
        try {
            audio.pitches().collect { estimate -> stableFrequency = smoother.update(estimate) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            listening = false
            message = "Microphone unavailable. Check microphone permission, privacy controls, or another app using the input."
        }
    }

    LaunchedEffect(tuning) {
        // Do not keep sounding a target from a previous tuning.
        referenceTone = null
    }

    LaunchedEffect(referenceTone, resumed) {
        val tone = referenceTone ?: return@LaunchedEffect
        if (!resumed) return@LaunchedEffect
        try {
            audio.playReference(tone)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            message = "Could not play the reference tone. Check your audio output."
        }
        referenceTone = null
    }

    val targets = GuitarTuner.targets(tuning, aHz.toDouble())
    val reading = if (listening && resumed) stableFrequency?.let {
        GuitarTuner.reading(it, tuning, manualString, aHz.toDouble())
    } else null
    val target = manualString?.let(targets::getOrNull)
        ?: reading?.target
    val tonePlaying = referenceTone != null

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Guitar tuner", style = MaterialTheme.typography.headlineSmall)
        Text(tuning.displayName, style = MaterialTheme.typography.titleMedium)
        Text(
            "Pluck one open string at a time and let it ring. Start below the target pitch and tighten slowly. If the app reports a very different note, check the string first.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            FilterChip(
                selected = manualString == null,
                enabled = !tonePlaying,
                onClick = { manualString = null },
                label = { Text("Auto detect") },
                modifier = Modifier.semantics { testTag = "tuner-auto" },
            )
            Text(if (manualString == null) "Nearest open string" else "Manual string target", style = MaterialTheme.typography.bodySmall)
        }

        targets.chunked(3).forEach { strings ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                strings.forEach { string ->
                    FilterChip(
                        selected = manualString == string.stringIndex,
                        enabled = !tonePlaying,
                        onClick = { manualString = string.stringIndex },
                        label = { Text("${string.stringNumber} · ${string.label}") },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).semantics {
                            testTag = "tuner-string-${string.stringNumber}"
                            contentDescription = "String ${string.stringNumber}, ${string.label}"
                        },
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Column(
                Modifier.padding(16.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    if (target == null) "Target: automatic" else "String ${target.stringNumber}: ${target.label} · ${formatHz(target.frequencyHz)} Hz",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    reading?.let { "${it.detectedNote} · ${formatHz(it.frequencyHz)} Hz" }
                        ?: if (listening) "Listen for a clear note…" else if (tonePlaying) "Playing reference · ${formatHz(referenceTone ?: 0.0)} Hz" else "Microphone is off",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { testTag = "tuner-pitch" },
                )
                TunerGauge(reading)
                val status = tuningStatus(reading)
                Text(
                    status,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (reading?.inTune == true) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { testTag = "tuner-status" },
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).semantics { testTag = "tuner-listen" },
                enabled = !tonePlaying,
                onClick = {
                    if (listening) {
                        listening = false
                        stableFrequency = null
                    } else {
                        message = null
                        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                            listening = true
                        } else permission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
            ) { Text(if (listening) "Stop listening" else "Start listening") }
            FilledTonalButton(
                onClick = {
                    listening = false
                    stableFrequency = null
                    message = null
                    referenceTone = target?.frequencyHz
                },
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).semantics { testTag = "tuner-reference" },
                enabled = target != null && !tonePlaying,
            ) { Text("Play reference") }
        }
        if (tonePlaying) Text("Listening is paused during playback. Tap Start listening again after the tone.", style = MaterialTheme.typography.bodySmall)
        if (message != null) Text(message!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Concert A", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { aHz-- }, enabled = aHz > 430 && !tonePlaying, modifier = Modifier.semantics { contentDescription = "Decrease concert A" }) {
                Text("−")
            }
            Text("$aHz Hz")
            OutlinedButton(onClick = { aHz++ }, enabled = aHz < 450 && !tonePlaying, modifier = Modifier.semantics { contentDescription = "Increase concert A" }) {
                Text("+")
            }
        }
        Text(
            "Microphone audio is processed on this device and discarded. Tuning accuracy depends on your microphone and environment.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun formatHz(hz: Double): String = String.format(Locale.ROOT, "%.1f", hz)

private fun tuningStatus(reading: TunerReading?): String {
    if (reading == null) return "No stable pitch"
    val cents = reading.cents ?: return "No nearby target string · choose a string"
    val signed = String.format(Locale.ROOT, "%+.1f¢", cents)
    return when {
        reading.inTune -> "In tune ($signed)"
        abs(cents) > 150.0 -> "$signed · Check the selected string first"
        cents < 0.0 -> "Flat ($signed) · tighten slowly"
        else -> "Sharp ($signed) · loosen slowly"
    }
}

@Composable
private fun TunerGauge(reading: TunerReading?) {
    val colors = MaterialTheme.colorScheme
    val cents = reading?.cents
    Canvas(
        modifier = Modifier.fillMaxWidth().height(50.dp).semantics {
            contentDescription = if (cents == null) "No tuning deviation"
            else String.format(Locale.ROOT, "Deviation %+.1f cents", cents)
        },
    ) {
        val inset = 12.dp.toPx()
        val width = (size.width - inset * 2f).coerceAtLeast(1f)
        fun x(value: Float) = inset + ((value + 50f) / 100f) * width
        val y = size.height * 0.55f
        val stroke = 5.dp.toPx()
        drawLine(colors.outline, Offset(x(-50f), y), Offset(x(50f), y), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(colors.tertiary, Offset(x(-3f), y), Offset(x(3f), y), strokeWidth = stroke * 1.7f, cap = StrokeCap.Round)
        (-50..50 step 10).forEach { tick ->
            val px = x(tick.toFloat())
            val len = if (tick == 0) 15.dp.toPx() else 8.dp.toPx()
            drawLine(colors.onSurfaceVariant, Offset(px, y - len), Offset(px, y + len), strokeWidth = 1.dp.toPx())
        }
        cents?.let {
            val color = if (reading?.inTune == true) colors.tertiary else colors.primary
            drawLine(color, Offset(x(it.toFloat().coerceIn(-50f, 50f)), 4.dp.toPx()),
                Offset(x(it.toFloat().coerceIn(-50f, 50f)), size.height - 4.dp.toPx()), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("−50¢")
        Text("0¢")
        Text("+50¢")
    }
}
