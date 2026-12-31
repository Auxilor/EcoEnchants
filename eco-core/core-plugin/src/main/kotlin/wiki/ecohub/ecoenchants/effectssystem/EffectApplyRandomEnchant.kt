package wiki.ecohub.ecoenchants.effectssystem

import org.bukkit.Material
import org.bukkit.Registry
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import org.bukkit.inventory.meta.ItemMeta
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoenchants.enchants.service.ApplicabilityService
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.enchants.service.removeEnchantsReplacedBy
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectApplyRandomEnchant(
    private val enchantService: EnchantService,
    private val applicability: ApplicabilityService
) : Effect<NoCompileData>("apply_random_enchant") {
    override val description = "Applies a random enchantment to the triggering item, " +
        "optionally restricted by type, rarity, or enchant list."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "If types, rarities, and enchants are all left empty, any enchantment can be chosen.",
        "If allow_unsafe is false, only enchantments that the item can normally receive will be chosen."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        optional(
            "types",
            description = "If not empty, only enchantments belonging to these enchantment types can be chosen.",
            type = ArgType.STRING_LIST,
            default = "[]"
        )
        optional(
            "rarities",
            description = "If not empty, only enchantments with these rarities can be chosen.",
            type = ArgType.STRING_LIST,
            default = "[]"
        )
        optional(
            "enchants",
            description = "If not empty, only enchantments with these IDs can be chosen.",
            type = ArgType.ENCHANTMENT_LIST,
            default = "[]"
        )
        optional(
            "allow_unsafe",
            description = "If true, enchantments that wouldn't normally be allowed on the item " +
                "(e.g. exceeding level caps or conflicting enchantments) can still be chosen.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.item?.takeIf { data.player != null }
        val enchant = item?.let { randomEnchant(config, it) }
        val meta = enchant?.let { item.itemMeta }

        if (enchant != null && meta != null) {
            applyEnchant(item, meta, enchant)
        }

        return enchant != null && meta != null
    }

    private fun randomEnchant(config: Config, item: ItemStack): EcoEnchantLike? {
        val types = config.getStrings("types").map { it.lowercase() }.toSet()
        val rarities = config.getStrings("rarities").map { it.lowercase() }.toSet()
        val enchants = config.getStrings("enchants").map { it.lowercase() }.toSet()

        val allowUnsafe = config.getBool("allow_unsafe")

        return Registry.ENCHANTMENT.asSequence()
            .map { enchantService.wrap(it) }
            .filter { types.isEmpty() || it.type.id.lowercase() in types }
            .filter { rarities.isEmpty() || it.enchantmentRarity.id.lowercase() in rarities }
            .filter { enchants.isEmpty() || it.enchantment.key.key in enchants }
            .filter { allowUnsafe || applicability.canEnchantItem(it, item) }
            .toList()
            .randomOrNull()
    }

    private fun applyEnchant(item: ItemStack, meta: ItemMeta, enchant: EcoEnchantLike) {
        val level = NumberUtils.randInt(min = 1, max = maxOf(a = 1, b = enchant.maximumLevel))

        val isNew = if (item.type == Material.ENCHANTED_BOOK && meta is EnchantmentStorageMeta) {
            !meta.hasStoredEnchant(enchant.enchantment).also {
                meta.addStoredEnchant(enchant.enchantment, level, true)
            }
        } else {
            !meta.hasEnchant(enchant.enchantment).also {
                meta.addEnchant(enchant.enchantment, level, true)
            }
        }

        if (isNew) {
            meta.removeEnchantsReplacedBy(listOf(enchant.enchantment))
        }

        item.itemMeta = meta
    }
}
