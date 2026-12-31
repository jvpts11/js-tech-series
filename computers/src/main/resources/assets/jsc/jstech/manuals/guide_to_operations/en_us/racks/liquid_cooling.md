---
section: racks
order: 60
icon: jsc:cooling_tower_fan
covers: [jsc:cooling_tower_basin, jsc:cooling_tower_louvre, jsc:cooling_tower_fill, jsc:cooling_tower_fan, jsc:cooling_tower_terminal, jsc:chiller_evaporator, jsc:chiller_condenser, jsc:chiller_compressor, jsc:chiller_terminal, jsc:cdu, jsc:dry_cooler_coil, jsc:dry_cooler_fan, jsc:dry_cooler_header, jsc:dry_cooler_terminal]
---
# Liquid cooling

Liquid cooling carries heat away in water, for a Supercomputer Rack or an AI Rack that makes more of it than air can take. The liquid is plain **water**, and you pour it in with a **bucket**: use a bucket of water on the CDU, on any of its blocks, and its water becomes the loop's Cold Water. There is no coolant to craft.

Two waters go round, through pipes: **Cold Water**, out to what it cools, and **Hot Water**, coming back. One millibucket a second carries one kilowatt. The water is not used up, so you fill a loop once.

> [!DEFINE] Loop
> A ring of pipe that the same water goes round: out cold, back hot, cooled again.

> [!DEFINE] CDU
> The coolant distribution unit. Its pumps send water round the racks, and its plate exchanger gives the racks' heat to a second loop, the plant's, which takes it outside.

## When a rack needs it

A Supercomputer Rack takes away 1,000 W by air, plus what a Cooling Unit or a Vent Panel adds ([](jsc:rack_cooling_and_heat)). Add up the watts of the parts in its nodes. A node with one processor and an Integra Phi 5100 makes about 340 W at full load, so air is enough for two of them, and a rack of three or four slows down without water. Big graphics cards get there with one node.

With cold water reaching it, the rack takes away up to **8,000 W more**, and so does an AI Rack. A Server Rack takes no water: it is cooled by air alone ([](jsc:rack_equipment)).

> [!NOTE]
> The CDU of this page is a block as big as a rack. The Rack Coolant Distribution Unit is another thing: a unit you mount inside an AI Rack, so that its water carries twice the heat ([](jsc:ai_racks)). It brings no water by itself, so that rack needs this page's CDU too.

## What to build for one rack

{{table}} is the whole list. You make the CDU and the blocks of the Dry Cooler at a crafting table, and their recipes are at the end of this page.

Table: The smallest setup, for one rack

| What | How many | What it does |
| --- | --- | --- |
| CDU | 1 | Its pumps send the water round. One serves up to eight racks. |
| Dry Cooler | 1 | Cools the water with the outside air. You build it out of twelve blocks. |
| Copper Pipe | As many as the way is long | Carries the water ([](jscore:basic_pipes)). |
| Dye | Four colours | Keeps the four pipes apart: a dye for each block of pipe. |
| Bucket of water | 2 | Fills the two loops, a bucket each. |
| Energy, low voltage or FE | Up to 1.5 kW for the CDU and 3 kW for the Dry Cooler | Runs the pumps and the fans ([](jscore:insulated_copper_cable)). |

![CDU](item:jsc:cdu)

The CDU's four ports are in its roof, and a pipe meets each one from above ({{table}}). The left pair is the racks' and the right pair the plant's. Here the plant is the Dry Cooler.

The rack has two ports, in its roof too: Cold Water goes in at its back right, and Hot Water comes out at its front left. On this page, left and right are always yours as you stand looking at a machine's front.

Table: The CDU's roof, seen from above with its front toward you

| Row | Left | Right |
| --- | --- | --- |
| Back | From the racks: Hot Water in | To the plant: Hot Water out |
| Front | To the racks: Cold Water out | From the plant: Cold Water in |

## Building it, step by step

