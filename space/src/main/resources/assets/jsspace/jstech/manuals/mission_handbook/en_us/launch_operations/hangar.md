---
section: launch_operations
order: 1
icon: jsspace:hangar_terminal
covers: [jsspace:hangar_terminal, jsspace:hangar_wall, jsspace:hangar_frame, jsspace:hangar_roof, jsspace:hangar_window, jsspace:hangar_floor, jsspace:hangar_lamp, jsspace:bay_door, jsspace:control_floor, jsspace:control_step, jsspace:step_railing, jsspace:hangar_console, jsspace:door_console, jsspace:console_chair, jsspace:design_table, jsspace:status_board, jsspace:personnel_door, jsspace:ceiling_light, jsspace:loading_dock, jsspace:crane_bridge, jsspace:crane_hoist, jsspace:crane_rail, jsspace:work_platform]
---
# Rocket Hangar

## What it is

The building a rocket is made in: you draw the rocket on a screen, and a crane builds it standing, as in the high bay of the Vehicle Assembly Building. It is one building of one size. Its bay is 29 blocks across, 37 long and 108 high, for rockets up to 96 blocks tall and 17 wide.

In its end wall is a stepped door: a lower door 25 wide and 12 high for the crawler and the launcher's deck, and a slot 17 wide over it, up to 106, for the rocket and the tower. Against a long wall stands its control room: a row of consoles before windows into the bay, the Hangar Terminal among them, a chair at each, the Bay Door Console at the row's end, the Rocket Design Table on a step at the back, the Status Board on the end wall. Its loading dock is in the control room's outer wall, and its Personnel Doors open when you use them.

## What it is for

Having a rocket built on its [mobile launcher](jsspace:launcher), and rolled out through the door by the [crawler](jsspace:crawler) to [the launch pad](jsspace:launch_pad). The terminal keeps up to 16 plans.

> [!DEFINE] Stage
> A part of a rocket with its own engine and tanks, which comes loose once it has burnt out, so the rest of the rocket no longer carries it.

> [!DEFINE] Delta-v
> How much a rocket can still change its speed, in metres a second: its fuel gauge for a journey. Every leg of a journey has its price in delta-v, and a stage gives more of it the more propellant and the less weight it has.

## How to get it

From the creative menu, J's Space tab.

## How to use it

```multiblock
id: jsspace:rocket_hangar
caption: The Rocket Hangar, built
height: 180
yaw: -145
```

1. Build it from the ghost of a [Structure Projector](jscore:structure_projector), or use a [Multiblock Builder](jscore:multiblock_builder) on the projector. Its floor, with the crawler's two lanes of gravel, is laid into the ground.
2. Set the Hangar Terminal last, in its place in the console row. The building forms: the consoles and the Status Board light up, and the crane takes its shape.
3. Use the terminal or the Rocket Design Table to open the Rocket Design. Drag parts from the bins to the green nodes, then Confirm and build ([[E]]). For boosters, set the mirror to one, two or four and drag an engine to the node beside the first stage's engine, then a tank onto them: it stacks on each.
4. Feed the blocks through the Loading Dock by hopper or pipe and the crane lays them, or lay them by hand where the hologram shows. The launcher under the rocket is part of the plan.
5. Place Work Platforms round the rocket to reach it: each has its railing on the edge you faced, where no platform follows.
6. Press the Bay Door Console high on its screen to open the bay door, low to shut it; it takes five seconds. The door also opens by itself for a crawler going through.

### A first rocket

{{table}} is a small rocket that puts one player in orbit and brings them home, its parts three blocks across. The screen gives it about 9,890 m/s of delta-v, and the climb from the Overworld to a low orbit takes 9,400.

Table: A first rocket, from the top down

| Part | How tall |
| --- | --- |
| Capsule | 3 blocks |
| Tank | 5 layers |
| Vacuum Engine | 3 blocks |
| Separation Ring | 1 block |
| Tank | 14 layers |
| Sea-Level Engine | 2 blocks |

1. Drag the Sea-Level Engine in first: a rocket is stacked from the bottom up.
2. Drag a Tank onto it, and with Offset stretch it to 14 layers. Go on up the list the same way.
3. Read the plate on the right: each stage's delta-v, whether the rocket leaves the ground, and under Destinations how much is to spare or short for each. The sign at its foot reads Ready once the design can be built.
4. Name the design and save it with [[S]]; [[L]] opens the saved plans.

The right mouse button turns the view, the wheel brings it nearer, and [[Ctrl]]+[[Z]] undoes a change.

> [!SEE] jsspace:launcher, jsspace:launch_panel

## What can go wrong

> [!PROBLEM] The terminal opens a machine screen instead of the Rocket Design.
> The building is not whole: the screen says which block is missing, and where.

> [!PROBLEM] The Rocket Design says the rocket is too tall or too wide.
> The hangar builds rockets up to 96 blocks tall and 17 wide, as wide as its door's slot.

> [!PROBLEM] The Rocket Design refuses the order of the stack.
> Each stage's engine stands at its foot; one capsule at most, on top; with no capsule, the lander on top; a lander's ascent stage stands on its descent stage. A rocket needs a capsule or a lander: its flight computer flies it. Boosters hang only beside the first stage's engine, each an engine with tanks of its size over it.

> [!PROBLEM] The Loading Dock takes nothing.
> It takes only the blocks the plan sent to the bay still wants, and no more of each than it wants.

> [!CAUTION]
> Breaking the terminal undoes the hangar: its rocket's parts come apart, and the blocks its crane held drop. Sending a new design takes the rocket in the bay apart too.
