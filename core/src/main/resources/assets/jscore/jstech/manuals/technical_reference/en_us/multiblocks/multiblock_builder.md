---
section: multiblocks
order: 11
icon: jscore:multiblock_builder
covers: [jscore:multiblock_builder]
---
# Multiblock Builder

## What it is

A handheld instrument that builds a multiblock for you, block by block, from the blocks you have. It says what it will place and how much of each you have, and asks what goes where a place takes several blocks. It needs no energy.

![The Multiblock Builder](item:jscore:multiblock_builder)

> [!DEFINE] Multiblock
> A machine or a building made of many blocks in a set shape, which works as one once every block is in place. One of its blocks, the terminal, runs it.

## What it is for

Building a large multiblock without placing every block of it by hand. It makes no blocks: you bring them all, and it places them right.

## How to get it

Make it at the Crafting Table, of copper, glass, redstone and an iron ingot.

```recipes
type: minecraft:crafting
making: jscore:multiblock_builder
```

## How to use it

1. Place the multiblock's terminal, then use the builder on it: it is aimed at it, and its display shows what is missing and what you have. Or use it on a Structure Projector showing the multiblock ([](jscore:structure_projector)): it builds it where the projector shows it, terminal and all, which is the way for a terminal that stands off the ground.
2. On the CHOICES page, choose with the arrows what goes where a place takes several blocks.
3. On the SOURCE page, choose where the blocks come from: your inventory, or your network's storage when you carry a tablet or a phone of J's Computers that reaches it ([the portables](jsc:portables)).
4. On the BUILD page, press OK. It first takes out whatever stands where the multiblock must stay empty or where another block goes, from the top down, and gives the blocks back to you. Then it builds, five blocks a second, as you would place them.
5. Stay within 32 blocks of it until it says BUILT. HOLD holds it and carries it on.
6. SHOW shows the multiblock's ghosts while you hold the builder; LIGHT lights its display.

## What can go wrong

> [!PROBLEM] It says it aims at no multiblock it knows.
> The block is not a multiblock's terminal, or the projector shows nothing. Use it on the terminal itself, or choose the multiblock on the projector.

> [!PROBLEM] It says that the multiblock would stand sunk into the ground.
> This terminal goes higher in its shape than where you placed it. The display names the place where it goes: move the terminal there, or build from a Structure Projector.

> [!PROBLEM] It stops with a reason.
> You ran out of a block, walked too far away, a place is protected, or something it cannot move is in the way, as bedrock. Its display says which; fix it and press OK again.
