package com.willfp.ecoenchants.dragdrop

internal fun isDragAndDropUpgrade(existing: Int?, incoming: Int, maxLevel: Int): Boolean =
    existing == null || mergeDragAndDropLevel(existing, incoming, maxLevel) > existing

fun mergeDragAndDropLevel(existing: Int, incoming: Int, maxLevel: Int): Int {
    return if (existing == incoming && existing < maxLevel) {
        existing + 1
    } else {
        maxOf(existing, incoming)
    }
}
