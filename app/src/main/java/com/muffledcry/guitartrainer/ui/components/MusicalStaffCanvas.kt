package com.muffledcry.guitartrainer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.muffledcry.guitartrainer.domain.Accidental
import com.muffledcry.guitartrainer.domain.KeySignature
import com.muffledcry.guitartrainer.domain.StaffMapper
import com.muffledcry.guitartrainer.domain.StaffNote
import kotlin.math.abs

private data class StaffGeometry(
    val gap: Float, val bottomY: Float, val left: Float, val right: Float,
    val keyStart: Float, val keySpacing: Float, val notesStart: Float, val usableWidth: Float,
    val noteCenters: List<Offset>,
)

private fun staffGeometry(width: Float, height: Float, notes: List<StaffNote>, key: KeySignature, stacked: Boolean): StaffGeometry {
    val lowStep = minOf(-5, notes.minOfOrNull { it.diatonicStepFromE4 } ?: 0)
    val highStep = maxOf(11, notes.maxOfOrNull { it.diatonicStepFromE4 } ?: 8)
    val left = 16f
    val right = (width - 16f).coerceAtLeast(left + 1f)
    val keyCount = key.keySignatureSteps.size
    // Fit both the real ledger-line range and the key/accidental space.
    val gap = minOf(height / 14f, (height - 32f).coerceAtLeast(1f) * 2f / (highStep - lowStep + 2),
        ((right - left) / (8f + keyCount * 0.95f)).coerceAtLeast(1f))
    val half = gap / 2f
    val bottom = (height * 0.62f).coerceIn(12f + highStep * half,
        maxOf(12f + highStep * half, height - 20f + lowStep * half))
    val keyStart = left + gap * 3.4f
    val spacing = gap * 0.95f
    val notesStart = keyStart + keyCount * spacing + gap * 1.2f
    val usable = (right - notesStart - gap).coerceAtLeast(1f)
    val radius = gap * 0.62f
    var prior: Int? = null
    var shifted = false
    val centers = notes.mapIndexed { i, note ->
        val base = if (stacked) notesStart + usable * 0.42f else notesStart + usable / notes.size.coerceAtLeast(1) * (i + 0.5f)
        val x = if (stacked && prior != null && abs(note.diatonicStepFromE4 - prior!!) <= 1 && !shifted) {
            shifted = true; base + radius * 1.85f
        } else { shifted = false; base }
        prior = note.diatonicStepFromE4
        Offset(x, bottom - note.diatonicStepFromE4 * half)
    }
    return StaffGeometry(gap, bottom, left, right, keyStart, spacing, notesStart, usable, centers)
}

