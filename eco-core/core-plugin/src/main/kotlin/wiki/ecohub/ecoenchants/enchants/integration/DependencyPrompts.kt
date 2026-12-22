package wiki.ecohub.ecoenchants.enchants.integration

import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Logger

/** Counts enchantments skipped for a missing plugin, so one warning per plugin is logged after a reload. */
class DependencyPrompts(private val logger: Logger) {
    private val prompts = ConcurrentHashMap<String, Int>()

    fun record(plugins: Set<String>) {
        for (pluginName in plugins) {
            prompts.merge(pluginName, 1, Int::plus)
        }
    }

    fun send() {
        for ((pluginName, amount) in prompts) {
            logger.warning("$amount enchantments were not loaded because they need $pluginName to be installed!")
            logger.warning(
                "Either download $pluginName or delete the folder at " +
                    "/plugins/EcoEnchants/enchants/${pluginName.lowercase()} to remove this message"
            )
        }

        prompts.clear()
    }
}
