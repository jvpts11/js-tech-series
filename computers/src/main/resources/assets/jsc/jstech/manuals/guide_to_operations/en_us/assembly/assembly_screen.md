---
section: assembly
order: 15
icon: jsc:personal_computer
shows: [jsc:motherboard_atx_standard_lga1150, jsc:cpu_integra_centro_c5_4690k, jsc:ram_ddr3_8192, jsc:gpu_vertex_gtx_970, jsc:psu_650g]
---
# The assembly screen

A computer here is a case with parts inside it, and the assembly screen is where you put them in. Right-click the case to open it. It shows the inside of the computer: a slot for each part, and the switches and lamps that run it. Sneak-click the side of the case with an empty hand, not one of its front parts, to take its left side panel off or put it back. With it off you see every part in its seat, each with its name or its size on it, and the cables that join them. The cables come by themselves as you put a part in.

You make the parts at the Electronics Workbench of their era ([](jsc:electronics_workbench)), find them in abandoned buildings ([](jsc:abandoned_buildings)) or buy them from the IT Technician ([](jsc:computer_villagers)).

```scene
{"balloons": [{"detail": "Every other part sits on it, and it decides which parts fit.", "number": 1, "part": {"box": [1, 5, 0, 13, 15, 3], "x": 15, "y": 0, "z": 15}, "text": "The motherboard"}, {"detail": "The processor sits under the cooler, in the socket its board names.", "number": 2, "part": {"box": [4, 10, 2, 9, 15, 7], "x": 15, "y": 0, "z": 15}, "text": "The processor and its cooler"}, {"detail": "Two modules stand in their slots.", "number": 3, "part": {"box": [9, 9, 1, 13, 15, 4], "x": 15, "y": 0, "z": 15}, "text": "The memory"}, {"number": 4, "part": {"box": [1, 7, 1, 11, 10, 5], "x": 15, "y": 0, "z": 15}, "text": "The graphics card"}, {"number": 5, "part": {"box": [1, 0, 1, 13, 4, 9], "x": 15, "y": 0, "z": 15}, "text": "The power supply"}, {"number": 6, "part": {"box": [9, 0, 6, 14, 2, 11], "x": 15, "y": 0, "z": 15}, "text": "The hard disk"}, {"detail": "It sits on the board itself, not in a bay.", "number": 7, "part": {"box": [8, 6, 1, 12, 8, 3], "x": 15, "y": 0, "z": 15}, "text": "The M.2 drive"}, {"detail": "It sits behind the front of the case.", "number": 8, "part": {"box": [7, 12, 3, 16, 15, 13], "x": 15, "y": 0, "z": 15}, "text": "The DVD drive in the bay"}], "blocks": [{"data": "{Hardware:{Size:15,Items:[{Slot:0,id:\"jsc:motherboard_atx_standard_lga1150\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4690k\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_970\",count:1},{Slot:10,id:\"jsc:psu_650g\",count:1},{Slot:11,id:\"jsc:disk_hdd_4t\",count:1},{Slot:12,id:\"jsc:disk_nvme_500g\",count:1},{Slot:13,id:\"jsc:internal_dvd_drive\",count:1}]},SidePanelOff:1b}", "state": "jsc:personal_computer[facing=east]", "x": 15, "y": 0, "z": 15}], "caption": "A Personal Computer with its side panel off and every part in its seat. Drag it to turn the case.", "height": 130, "view": {"pitch": 20.0, "yaw": -20.0, "zoom": 1.2}}
```

A computer runs only when its parts make a build that stands. It needs a motherboard, a processor, memory and a power supply, and a cooler over the processor so that it does not overheat. A disk holds its system. Without a graphics card the monitor stays dark, unless the processor has graphics built in.

The motherboard goes in first: until there is one, the slots of the processor, the memory, the cards and the disks take nothing. You read the state of the build in the header of the window. Hold a part over a slot that does not take it, and the window says why ([](jsc:build_refusals)).

> [!DEFINE] Build
> The set of parts in the slots of the assembly screen. It is valid when it has no problems.

