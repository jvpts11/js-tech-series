---
section: starships
order: 8
icon: jsspace:ship_pad
covers: [jsspace:ship_pad, jsspace:ship_pad_plate, jsspace:ship_pad_truss, jsspace:ship_pad_step, jsspace:ship_pad_mast]
---
# Ship Landing Pad

## What it is

A raised round pad where a starship sets down at a base, found and flown to by its autopilot. Its deck of Ship Pad Plates is twenty-one blocks across, three blocks up on a truss of Ship Pad Truss blocks, with a stair of Ship Pad Steps down one side and a Ship Pad Light Mast six blocks tall at each of four corners. Its terminal, the Ship Landing Pad, is a pedestal on the deck by the stair's head.

Formed, its blocks merge into the pad drawn whole: the touchdown ring, the hazard band and the yellow cross on the deck, flush cyan lights round the rim, floodlights and red lamps on the masts, lit in the dark.

It has a second build, flat on the ground: an octagon of Ship Pad Plates as wide, ten blocks out from the middle along each side and fourteen along a diagonal, its terminal on the plates where the raised deck has it. Formed, it is painted and lit round its edge the same way.

## What it is for

Bringing a ship down at a base on its LAND autopilot. A pad its pilot may use is found from 512 blocks away, and the ship sets down on the deck's middle, whichever way the pad was built. From orbit, the pad is one of the places the ship's DEST page offers to come down onto.

Rocket stages land on [another platform](jsspace:landing_platform), not on this one.

## How to get it

From the creative menu, J's Space tab.

## How to use it

```multiblock
id: jsspace:ship_pad
caption: The Ship Landing Pad, built
height: 120
```

1. Build the truss two blocks high: a column under the middle and a ring of braced posts round it. For the flat build, lay the octagon of plates on the ground instead and go on at step 3.
2. Lay the deck on it, the stair down from its edge and the masts on its rim. J's Core's [Structure Projector](jscore:structure_projector) shows every block, and a [Multiblock Builder](jscore:multiblock_builder) used on the projector builds the pad, its terminal last.
3. Place the terminal on the deck by the stair's head. Whoever places it owns the pad.
4. To share it, its owner turns the key switch on the terminal's Protection tab, to their team or to everyone.
5. Within 512 blocks, press [[J]] at a ship's helm for LAND ([flying a ship](jsspace:flying_a_ship)). The ship flies over high, slows as it nears and comes down hovering over the middle.

## What can go wrong

> [!PROBLEM] LAND does not take the pad.
> It is not formed, it is in another world or more than 512 blocks away, you may not use it, or another ship stands on it.

> [!PROBLEM] The pad does not form.
> A block is missing or wrong. The Structure Projector shows which.

> [!CAUTION]
> A pad taken apart, or its terminal broken, is no longer found by LAND.
