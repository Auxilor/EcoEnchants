---
title: "How to Make an Enchantment"
sidebar_position: 2
---

EcoEnchants lets you build your own enchantments entirely from config, with no code and no compiling. Every enchantment is a single YAML file describing **how it looks**, **how it's obtained**, and **what it does**. This page covers making one from scratch.

## Quick start

1. Open the `EcoEnchants/enchants/` folder in your server files.
2. Create a new file, e.g. `lifesteal.yml`. **The file name becomes the enchantment's ID.**
3. Paste in an enchantment config (copy `_example.yml` as a starting point).
4. Run `/ecoenchants reload`, then **re-log**. Adding *new* enchantments requires reconnecting; editing existing ones only needs a reload.
5. Give it to yourself with `/enchant lifesteal 1` while holding a valid item.
6. Run `/enchantinfo <display name>`, e.g. `/enchantinfo Lifesteal`, to confirm the name, description, and placeholders render correctly.

:::tip
`_example.yml` is included as a reference and is **never loaded**, so rename or copy it to make a real enchantment. You can also organise enchantments into subfolders inside `enchants/`, and they'll still load.
:::

## Naming and IDs

The **file name (without `.yml`) is the enchantment's ID**. So `razor.yml` has the ID `razor`.

That ID is what you use in commands (`/enchant razor 3`) and in the [Item Lookup System](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system).

:::warning ID rules
IDs may only contain **lowercase letters, numbers, and underscores** (`a-z`, `0-9`, `_`). No spaces, capitals, or hyphens.
:::

## The structure of an enchantment

A config has four logical parts, top to bottom:

| Part | What it controls |
| --- | --- |
| **Display** | The name, description, and type shown to players |
| **Mechanics** | What it goes on, conflicts, requirements, rarity, max level |
| **Obtaining** | Whether players can trade, find, or enchant for it |
| **Effects** | The actual functionality, i.e. what the enchantment *does* |

The rest of this page covers each part in detail. Here's a complete example with everything in place:

```yaml
# === Display: what the player sees ===
display-name: "Example" # In-game name of the enchantment.
description: # Lore shown under the enchantment.
  - "Gives a &a%placeholder%%&8 bonus to damage"
placeholder: "%level% * 20" # Value injected wherever %placeholder% appears.
placeholders: # Extra named placeholders (optional).
  example: "%level% * 800" # Used as %example% in the description.
type: normal # Enchantment type, from types.yml.

# === Mechanics: where it goes and how it relates to others ===
targets: # Item groups it can apply to, from targets.yml.
  - sword
conflicts: # Enchantments it can't coexist with (optional).
  - sharpness
required: # Enchantments that must be present first (optional), as id[:level] [remove].
  - unbreaking
rarity: common # Rarity, from rarity.yml.
max-level: 4 # Highest obtainable level.
anvil-cost: 1 # Anvil cost per level (optional).

# === Obtaining: how players can get it naturally ===
tradeable: true # Buyable from villagers.
discoverable: true # Generates in loot chests.
# To toggle individual discovery methods instead, use a map:
# discoverable:
#   chests: true
#   fishing: true
#   mob-drops: true
#   raids: true
enchantable: true # Rolls from the enchanting table.
hide-from-enchantgui: false # Hide it from the enchant GUI and /enchantinfo.

# === Drag and drop: applying via an enchanted book (optional) ===
drag-and-drop:
  enabled: false # Lets players apply this enchantment by holding an enchanted book on their cursor and clicking an eligible item.
  price: # Same format as any other eco price.
    value: "100"
    type: coins
    display: "&a%value% coins"
  price-level-multiplier: "%level%" # Optional; %level% is the book's stored level, used as the price multiplier.

# === Effects: what the enchantment actually does ===
effects:
  - id: damage_multiplier # The effect to run.
    args:
      multiplier: "1 + 0.2 * %level%" # Effect strength, scaling with level.
    triggers:
      - melee_attack # When it fires.

conditions: [ ] # When the enchantment may activate ([ ] = always).
```

### Display

This is everything the player sees on the item and in menus.

```yaml
display-name: "Example" # In-game name. Supports color codes like &a and &8.
description: # Lore shown under the enchant. One string or a list of lines, color codes and placeholders work.
  - "Gives a &a%placeholder%%&8 bonus to damage"
placeholder: "%level% * 20" # Optional. Replaces %placeholder% in the description, good for scaling numbers.
placeholders: # Optional. Define extra named placeholders when one isn't enough.
  example: "%level% * 800" # Referenced as %example% in the description.
type: normal # Enchantment type from types.yml. Controls coloring and grouping (e.g. normal, curse, special).
name-translation-key: "" # Optional. A client translation key to use for the name instead of display-name.
```

