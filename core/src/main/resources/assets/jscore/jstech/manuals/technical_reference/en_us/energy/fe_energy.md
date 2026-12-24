---
section: energy
order: 1
icon: minecraft:redstone
---
# Energy (FE)

## What it is

Energy is what machines and computers run on. It is counted in FE, the same unit most machine mods use, so a generator of another mod can run the machines of this series, and the other way round.

The screens of the series often say it in real units: joules (J) for an amount and watts (W) for how fast it flows. One FE is one joule, so 1 FE a tick is 20 W, and a generator of 5 kW makes 250 FE a tick.

## What it is for

A generator makes it, a cable carries it, a machine spends it while it works. A battery keeps it for later.

> [!DEFINE] Tick
> The game's beat: 20 ticks make a second. 40 FE a tick is 800 FE a second.

> [!DEFINE] Buffer
> The energy a machine can store, like a small battery inside it. It keeps a machine working for a while after its power stops.

## How to get it

Make it with a generator. J's Industrial has the [Coal Generator](jsindustrial:coal_generator), taken from its creative tab, which burns coal, charcoal, planks or logs. J's Core and J's Computers have none, so without J's Industrial, take the generator of any other mod that makes FE.

## How to use it

1. Place a generator and give it what it burns.
2. Put machines against it, or lay Insulated Copper Cable from it to them ([](jscore:insulated_copper_cable)).
3. Watch a machine's energy bar: it fills while energy comes in, and the machine works as soon as it has enough.
4. Put a Lead-Acid Battery Bank on the line to keep what is left over ([](jscore:lead_acid_battery_bank)).

## What can go wrong

> [!PROBLEM] A machine works in bursts.
> It spends more a tick than its generators make. Add a generator, or run fewer machines at once.

> [!PROBLEM] The generator has fuel, but nothing gets energy.
> Nothing touches it and no cable runs from it. Join a machine to it. A Coal Generator burns only what the machines draw, so one that stands still with fuel in it is not broken: nothing is asking for energy.

> [!PROBLEM] You do not know where the energy goes.
> Clamp the Clamp Meter on the line or the machine, and it tells you ([](jscore:clamp_meter)).
