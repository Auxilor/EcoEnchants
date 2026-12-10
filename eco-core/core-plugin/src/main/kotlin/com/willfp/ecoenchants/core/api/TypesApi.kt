package com.willfp.ecoenchants.core.api

import com.willfp.ecoenchants.api.type.EnchantType
import com.willfp.ecoenchants.api.type.TypesManager
import com.willfp.ecoenchants.types.service.TypeService

class TypesApi(private val types: TypeService) : TypesManager {
    override fun getTypes(): Set<EnchantType> = types.all()

    override fun getType(id: String): EnchantType? = types.get(id)
}