@Composable
fun MusicalStaffView(
    keySignature: KeySignature,
    staffNotes: List<StaffNote>,
    isStackedChord: Boolean,
    selectedMidi: Int?,
    onNoteTapped: (midi: Int) -> Unit,
    modifier: Modifier = Modifier,
    showNoteLabels: Boolean = true,
    interactive: Boolean = true,
) {
    val latestTap by rememberUpdatedState(onNoteTapped)
    val density = LocalDensity.current
    val lineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val noteFillColor = MaterialTheme.colorScheme.onSurface
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val highlightColor = Color(0xFFFFA000)

    // If user tapped a fretboard note not already in staffNotes, show it too
    val displayedNotes = remember(staffNotes, selectedMidi, keySignature) {
        if (selectedMidi != null && staffNotes.none { it.midi == selectedMidi }) {
            staffNotes + StaffMapper.mapMidiToStaff(selectedMidi, keySignature, isRoot = false)
        } else {
            staffNotes
        }
    }

    val symbolPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }
    val captionPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Musical Staff (Treble 8vb)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = "Key of ${keySignature.displayName} (${keySignature.relativeMinorName})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .semantics {
                        contentDescription = "Musical treble staff showing ${displayedNotes.size} notes in ${keySignature.displayName}"
                    }
                    .pointerInput(displayedNotes, isStackedChord, keySignature, interactive) {
                        if (interactive) detectTapGestures { tap ->
                            if (displayedNotes.isEmpty() || size.width <= 0) return@detectTapGestures
                            val layout = staffGeometry(size.width.toFloat(), size.height.toFloat(), displayedNotes, keySignature, isStackedChord)
                            val closest = layout.noteCenters.indices.minByOrNull { (tap - layout.noteCenters[it]).getDistance() }
                            if (closest != null && (tap - layout.noteCenters[closest]).getDistance() <= maxOf(layout.gap * 2f, 20f)) {
                                latestTap(displayedNotes[closest].midi)
                            }
                        }
                    }
            ) {
                if (size.minDimension <= 0f) return@Canvas

                val layout = staffGeometry(size.width, size.height, displayedNotes, keySignature, isStackedChord)
                val lineGap = layout.gap
                val halfStepY = lineGap / 2f
                val bottomLineY = layout.bottomY
                val leftMargin = layout.left
                val rightMargin = layout.right

                // Draw 5 horizontal treble staff lines (steps 0, 2, 4, 6, 8)
                for (i in 0..4) {
                    val y = bottomLineY - i * lineGap
                    drawLine(
                        color = lineColor,
                        start = Offset(leftMargin, y),
                        end = Offset(rightMargin, y),
                        strokeWidth = 2f,
                    )
                }

                // Draw stylized Treble Clef (G clef) & 8vb mark
                symbolPaint.color = noteFillColor.toArgb()
                symbolPaint.textSize = lineGap * 5.1f
                drawContext.canvas.nativeCanvas.drawText(
                    "𝄞",
                    leftMargin + lineGap * 1.5f,
                    bottomLineY + lineGap * 0.55f,
                    symbolPaint,
                )
                captionPaint.color = labelColor.toArgb()
                captionPaint.textSize = 10.5f * density.density
                drawContext.canvas.nativeCanvas.drawText(
                    "8vb",
                    leftMargin + lineGap * 1.5f,
                    bottomLineY + lineGap * 1.85f,
                    captionPaint,
                )

                // Draw Key Signature sharps / flats
                val keyStartX = layout.keyStart
                val accSpacing = layout.keySpacing
                symbolPaint.textSize = lineGap * 1.65f
                val keyAccSymbol = if (keySignature.sharpCount > 0) "♯" else "♭"
                keySignature.keySignatureSteps.forEachIndexed { idx, step ->
                    val x = keyStartX + idx * accSpacing
                    val y = bottomLineY - step * halfStepY + lineGap * 0.45f
                    drawContext.canvas.nativeCanvas.drawText(keyAccSymbol, x, y, symbolPaint)
                }

                val notesStartX = layout.notesStart
                val usableW = layout.usableWidth
                val noteRadiusX = lineGap * 0.62f
                val noteRadiusY = lineGap * 0.44f

                displayedNotes.forEachIndexed { idx, note ->
                    val center = layout.noteCenters[idx]
                    val nx = center.x
                    val ny = center.y

                    // Ledger lines below E4 (steps -2, -4, -6, -8)
                    if (note.diatonicStepFromE4 <= -2) {
                        var s = -2
                        while (s >= note.diatonicStepFromE4) {
                            val ly = bottomLineY - s * halfStepY
                            drawLine(
                                color = lineColor,
                                start = Offset(nx - noteRadiusX * 1.55f, ly),
                                end = Offset(nx + noteRadiusX * 1.55f, ly),
                                strokeWidth = 2f,
                            )
                            s -= 2
                        }
                    }
                    // Ledger lines above F5 (steps 10, 12, 14)
                    if (note.diatonicStepFromE4 >= 10) {
                        var s = 10
                        while (s <= note.diatonicStepFromE4) {
                            val ly = bottomLineY - s * halfStepY
                            drawLine(
                                color = lineColor,
                                start = Offset(nx - noteRadiusX * 1.55f, ly),
                                end = Offset(nx + noteRadiusX * 1.55f, ly),
                                strokeWidth = 2f,
                            )
                            s += 2
                        }
                    }

                    val isSelected = selectedMidi == note.midi
                    val fill = when {
                        isSelected -> highlightColor
                        note.isRoot -> primaryColor
                        else -> noteFillColor
                    }

                    // Accidental next to notehead
                    if (note.displayedAccidental != Accidental.NONE) {
                        symbolPaint.color = fill.toArgb()
                        symbolPaint.textSize = lineGap * 1.55f
                        drawContext.canvas.nativeCanvas.drawText(
                            note.displayedAccidental.symbol,
                            nx - noteRadiusX * 2.1f,
                            ny + lineGap * 0.4f,
                            symbolPaint,
                        )
                    }

                    // Tilted oval notehead
                    rotate(degrees = -18f, pivot = Offset(nx, ny)) {
                        drawOval(
                            color = fill,
                            topLeft = Offset(nx - noteRadiusX, ny - noteRadiusY),
                            size = Size(noteRadiusX * 2f, noteRadiusY * 2f),
                        )
                    }

                    // Selection halo
                    if (isSelected) {
                        drawCircle(
                            color = highlightColor,
                            radius = noteRadiusX * 1.55f,
                            center = Offset(nx, ny),
                            style = Stroke(width = 3f),
                        )
                    }

                    // Note name label below staff (or beside stacked chord)
                    if (showNoteLabels && !isStackedChord) {
                        captionPaint.color = fill.toArgb()
                        drawContext.canvas.nativeCanvas.drawText(
                            note.noteName,
                            nx,
                            size.height - 6f,
                            captionPaint,
                        )
                    }
                }

                // In stacked chord mode, list chord tone names neatly to the right
                if (showNoteLabels && isStackedChord && displayedNotes.isNotEmpty()) {
                    val summaryX = notesStartX + usableW * 0.72f
                    captionPaint.color = labelColor.toArgb()
                    captionPaint.textSize = 11.5f * density.density
                    val names = displayedNotes.map { it.fullNoteName }.distinct().joinToString(" · ")
                    drawContext.canvas.nativeCanvas.drawText(
                        names,
                        summaryX.coerceAtMost(rightMargin - 64f),
                        size.height - 6f,
                        captionPaint,
                    )
                }
            }
        }
    }
}
