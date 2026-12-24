---
section: world
order: 13
icon: jscore:atmosphere_detector
covers: [jscore:atmosphere_detector]
---
# Atmosphere Detector

## What it is

A gauge for the air: it reads the air round it, a sealed room's or the open air's, and shows what it is made of, its pressure and the room it stands in. It needs no energy.

![The Atmosphere Detector](item:jscore:atmosphere_detector)

## What it is for

Knowing whether a room can be breathed before you take your helmet off, and finding where a room leaks its air. You need it where the air outside will not do, on the Moon, on Mars or aboard a starship of J's Space. In the Overworld it reads plain air.

> [!DEFINE] Sealed room
> A space walled in on every side by blocks that hold air. It keeps its own air: filled with oxygen it can be breathed on the Moon; a hole in it lets its air out.

> [!DEFINE] Kilopascal
> The unit of pressure on the display, kPa. The air at sea level presses at about 101 kPa; a breath needs oxygen at more than 16 kPa of it.

Whole solid blocks and glass hold air, and so does a shut door. Slabs, stairs, fences and an open door let it through. A space larger than 16,384 blocks counts as the open air, unless the server sets another size.

{{table}} says how to read the air.

Table: What the air does to you

| The air | What it does |
| --- | --- |
| Oxygen over 16 kPa | Fine to breathe |
| Oxygen under 16 kPa | You suffocate |
| Oxygen over 50 kPa | It poisons you slowly |
| Carbon dioxide over 1% | A headache |
| No air | Vacuum: you suffocate |

## How to get it

It has no recipe. Take it from the creative tab J's Tech.

## How to use it

1. Place it in the room, or in its wall: a detector in a wall reads the room beside it.
2. Use it to open its screen. THE AIR lists each gas and its share, the pressure, and whether it is falling or rising.
3. THE ROOM draws the room from above, its leaks marked, with its size and how many leaks it has. It says OPEN AIR when no room holds it.
4. Press SHOW to see the room outlined round you, its leaks lit, while you walk it; press it again to stop.
5. Close every leak, and wait until the pressure reads STEADY. Only then take your helmet off.

## What can go wrong

> [!PROBLEM] The HYPOXIA lamp is lit.
> There is too little oxygen to breathe: fill the room with oxygen, or keep your helmet on.

> [!PROBLEM] The LEAKING lamp is lit.
> The room loses its air somewhere: show it in the world and close the leaks lit, a missing block, an open door or a slab where a whole block should be.

> [!PROBLEM] The VACUUM lamp is lit.
> There is no air at all: the room is open to space, or was never filled.

> [!PROBLEM] It says OPEN AIR in a room you closed.
> There is a way out of it you did not see, such as a slab in the roof, or the room is larger than the server allows.
