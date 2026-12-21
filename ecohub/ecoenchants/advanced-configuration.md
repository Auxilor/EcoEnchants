---
title: "Advanced Configuration"
sidebar_position: 3
---

Once your enchantments are working, these settings let you fine-tune how the plugin feels: how anvil costs scale, and how enchantment levels are distributed when players obtain them.

## Cost Exponent

Cost exponent is a feature of anvils, which can increase or decrease cost based on the original cost.

The formula works as follows:

```
cost = levels^exponent + repair cost
```

`levels` is the enchantment levels the anvil adds, each multiplied by the enchantment's `anvil-cost` (1 by default), and `repair cost` is the cost of any repair material used, 0 if none. So, working with an exponent of `1.02`, 25 added levels and no repair:

```
cost = 25^1.02 + 0
```

This is then **rounded** to the nearest whole number, so the cost in this example would become **27**. This formula ensures cost scaling stays fair, fun, and consistent across all levels.

### Configuration tips

Set the `cost-exponent` in your config to control difficulty:

- `0.8`: easy
- `0.9`: balanced
- `1.0`: vanilla-like
- `1.2`: harder

### Anvil cost per enchantment

Set `anvil-cost` on an enchantment to make its levels cost more in an anvil. It goes in the enchantment's own file for custom enchantments, or in its section of `vanillaenchants.yml` for vanilla ones.

```yaml
mending:
  anvil-cost: 4 # Each level of Mending counts as 4 levels in the anvil cost.
```

Use a whole number of 1 or higher. Without it, each level counts as 1. The multiplier is applied before the exponent, so with an exponent of `1.0`, a book with Mending I and Unbreaking III costs `1 x 4 + 3 = 7` levels on a new item.

`max-repair-cost` still applies to the total cost.

## Enchantment Type Bias

You might design some enchantment types (e.g. special enchantments) to be extremely rare, and require a lot of work to balance out their power.

To do this, you can bias enchantment levels according to a curve.

Let's use an enchantment called Razor for this example.

By default, Razor has 5 Levels. So, to calculate the level to apply, a random number between 0 and 1 is generated. This number is then biased according to a curve, which means that more inputs give a lower output, so for example 0.7 may become 0.1, and only extremely high inputs, such as 0.99 may become 0.6 or higher.

The "band" for each level is calculated by dividing 1 by the amount of levels. This looks like this for an enchantment with 5 levels:

| Level | Range      |
| ----- | ---------- |
| 1     | 0 - 0.2    |
| 2     | 0.21 - 0.4 |
| 3     | 0.41 - 0.6 |
| 4     | 0.61 - 0.8 |
| 5     | 0.81 - 1   |

Increasing the bias towards 1 will lead to an increased likeliness of low-level enchantments, and lowering the bias towards -1 will lead to an increased likeliness of high-level enchantments.

Loot works differently. Instead of a number between 0 and 1, loot starts from a high number between 0.7 and 1, biases it, and then picks the level randomly around the result. This means the bias lowers loot levels but never rules them out: even with a bias of 1, a 5-level enchantment found in loot is only level 1 about a third of the time.

To cap loot levels for a type, set `max-loot-level` on the type in `types.yml`. Loot levels for that type then fall between 1 and the cap, with the same spread as an enchantment that only has that many levels. For example, `max-loot-level: 1` means enchantments of that type are only ever level 1 from loot. Leave it at `-1` for no cap.

```yaml
  - id: special
    format: "<gradient:#FB57EC:#EF1DEC>"
    limit: 1
    high-level-bias: 0.7
    max-loot-level: 2 # Special enchants from loot are level 1 or 2.
    no-grindstone: false
```

## Book Items

Enchanted books can look different per enchantment type or rarity. Add `book-item` to a type in `types.yml` or a rarity in `rarity.yml`, set to an [item lookup](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system). Books then show that item's model, custom model data, glint and tooltip style.

```yaml
  - id: legendary
    display-name: "Legendary"
    book-item: "enchanted_book item_model:myserver:legendary_book" # Legendary books use a custom model.
```

The book is chosen by the first enchantment in display order. If its type and its rarity both set `book-item`, `display.book-item.priority` in `config.yml` decides which is used: `type` (the default) or `rarity`. The change is visual only: the item is still a normal enchanted book, so anvils and combining work as usual. Books that already have their own model, custom model data, glint or tooltip style are not changed.

## Types, rarities and targets

Types, rarities and targets are lists in their own files. Each entry needs an `id`, which enchantments use in `type`, `rarity` and `targets`.

**`types.yml`**, under `types`:

| Key | What it does |
| --- | --- |
| `id` | The type's ID |
| `format` | The colour or format put before enchantment names of this type |
| `limit` | The most enchantments of this type one item can have. `-1` is no limit |
| `high-level-bias` | The level bias, described above. Capped at `0.999` |
| `max-loot-level` | The highest level from loot. `-1` is no cap |
| `no-grindstone` | If true, a grindstone does not remove enchantments of this type |
| `book-item` | Optional. The look of books, described below |

**`rarity.yml`**, under `rarities`:

| Key | What it does |
| --- | --- |
| `id` | The rarity's ID |
| `display-name` | The name shown for the rarity |
| `table-chance` | The percentage chance to roll from an enchanting table |
| `minimum-level` | The lowest XP level that can roll it from an enchanting table |
| `villager-chance` | The percentage chance for a villager to offer it |
| `loot-chance` | The percentage chance for a loot chest item to have it |
| `book-item` | Optional. The look of books, described below |

**`targets.yml`**, under `targets`:

| Key | What it does |
| --- | --- |
| `id` | The target's ID |
| `display-name` | The name shown for the target |
| `items` | The items in the target, as item lookups |
| `slot` | Where the item must be for the enchantment to work: `mainhand`, `offhand`, `hands`, `helmet`, `chestplate`, `leggings`, `boots`, `armor`, `any`, a slot number from 0 to 40, or a list such as `"9, 10, 11, mainhand"` |

## Vanilla enchantments

`vanillaenchants.yml` sets how vanilla enchantments show in EcoEnchants: `name`, `description`, `placeholder` and `placeholders`, `type`, `targets`, `rarity`, `tradeable`, `discoverable`, `enchantable` and `hide-from-enchantgui`. These keys only change the display, in lore, `/enchantinfo` and the enchant GUI. They do not change how a vanilla enchantment is obtained or what it can go on.

Three keys do change the enchantment:

- `max-level` raises the highest level. Lowering it may cause problems.
- `conflicts` replaces its conflicts.
- `anvil-cost` sets how many levels each level counts as in the anvil cost.

`drag-and-drop` works the same way as on custom enchantments.

## Old enchantment configs

Enchantments from older versions that use `single-use`, `not-while-holding`, `frequency`, `consume-seeds` or `only-fully-grown` are migrated to the current format when they load.

<hr/>

## Where to go next

- **The systems being tuned:** revisit [The Gameplay](the-gameplay) for how rarity and types drive obtaining.
- **Where these options live:** the [Plugin Config](plugin-config) reference.

