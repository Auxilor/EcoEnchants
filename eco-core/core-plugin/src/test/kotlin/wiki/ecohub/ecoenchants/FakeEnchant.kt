package wiki.ecohub.ecoenchants

import wiki.ecohub.ecoenchants.enchants.model.EnchantObtaining
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.rarities.service.EnchantmentRarity
import wiki.ecohub.ecoenchants.targets.service.EnchantmentTarget
import wiki.ecohub.ecoenchants.types.service.EnchantmentType
import org.bukkit.enchantments.Enchantment
import wiki.ecohub.config.Config

private const val NOT_USED = "not used in these tests"

/** An enchantment with only a config, for tests of what reads it. */
internal fun fakeEnchant(values: Map<String, Any?> = emptyMap()): EcoEnchantLike = object : EcoEnchantLike {
    override val config: Config = FakeConfig(values)
    override val maximumLevel: Int = 5
    override val enchantment: Enchantment get() = throw UnsupportedOperationException(NOT_USED)
    override val rawDisplayName: String = "fake"
    override val nameTranslationKey: String? = null
    override val type: EnchantmentType get() = throw UnsupportedOperationException(NOT_USED)
    override val enchantmentRarity: EnchantmentRarity get() = throw UnsupportedOperationException(NOT_USED)
    override val targets: Set<EnchantmentTarget> = emptySet()
    override val obtaining: EnchantObtaining get() = throw UnsupportedOperationException(NOT_USED)
}
