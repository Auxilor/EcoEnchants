package wiki.ecohub.ecoenchants.enchants.integration.holders

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.HolderChange
import wiki.ecohub.rules.holder.ProvideContext
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.ScopedHolderProvider
import wiki.ecohub.rules.holder.get

/**
 * Provides enchantment holders, except in worlds EcoEnchants is disabled in.
 *
 * Registered in place of a generic lambda so that libreforge stores its answers and asks it with
 * signal scopes, letting the finder re-check only the items that changed.
 */
class EnchantHolderProvider(
    private val plugin: EcoPlugin,
    finder: EnchantFinder
) : ScopedHolderProvider {
    private val finder = finder.toHolderProvider()

    override val id: String
        get() = finder.id

    override val invalidatedBy: Set<HolderChange>
        get() = finder.invalidatedBy

    override fun maxAge(dispatcher: Dispatcher<*>): Int? =
        finder.maxAge(dispatcher)

    override fun provide(dispatcher: Dispatcher<*>): Collection<ProvidedHolder> {
        if (plugin.isDisabledFor(dispatcher)) {
            return emptyList()
        }

        return finder.provide(dispatcher)
    }

    override fun provide(context: ProvideContext): Collection<ProvidedHolder> {
        if (plugin.isDisabledFor(context.dispatcher)) {
            return emptyList()
        }

        return (finder as? ScopedHolderProvider)?.provide(context)
            ?: finder.provide(context.dispatcher)
    }
}
