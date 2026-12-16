---
section: racks
order: 60
icon: jsc:cooling_tower_fan
covers: [jsc:cooling_tower_basin, jsc:cooling_tower_louvre, jsc:cooling_tower_fill, jsc:cooling_tower_fan, jsc:cooling_tower_terminal, jsc:chiller_evaporator, jsc:chiller_condenser, jsc:chiller_compressor, jsc:chiller_terminal, jsc:cdu, jsc:dry_cooler_coil, jsc:dry_cooler_fan, jsc:dry_cooler_header, jsc:dry_cooler_terminal]
---
# Liquid cooling

A Supercomputer Rack that runs hotter than its air can take away is cooled with water. Two liquids go round, through pipes: **Cold Water**, out to what it cools, and **Hot Water**, coming back. One millibucket a second carries one kilowatt.

> [!DEFINE] Loop
> A ring of pipe that the same water goes round: out cold, back hot, cooled again.

A rack takes away 1,000 W by air, plus its Cooling Units and Vent Panels. With cold water reaching it, it takes away up to **8,000 W more**, so a full rack of Supercomputer Nodes runs at full speed.

1. Build a **Chiller** and a **Cooling Tower** from the chain's kit and their own parts, as each machine's page in a recipe viewer shows, and place a **CDU** beside the racks. Feed each with energy: the Chiller and the tower through their Power Entries, the CDU at the bottom of its back left.
2. Pipe the **racks' loop**: the CDU's COLD outlet, in its roof at the front left as you face its front, to the inlet on top of each rack (the top block at its back right), and each rack's outlet (the top block at its front left) back to the CDU's HOT inlet, at the back left of its roof. One CDU feeds up to eight racks.
3. Pipe the **CDU's loop**: the Chiller's COLD outlet on its water box's end to the CDU's COLD inlet, at the front right of its roof, and the CDU's HOT outlet, at the back right, back to the Chiller's HOT inlet.
4. Pipe the **tower's loop**: the Chiller's HOT outlet on the back of its water box to the tower's HOT inlet, on its left; the tower's COLD outlet, on its right, back to the Chiller's COLD inlet on the front of its water box.
5. Pipe plain **water** into the tower's FILL inlet: it evaporates a millibucket for every ten it cools.
6. To fill the loops at first, pipe plain water into any COLD inlet: it is taken as Cold Water.

{{table}} shows what each machine does at full load.

Table: What each machine does at full load

| Machine | Cools | Uses |
| --- | --- | --- |
| Supercomputer Rack | up to 8 mB/s, +8,000 W to its budget | cold water |
| CDU | up to 64 mB/s, eight racks | up to 1.5 kW, and 64 mB/s of the Chiller's cold water |
| Chiller | up to 120 mB/s, 120 kW | 30 kW, and 150 mB/s of the tower's cold water |
| Cooling Tower | up to 200 mB/s, 200 kW | up to 2 kW, and 20 mB/s of plain water |
| Dry Cooler | up to 100 mB/s, 100 kW, as far as the air allows | up to 3 kW, and no water |

The **Dry Cooler** cools the hot water with air alone, as an immersion tank's or a Cooling Module's water is often cooled ([](jsc:immersion_tank)): Hot Water in, Cold Water out. It cools as much as the air round it lets: all of its 100 mB a second in a cold biome, about half at 17 °C, and a tenth in a desert or the Nether.

The rack's window shows a **drop** before its state while water cools it: blue while it gets all it asks for, amber when it is short. Point at the drop to see the watts the water takes away and the flow.

## The machines' shapes

The Chiller, the Cooling Tower and the Dry Cooler are chain machines: you build each block by block, with its terminal at the terminal's place, as [Building a chain machine](jsc:building_chain_machines) tells you, and a Structure Projector shows you their shapes ([](jscore:structure_projector)).

{{table}} shows the blocks of each machine.

Table: The blocks of each machine

| Machine | Size | Blocks |
| --- | --- | --- |
| Chiller | 3 wide, 2 deep, 2 tall | 3 Machine Casing, a Chiller Evaporator, a Chiller Condenser, a Chiller Compressor, 2 Liquid Inlets, 2 Liquid Outlets, a Power Entry and the Chiller Terminal |
| Cooling Tower | 3 wide, 3 deep, 4 tall | 19 Machine Casing, a Cooling Tower Basin, 8 Cooling Tower Louvres, 2 Cooling Tower Fills, a Cooling Tower Fan, 2 Liquid Inlets, a Liquid Outlet, a Power Entry and the Cooling Tower Terminal |
| Dry Cooler | 3 wide, 2 deep, 2 tall | 3 Dry Cooler Coils, 3 Dry Cooler Fans, 2 Dry Cooler Headers, a Liquid Inlet, a Liquid Outlet, a Power Entry and the Dry Cooler Terminal |

The Chiller's terminal stands at one end of the top of its front, over its Power Entry. The Cooling Tower stands in four layers: at the bottom a ring of casing round its basin, above it a ring of louvres round a fill, then the layer with its terminal in the middle of its front, its entries round a second fill, and on top a ring of casing round its fan.

The CDU is placed whole, as a rack is ([](jsc:server_racks)): the block you place becomes its bottom front corner on your right, its front facing you, and it grows two blocks wide, three tall and two deep. Click it to open its window, with its tanks and the energy it holds.

## If something goes wrong

> [!PROBLEM] The drop is amber.
> The rack gets less cold water than it needs. Check that the CDU and the Chiller are on and fed, that the tower has water at its FILL inlet, and that the rack's outlet can drain: a full outlet stops the water too.

> [!PROBLEM] The Chiller stands still with hot water in it.
> It cools nothing without the tower's cold water to carry its heat away. Check the tower's loop and its FILL water.

> [!PROBLEM] A pipe does not join a Server Rack.
> Only a Supercomputer Rack is cooled with water. Cool a Server Rack with Cooling Units and Vent Panels ([](jsc:rack_equipment)).

> [!PROBLEM] The Chiller or the Cooling Tower is not formed.
> A block is missing or out of place. Check it against {{table:-1}}, or with a Structure Projector, with the terminal at its place ([](jsc:building_chain_machines)).

> [!SEE] jsc:rack_cooling_and_heat, jsc:server_racks