> [!DEFINE] Motherboard
> The board every other part sits on. It decides which parts the computer can take.

> [!DEFINE] Processor (CPU)
> The part that does the computing. CPU stands for central processing unit.

> [!DEFINE] Memory (RAM)
> Where a computer keeps what it works on right now. RAM stands for random-access memory.

> [!DEFINE] Graphics card (GPU)
> The part that draws the picture for the monitors. GPU stands for graphics processing unit.

> [!DEFINE] Power supply (PSU)
> The part that gives power to the other parts. PSU stands for power supply unit.

> [!DEFINE] Socket
> The place on the board where a processor sits. A processor fits only the socket its board names.

> [!DEFINE] RAM buffer
> How many items a computer can hold while it moves them: the total buffer of its memory modules.

## Reading the window

The title in the header tells you which computer you are looking at ({{table}}).

Table: Title in the header

| Title | Computer |
| --- | --- |
| `PC` | A Personal Computer. |
| `WORKSTATION` | A Workstation Computer. |
| `SPARKSTATION`, `ULTRA`, `BLADE`, `ZX` | A workstation of Sun or Pakard, by its line. |
| `RUSSET` | A computer of Quince. |
| `CC` | A Crafting Computer. |
| `CMC` | A Cluster Management Computer (CMC). |
| `RIG` | A Mining Computer. |
| `MAINFRAME` | A Mainframe. |
| `WAN GATEWAY` | A WAN Gateway Computer. |
| `SERVER` | A server, of a Server Rack or of a Floor Server. |
| `SUPERCOMPUTER NODE` | A node of a supercomputer, for a Supercomputer Rack. |

The word in the top right tells you the state of the computer ({{table}}).

Table: The state word

| Word | Colour | What it means |
| --- | --- | --- |
| `OFFLINE` | Red | The build is not valid: there is no build, or it has problems. |
| `READY` | Amber, or green on a server | The build is valid, and the computer is switched off. |
| `ONLINE` | Green | The build is valid, and the computer is switched on and runs. |
| `NO FIRMWARE` | Amber | The computer is switched on, but its board has no firmware: its fans turn and nothing more ([](jsc:motherboards)). |
| `THROTTLED` | Amber | The computer runs, but slowed down by its heat ([](jsc:cooling)). |
| `STANDBY` | Amber | This Mainframe waits to take over from another ([](jsc:failover)). |
| `CONFLICT` | Red | Two Mainframes share one network ([](jsc:network_identity)). |
| `UNASSEMBLED` | Dim | A server with no motherboard or no power supply yet. |
| `ERROR` | Red | A server whose build has problems: CHECKS lists them. |
| `WARN` | Amber | A server that runs with a card that does nothing, or with no memory module: CHECKS names the card. |

Three lamps show what the computer is doing ({{table}}).

Table: The lamps

| Lamp | Lit when |
| --- | --- |
| `PWR` | Green while the computer runs. Red while it does not. |
| `DISK` | Amber while the computer works its disk. |
| `NET` | In the accent colour while the computer is linked to a network. |

A tower has readouts that show its numbers. Hover one to read its tooltip.

Table: The readouts of a tower

| Readout | What it shows |
| --- | --- |
| `CAPACITY` | The items per tick (it/t) the computer handles, lit while it runs. |
| `RAM BUFFER` | The buffer of its memory, in items (it). |
| `NETWORK` | LINKED in the accent colour on a network, otherwise a dim "--"; the tooltip counts the linked servers. With two graphics cards or more, GRAPHICS takes its place ([](jsc:graphics_cards)). |
| `DRAW` | The watts its parts ask for, against what its power supply gives. NO POWER means that no energy reaches the computer ([](jsc:power_supplies)). |
| `TEMP` | How hot the computer is. The tooltip says what its cooling lacks ([](jsc:cooling)). |

