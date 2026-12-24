---
section: world
order: 12
icon: jscore:space_persistor
covers: [jscore:space_persistor]
---
# Space Persistor

## What it is

A chunk loader: it keeps an area round it loaded and working while nobody is near, so a quarry far away, a station or a starship left in orbit goes on.

![The Space Persistor](item:jscore:space_persistor)

## What it is for

Keeping machines working far from you, whether you are at the other end of the world, in another dimension or not playing at all while the server runs.

> [!DEFINE] Chunk
> A column of the world 16 blocks wide. The game loads the chunks near players and lets the rest go; a machine in a chunk let go stops.

## How to get it

It has no recipe. Take it from the creative tab J's Tech.

## How to use it

1. Place it among the machines to keep working: it is yours, and starts with a square of three by three chunks round it.
2. Bring energy to it with an Insulated Copper Cable ([](jscore:insulated_copper_cable)). Each chunk it keeps costs 200 W, 10 FE a tick, so the first nine cost 1.8 kW. A server may set another cost, or none.
3. Use it to open its screen, and see that the KEEPING lamp is lit. The map shows the land round it, the chunks it keeps outlined, another owner's hatched; zoom out with the minus.
4. Pick a shape with the keys (a square, a circle, a line or only what you click) and turn the radius' drums to reach further.
5. Click a chunk on the map to add it, or take it off. Click its plate to give it a name.
6. Its Protection tab holds a fuse and a battery as every machine's does. A battery keeps it going when the line goes down.

> [!CAUTION]
> The generator that feeds it has to be in a chunk it keeps. If the generator's chunk is let go, the energy stops, and the Persistor lets everything go.

The chunks you may keep have no limit, unless the server counts them against a number for each owner and a budget for all. YOURS and SERVER, on its screen, show both.

## What can go wrong

> [!PROBLEM] The KEEPING lamp is dark.
> It is switched off, short of power, or has nothing to keep: feed it, switch it on, or check its area. A larger area costs more energy than the line may carry.

> [!PROBLEM] The FULL lamp is lit.
> The server counts loaded chunks, and you keep as many as you may, or everyone together does. Take chunks off here or elsewhere.

> [!PROBLEM] The machines stop when you leave the server.
> A server may let an owner's chunks go while the owner is away. Ask its operator.
