package wiki.ecohub.ecoenchants.dragdrop.model



/** The level after dragging a book at [incoming] onto an item holding [existing]: equal levels combine. */
fun mergeDragAndDropLevel(existing: Int, incoming: Int, maxLevel: Int): Int =
    if (existing == incoming) minOf(a = maxLevel, b = existing + 1) else maxOf(a = existing, b = incoming)