A Crafting Computer shows CRAFT and RECIPE ROM, for its Crafting Cards, in place of RAM BUFFER ([](jsc:crafting_cards)). A Cluster Management Computer shows CLUSTERS and MANAGEMENT ([](jsc:cluster_management_computers)).

## The board and the cooling

Two tabs under the lamps turn the window from one face to the other. BOARD shows the slots of the parts. COOLING shows a seat for a cooler over each processor, and the seats of the case fans.

Do not leave the second face empty. A processor with no cooler over it overheats as soon as it works, whatever the case takes away, and the computer shuts itself down. The lamp of the COOLING tab is lit while something is missing there ([](jsc:cooling)). A server has no such face: its rack cools it.

## The switches and the power button

The large button on the left of a tower's front panel is POWER. It switches the computer on and off. A tower has two switches.

Table: The switches of a tower

| Switch | What it does |
| --- | --- |
| `AUTO START` | Keeps the computer on while its build stands (see below). |
| `SIDE PANEL` | Lit while the side panel is off, so you can see the parts. On a low Sun case it reads LID. |

Switch AUTO START on while the build is valid, and the computer turns on at once. It stays on as long as the build stands. While it runs with AUTO START on, POWER is locked, and its tooltip says: "Auto start keeps it on: switch auto start off to switch it off here". If you shut the computer down from its own system, POWER switches it on again.

If the build stops standing, the computer goes dark. When the build stands again with AUTO START on, the computer comes back on by itself.

If you switch the power on with an invalid build, the switch goes on, but the computer does not run. The board then tests itself and beeps its failure.

While the build is not valid, hovering POWER shows three lines: "Not a computer yet", then "Needs a board, a CPU, RAM, a disk and a PSU", then "Then press to switch on". The middle line is a general reminder, so it does not name the part that is wrong. POWER also tells you when the power supply has failed, and when the computer is still too hot to start.

The readouts and the POWER button show their tooltip only when the mouse rests on them and the cursor holds nothing.

The screen of a Mainframe has AUTO START and FAILOVER. Read about failover in [Failover](jsc:failover) and about the Mainframe in [Mainframes](jsc:mainframes).

## Naming the computer

The name field in the header names the computer. It takes up to 32 characters, and it saves each change as you type. An empty field shows a hint that invites you to name the computer.

## Taking a computer with you

Break a computer and it comes back to you whole: one item with every part in its seat, and its name. Its tooltip lists the parts inside it, with the firmware on the board and the system on the disks. Place it again and it stands as it was. Only what its front holds comes out on its own: the discs, the USB sticks and the disk in a hot-swap bay.

## To make a computer run

1. Right-click the case to open the assembly screen.
2. Put the motherboard in, then the other parts into the slots it opens.
3. Open COOLING, and put a cooler over the processor and fans in the case.
4. Bring energy to the case, with any cable that carries it ([](jsc:power_supplies)).
5. Read the word in the header: READY means the build is valid and the computer is off.
6. Press POWER, or switch AUTO START on to keep the computer on.

You know it worked when the word turns to ONLINE and the PWR lamp turns green. From there you use the computer at a monitor ([](jsc:monitors)), where you install a system on it ([](jsc:installing)).

## If something goes wrong

> [!PROBLEM] The POWER button does nothing.
> No energy reaches the computer, and its DRAW readout says NO POWER; or it is still too hot to start, or its power supply has failed, and the tooltip of POWER says so. If the computer runs and does not switch off, AUTO START is on: switch it off first.

> [!PROBLEM] The switch is on, but the computer stays off.
> The build is not valid. Hover POWER: its three lines name the parts a computer needs. On a server, the CHECKS list names each problem ([When the build is refused](jsc:build_refusals)).

> [!PROBLEM] The window takes none of the parts.
> There is no motherboard yet. Put one in, and its slots open.

> [!PROBLEM] A part sits in the window and does nothing.
> You changed the motherboard for one with fewer slots, and the part kept its old place. Take the part out, or use a board with more slots ([](jsc:motherboards)).

> [!SEE] jsc:first_computer, jsc:case_front, jsc:build_refusals, jsc:cooling
