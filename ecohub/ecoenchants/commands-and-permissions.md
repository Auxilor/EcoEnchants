---
title: "Commands and Permissions"
sidebar_position: 4
---

Every command and its permission node is listed below. Permissions follow the `ecoenchants.command.<name>` pattern. `/ecoenchants`, `/ecoenchants gui`, `/ecoenchants toggledescriptions` and `/enchantinfo` are for everyone by default; the rest are for operators.

| Command                                                          | Description                                                             | Permission                               |
|------------------------------------------------------------------|-------------------------------------------------------------------------|------------------------------------------|
| `/ecoenchants reload`                                            | Reload the plugin configs (adding new enchantments requires re-logging) | `ecoenchants.command.reload`             |
| `/enchant <enchant> [level]`                                     | Enchant the held item. Level defaults to 1, and 0 or below removes the enchantment. From the console: `/enchant <player> <enchant> [level]` | `ecoenchants.command.enchant`            |
| `/enchantinfo <enchant> [level]`                                 | Open the enchant info GUI for an enchantment, by its display name (not its ID), at an optional level | `ecoenchants.command.enchantinfo`   |
| `/ecoenchants gui`                                               | Open the enchantment GUI                                                | `ecoenchants.command.gui`                |
| `/ecoenchants givebook <player> <enchant:level,...> [amount]` | Give a player an enchanted book with the listed enchantments (vanilla or custom, level defaults to 1) | `ecoenchants.command.givebook` |
| `/ecoenchants giverandombook <player> [type/rarity/all] [min] [max] [include-vanilla]` | Give a player a random enchanted book. Set `include-vanilla` to `true` to also pick from vanilla enchantments | `ecoenchants.command.giverandombook`     |
| `/ecoenchants toggledescriptions`                                | Let players toggle enchantment descriptions                             | `ecoenchants.command.toggledescriptions` |

### Additional permissions

| Permission                   | Description                                                                                   |
|------------------------------|-----------------------------------------------------------------------------------------------|
| `ecoenchants.fromtable.<id>` | Permission to allow an enchantment to be obtained from an enchanting table (given by default) |
| `ecoenchants.anvil.color`    | Use colour codes when renaming items in an anvil                                              |
| `ecoenchants.seehidden`      | See enchantments with `hide-from-enchantgui: true` in the GUI and `/enchantinfo`              |

`ecoenchants.command.*` grants every command, `ecoenchants.anvil.*` every anvil perk, `ecoenchants.fromtable.*` every enchantment from the table, and `ecoenchants.*` all of these.

<hr/>

## Where to go next

- **Make an enchantment to use these on:** the [How to Make an Enchantment](how-to-make-a-custom-enchant) guide.
- **Configure the plugin:** every option in the [Plugin Config](plugin-config).
- **Placeholders:** the [PlaceholderAPI](placeholderapi) placeholders.
