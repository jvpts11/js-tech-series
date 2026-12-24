---
section: starships
order: 1
icon: jsspace:shipyard_terminal
covers: [jsspace:shipyard_terminal, jsspace:booth_panel, jsspace:cradle_clamp, jsspace:dock_feeder, jsspace:dock_floodlight, jsspace:dock_gantry, jsspace:dock_girder, jsspace:dock_rail, jsspace:dock_stairs, jsspace:dock_tower, jsspace:dock_walkway, jsspace:pit_rim, jsspace:item_port]
---
# Small Shipyard

## What it is

The dry dock a small starship is built in: a pit sixteen blocks wide, twenty-four long and three deep, ringed by Pit Rim, with Cradle Clamps rising from its floor. Lattice Towers, Dock Girders, Dock Walkways and Gantry Rails line its sides, under the Gantry Bridge and four Dock Floodlights. Dock Stairs climb one side. At the back of the other, a booth of Control Booth Panels, its door on the walkway, holds the Shipyard Terminal, the console under its windows on the bay, and a bench at its back; the Item Port stands under it. A Block Feeder stands on each lower walkway.

## What it is for

Building a ship from a design, letting it go to fly, and taking it back to change or mend it. Unlike a rocket, a starship is flown by hand, needs no launch pad and no propellant depot, and drops nothing on the way.

## How to get it

From the creative menu, J's Space tab. The Item Port is in the same tab.

## How to use it

```multiblock
id: jsspace:small_shipyard
caption: The Small Shipyard, built
height: 120
```

1. Build the dock whole, its pit dug clear and nothing over it up to the crane. A [Structure Projector](jscore:structure_projector) shows it block by block, and the [Multiblock Builder](jscore:multiblock_builder) used on that projector digs the pit and builds the dock for you, its terminal up in the booth last.
2. Use the terminal to open the Starship Design. Drag parts from their cards to the green node of a joint; the right mouse button turns the view.
3. Mind the flight check: a cockpit, an airlock, a reactor, a main engine, landing gear, a whole spine, and a ship that fits the bay.
4. Press [[S]] to keep the design, [[E]] to send it to the dock, which closes to build it if it stood open. [[L]] opens the plans kept by name: Load puts one in the designer, Delete forgets it, and Ctrl and Z undoes a load or any other change.
5. Build it by hand on the ghosts of its hologram, or feed the Item Port for the four robot arms: put the blocks in its screen, or bring them by hopper or pipe. It takes only what the ship still lacks, and lists it. Each part forms into its model as its last block goes in.
6. With every part formed, use the Flight Console aboard with an empty hand, or press Release ship on the Starship Design. The crane rolls back, a floor rises under the ship and the cradle folds; after about ten seconds the ship stands on its own gear, yours to [fly](jsspace:flying_a_ship).

A dock with nothing to build stands open, its floor up, ready for a ship to come in.

To change a ship, mend it or fill its reactor, land it on the floor of an open dock, go to the terminal and press Take ship in. Only a pilot of that ship may ask. The dock closes round it, fills its reactor and keeps its plan, to change and send again with [[E]].

### A first ship

{{table}} is a ship of fifteen blocks that takes off straight up, reaches orbit and lands on the Moon and on Mars. Set the parts of the spine one behind the other, from the nose to the tail, and hang the others where the green nodes show.

Table: A first ship

| Where | Part |
| --- | --- |
| Spine, from the nose | Orbiter Cockpit |
| Spine | Airlock |
| Spine | Quarters |
| Spine | Workshop |
| Spine, last | Reactor, Flush Radiators |
| At the tail | Twin Bells |
| At the tail | Twin Canted Fins |
| Along the sides | Side Intakes |
| At the wings' root | Blended Delta |
| Round the ship | Thruster Blisters |
| Under the ship | Wheels |

## What can go wrong

> [!PROBLEM] The terminal opens a plain machine screen.
> The dock is not whole: the screen says what it lacks. The pit and the bay over it must be empty.

> [!PROBLEM] "The ship is not whole yet: build every part of it in the dock"
> A part is not formed yet: its tag in the hologram counts its blocks in place.

> [!PROBLEM] The dock says something stands in the crane's or the floor's way.
> It names the place: clear it, and it goes on by itself. It never moves its floor under a ship in the bay.

> [!PROBLEM] "No ship stands in the bay"
> The ship is not over the dock's floor. Land it there, between the towers, and press Take ship in again.

> [!CAUTION]
> The dock's moving floor hurts whoever stands in the pit. Watch it from the walkway or the booth.

> [!CAUTION]
> Breaking the terminal takes every formed part apart, and the arms drop the blocks they hold.
