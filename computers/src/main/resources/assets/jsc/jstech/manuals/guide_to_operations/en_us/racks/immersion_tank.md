---
section: racks
order: 60
icon: jsc:immersion_tank
shows: [jsc:immersion_tank]
---
# The immersion tank

The immersion tank is the Exa's rack of its own kind: a cabinet lying on the floor, 3 blocks long, 2 deep and 2 tall, its servers standing upright in a fluid that does not conduct. The fluid takes their heat, so their fans stop.

> [!DEFINE] Immersion cooling
> Cooling servers by standing them in a fluid that carries their heat away, instead of blowing air over them.

It has eight seats along its length, which are its rack rows. It takes the 1U, storage and compute servers and the qServes of every era, and nothing else: no rack units. A 2U server fills two seats. Set a server in from its screen, or hold it and use the tank's roof over the seat you want. A server brings its drives inside its item ([](jsc:rack_drive_bays)).

## Its fluid

Pour its fluid in from above, with a bucket or a pipe on its roof. It holds 16 buckets, and one fluid at a time ({{table}}).

Table: The two fluids

| Fluid | Takes away at most | Notes |
| --- | --- | --- |
| Immersion Oil | about 100 kW | Single-phase: it never boils and carries the heat away by flowing. |
| Two-Phase Immersion Fluid | about 200 kW | It boils on the hot chips and condenses on the tank's coil. It boils off slowly as it works, a millibucket a minute for every 20 kW, and must be topped up. |

Below three quarters full, the servers' tops stand out of the fluid and it takes less heat away. Below nine tenths, the FLUID lamp turns amber and the screen asks you to top it up.

## Its water

The fluid gives its heat to the tank's heat exchanger, and the facility's water takes it away: Cold Water in at the low port on the tank's end, Hot Water out at the high one, a kilowatt for each millibucket a second, as far as its fluid carries. A Dry Cooler or a cooling tower makes the hot water cold again ([](jsc:liquid_cooling)).

That water is all its cooling. With the PUMP switch off, no water or no fluid, nothing takes the heat away: the fluid heats, and the servers slow down and then trip, as in any rack ([](jsc:rack_cooling_and_heat)).

## Its screen

Its screen shows its servers standing in the fluid, their heat sinks glowing with their load; HEAT, what they give off against what the water takes away; LEVEL; FLUID, its temperature; and HEAT OUT, where the heat goes. POWER switches every server off, or every one on when none runs.

> [!NOTE]
> The HEAT LINE switch is greyed: the tank's heat out through a HEAT line to the machines that use it comes with J's Industrial.

## If something goes wrong

> [!PROBLEM] The servers slow down and trip.
> The heat is not going out. Check the PUMP switch, the cold water coming in, room for the hot water going out, and the fluid's level.

> [!PROBLEM] The fluid will not go in.
> The tank holds one fluid at a time. Empty it before you change from the oil to the two-phase fluid, or back.

> [!SEE] jsc:server_racks, jsc:liquid_cooling, jsc:rack_drive_bays
