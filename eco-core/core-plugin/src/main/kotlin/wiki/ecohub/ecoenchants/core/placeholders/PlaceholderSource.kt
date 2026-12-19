package wiki.ecohub.ecoenchants.core.placeholders

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder

/**
 * A slice's contribution to the plugin's placeholder surface. Sources are
 * registered by the composition root; they never register themselves.
 */
interface PlaceholderSource {
    fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = emptyList()
}
