---
section: cables
order: 14
icon: jscore:basic_wrench
covers: [jscore:basic_wrench]
---
# Basic Wrench

## What it is

An open-ended spanner of iron, the series' shared wrench. One wrench works on the lines and the machines of every mod of the series, and never wears out.

![The Basic Wrench](item:jscore:basic_wrench)

## What it is for

Three things: setting how each end of a cable or a pipe meets the block it plugs into, setting what each face of a machine lets in and out, and taking a machine or a part away whole.

{{table}} says what each mode of an end does.

Table: The modes of an end

| Property | Value |
| --- | --- |
| Normal | As the block says: a machine's output gives, its input takes, a tank both |
| Push | The line only fills the block, and never draws from it |
| Pull | The line only draws from the block, and never fills it |
| Off | The end plugs into nothing, and joins no cable beside it |

## How to get it

Craft it of four iron ingots: two at the top corners, two down the middle.

```recipes
type: minecraft:crafting
making: jscore:basic_wrench
```

## How to use it

1. On a cable or a pipe, point at the end you want, near the block it meets, and use the wrench. Each use goes to the next mode, and the line above the hotbar says which end you set and how.
2. On a pipe or a line of items, sneak and use it to open the end's screen: there you set the mode, the priority (from -99 to 99, the highest fills first), the rate, the channel, the filter and what redstone does to the end. On any other line, sneaking goes round the modes the other way.
3. While it is in your hand, look at a pipe or a line of items: beside the crosshair you read what flows along it, which way and how much, and how the end you look at is set. It does not read energy: that is the Clamp Meter's work ([](jscore:clamp_meter)).
4. On a machine, use it on a face to change what that face does with the resource the wrench shows: in, out, both or neither. While you look at the machine, each face shows in its colour: blue in, amber out, green both, grey neither.
5. Sneak and turn the mouse wheel at the machine to show another of its resources, such as its energy or its fluids.
6. Sneak and use it on a machine to take the machine away whole: its contents, upgrades, fuse, battery, settings and the work under way go with it in its item. A pickaxe breaks it instead, and what it held falls out.
7. On a part mounted on a cable, use it to turn the part, when the part turns, and sneak and use it to take the part off.

The wrenches of other mods set a machine's faces, take it away and turn parts as this one does. The ends of a cable are set with this one.

## What can go wrong

> [!PROBLEM] Nothing changes on the cable.
> Point at the wire itself, near the end you want: a part on that face closes the end.

> [!PROBLEM] A machine neither changes nor comes away.
> It is someone else's: only its owner, or an operator, may set it up or take it.

> [!PROBLEM] A line stopped working after you used the wrench on it.
> The end may be left Off, or on Push where it has to draw. Use the wrench on it until it says Normal.

> [!SEE] jscore:cable_block, jscore:configuration_card
