<div align="center">

# EcoEnchants

**Hundreds of custom enchantments that work like vanilla ones.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoEnchants?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecoenchants)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoEnchants/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoEnchants/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/7666?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoEnchants/7666)
[![Players](https://img.shields.io/bstats/players/7666?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoEnchants/7666)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecoenchants) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Real enchantments.** Registered with the server, so other plugins see them as they see vanilla enchantments.
- **Obtained like vanilla.** Enchanting tables, villagers, loot, anvils and grindstones.
- **Make your own.** Each enchantment is one YAML file built on the eco effects system.
- **Types, rarities and targets.** Control how strong an enchantment is, how rare it is and what it goes on.
- **Anvil control.** Set how costs scale, for all enchantments or for one.
- **Translatable.** Enchantment names are separate from the item, so a rename updates every item.

## Buy

| | |
| --- | --- |
| **EcoEnchants** | [EcoHub](https://ecohub.wiki/resources/ecoenchants), [SpigotMC](https://www.spigotmc.org/resources/79573/), [BuiltByBit](https://builtbybit.com/resources/23935/), [VoxelShop](https://polymart.org/resource/490) or [McModels](https://mcmodels.net/products/16910/ecoenchants/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoEnchants and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecoenchants) covers everything. Good places to start:

- [The Gameplay](ecohub/ecoenchants/the-gameplay.md)
- [How to Make an Enchantment](ecohub/ecoenchants/how-to-make-a-custom-enchant.md)
- [Advanced Configuration](ecohub/ecoenchants/advanced-configuration.md)
- [Commands and Permissions](ecohub/ecoenchants/commands-and-permissions.md)
- [Plugin Config](ecohub/ecoenchants/plugin-config.md)
- [PlaceholderAPI](ecohub/ecoenchants/placeholderapi.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoEnchants
cd EcoEnchants
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoEnchants:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoEnchants is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
