---
section: energy
order: 6
icon: jscore:lead_acid_battery_bank
covers: [jscore:lead_acid_battery_bank]
---
# Lead-Acid Battery Bank

## What it is

The basic battery, a block that stores energy: cells of lead plates in acid, in a steel case, at low voltage.

![The Lead-Acid Battery Bank](item:jscore:lead_acid_battery_bank)

## What it is for

Keeping energy for when nothing makes it, and smoothing what a line carries: it fills while the generators make more than the machines spend, and gives it back when they make less.

Table: What it keeps

| Property | Value |
| --- | --- |
| Store | 50 MJ |
| Takes and gives | 10 kW, 500 J a tick |
| Voltage | Low, 400 V |

A joule is one FE, so a full bank holds 50,000,000 FE: a line at its full 10 kW empties it in about an hour and twenty minutes.

## How to get it

Craft it at the Crafting Table of four iron ingots at the corners, a copper ingot above and below a water bucket, and redstone at its sides.

```recipes
type: minecraft:crafting
making: jscore:lead_acid_battery_bank
```

## How to use it

1. Place it and lay an Insulated Copper Cable from it to the line ([](jscore:insulated_copper_cable)). It takes what the line has spare and gives it back when the line runs short.
2. The gauge on its sides shows how full it is, in four steps. For the exact amount, clamp the Clamp Meter on it, or look at it with Jade installed ([](jscore:clamp_meter)).
3. Break it with a pickaxe to move it: its charge goes with it, and its tooltip says how much.
4. To store more, put more banks on the same line.

```scene
{"balloons": [{"number": 1, "part": {"x": 0, "y": 0, "z": 0}, "text": "A Lead-Acid Battery Bank"}, {"number": 2, "part": {"x": 2, "y": 0, "z": 0}, "text": "Insulated Copper Cable", "detail": "Cables beside each other of the same line join."}, {"number": 3, "part": {"x": 4, "y": 0, "z": 0}, "text": "A second bank on the same line"}], "blocks": [{"state": "jscore:lead_acid_battery_bank[charge=3,facing=north]", "x": 0, "y": 0, "z": 0}, {"state": "jscore:cable", "x": 1, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,4144,0]}"}, {"state": "jscore:cable", "x": 2, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,48,0]}"}, {"state": "jscore:cable", "x": 3, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,8240,0]}"}, {"state": "jscore:lead_acid_battery_bank[charge=3,facing=north]", "x": 4, "y": 0, "z": 0}], "caption": "Two battery banks on one line of Insulated Copper Cable. Drag it to see the back.", "height": 120}
```

## What can go wrong

> [!PROBLEM] It neither charges nor gives.
> It takes and gives through any face, but it does not push its energy into a block that only touches it. Lay a cable between them.

> [!PROBLEM] It never fills.
> The machines on the line spend all the generators make. Add a generator, or turn some machines off.
