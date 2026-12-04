package com.willfp.ecoenchants.api.type

interface TypesManager {
    fun getTypes(): Set<EnchantType>

    fun getType(id: String): EnchantType?
}
