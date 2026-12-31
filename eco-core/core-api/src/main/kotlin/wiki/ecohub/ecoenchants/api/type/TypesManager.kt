package wiki.ecohub.ecoenchants.api.type

/** The types loaded from `types.yml`. */
interface TypesManager {
    /** Every loaded type. */
    fun getTypes(): Set<EnchantType>

    /** The type with this [id]; null when there is none. */
    fun getType(id: String): EnchantType?
}
