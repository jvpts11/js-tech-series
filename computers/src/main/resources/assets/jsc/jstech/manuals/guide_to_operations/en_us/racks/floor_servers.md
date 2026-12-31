---
section: racks
order: 61
icon: jsc:floor_server
shows: [jsc:floor_server]
covers: [jsc:sun_enterprise_450, jsc:floor_server_legacy, jsc:floor_server_transition, jsc:floor_server, jsc:floor_server_advanced, jsc:floor_server_exa, jsc:pakard_integrum_rx4640, jsc:pakard_integrum_rx3600]
---
# Floor Servers

A Floor Server is a real server that stands on the floor, with no rack: the way into servers for a small network or early in a game. It holds one server, which does everything a rack server does: it joins the network, runs the services ([](jsc:network_services)) and keeps the network's items on the disks in its bays.

> [!DEFINE] Floor Server
> A server in a case of its own, lying on the floor: two blocks wide, one tall and two deep, its top cover off so you see the board, the memory, the cards and the supplies you put in it, behind a wall of five fans.

```scene
{"blocks": [{"data": "{ServerParts:['jsc:motherboard_eeb_s_2011','jsc:cpu_integra_servo_2620','jsc:cpu_integra_servo_2620','minecraft:air','minecraft:air','jsc:ram_ddr3_16384_rdimm','jsc:ram_ddr3_16384_rdimm','jsc:ram_ddr3_16384_rdimm','jsc:ram_ddr3_16384_rdimm','minecraft:air','minecraft:air','minecraft:air','minecraft:air','jsc:gpu_tessera_k40','minecraft:air','minecraft:air','jsc:optical_network_card','minecraft:air','minecraft:air','jsc:psu_1200p']}", "state": "jsc:floor_server[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "The Floor Server of the Standard, its top cover off. Drag it to turn it.", "height": 110, "view": {"pitch": 30.0, "yaw": -35.0, "zoom": 1.0}}
```

## Setting one up

1. Place it. It is placed whole, like a rack: it needs four blocks of room on the floor, the one you place, the one to its left as you face it, and the two behind them. Where something is in the way, nothing is placed, and particles mark the blocks in the way.
2. Use it to open its window, and press ASSEMBLY. Put in a board, a processor, memory and a power supply, as in any computer ([](jsc:assembly_screen)). A board you made at a bench needs its firmware first, which a Preinstaller writes ([](jsc:computer_making_machines)).
3. Put disks in the bays of its front, in the same window.
4. Bring energy to any of its blocks ([](jsc:power_supplies)).
5. Bring the network to its back, to either of the two blocks behind. It takes the backbone cable, which can come straight from the Mainframe, or the access cable, which comes from a router ([](jsc:data_cables)). Either has to be of its era or an earlier one.
6. Press PWR. Its card says ONLINE once it is on the network, and its disks are room for your items from then on.

To run programs and services on it, install a system: join a monitor and a drive to it with peripheral cables, on any face, or stand them against it ([](jsc:installing)). A rack server's board shows a picture by itself. The boards of the Sun and the Pakard ones do not: put a graphics card in one of their two card slots before you join the monitor.

## Its window

The server is the Floor Server's own: it comes with it, empty, and never leaves it. The window shows:

- its front's bays, where the disks go, as in a rack's front ([](jsc:rack_drive_bays)). A RAID controller in the server makes them one array ([](jsc:raid_arrays));
- PWR, its power switch;
- ASSEMBLY, which opens the server's assembly. It opens only with the server switched off: switch it off first;
- the server's card: its state, the disk it boots from, its system, its network and its array.

## The eight of them

Every Floor Server's server takes two processors, eight memory modules and two cards. The generic ones take the rack servers' boards of their own era; Sun's and Pakard's take only their maker's own.

Table: The Floor Servers

| Floor Server | Era | Board | Drive bays |
| --- | --- | --- | --- |
| Sun Enterprise 450 | Vintage | Sun Gigaplane | 6 |
| Legacy Floor Server | Legacy | a server board | 6 |
| Pakard Integrum rx4640 | Legacy | Pakard zx1 | 8 |
| Transition Floor Server | Transition | a server board | 8 |
| Pakard Integrum rx3600 | Transition | Pakard zx2 | 8 |
| Floor Server | Standard | a server board | 12 |
| Advanced Floor Server | Advanced | a server board | 24 |
| Exa Floor Server | Exa | a server board | 16 |

Broken, a Floor Server is given back whole, its server and the disks in its bays inside it. Placed again, it is the same server, with its name and its place on the network.

It takes away 1,000 W of heat, as a rack does by itself, and has no room for a Cooling Unit. Two big graphics cards may be too much for it ([](jsc:rack_cooling_and_heat)).

## How to make it

The bench of each era makes the case ([](jsc:electronics_workbench)), and the board and the parts go in afterwards, at ASSEMBLY. Here is the recipe of each, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:sun_enterprise_450
```

```recipes
type: jsc:legacy_electronics
making: jsc:floor_server_legacy
```

```recipes
type: jsc:legacy_electronics
making: jsc:pakard_integrum_rx4640
```

```recipes
type: jsc:transition_electronics
making: jsc:floor_server_transition
```

```recipes
type: jsc:transition_electronics
making: jsc:pakard_integrum_rx3600
```

```recipes
type: jsc:standard_electronics
making: jsc:floor_server
```

```recipes
type: jsc:advanced_electronics
making: jsc:floor_server_advanced
```

```recipes
type: jsc:exa_electronics
making: jsc:floor_server_exa
```

## If something goes wrong

> [!PROBLEM] ASSEMBLY does not open: "Switch the server off before you open it".
> The server is running. Switch it off with PWR, then press ASSEMBLY.

> [!PROBLEM] The Floor Server will not go down.
> It needs its four blocks of room. The particles show what is in the way.

> [!PROBLEM] A motherboard will not go in.
> Sun's Enterprise 450 takes only the Gigaplane, the Integrum rx4640 only the zx1 and the rx3600 only the zx2. The generic Floor Servers take the rack servers' boards of their own era, neither older nor newer.

> [!PROBLEM] The monitor does not join it.
> A Sun Enterprise 450, an rx4640 and an rx3600 have nowhere to plug a screen in until they have a graphics card. Put one in at ASSEMBLY.

> [!PROBLEM] The data cable does not join it.
> It goes in at the back only, and has to be of the Floor Server's era or an earlier one.

> [!PROBLEM] The window says OFFLINE.
> The cable at its back reaches no network. Follow it to the Mainframe or to the router ([](jsc:first_network)).

> [!SEE] jsc:server_racks, jsc:rack_drive_bays, jsc:raid_arrays
