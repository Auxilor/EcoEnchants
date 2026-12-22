package wiki.ecohub.ecoenchants.core.api

import wiki.ecohub.ecoenchants.api.type.EnchantType
import wiki.ecohub.ecoenchants.api.type.TypesManager
import wiki.ecohub.ecoenchants.types.service.TypeService

class TypesApi(private val types: TypeService) : TypesManager {
    override fun getTypes(): Set<EnchantType> = types.all()

    override fun getType(id: String): EnchantType? = types.get(id)
}
