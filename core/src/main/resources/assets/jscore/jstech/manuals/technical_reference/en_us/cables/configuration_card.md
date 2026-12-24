---
section: cables
order: 15
icon: jscore:configuration_card
covers: [jscore:configuration_card]
---
# Configuration Card

## What it is

A card that remembers how a machine is set up. You set one machine up by hand, copy it to the card, and paste it into the others.

![The Configuration Card](item:jscore:configuration_card)

## What it is for

Setting up many machines alike: a row of Electric Furnaces, a wall of Macerators. It works on the machines of every mod of the series. {{table}} says what goes with it.

Table: What it carries

| Property | Value |
| --- | --- |
| Sides | What each face does with each resource, and what the machine pushes and pulls by itself, through which filter |
| Redstone | How the machine answers redstone, and what a comparator reads of it |
| Locks and recipe | Its input slots' locks and the recipe picked, for a machine of the same kind only |

It carries no items, no upgrades and no energy: only the settings.

## How to get it

Craft it at the Crafting Table of a sheet of paper, a redstone dust and a gold nugget, in any order.

```recipes
type: minecraft:crafting
making: jscore:configuration_card
```

## How to use it

1. Sneak and use it on the machine you set up. The line above the hotbar says it copied the setup, and the card's tooltip says whose it holds.
2. Use it on another machine to paste it: whole into one of the same kind, what fits into another.
3. To paste into many at once, use it on a block that is not a machine, then on the opposite corner of a box. Every machine in the box takes the setup, and the line above the hotbar says how many did.
4. Sneak and use it in the air, or on a block that is not a machine, to blank it. Copying another machine also takes the place of what it held.

## What can go wrong

> [!PROBLEM] It says that the card holds no setup.
> You used it without sneaking, and it is blank. Sneak and use it on the machine to copy first.

> [!PROBLEM] A machine takes nothing.
> It is someone else's, or it has none of the resources copied: copy from a machine of the same kind.

> [!PROBLEM] Pasting over a box does nothing.
> The box holds more than 4,096 blocks: mark a smaller one.

> [!SEE] jscore:basic_wrench
