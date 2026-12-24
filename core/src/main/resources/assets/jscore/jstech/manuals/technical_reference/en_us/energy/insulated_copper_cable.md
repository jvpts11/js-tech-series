---
section: energy
order: 5
icon: jscore:insulated_copper_cable
covers: [jscore:insulated_copper_cable]
---
# Insulated Copper Cable

## What it is

The basic cable that carries energy: copper in black rubber, laid like every cable of the series in the shared cable block ([](jscore:cable_block)).

![Insulated Copper Cable](item:jscore:insulated_copper_cable)

## What it is for

Carrying energy from what makes or keeps it to what spends it, block to block. It carries FE to any mod's machine. In a world whose owner turned J's Energy on, it is that energy's low voltage line instead, and a machine that takes FE alone needs a converter between the two ([](jscore:fe_converters)).

Table: What it carries

| Property | Value |
| --- | --- |
| Voltage | Low, 400 V |
| Most it carries | 10 kW, 500 J a tick |
| What it loses | A tenth of what it carries over a hundred blocks |

A joule is one FE, so that is 500 FE a tick: two Coal Generators of J's Industrial fill one line.

## How to get it

Craft six at the Crafting Table of a row of copper ingots between two rows of dried kelp.

```recipes
type: minecraft:crafting
making: jscore:insulated_copper_cable
```

## How to use it

1. Lay it from a generator or a battery to a machine. It plugs into them by itself, on any face that takes or gives energy.
2. Keep it short: a longer line loses more on the way.
3. To see what it carries, clamp the Clamp Meter on it ([](jscore:clamp_meter)).

## What can go wrong

> [!PROBLEM] The machine at the end gets less than it needs.
> The line carries 10 kW at most, and loses some on the way. Lay a second line, dyed in another colour so that the two do not join, or keep it shorter.

> [!PROBLEM] The machine at the end gets nothing.
> Look at both ends: a cable with no plug against the block was laid beside a face that takes no energy, or its end was set to Off with the wrench ([](jscore:basic_wrench)).

> [!SEE] jscore:lead_acid_battery_bank