1. Place the **CDU** near the rack, facing the same way. Any place will do. The easiest is this one: the rack on the CDU's left, with two blocks between them, and one block nearer to you than the CDU.
2. Build the **Dry Cooler** where you have the room, block by block, as {{table}} shows. When the last block is in, they merge into one machine.
3. Bring energy to the CDU, at the back of its bottom left block, and to the Dry Cooler's Power Entry, under its terminal.
4. Lay the racks' cold pipe, from above the CDU's front left port to above the rack's back right port. In the easy place it is four pipes in a straight line.
5. Lay the racks' hot pipe, from above the rack's front left port to above the CDU's back left port. In the easy place it is seven pipes: one above the port, two more going back, and four along to the CDU.
6. Lay the plant's two pipes. One goes from above the CDU's back right port to the Dry Cooler's Liquid Inlet, and the other from the Dry Cooler's Liquid Outlet to above the CDU's front right port.
7. **Dye the four pipes, each a colour of its own.** Use a dye on every block of a pipe that touches another of the four. The CDU's ports stand side by side, and a pipe with no dye joins every pipe beside it, whatever its colour, so the four would be one.
8. Use a bucket of water on the CDU, twice. The first fills the racks' loop, the second the plant's. The line over your hotbar says which loop took it and what each holds, such as "Poured into the racks' loop. Racks: 1000 mB, plant: 0 mB".

Table: The Dry Cooler, block by block, with its front toward you

| Layer and row | Left | Middle | Right |
| --- | --- | --- | --- |
| Bottom, front | Liquid Outlet (Cold Water) | Dry Cooler Coil | Power Entry |
| Bottom, back | Liquid Inlet (Hot Water) | Dry Cooler Coil | Dry Cooler Coil |
| Top, front | Dry Cooler Header | Dry Cooler Fan | Dry Cooler Terminal |
| Top, back | Dry Cooler Header | Dry Cooler Fan | Dry Cooler Fan |

You have done it right when the CDU's window says "Resting: the racks send no hot water back". The rack is cool enough by its air, so the water waits. Give the nodes work ([](jsc:slurry)), and once the rack makes more heat than its air sheds, the CDU says what it moves, such as "4 mB/s, 4 kW", and a blue **drop** shows in the rack's window.

For each rack you add to the same CDU, up to eight, join its two ports to the same two pipes and pour one more bucket.

> [!NOTE]
> After the first two, each bucket goes to the loop that holds less in the CDU, which keeps up to four buckets of each. In creative the bucket stays full. When a loop has no room for a whole bucket, the bucket stays as it is and the line says so.

## Where a bucket of water works

{{table}} shows what takes a bucket of water. A pipe of plain water works at the same places, at the COLD port.

Table: What a bucket of water fills

| Use it on | It fills |
| --- | --- |
| CDU, any block | The racks' loop first, then the plant's |
| Supercomputer Rack or AI Rack, any block | The rack's own COLD inlet, at its top back right, which holds one bucket |
| Immersion tank, any block | Its cold water, not the fluid its servers stand in ([](jsc:immersion_tank)) |
| A Mainframe's Cooling Module, any block | Its COLD inlet ([](jsc:mainframe_modules)) |
| Quantum computer, on its Liquid Inlet | The cold water that takes its heat ([](jsc:quantum_computer)) |
| Chiller, on its COLD Liquid Inlet | The loop of the tower |
| Cooling Tower, on its FILL Liquid Inlet | The water it evaporates |

## The full plant

The Dry Cooler cools as much as the air round it lets: all of its 100 mB a second in a cold biome, about half at 17 °C, and a tenth in a desert or the Nether. For a room full of racks, or a hot place, a Chiller and a Cooling Tower take its place. They work in any climate, with a third loop between them. {{table}} says where each pipe goes.

Table: The ports of the Chiller and the Cooling Tower, with the front toward you

| Port | Where it is | It joins |
| --- | --- | --- |
| Chiller, COLD outlet | Left end, bottom, at the front | The CDU's front right port |
| Chiller, HOT inlet | Left end, bottom, at the back | The CDU's back right port |
| Chiller, COLD inlet | Left end, top, at the front | The tower's COLD outlet |
| Chiller, HOT outlet | Left end, top, at the back | The tower's HOT inlet |
| Chiller, Power Entry | Right end, under its terminal | Energy |
| Cooling Tower, HOT inlet | Left side, third layer, at the front | The Chiller's HOT outlet |
| Cooling Tower, FILL inlet | Left side, third layer, at the back | Plain water |
| Cooling Tower, COLD outlet | Right side, third layer, in the middle | The Chiller's COLD inlet |
| Cooling Tower, Power Entry | Back, third layer, in the middle | Energy |

