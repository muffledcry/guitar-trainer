package com.muffledcry.guitartrainer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.muffledcry.guitartrainer.domain.Accidental
import com.muffledcry.guitartrainer.domain.SheetPiece
import com.muffledcry.guitartrainer.domain.SheetRhythm
import com.muffledcry.guitartrainer.domain.StaffMapper
import kotlin.math.abs

/**
 * Score renderer kept separate from the scale/chord explorer's pitch-only
 * staff. Each column is a timed onset or rest; simultaneous voices stack.
 * Rhythm, continuation and pitch labels remain readable even without a
 * music-symbol font. This is a practice display, not an engraved edition.
 */
@Composable
fun SheetStaffView(
    piece: SheetPiece,
    activeIndex: Int,
    onNoteTapped: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pageSize = 8
    val pageStart = (activeIndex.coerceAtLeast(0) / pageSize) * pageSize
    val events = piece.notes.drop(pageStart).take(pageSize)
    val selected = activeIndex - pageStart
    val allMapped = remember(events, piece.keySignature) {
        events.map { event -> event.pitches.map { pitch -> StaffMapper.mapMidiToStaff(pitch.midi, piece.keySignature) } }
    }
    val foreground = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary
    val selectedBackground = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    val tap by rememberUpdatedState(onNoteTapped)
    val paint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Score · ${piece.timeSignature} · ${piece.keySignature.displayName}", style = MaterialTheme.typography.titleMedium)
            Text("Stacked notes sound together · outlined heads are longer notes · arcs show held voices",
                style = MaterialTheme.typography.bodySmall, color = muted)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val width = maxOf(maxWidth, (124 + events.size.coerceAtLeast(1) * 76).dp)
                Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    Canvas(
                        Modifier.width(width).height(216.dp)
                            .semantics {
                                contentDescription = events.mapIndexed { i, ev ->
                                    "Measure ${ev.measureNumber}, ${if (i == selected) "active " else ""}${ev.label}, ${ev.rhythmLabel}"
                                }.joinToString("; ")
                            }
                            .pointerInput(events, allMapped) {
                                detectTapGestures { pos ->
                                    val keySpace = 124.dp.toPx()
                                    val cell = ((size.width - keySpace) / events.size.coerceAtLeast(1)).coerceAtLeast(1f)
                                    val eventIndex = ((pos.x - keySpace) / cell).toInt()
                                    if (pos.x >= keySpace && eventIndex in events.indices) {
                                        val mapped = allMapped[eventIndex]
                                        val low = minOf(-5, allMapped.flatten().minOfOrNull { it.diatonicStepFromE4 } ?: 0)
                                        val high = maxOf(11, allMapped.flatten().maxOfOrNull { it.diatonicStepFromE4 } ?: 8)
                                        val gap = minOf(13.dp.toPx(), (size.height - 78.dp.toPx()) * 2 / (high - low + 4))
                                        val bottom = 18.dp.toPx() + high * gap / 2
                                        mapped.minByOrNull { abs(pos.y - (bottom - it.diatonicStepFromE4 * gap / 2)) }?.let { tap(it.midi) }
                                    }
                                }
                            }
                    ) {
                        val allNotes = allMapped.flatten()
                        val low = minOf(-5, allNotes.minOfOrNull { it.diatonicStepFromE4 } ?: 0)
                        val high = maxOf(11, allNotes.maxOfOrNull { it.diatonicStepFromE4 } ?: 8)
                        val gap = minOf(13.dp.toPx(), (size.height - 78.dp.toPx()) * 2 / (high - low + 4))
                        val half = gap / 2
                        val bottom = 18.dp.toPx() + high * half
                        val keySpace = 124.dp.toPx()
                        val cell = ((size.width - keySpace) / events.size.coerceAtLeast(1)).coerceAtLeast(1f)
                        val rx = gap * 0.6f
                        val ry = gap * 0.43f
                        val radius = 4.dp.toPx()
                        if (selected in events.indices) {
                            drawRect(selectedBackground, Offset(keySpace + selected * cell, 0f), Size(cell, size.height))
                        }
                        for (line in 0..4) {
                            val y = bottom - line * gap
                            drawLine(muted, Offset(8.dp.toPx(), y), Offset(size.width - 8.dp.toPx(), y), 1.dp.toPx())
                        }
                        paint.color = foreground.toArgb()
                        paint.textSize = gap * 4.9f
                        drawContext.canvas.nativeCanvas.drawText("𝄞", 20.dp.toPx(), bottom + gap * 0.6f, paint)
                        paint.textSize = 10.dp.toPx()
                        drawContext.canvas.nativeCanvas.drawText("8vb", 20.dp.toPx(), bottom + gap * 1.7f, paint)
                        paint.textSize = gap * 1.45f
                        piece.keySignature.keySignatureSteps.forEachIndexed { i, step ->
                            drawContext.canvas.nativeCanvas.drawText(if (piece.keySignature.sharpCount > 0) "♯" else "♭",
                                39.dp.toPx() + i * 9.dp.toPx(), bottom - step * half + gap * 0.4f, paint)
                        }
                        events.forEachIndexed { idx, ev ->
                            val centerX = keySpace + cell * (idx + 0.5f)
                            val active = idx == selected
                            val color = if (active) accent else foreground
                            if (ev.measureStart || idx == 0) {
                                val bx = keySpace + idx * cell
                                drawLine(muted, Offset(bx, bottom - 4 * gap), Offset(bx, bottom), 1.dp.toPx())
                                paint.color = muted.toArgb()
                                paint.textSize = 10.dp.toPx()
                                drawContext.canvas.nativeCanvas.drawText("m.${ev.measureNumber}", bx + 16.dp.toPx(), 12.dp.toPx(), paint)
                            }
                            if (ev.isRest) {
                                // Draw a rest mark with explicit rhythm label below.
                                val y = bottom - 2 * gap
                                if (ev.durationBeats >= 2f) {
                                    drawRect(color, Offset(centerX - gap * 0.6f, y - if (ev.durationBeats >= 4f) 0f else gap * 0.5f), Size(gap * 1.2f, gap * 0.5f))
                                } else {
                                    drawLine(color, Offset(centerX + gap * 0.25f, y - gap), Offset(centerX - gap * 0.2f, y - gap * 0.3f), radius * 0.45f)
                                    drawLine(color, Offset(centerX - gap * 0.2f, y - gap * 0.3f), Offset(centerX + gap * 0.2f, y + gap * 0.2f), radius * 0.45f)
                                    drawLine(color, Offset(centerX + gap * 0.2f, y + gap * 0.2f), Offset(centerX - gap * 0.1f, y + gap), radius * 0.45f)
                                }
                            }
                            var previousStep: Int? = null
                            var shifted = false
                            ev.pitches.zip(allMapped[idx]).forEach { (pitch, staff) ->
                                val step = staff.diatonicStepFromE4
                                shifted = previousStep != null && abs(step - previousStep!!) <= 1 && !shifted
                                val x = centerX + if (shifted) rx * 1.6f else 0f
                                val y = bottom - step * half
                                val noteColor = if (pitch.attack) color else muted
                                val ledger = if (step <= -2) (-2 downTo step step 2).toList() else if (step >= 10) (10..step step 2).toList() else emptyList()
                                ledger.forEach { ls ->
                                    val ly = bottom - ls * half
                                    drawLine(muted, Offset(x - rx * 1.55f, ly), Offset(x + rx * 1.55f, ly), 1.dp.toPx())
                                }
                                if (staff.displayedAccidental != Accidental.NONE) {
                                    paint.color = noteColor.toArgb()
                                    paint.textSize = gap * 1.45f
                                    drawContext.canvas.nativeCanvas.drawText(staff.displayedAccidental.symbol, x - rx * 2.0f, y + gap * 0.4f, paint)
                                }
                                val glyph = SheetRhythm.glyph(pitch.notatedBeats)
                                val base = glyph.baseBeats
                                rotate(-16f, Offset(x,y)) {
                                    if (base >= 2f || !pitch.attack) drawOval(noteColor, Offset(x-rx,y-ry),Size(rx*2,ry*2),style=Stroke(1.5.dp.toPx()))
                                    else drawOval(noteColor,Offset(x-rx,y-ry),Size(rx*2,ry*2))
                                }
                                if (base < 4f && pitch.attack) {
                                    val stemUp = step < 4
                                    val stemX = x + if (stemUp) rx * 0.85f else -rx * 0.85f
                                    val stemEnd = y + if (stemUp) -gap * 2.8f else gap * 2.8f
                                    drawLine(noteColor, Offset(stemX,y),Offset(stemX,stemEnd),1.5.dp.toPx())
                                    val flags = when { base <= 0.125f -> 3; base <= 0.25f -> 2; base < 1f -> 1; else -> 0 }
                                    repeat(flags) { flag ->
                                        val at = stemEnd + (if(stemUp) 1 else -1) * flag * gap * 0.55f
                                        drawLine(noteColor,Offset(stemX,at), Offset(stemX+gap*0.8f,at+(if(stemUp) 1 else -1)*gap*0.9f),1.4.dp.toPx())
                                    }
                                }
                                repeat(glyph.dots) { dot ->
                                    drawCircle(noteColor, radius*0.42f, Offset(x+rx*(1.75f+dot*0.68f),y))
                                }
                                if (!pitch.attack) drawArc(noteColor, 0f, 155f, false,
                                    topLeft = Offset(x-cell*0.55f,y-gap*0.1f), size=Size(cell*0.6f,gap*1.2f), style=Stroke(1.dp.toPx()))
                                previousStep = step
                            }
                            paint.color = color.toArgb()
                            paint.textSize = 10.dp.toPx()
                            val pitchLabel = when {
                                ev.isRest -> "Rest"
                                ev.pitches.size > 4 -> "${ev.pitches.size} pitches"
                                else -> ev.pitches.joinToString(" ") { it.label }
                            }
                            drawContext.canvas.nativeCanvas.drawText(pitchLabel, centerX, size.height-31.dp.toPx(), paint)
                            paint.textSize = 9.5.dp.toPx()
                            drawContext.canvas.nativeCanvas.drawText(SheetRhythm.describe(ev.durationBeats), centerX, size.height-15.dp.toPx(), paint)
                        }
                    }
                }
            }
        }
    }
}
