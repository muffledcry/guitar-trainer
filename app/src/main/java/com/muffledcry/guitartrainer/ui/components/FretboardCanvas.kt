package com.muffledcry.guitartrainer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.muffledcry.guitartrainer.domain.FretNote
import com.muffledcry.guitartrainer.domain.GuitarTuning
import com.muffledcry.guitartrainer.viewmodel.NoteLabelMode
import kotlinx.coroutines.launch

@Composable
fun InteractiveFretboard(
    tuning: GuitarTuning,
    notes: List<FretNote>,
    activeFretWindow: IntRange?,
    selectedMidi: Int?,
    noteLabelMode: NoteLabelMode,
    onFretTapped: (stringIndex: Int, fret: Int) -> Unit,
    modifier: Modifier = Modifier,
    fretCount: Int = 15,
    interactive: Boolean = true,
) {
    val latestTap by rememberUpdatedState(onFretTapped)
    val scrollState = rememberScrollState()
    var zoomScale by rememberSaveable { mutableFloatStateOf(1f) }
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val onSecondaryContainer = MaterialTheme.colorScheme.onSecondaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val onTertiaryContainer = MaterialTheme.colorScheme.onTertiaryContainer
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val labelTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    val woodColor = Color(0xFF332119)
    val nutColor = Color(0xFFEFE4D4)
    val fretWireColor = Color(0xFFBFA98E)
    val inlayColor = Color(0xFFD9C7B2).copy(alpha = 0.45f)
    val stringColor = Color(0xFFE7D9C6)
    val highlightRingColor = Color(0xFFFFCA28)

    val noteLookup = remember(notes) {
        notes.associateBy { it.stringIndex to it.fret }
    }
    val unisonPositions = remember(selectedMidi, tuning, fretCount) {
        if (selectedMidi == null) emptySet()
        else tuning.findPositionsForMidi(selectedMidi, fretCount).map { it.stringIndex to it.fret }.toSet()
    }

    val baseFretWidthDp = 62f
    val nutAreaWidthDp = 56f
    val totalWidthDp = (nutAreaWidthDp + fretCount * baseFretWidthDp) * zoomScale
    val boardHeightDp = (210f * zoomScale.coerceIn(0.9f, 1.3f))

    val notePaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
        }
    }
    val fretNumPaint = remember {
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
                    text = "Guitar Fretboard · ${tuning.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = "${(zoomScale * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clipToBounds()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.type == PointerEventType.Scroll) {
                                    val delta = event.changes.firstOrNull()?.scrollDelta ?: Offset.Zero
                                    if (event.keyboardModifiers.isCtrlPressed) {
                                        val nextZoom = (zoomScale - delta.y * 0.08f).coerceIn(0.8f, 1.6f)
                                        zoomScale = nextZoom
                                        event.changes.forEach { it.consume() }
                                    } else if (event.keyboardModifiers.isShiftPressed) {
                                        coroutineScope.launch {
                                            scrollState.dispatchRawDelta(delta.y * 48f)
                                        }
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            var stylusSeen = false
                            do {
                                val event = awaitPointerEvent()
                                if (event.changes.any {
                                        it.type == PointerType.Stylus || it.type == PointerType.Eraser
                                    }
                                ) {
                                    stylusSeen = true
                                }
                                val touchDown = event.changes.count { it.pressed && it.type == PointerType.Touch }
                                if (!stylusSeen && touchDown >= 2) {
                                    val zoomChange = event.calculateZoom()
                                    if (zoomChange != 1f) {
                                        zoomScale = (zoomScale * zoomChange).coerceIn(0.8f, 1.6f)
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(totalWidthDp.dp)
                            .height(boardHeightDp.dp)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .semantics {
                                contentDescription = "Interactive guitar fretboard showing ${notes.size} highlighted notes"
                            }
                            .pointerInput(fretCount, zoomScale, tuning, interactive) {
                                if (interactive) detectTapGestures { offset ->
                                    val nutPx = with(density) { (nutAreaWidthDp * zoomScale).dp.toPx() }
                                    val fretW = (size.width - nutPx) / fretCount
                                    val topPad = size.height * 0.14f
                                    val boardH = size.height * 0.72f
                                    val stringSpacing = boardH / 5f

                                    // String 5 (high e) is at top (row 0), String 0 (low E) is at bottom (row 5)
                                    val row = ((offset.y - topPad) / stringSpacing + 0.5f).toInt().coerceIn(0, 5)
                                    val stringIndex = 5 - row

                                    val fret = if (offset.x <= nutPx) {
                                        0
                                    } else {
                                        (((offset.x - nutPx) / fretW).toInt() + 1).coerceIn(1, fretCount)
                                    }
                                    latestTap(stringIndex, fret)
                                }
                            }
                    ) {
                        if (size.minDimension <= 0f) return@Canvas

                        val nutPx = with(density) { (nutAreaWidthDp * zoomScale).dp.toPx() }
                        val fretW = (size.width - nutPx) / fretCount
                        val topPad = size.height * 0.14f
                        val boardH = size.height * 0.72f
                        val stringSpacing = boardH / 5f

                        // Fretboard rosewood body
                        drawRoundRect(
                            color = woodColor,
                            topLeft = Offset(nutPx - 6f, topPad - 12f),
                            size = Size(size.width - nutPx + 6f, boardH + 24f),
                            cornerRadius = CornerRadius(10f, 10f),
                        )

                        // Active position window highlight
                        if (activeFretWindow != null) {
                            val startX = if (activeFretWindow.first == 0) 0f else nutPx + (activeFretWindow.first - 1) * fretW
                            val endX = nutPx + activeFretWindow.last * fretW
                            drawRoundRect(
                                color = primaryColor.copy(alpha = 0.22f),
                                topLeft = Offset(startX, topPad - 12f),
                                size = Size((endX - startX).coerceAtLeast(fretW), boardH + 24f),
                                cornerRadius = CornerRadius(8f, 8f),
                            )
                        }

                        // Nut bar
                        drawRect(
                            color = nutColor,
                            topLeft = Offset(nutPx - 7f, topPad - 12f),
                            size = Size(8f, boardH + 24f),
                        )

                        // Fret wires & inlays
                        val singleDots = setOf(3, 5, 7, 9, 15)
                        fretNumPaint.color = labelTextColor.toArgb()
                        fretNumPaint.textSize = (12f * density.density * zoomScale.coerceAtMost(1.2f))

                        for (f in 1..fretCount) {
                            val x = nutPx + f * fretW
                            drawLine(
                                color = fretWireColor,
                                start = Offset(x, topPad - 12f),
                                end = Offset(x, topPad + boardH + 12f),
                                strokeWidth = 2.5f,
                            )
                            val centerX = x - fretW / 2f
                            if (f in singleDots) {
                                drawCircle(
                                    color = inlayColor,
                                    radius = 7f * zoomScale.coerceAtMost(1.2f),
                                    center = Offset(centerX, topPad + boardH / 2f),
                                )
                            } else if (f == 12) {
                                drawCircle(
                                    color = inlayColor,
                                    radius = 7f * zoomScale.coerceAtMost(1.2f),
                                    center = Offset(centerX, topPad + stringSpacing * 1.5f),
                                )
                                drawCircle(
                                    color = inlayColor,
                                    radius = 7f * zoomScale.coerceAtMost(1.2f),
                                    center = Offset(centerX, topPad + stringSpacing * 3.5f),
                                )
                            }
                            // Fret number caption below board
                            if (f == 1 || f == 3 || f == 5 || f == 7 || f == 9 || f == 12 || f == 15) {
                                drawContext.canvas.nativeCanvas.drawText(
                                    f.toString(),
                                    centerX,
                                    size.height - 4f,
                                    fretNumPaint,
                                )
                            }
                        }

                        // Strings (high e on top -> low E on bottom)
                        for (row in 0..5) {
                            val stringIndex = 5 - row
                            val y = topPad + row * stringSpacing
                            val strokeW = 1.6f + row * 0.55f
                            drawLine(
                                color = stringColor,
                                start = Offset(nutPx - 7f, y),
                                end = Offset(size.width, y),
                                strokeWidth = strokeW,
                            )
                            // Open string label at far left
                            drawContext.canvas.nativeCanvas.drawText(
                                tuning.stringLabels[stringIndex],
                                nutPx * 0.28f,
                                y + fretNumPaint.textSize * 0.35f,
                                fretNumPaint,
                            )
                        }

                        // Draw highlighted scale / chord / drill notes and unison rings
                        val dotRadius = (13.5f * density.density * zoomScale.coerceIn(0.85f, 1.25f))
                        notePaint.textSize = (10.5f * density.density * zoomScale.coerceIn(0.85f, 1.25f))

                        val allCoords = (noteLookup.keys + unisonPositions)
                        for ((sIdx, f) in allCoords) {
                            val row = 5 - sIdx
                            val y = topPad + row * stringSpacing
                            val cx = if (f == 0) nutPx * 0.68f else nutPx + (f - 0.5f) * fretW
                            val note = noteLookup[sIdx to f]
                            val isSelectedUnison = (sIdx to f) in unisonPositions

                            if (note != null) {
                                val bg = when {
                                    note.isRoot -> primaryColor
                                    note.isChordTone -> secondaryContainer
                                    else -> tertiaryContainer
                                }
                                val fg = when {
                                    note.isRoot -> onPrimaryColor
                                    note.isChordTone -> onSecondaryContainer
                                    else -> onTertiaryContainer
                                }
                                drawCircle(color = bg, radius = dotRadius, center = Offset(cx, y))
                                if (isSelectedUnison) {
                                    drawCircle(
                                        color = highlightRingColor,
                                        radius = dotRadius + 3.5f,
                                        center = Offset(cx, y),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5f),
                                    )
                                }
                                val label = when (noteLabelMode) {
                                    NoteLabelMode.NOTE_NAME -> note.noteName
                                    NoteLabelMode.DEGREE -> note.degreeLabel.ifEmpty { note.noteName }
                                    NoteLabelMode.INTERVAL -> note.intervalLabel.ifEmpty { note.noteName }
                                    NoteLabelMode.FINGER -> note.finger?.toString() ?: note.noteName
                                }
                                notePaint.color = fg.toArgb()
                                drawContext.canvas.nativeCanvas.drawText(
                                    label,
                                    cx,
                                    y + notePaint.textSize * 0.36f,
                                    notePaint,
                                )
                            } else if (isSelectedUnison) {
                                // Unison pitch tapped on staff that is outside current scale box
                                drawCircle(
                                    color = highlightRingColor.copy(alpha = 0.25f),
                                    radius = dotRadius,
                                    center = Offset(cx, y),
                                )
                                drawCircle(
                                    color = highlightRingColor,
                                    radius = dotRadius,
                                    center = Offset(cx, y),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
                                )
                            }
                        }

                        // Subtle outer border
                        drawRect(
                            color = outlineColor.copy(alpha = 0.3f),
                            topLeft = Offset(0f, 0f),
                            size = size,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f),
                        )
                    }
                }
            }

            // Visible draggable horizontal scrollbar for desktop / Googlebook parity
            if (scrollState.maxValue > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalScrollbarTrack(scrollState = scrollState)
            }
        }
    }
}
