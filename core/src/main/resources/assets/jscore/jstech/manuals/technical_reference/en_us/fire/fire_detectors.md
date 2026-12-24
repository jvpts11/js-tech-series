---
section: fire
order: 27
icon: jscore:smoke_detector
covers: [jscore:smoke_detector, jscore:heat_detector]
---
# Fire Detectors

## What it is

Two detectors you hang under a ceiling: a Smoke Detector sees the smoke that rises to it, a Heat Detector feels the air reach 57 °C. Their lamp lights while they call. They need no energy.

## What it is for

Raising the alarm, or setting off anything you wire to them with redstone, when a fire starts: a bell, a lamp, a door.

> [!DEFINE] Obscuration
> How much of the light the smoke takes away, in percent. A Smoke Detector calls at 10%.

## How to get it

They have no recipe. Take them from the creative tab J's Tech.

## How to use it

1. Place one against the underside of a full block, over what might burn. It hangs from that block and falls off with it.
2. Lay redstone from any of its sides to what should answer. While it calls, it gives a full signal of 15 on every side.
3. Try it: light a fire under it, and see its lamp light and the redstone answer.

Each one tells whether there is a fire, or how much smoke or heat it reads. Sneak and use a [Signal Probe](jscore:signal_probe) on it to choose.

Pick the Smoke Detector for most places: it calls first, for one burning block up to 12 blocks below it and about 4 blocks to a side. Pick the Heat Detector where smoke is common, such as over a furnace room: one burning block sets it off from about 4 blocks away, and a larger fire from farther.

## What can go wrong

> [!PROBLEM] It never calls.
> Smoke rises, so a Smoke Detector sees no fire above it. Hang it higher and over the fire, or put up more than one in a wide room. A Heat Detector has to be closer still.

> [!PROBLEM] It cannot be placed.
> It hangs only from the flat underside of a block: not from stairs, glass panes or the open air.

> [!SEE] jscore:sprinkler, jscore:extinguishers
