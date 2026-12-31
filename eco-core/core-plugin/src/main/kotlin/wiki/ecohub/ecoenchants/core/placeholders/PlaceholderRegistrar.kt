package wiki.ecohub.ecoenchants.core.placeholders

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder

/**
 * Single owner of the plugin's entire placeholder surface. Grep here to see every
 * placeholder the plugin exposes.
 */
class PlaceholderRegistrar(
    private val plugin: EcoPlugin
) {
    fun registerAll(sources: List<PlaceholderSource>) {
        for (source in sources) {
            for (placeholder in source.externalPlaceholders(plugin)) {
                (placeholder as? RegistrablePlaceholder)?.register()
            }
        }
    }
}
