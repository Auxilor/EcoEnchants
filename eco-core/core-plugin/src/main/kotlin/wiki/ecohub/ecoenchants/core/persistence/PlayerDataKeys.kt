package wiki.ecohub.ecoenchants.core.persistence

import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/** Every player data key EcoEnchants stores. */
class PlayerDataKeys {
    val descriptionsEnabled = PersistentDataKey(
        NamespacedKeyUtils.create(namespace = "ecoenchants", key = "descriptions_enabled"),
        PersistentDataKeyType.BOOLEAN,
        true
    )
}
