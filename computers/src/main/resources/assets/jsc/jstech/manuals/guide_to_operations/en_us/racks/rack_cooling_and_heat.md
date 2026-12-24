---
section: racks
order: 59
---
# Cooling and heat

A rack has one temperature for the whole cabinet, shared by every machine in it. When you fill a rack it heats up, and past a point its machines slow down, and in the end shut down. You keep that from happening with Cooling Units and Vent Panels, which every rack takes, and with water in the racks that take it.

> [!DEFINE] Heat budget
> The watts of heat that a rack takes away. With a load equal to it, in the plains, the rack stands at 80 °C.

A rack's heat budget is 1,000 W by itself. Each Cooling Unit adds what its era gives, each Vent Panel adds 500 W, and every one in the rack counts, wherever it sits. An AI Rack starts at 5,000 W ([](jsc:ai_racks)).

```table
source: jsc:cooling_units
caption: Cooling Units
heads: Unit | Era | Adds to the heat budget
```

The load is what the machines whose bay is on draw at that moment: their processors, their cards, their memory and their disks, added up. A machine at rest draws 30% of its parts' watts, and all of them at full work. To be safe, count them all.

## What the temperature does

The rack's temperature follows the same rules as a computer's ([](jsc:cooling)): the surroundings plus 60 °C times the load over the heat budget. The surroundings are about 20 °C in the plains, 38 °C in a desert and 8 °C in the snow, so the same rack is hotter in a desert.

- Up to 80 °C every machine runs at full speed.
- From 80 °C to 90 °C the speed drops little by little, to 85%.
- At 90 °C every machine slows down by the same share, just enough to hold the rack there, and never below 25%.
- At 100 °C, when not even 25% holds the heat, every machine in the rack shuts down at once. The disks in use may lose a part of what they hold, and no bay switches on until the rack has cooled below 60 °C.

{{table}} shows some loads, in the plains.

Table: Some loads, in the plains

| Load | Heat budget | Temperature | Share of speed |
| --- | --- | --- | --- |
| 1,000 W | 1,000 W | 80 °C | 100% |
| 1,500 W | 1,000 W | 90 °C | 66% |
| 2,000 W | 1,000 W | 90 °C | 50% |
| 4,000 W | 1,000 W | 91 °C | 25%, the lowest share |
| 5,000 W | 1,000 W | 108 °C | Thermal trip: every machine shuts down |
| 5,000 W | 2,500 W, with one Standard Cooling Unit | 90 °C | 50% |

The slowdown cuts the capacity of each server, including the bonus from its graphics cards, and wears the servers' power supplies twice as fast.

## Keeping a rack cool

1. Add up the watts of what you mean to run in the rack.
2. Mount enough Cooling Units and Vent Panels for the heat budget to pass that sum ([](jsc:rack_equipment)). They take rack units, so leave them room.
3. Click a Cooling Unit or a Vent Panel on the rack screen to read its card. It gives what it adds (ADDS), the rack's budget (BUDGET), the load now (LOAD), the temperature (TEMP) and the speed the machines run at (MACHINES).

The header of the rack screen shows THROTTLED, the temperature and the share while the machines slow down.

A Supercomputer Rack and an AI Rack can shed 8,000 W more in water. That is the way to cool a rack full of nodes, which leaves no room for a Cooling Unit ([](jsc:liquid_cooling)).

## If something goes wrong

> [!PROBLEM] The rack shows THROTTLED.
> Switch off the bays of the machines you do not need, or add a Cooling Unit or a Vent Panel ([](jsc:rack_equipment)).

> [!PROBLEM] The rack shows NO WATER.
> It is a rack that takes water, hotter than its air can take away, and none reaches it. Use a bucket of water on it, and check its pipes ([](jsc:liquid_cooling)).

> [!PROBLEM] Every server in the rack went dark at once.
> The rack tripped at 100 °C. Wait until it has cooled below 60 °C, and add cooling or take load out before you switch the bays on again.

> [!SEE] jsc:rack_equipment, jsc:liquid_cooling, jsc:cooling