1. Build a **Chiller** and a **Cooling Tower**, and place one **CDU** for every eight racks. Feed each with energy.
2. Pipe the **racks' loop** as for one rack: the CDU's front left port to the port at the back right of every rack's roof, and the port at the front left of every rack's roof back to the CDU's back left port.
3. Pipe the **plant's loop** between the CDU and the bottom two ports of the Chiller.
4. Pipe the **tower's loop** between the top two ports of the Chiller and the tower.
5. Pipe plain **water** into the tower's FILL inlet, and keep it coming: the tower evaporates a millibucket for every ten it cools.
6. Dye the pipes wherever two of them touch, as for one rack.
7. Fill the loops: one bucket for each rack and two for the plant's on the CDU, and two on the Chiller's COLD inlet.

{{table}} shows what each machine does at full load.

Table: What each machine does at full load

| Machine | Cools | Uses |
| --- | --- | --- |
| Supercomputer Rack or AI Rack | up to 8 mB/s, +8,000 W to its budget | cold water |
| AI Rack with a Rack Coolant Distribution Unit | up to 16 mB/s, +16,000 W to its budget | cold water |
| CDU | up to 64 mB/s, eight racks | up to 1.5 kW, and 64 mB/s of the plant's cold water |
| Chiller | up to 120 mB/s, 120 kW | 30 kW, and 150 mB/s of the tower's cold water |
| Cooling Tower | up to 200 mB/s, 200 kW | up to 2 kW, and 20 mB/s of plain water |
| Dry Cooler | up to 100 mB/s, 100 kW, as far as the air allows | up to 3 kW, and no water |

The Dry Cooler also serves an immersion tank ([](jsc:immersion_tank)) or a Mainframe's Cooling Module ([](jsc:mainframe_modules)), with no CDU between.

## What the windows tell

Click the CDU with an empty hand to open its window, with its tanks and the energy it holds. It says in one line, on its screen and when you point at its lamps, what it waits for or what it moves. Point at one of its four sight glasses to read which port it is and what it holds.

The rack's window shows a **drop** before its state while water cools it: blue while it gets all it asks for, amber when it is short. A rack that is hotter than its air sheds and gets no water at all says **NO WATER**. Point at the drop to see the watts the water takes away, the flow, and where the water goes in.

The CDU and the racks list their ports in the tooltips of their items. With Jade installed, looking at a port of the CDU, of a rack or of a Cooling Module tells which it is.

## The machines' shapes

The Chiller, the Cooling Tower and the Dry Cooler are chain machines: you build each block by block, with its terminal at the terminal's place, as [Building a chain machine](jsc:building_chain_machines) tells you. A Structure Projector shows you their shapes in the world ([](jscore:structure_projector)).

```multiblock
id: jsc:chain/dry_cooler
caption: The Dry Cooler, built
height: 130
```

```multiblock
id: jsc:chain/chiller
caption: The Chiller, built
height: 130
```

```multiblock
id: jsc:chain/cooling_tower
caption: The Cooling Tower, built
height: 160
```

{{table}} shows the blocks of each machine.

Table: The blocks of each machine

| Machine | Size | Blocks |
| --- | --- | --- |
| Chiller | 3 wide, 2 deep, 2 tall | 3 Machine Casing, a Chiller Evaporator, a Chiller Condenser, a Chiller Compressor, 2 Liquid Inlets, 2 Liquid Outlets, a Power Entry and the Chiller Terminal |
| Cooling Tower | 3 wide, 3 deep, 4 tall | 19 Machine Casing, a Cooling Tower Basin, 8 Cooling Tower Louvres, 2 Cooling Tower Fills, a Cooling Tower Fan, 2 Liquid Inlets, a Liquid Outlet, a Power Entry and the Cooling Tower Terminal |
| Dry Cooler | 3 wide, 2 deep, 2 tall | 3 Dry Cooler Coils, 3 Dry Cooler Fans, 2 Dry Cooler Headers, a Liquid Inlet, a Liquid Outlet, a Power Entry and the Dry Cooler Terminal |

