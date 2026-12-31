package wiki.ecohub.ecoenchants.dragdrop.model



/** The level after dragging a book at [incoming] onto an item holding [existing]: equal levels combine. */
fun mergeDragAndDropLevel(existing: Int, incoming: Int, maxLevel: Int): Int =
    if (existing == incoming && existing < maxLevel) existing + 1 else maxOf(a = existing, b = incoming)

/** If dragging a book at [incoming] onto an item holding [existing], or null for none, raises the level. */
fun isDragAndDropUpgrade(existing: Int?, incoming: Int, maxLevel: Int): Boolean =
    existing == null || mergeDragAndDropLevel(existing, incoming, maxLevel) > existing
