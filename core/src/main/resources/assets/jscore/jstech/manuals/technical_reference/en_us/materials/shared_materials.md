---
section: materials
order: 0
icon: jscore:iron_plate
covers_family: jscore:materials
---
# Materials

## What it is

What the world is made of, which every mod of the series shares: the elements and their isotopes, alloys, minerals, the exotic forms of matter, the common fuels and the generic components. A material comes in forms: an ingot, a dust, a plate, a wire, a gear, an ore in each rock, a liquid. Its tooltip gives its symbol and, with Shift held, more.

![Iron Plate](item:jscore:iron_plate)

## What it is for

Every mod uses the same ones, so the iron plate one mod makes is the iron plate another asks for. Machines and parts are made from them. You see only the forms some mod you have installed uses, so a world with one mod of the series shows fewer than a world with all of them.

## How to get it

You start from ore: mine it, or find it as the page on veins says ([](jscore:veins)). J's Core itself smelts tin and makes bronze; everything else is made by the machines of the mods. {{table}} says which one makes each form.

Table: Where each form is made

| Form | With J's Industrial | With J's Computers |
| --- | --- | --- |
| Dust | Macerator, from ore, raw metal or an ingot | Grinder, from an ingot |
| Crushed ore | Not made | Crusher, from ore or raw metal |
| Ingot | Furnace, blast furnace or Electric Furnace, from dust | Furnace, blast furnace or Induction Furnace, from crushed ore or dust |
| Plate | Compressor, from an ingot | Rolling Mill, from an ingot |
| Wire | Draw Plate, by hand, from an ingot | Wire Drawer |

J's Industrial also has hand tools for the first plates, wire and dust: the Forge Hammer, the Draw Plate and the Mortar ([their page](jsindustrial:hand_tools)). You craft the hand tools; its machines have no recipe, and come from its creative tab. J's Computers' machines are multiblocks you craft and build ([their page](jsc:ore_and_metal_machines)).

Raw tin and tin ore smelt in the furnace and the blast furnace, as the game's raw iron and iron ore do. Three copper ingots and one tin ingot make four bronze ingots at the Crafting Table.

```recipes
type: minecraft:crafting
making: jscore:bronze_ingot
```

In creative, every material in use is in the tab J's Tech.

## How to use it

1. Do not smelt the ore straight away. Put it in a Macerator, or in a Crusher: one ore gives two dusts or two pieces of crushed ore, so you end with twice the ingots.
2. Smelt each dust or crushed ore in a furnace: one gives one ingot.
3. Press ingots in a Compressor, or roll them in a Rolling Mill: one ingot gives one plate.

## What can go wrong

> [!PROBLEM] A dust will not go into a machine.
> Only the recipes the machine knows take it. Dust is smelted, not pressed.

> [!PROBLEM] You cannot find a form another player told you of.
> No mod you have uses it, so it is not in your game. The recipes your recipe viewer shows are all there are.

> [!PROBLEM] Another mod's ingot no longer comes out of its own recipe.
> When several mods make the same material, one item stands for all of them: the game's own first, then J's Core's. Every recipe makes that one and asks for it, so nothing of yours goes to waste. The others are left out of the creative inventory and of your recipe viewer, and one you hold or pick up turns by itself into the one that is kept. A server sets all of it in `jstech-unification.toml`.