The Chiller's terminal stands at the right end of the top of its front, over its Power Entry. The Cooling Tower stands in four layers: at the bottom a ring of casing round its basin, above it a ring of louvres round a fill, then the layer with its terminal in the middle of its front, its entries round a second fill, and on top a ring of casing round its fan.

The CDU is placed whole, as a rack is ([](jsc:server_racks)): the block you place becomes its bottom front corner on your right, its front facing you, and it grows two blocks wide, three tall and two deep.

## How to make it

A crafting table makes the CDU and every block of the Dry Cooler. The Machine Casing and the Power Entry are the kit all these machines share ([](jsc:building_chain_machines)). The Electric Motor and the Machine Terminal come from the Vintage bench ([](jsc:electronics_workbench)), and the steel and the aluminium from the machines that work the metals ([](jsc:ore_and_metal_machines)). The Chiller's and the Cooling Tower's own blocks are made at a crafting table too: look each one up in a recipe viewer.

```recipes
type: minecraft:crafting
making: jsc:cdu
```

```recipes
type: minecraft:crafting
making: jsc:dry_cooler_coil
```

```recipes
type: minecraft:crafting
making: jsc:dry_cooler_fan
```

```recipes
type: minecraft:crafting
making: jsc:dry_cooler_header
```

```recipes
type: minecraft:crafting
making: jsc:dry_cooler_terminal
```

```recipes
type: minecraft:crafting
making: jsc:liquid_inlet
```

```recipes
type: minecraft:crafting
making: jsc:liquid_outlet
```

## If something goes wrong

> [!PROBLEM] The CDU says "No energy: bring it to the bottom of its back left".
> Its cable is missing, or meets another block of it. Bring a low-voltage cable to the back of the bottom block at its back left.

> [!PROBLEM] The CDU says "No water in the racks' loop: pour in a bucket of water".
> The loop is empty. Use a bucket of water on the CDU: the first goes to the racks.

> [!PROBLEM] The CDU says "No cold water from the plant: pipe it in, or pour in a bucket of water".
> The plant's loop is empty, or its water does not come back cold. Use one more bucket of water on the CDU. If the line comes back, check that the Dry Cooler or the Chiller is formed and has energy, and that its outlet leads to the CDU's front right port.

> [!PROBLEM] The CDU says "Resting: the racks send no hot water back".
> Nothing is wrong while the racks are cool: their air is enough. If a rack's drop is amber, its water does not get there or back: check the pipe to its top at the back right, and the one from its top at the front left to the CDU's back left port.

> [!PROBLEM] The CDU says "An outlet is full: pipe its water on".
> The cooled water has nowhere to go. Check that its back right port leads to the Dry Cooler or the Chiller, that this machine works, and that its front left port leads to the racks.

> [!PROBLEM] The rack says NO WATER, or its drop is amber.
> The rack gets less cold water than it needs. Use a bucket of water on it, then see what its CDU says: the loop is short of water, or one of its pipes is missing.

> [!PROBLEM] The waters mix, or go round the wrong way.
> Two of the CDU's pipes touch and join. Dye each a colour of its own wherever they touch, both of them, or set the ends that touch to Off with a Basic Wrench ([](jscore:basic_wrench)).

> [!PROBLEM] Everything runs, and the rack is still hot.
> The Dry Cooler stands in warm air and cools too little, or the rack makes more heat than its water carries. Build a second Dry Cooler on the same two pipes, or a Chiller and a Cooling Tower in its place.

> [!PROBLEM] The Chiller stands still with hot water in it.
> It cools nothing without the tower's cold water to carry its heat away. Check the tower's loop and its FILL water.

> [!PROBLEM] A pipe does not join a Server Rack.
> A Server Rack is cooled by air only. Cool it with Cooling Units and Vent Panels ([](jsc:rack_equipment)).

> [!PROBLEM] The Chiller, the Cooling Tower or the Dry Cooler is not formed.
> A block is missing or out of place. Check it against {{table:-1}}, or with a Structure Projector, with the terminal at its place ([](jsc:building_chain_machines)).

> [!SEE] jsc:rack_cooling_and_heat, jsc:supercomputers, jsc:immersion_tank, jsc:mainframe_modules
