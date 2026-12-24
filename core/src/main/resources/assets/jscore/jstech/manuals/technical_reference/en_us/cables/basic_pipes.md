---
section: cables
order: 29
icon: jscore:copper_pipe
covers: [jscore:copper_pipe, jscore:iron_gas_pipe, jscore:vacuum_jacketed_pipe]
---
# Basic Pipes

## What it is

Three pipes that carry liquids and gases between machines and tanks. They are glass their whole length between the rails of their frame, so you see what flows inside, how full the pipe is and which way it goes.

![Copper Pipe](item:jscore:copper_pipe)

![Iron Gas Pipe](item:jscore:iron_gas_pipe)

![Vacuum-Jacketed Pipe](item:jscore:vacuum_jacketed_pipe)

Pipes of different kinds share a block, each in its own place of their cross: the Copper Pipe in the middle, the Iron Gas Pipe on top, the Vacuum-Jacketed Pipe on the right. A pipe alone in a block runs through its middle. A pipe and a cable never share a block.

## What it is for

Carrying liquids and gases from what makes them to what uses or keeps them. Pick the pipe by what you carry: {{table}} says what each one stands.

Table: What each carries

| Property | Value |
| --- | --- |
| Copper Pipe | Liquids from -73 °C to 200 °C, 100 mB a tick |
| Iron Gas Pipe | Gases at low pressure, 100 mB a tick |
| Vacuum-Jacketed Pipe | Liquids from the coldest up to 200 °C, 400 mB a tick |

Liquid Nitrogen, Liquid Oxygen and the other liquids kept far below zero need the Vacuum-Jacketed Pipe: the vacuum between its two walls keeps the cold in.

## How to get it

Craft them at the Crafting Table. A row of glass panes between two rows of copper ingots makes six Copper Pipes, and the same with iron ingots makes six Iron Gas Pipes. Iron, glass panes and obsidian make four Vacuum-Jacketed Pipes.

```recipes
type: minecraft:crafting
making: jscore:copper_pipe
```

```recipes
type: minecraft:crafting
making: jscore:iron_gas_pipe
```

```recipes
type: minecraft:crafting
making: jscore:vacuum_jacketed_pipe
```

## How to use it

1. Lay the pipe from the output of one machine to the input of another, as you lay a cable: click to lay one, or hold the click and look further along to lay a whole run ([](jscore:cable_block)).
2. A machine needs nothing more: it pushes what it makes into the pipe by itself, and you see it flow through the glass.
3. Two tanks never pour into each other by themselves. Use the Basic Wrench on the end that touches the tank to empty until it says Pull ([](jscore:basic_wrench)).
4. To set more at one end, sneak and use the wrench on it. A screen opens with its mode, its priority, its rate, its channel, its filter and what redstone does to it.

## What can go wrong

> [!PROBLEM] A pipe bursts or cracks and spills.
> For about five seconds it carried a liquid too hot or too cold for it. Lay the pipe made for that liquid ({{table:-1}}).

> [!PROBLEM] Nothing flows.
> The end may be off, on another channel than the other ends, waiting for a redstone signal, or its filter may let nothing through. Between two tanks, one end has to be set to Pull. With the Basic Wrench in your hand, what flows in the pipe you look at shows beside the crosshair.

> [!PROBLEM] Less flows than the machine makes.
> The pipe carries only so much a tick ({{table:-1}}). The Network Probe shows how full the line is ([](jscore:network_probe)). Lay a second line, dyed in another colour so that the two do not join.

> [!SEE] jscore:gas_vent, jscore:gas_cylinder
