package wiki.ecohub.ecoenchants.core.error

import wiki.ecohub.config.ViolationContext

/**
 * Handed to a loader for one config file. Every rejected value goes through here:
 * skipping without reporting is not permitted, because a typo that silently
 * deletes behaviour is indistinguishable from working config.
 */
class LoadContext(
    /**
     * Exposed so loaders can hand it to libreforge's own compilers.
     *
     * Constructing a fresh one instead would report violations against the wrong
     * file, which is worse than not reporting them at all.
     */
    val violationContext: ViolationContext,
    private val report: LoadReport
) {
    /**
     * Skips a config that is not for this server, such as one past a limit or for a
     * switched-off feature. Counted apart from violations, because nothing is broken.
     *
     * @return null, so callers can `return context.skip()`.
     */
    fun <T> skip(): T? {
        report.recordSkip()
        return null
    }
}
