package com.muffledcry.guitartrainer.domain

data class SheetTechniqueMark(val pitch: SheetPitch, val mark: String)
data class SheetTechniqueGuide(val marks: List<SheetTechniqueMark>, val guidance: String)

/**
 * Suggested playable right-hand actions for the selected guitar fingering.
 * These are practice suggestions, never source-authored fingerings or
 * instructions to change the imported pitches or timing.
 */
object SheetRightHandGuide {
    fun forFrame(piece: SheetPiece, index: Int, style: RightHandStyle): SheetTechniqueGuide {
        val event = piece.notes.getOrNull(index) ?: return SheetTechniqueGuide(emptyList(), "")
        if (event.isRest) return SheetTechniqueGuide(emptyList(), "Rest: leave this duration silent.")
        val attacks = event.attacks
        if (attacks.isEmpty()) return SheetTechniqueGuide(event.pitches.map { SheetTechniqueMark(it, "Hold") }, "Hold the existing notes; do not reattack.")
        val unplayable = attacks.any { it.stringIndex == null }
        val ordered = attacks.filter { it.stringIndex != null }.sortedBy { it.stringIndex }
        val previousAttacks = piece.notes.subList(0, index).count { it.attacks.isNotEmpty() }
        val stringIndices = ordered.mapNotNull { it.stringIndex }
        val contiguous = stringIndices.zipWithNext().all { (a,b) -> b == a + 1 }
        val marks = mutableMapOf<SheetPitch, String>()
        val guidance = if (style == RightHandStyle.PICK) {
            val stroke = if (previousAttacks % 2 == 0) "↓" else "↑"
            ordered.forEach { marks[it] = if (ordered.size > 1 && !contiguous) "Roll" else stroke }
            if (ordered.size > 1 && !contiguous) "Nonadjacent strings: use a controlled spread or an appropriate hybrid technique, not a single simultaneous pick stroke."
            else "Use the indicated alternate stroke; practice gently and adjust as needed for phrasing."
        } else {
            when {
                ordered.size > 4 -> {
                    ordered.forEach { marks[it] = "Roll" }
                    "More than four struck strings: use a deliberate roll or strum rather than assigning an impossible fifth finger."
                }
                ordered.size > 1 -> {
                    val fingers = if (ordered.size == 4 || (ordered.first().stringIndex ?: 5) <= 2)
                        listOf("P", "I", "M", "A") else listOf("I", "M", "A")
                    ordered.forEachIndexed { i, pitch -> marks[pitch] = fingers[i] }
                    "Play the assigned fingers together; P thumb, I index, M middle, A ring."
                }
                else -> {
                    ordered.firstOrNull()?.let { pitch ->
                        marks[pitch] = if ((pitch.stringIndex ?: 5) <= 2) "P" else if (previousAttacks % 2 == 0) "I" else "M"
                    }
                    "Use the thumb on bass strings and alternate index/middle for single-note treble practice."
                }
            }
        }
        return SheetTechniqueGuide(event.pitches.map { pitch ->
            SheetTechniqueMark(pitch, when {
                !pitch.attack -> "Hold"
                pitch.stringIndex == null -> "Unmapped"
                else -> marks[pitch] ?: "Roll"
            })
        }, guidance + if (unplayable) " Some written pitches have no available guitar position; arrange them before playing." else "")
    }
}
