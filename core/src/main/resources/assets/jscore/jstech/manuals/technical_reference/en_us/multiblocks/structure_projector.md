---
section: multiblocks
order: 10
icon: jscore:structure_projector
covers: [jscore:structure_projector]
---
# Structure Projector

## What it is

A projector that shows any multiblock of any mod you have in the world, before you build it: the blocks still missing as pale ghosts, a wrong block outlined in red, and above the structure how much is in place.

![The Structure Projector](item:jscore:structure_projector)

## What it is for

Building a multiblock right the first time, block by block, without counting layers from a picture.

> [!DEFINE] Ghost
> A pale, see-through block where a block of the multiblock still goes. Look at one, from up to 32 blocks away, to outline it and see which block and on which layer; plants and the projector do not stand in the way.

## How to get it

Make it at a crafting table, of iron, glass, redstone, an amethyst shard and a copper ingot. In creative, take it from the J's Tech tab.

```recipes
type: minecraft:crafting
making: jscore:structure_projector
```

## How to use it

1. Place it on the near side of where the multiblock is to stand, looking that way: it shows the multiblock beyond itself, in front of you.
2. Use it to open its screen and choose the multiblock from the list.
3. Turn it with the knob, mirror it if it allows, and show it a layer at a time with the layer's wheel, or only what is still missing.
4. Build into the ghosts: each goes as its block is placed, and the count above follows.

## What can go wrong

> [!PROBLEM] Nothing shows.
> Its switch is off, no multiblock is chosen, or you are more than 64 blocks away.

> [!PROBLEM] A block stays outlined in red.
> Another block stands there. Break it and place the one the ghost shows.

> [!PROBLEM] Blocks with no ghost, even the ground, are outlined in red.
> The multiblock must be left empty there, as a dock's pit dug into the ground: break them until nothing stands there. A multiblock sunk into the ground shows its sunk layers under the projector, the layer that stands on the ground level with it.
