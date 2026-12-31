---
section: racks
order: 60
icon: jsc:immersion_tank
shows: [jsc:immersion_tank]
---
# The immersion tank

The immersion tank is the Exa's rack of its own kind: a cabinet lying on the floor, 3 blocks long, 2 deep and 2 tall, its servers standing upright in a fluid that does not conduct. The fluid takes their heat, so their fans stop. A Server Rack full of strong servers slows down for the heat; a tank takes away up to a hundred times what the rack does by itself.

> [!DEFINE] Immersion cooling
> Cooling servers by standing them in a fluid that carries their heat away, instead of blowing air over them.

It has eight seats along its length, which are its rack rows. It takes the 1U, storage and compute servers and the qServes of every era, and nothing else: no rack units. A 2U server fills two seats.

## What you need

- The tank, from the Exa's bench.
- 16 buckets of one fluid, or at least 12 buckets.
- A Dry Cooler, with two pipes, two dyes and a bucket of water ([](jsc:liquid_cooling)). No CDU: the tank has a pump of its own.
- Servers already built, best with their systems installed. The tank takes no KVM Switch, so a monitor reaches a server in it only while it holds one. Set the servers up in a Server Rack first, or reach them by name afterwards ([](jsc:remote_access)).

## Setting it up

1. Place the tank. The block you place becomes the middle of its front, facing you.
2. Bring energy to any of its blocks, and the network's backbone to its back. It takes any backbone cable, copper or fibre: its own ports are optical, so fibre needs no interface here.
3. Pour in its fluid from above: use a bucket of it on the tank, or lead a pipe to its roof.
4. Pipe its water. Both ports are at the end on your left as you face its front, in the block at the back: Cold Water goes in at the low one, and Hot Water comes out at the high one. Join the high one to the Dry Cooler's Liquid Inlet, and the Dry Cooler's Liquid Outlet to the low one. Dye the two pipes apart where they touch.
5. Use a bucket of water on the tank, on any of its blocks. It goes to the water, never into the fluid.
6. Set the servers in, from its screen, or hold one and use the tank's roof over the seat you want. A server brings its disks inside its item ([](jsc:rack_drive_bays)).
7. Open its screen with an empty hand. See that PUMP is on, and press POWER.

It works when the screen says ONLINE and HEAT OUT says "Water".

## Its fluid

It holds 16 buckets, and one fluid at a time ({{table}}).

Table: The two fluids

| Fluid | Takes away at most | Notes |
| --- | --- | --- |
| Immersion Oil | about 100 kW | Single-phase: it never boils and carries the heat away by flowing. |
| Two-Phase Immersion Fluid | about 200 kW | It boils on the hot chips and condenses on the tank's coil. It boils off slowly as it works, a millibucket a minute for every 20 kW, and must be topped up. |

A Chemical Reactor makes both: the oil from acetylene and hydrogen, and the two-phase fluid from hydrofluoric acid and methanol ([](jsc:chemistry_machines)).

You see the fluid through the front of the tank, as high as there is of it, with the servers in it and their lamps working. The oil is amber. The two-phase fluid is pale blue: while the servers run it bubbles off their chips, its vapour lies over it, and drops run back from the coil.

Below three quarters full, the servers' tops stand out of the fluid and it takes less heat away. Below nine tenths, the FLUID lamp turns amber and the screen asks you to top it up.

## Its water

The fluid gives its heat to the tank's heat exchanger, and the water takes it away, a kilowatt for each millibucket a second, as far as its fluid carries. A Dry Cooler makes the hot water cold again, up to 100 kW of it in a cold place, and less where the air is warm. For more, use more of them, or a Chiller and a Cooling Tower ([](jsc:liquid_cooling)).

That water is all its cooling. With the PUMP switch off, no water or no fluid, nothing takes the heat away: the fluid heats, and the servers slow down and then trip, as in any rack ([](jsc:rack_cooling_and_heat)).

## Its screen

Its screen shows its servers standing in the fluid, their heat sinks glowing with their load.

Table: What the tank's screen shows

| Part | What it shows |
| --- | --- |
| HEAT | What the servers give off, against what the water can take away. |
| LEVEL | How full of fluid it is. |
| FLUID | How hot the fluid is. |
| HEAT OUT | Where the heat goes: "Water", "Short of water", "No water" or "Pump off". |
| POWER | Switches every server off, or every one on when none runs. |
| PUMP | Moves the fluid through the heat exchanger. Leave it on. |

> [!NOTE]
> The HEAT LINE switch is greyed: the tank's heat out through a HEAT line to the machines that use it comes with J's Industrial.

Broken, the tank keeps its fluid inside its item, and gives you back its servers.

## How to make it

```recipes
type: jsc:exa_electronics
making: jsc:immersion_tank
```

## If something goes wrong

> [!PROBLEM] The servers slow down and trip.
> The heat is not going out. Check the PUMP switch, the cold water coming in, room for the hot water going out, and the fluid's level.

> [!PROBLEM] HEAT OUT says "Short of water".
> The heat asks for more water than comes in. Use another bucket of water on the tank, and see that the Dry Cooler is formed, has energy, and stands where the air is cool.

> [!PROBLEM] The fluid will not go in.
> The tank holds one fluid at a time. Empty it before you change from the oil to the two-phase fluid, or back: use empty buckets on it.

> [!PROBLEM] The monitor shows nothing, and the tank holds two servers or more.
> A monitor needs a KVM Switch to choose between them, and the tank takes none. Reach each one by its name with ssh ([](jsc:remote_access)). Remote Control lists the tank once, as it does a rack, and not each server in it.

> [!SEE] jsc:liquid_cooling, jsc:server_racks, jsc:rack_drive_bays