:::info Math in placeholders
Placeholder values are **expressions**, not plain text. `%level% * 20` is evaluated, so a level-3 enchantment shows `60`. You can use `%level%` and any other available placeholders inside them.
:::

### Mechanics

This part defines where the enchantment can go and how it relates to others.

```yaml
targets: # Item groups it applies to (sword, axe, bow, armor...) from targets.yml. List as many as you like.
  - sword
conflicts: # Optional. IDs of enchantments that can't share an item with this one.
  - sharpness
required: # Optional. IDs that must already be on the item before this can apply.
  - unbreaking
rarity: common # Rarity from rarity.yml. Affects coloring and how likely it rolls randomly.
max-level: 4 # Highest level players can reach. Effects scale with %level% up to here.
anvil-cost: 1 # Optional, defaults to 1. How many levels each level counts as in the anvil cost.
dependencies: # Optional. Plugin names this enchantment needs. It does not load if any are missing.
  - WorldGuard
```

Set `conflicts` to `all` or `everything` to conflict with every other enchantment. A `type` or `rarity` that does not exist falls back to the first one defined in `types.yml` or `rarity.yml`, without a warning.

Raise `anvil-cost` to make an enchantment more expensive to apply in an anvil. See [Anvil cost per enchantment](advanced-configuration#anvil-cost-per-enchantment) for the formula.

Each `required` entry is written as `id[:level] [remove]`. The level is the minimum level the item needs (1 if left out), and `remove` takes that enchantment off the item when this one is applied, which is useful for enchantments that upgrade or replace another:

```yaml
required:
  - ambush # Ambush, any level.
  - unbreaking:3 # Unbreaking III or higher.
  - sharpness:2 remove # Sharpness II or higher, removed from the item when this enchantment is applied.
```

An enchantment marked with `remove` can also be listed under `conflicts`, so it can't be added back afterwards; it won't block applying this enchantment.

A few rules apply wherever the enchantment comes from:

- **Levels from books:** a required enchantment on the same book counts at its level on the book. In an anvil, an enchantment already on the item counts at the level it has before the merge.
- **Added at once:** a required enchantment can come from the same book or roll. If it's marked `remove`, it's still removed, so the item doesn't end up with both.
- **Book order:** with drag and drop, the order of enchantments on a book doesn't matter. An anvil goes through the book once, so the required enchantment has to come first.
- **Books keep everything:** `remove` only applies to items. Enchanted books never lose an enchantment, so merging books can't delete one. It's removed when the book is applied to an item.
- **Needed by another enchantment:** an enchantment can't be applied if it would remove something another enchantment on the item still requires.
- **Invalid entries:** an entry that can't be read logs a warning, and the enchantment can't be applied until it's fixed.

### Obtaining

These three flags control how players can get the enchantment naturally. Set any to `false` to disable that route, which is useful for admin-only or reward enchantments.

```yaml
tradeable: true # Can be bought from villagers.
discoverable: true # Can generate in loot chests.
enchantable: true # Can roll from the enchanting table.
hide-from-enchantgui: false # If true, hides this enchantment from the enchant GUI and /enchantinfo.
```

Players with `ecoenchants.seehidden` still see hidden enchantments in the GUI and `/enchantinfo`.

:::tip Admin-only enchantments
Set all three to `false` so the enchantment can only be given via `/enchant` or `/ecoenchants giverandombook`. Combine with the `ecoenchants.fromtable.<id>` permission to gate enchanting-table access per enchantment.
:::

`discoverable` can also be a map, to toggle individual discovery methods instead of all of them at once:

```yaml
discoverable:
  chests: true # Loot chests.
  fishing: true # Fishing rewards.
  mob-drops: true # Mob drop tables.
  raids: true # Raid rewards.
```

Missing sub-keys default to `true`. If `discoverable` is `false` (the plain boolean form), every method is disabled regardless of the map.

### Drag and drop

Optionally, players can apply the enchantment by holding an enchanted book on their cursor and clicking an eligible item in their own inventory, in exchange for a price:

```yaml
drag-and-drop:
  enabled: false # Off by default.
  price: # Same format as any other eco price - see the price lookup system docs.
    value: "100"
    type: coins
    display: "&a%value% coins"
  price-level-multiplier: "%level%" # Optional expression; %level% is the book's stored level, used as the price multiplier.
```

If the item already has this enchantment, applying another book of the same level bumps it by one level (up to `max-level`); a higher-level book always takes the higher level. The price is charged once per application, using the multiplier evaluated against the book's level *before* any bump.

To show players the cost, set `display.book-drag-and-drop-price.enabled` to `true` in `config.yml`. Enchanted books then show the price under each enchantment that allows drag and drop. In `/enchantinfo`, use the `%drag_and_drop_price%` placeholder.

### Effects

This is the heart of the enchantment, i.e. what it actually does.

```yaml
effects:
  - id: damage_multiplier # Which effect to run.
    args:
      multiplier: "1 + 0.2 * %level%" # Effect strength. Scales with level.
    triggers:
      - melee_attack # Event that fires the effect.

conditions: [ ] # Restrict when the enchant works ([ ] = always active).
```

Each effect has an **`id`** (what it does), **`args`** (how strongly), and **`triggers`** (when it fires). The example multiplies melee damage by `1 + 0.2 * level` every time the player lands a melee hit.

`conditions` restrict *when* the enchantment is allowed to work at all (for example, only at night, or only while sneaking). An empty list `[ ]` means "always active".

:::danger The Effects section is its own system
Effects, triggers, conditions, filters, and mutators are a shared system across all Eco plugins, with hundreds of options. They are **not** documented here, so see the dedicated guides:

- [Configuring an Effect](https://hub.auxilor.io/wiki/libreforge/configuring-an-effect) is the full effect/trigger/condition reference.
- [Configuring an Effect Chain](https://hub.auxilor.io/wiki/libreforge/configuring-a-chain) lets you string multiple effects under one trigger for advanced enchantments.

Use `%level%` as a placeholder anywhere in this section to scale with enchantment level.
:::

:::tip Single-use enchantments
To make an enchantment work once and then disappear, add the `remove_this_enchant` effect with the trigger that should use it up. This one keeps the inventory on one death, then removes itself from the item:

```yaml
effects:
  - id: keep_inventory
  - id: remove_this_enchant
    triggers:
      - death
```
:::

## Internal placeholders

These placeholders are provided by EcoEnchants and can be used in the description, `placeholder`/`placeholders`, effect args, and conditions:

| Placeholder | Value |
| --- | --- |
| `%level%` | The current level of the enchantment. Use it to make enchantments scale as the level increases. |

### `/enchantinfo` placeholders

These are separate from the placeholders above - they're only available in `enchantinfo.item.lore` in `config.yml`, not in an enchant's own `description`:

| Placeholder | Value |
| --- | --- |
| `%tradeable%` | Whether the enchantment is obtainable from villagers |
| `%discoverable%` | Whether the enchantment is obtainable through discovery (any method) |
| `%discoverable_chests%` | Whether the enchantment can be found in loot chests |
| `%discoverable_fishing%` | Whether the enchantment can be found through fishing |
| `%discoverable_mob_drops%` | Whether the enchantment can be found from mob drops |
| `%discoverable_raids%` | Whether the enchantment can be found from raids |
| `%enchantable%` | Whether the enchantment is obtainable from the enchanting table |
| `%drag_and_drop%` | Whether the enchantment can be applied by dragging an enchanted book onto an item |
| `%drag_and_drop_price%` | The drag and drop price at the shown level, or the "No" option from your language file if drag and drop is disabled |

:::tip Troubleshooting
- **Enchantment doesn't appear after reload?** It's new, so you must re-log, not just reload.
- **`%placeholder%` shows literally instead of a number?** Make sure the `placeholder` field is defined and the name matches exactly.
- **Can't apply it to your item?** Check `targets`, as the item must belong to a listed target group.
- **Effect does nothing?** Verify the effect `id` and `trigger` names against the [effects documentation](https://hub.auxilor.io/wiki/libreforge/configuring-an-effect).
:::

<hr/>

## Where to go next

- **Defaults:** study the [built-in enchantments](https://github.com/Auxilor/EcoEnchants/tree/master/eco-core/core-plugin/src/main/resources/enchants) for real, working examples.
- **Effects reference:** the [Configuring an Effect](https://hub.auxilor.io/wiki/libreforge/configuring-an-effect) guide for everything the effects section can do.