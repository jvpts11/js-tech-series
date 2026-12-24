---
section: launch_operations
order: 9
icon: jsspace:transfer_pump
covers: [jsspace:sphere_shell, jsspace:tank_leg, jsspace:transfer_pump, jsspace:vent_stack]
---
# Propellant Depot

## What it is

A white welded sphere on legs that stores one propellant for the pad. Its sphere is built as a cube of Sphere Shell, its edge an odd number of blocks from three to nine, its outside whole. A column of Tank Legs stands under each bottom corner down to the ground, all four as tall; a Vent Stack stands on the middle of its top; and the Transfer Pump stands on the ground against a leg. Once the depot is whole, the pump draws it as a round sphere.

## What it is for

Holding liquid oxygen or liquid methane for pipes to take to the [launch pad's](jsspace:launch_pad) service port. It holds as much as a ball as wide as the cube. A depot of liquid oxygen also fills an Oxygen Bottle used on its pump, with oxygen boiled back to gas.

Table: How much a depot holds

| Edge of the cube | Holds |
| --- | --- |
| 3 blocks | 14,137 mB |
| 5 blocks | 65,450 mB |
| 7 blocks | 179,594 mB |
| 9 blocks | 381,704 mB |

The first rocket of [the hangar's page](jsspace:hangar) takes about 76,000 mB of liquid oxygen and 57,000 of liquid methane.

## How to get it

From the creative menu, J's Space tab. No machine of the series makes the two liquids yet in this release, so they are had in creative too: take the Liquid Oxygen Bucket and the Liquid Methane Bucket from the J's Tech tab, empty them into a tank of any mod that takes buckets, and pipe the liquid from it to the pump.

## How to use it

```multiblock
id: jsspace:propellant_depot
caption: The Propellant Depot, built at its largest
height: 120
```

1. Build the cube of Sphere Shell, its four legs, the vent stack and the pump. A [Structure Projector](jscore:structure_projector) shows the largest depot, nine blocks wide on legs two tall, and a [Multiblock Builder](jscore:multiblock_builder) used on the projector builds it; a depot of another size is built by hand.
2. The pump looks for its depot every two seconds, and forms it once it is whole.
3. Pipe one liquid into the pump, with the Vacuum-Jacketed Pipe: the Copper Pipe cracks with liquids this cold ([basic pipes](jscore:basic_pipes)). A methalox rocket needs a depot of each.
4. Coming from another tank, set the pipe's end at that tank to Pull with the [Basic Wrench](jscore:basic_wrench): two tanks never pour into each other by themselves.
5. Run the same pipe from the pump to the Pad Service Port, which draws what it needs with no wrench.

## What can go wrong

> [!PROBLEM] The depot does not form.
> Its edge is even, under three or over nine; a block of its outside is missing; its legs are not all as tall, or stand on air; the vent stack is not on the middle of the top; or the pump does not stand against a leg.

> [!CAUTION]
> A depot that comes apart lets its liquid boil away: its pump holds nothing after.

> [!PROBLEM] The pump takes no liquid.
> It takes only liquid oxygen or liquid methane, one at a time, and only while its depot is formed. A bucket does nothing on it: it fills by pipe.

> [!PROBLEM] Nothing comes from the tank to the pump.
> The pipe's end at the tank is not set to Pull, or the pipe is a Copper Pipe and has cracked.
