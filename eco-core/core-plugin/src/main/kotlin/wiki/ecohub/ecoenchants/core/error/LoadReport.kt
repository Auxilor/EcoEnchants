package wiki.ecohub.ecoenchants.core.error

import wiki.ecohub.rules.holder.get
import java.util.concurrent.atomic.AtomicInteger

/**
 * Counts what every loader did so a single startup summary can report it.
 * Loaders never print the summary themselves.
 */
class LoadReport {
    private val skips = AtomicInteger(0)

    /**
     * True during eco's preliminary reload, which runs before other plugins have
     * registered their custom blocks and items, so its results are not real.
     */
    @Volatile
    var quiet: Boolean = false

    @Volatile
    private var loaded = emptyMap<String, Int>()

    fun recordSkip() {
        skips.incrementAndGet()
    }

    fun recordLoaded(category: String, count: Int) {
        loaded = loaded + (category to count)
    }

    fun reset() {
        skips.set(0)
        loaded = emptyMap()
    }

    /** One line, e.g. `Loaded 15 minion types, 10 upgrades (1 skipped)`. */
    fun summary(): String {
        val counts = loaded.entries.joinToString(", ") { "${it.value} ${it.key}" }
        val body = if (counts.isBlank()) "Loaded nothing" else "Loaded $counts"
        val skipped = skips.get()
        return if (skipped == 0) body else "$body ($skipped skipped)"
    }
}
