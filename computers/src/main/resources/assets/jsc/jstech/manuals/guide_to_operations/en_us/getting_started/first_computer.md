---
section: getting_started
order: 2
icon: jsc:personal_computer
shows: [jsc:personal_computer, jsc:motherboard_atx_standard_lga1150, jsc:cpu_integra_centro_c5_4690k, jsc:ram_ddr3_8192, jsc:gpu_vertex_gtx_970, jsc:psu_650g, jsc:disk_ssd_1t, jsc:monitor, jsc:dock_station]
---
# Building your first computer

Building a computer is easier than it sounds. You place a case, put the parts in it one by one, bring it energy, and then you add a monitor. This page builds a computer of the Standard era, and every other era goes the same way.

You will need a case with its parts, a cable that carries energy, a monitor, and the install medium of a system. In creative, take them from the creative tab J's Computers - Standard.

Place the Personal Computer and use it: its window opens, which is the inside of the case, with one place for each part. A case on its own does nothing yet.

## In survival

In survival there are four ways to get a computer and its parts, and you can mix them:

1. Loot an abandoned building: its chests and hardware boxes hold computers and parts of the era of the place ([](jsc:abandoned_buildings)).
2. Buy parts from the IT Technician, a villager who sells boards with their firmware, network cables and monitors ([](jsc:computer_villagers)).
3. Assemble the parts at the Electronics Workbench of their era. You start with the Vintage bench, and each bench makes the next one ([](jsc:electronics_workbench)).
4. Make what the bench asks for from the ore, through the chain of machines ([](jsc:fab_from_ore)).

> [!CAUTION] A motherboard you assemble at a bench has no firmware on it, and a computer built on it only turns its fans. Take the board to a Preinstaller first ([](jsc:computer_making_machines)). A board you find or buy has its firmware already.

## Making the parts of this computer

These parts are of the Standard era, so they are made at the Standard Electronics Workbench ([](jsc:electronics_workbench)): a motherboard, a processor, memory, a graphics card, a power supply, a disk, and then the case and the monitor.

```recipes
type: jsc:standard_electronics
making: jsc:motherboard_atx_standard_lga1150
```

```recipes
type: jsc:standard_electronics
making: jsc:cpu_integra_centro_c5_4690k
```

```recipes
type: jsc:standard_electronics
making: jsc:ram_ddr3_8192
```

```recipes
type: jsc:standard_electronics
making: jsc:gpu_vertex_gtx_970
```

```recipes
type: jsc:standard_electronics
making: jsc:psu_650g
```

```recipes
type: jsc:standard_electronics
making: jsc:disk_ssd_1t
```

```recipes
type: jsc:standard_electronics
making: jsc:personal_computer
```

```recipes
type: jsc:standard_electronics
making: jsc:monitor
```

## The parts

1. Put a motherboard in. It is the board the other parts sit on, and the case takes only a board of its own era ([](jsc:motherboards)).
2. Put a processor in. Its socket must match the board's socket ([](jsc:processors)).
3. Put memory in. The board takes some kinds of memory and not others ([](jsc:memory)).
4. Put a graphics card in. Without one the monitor has no picture, unless the processor has graphics built in ([](jsc:graphics_cards)).
5. Put a disk in. The system is installed on it, and your files are kept on it ([](jsc:disks)).
6. Put a power supply in. It gives the parts their power, rated in watts (W), so its watts must cover what they draw ([](jsc:power_supplies)).
7. Open the COOLING face of the window, and put a cooler over the processor. Without one the computer starts, but it heats up as it works, slows down and in the end switches itself off ([](jsc:cooling)).

The word in the top right of the window tells you how you are doing: OFFLINE while something is missing or does not fit, READY once the parts make a computer.

A part that does not fit does not go into its slot, and the window says why. A processor or a memory module must match the board's socket, era and memory generation. A graphics card must fit the board's bus.

A computer with no disk still switches on, and then it reports that no system can start ([](jsc:no_bootable_device)).

## The energy

A computer runs on energy, and its power supply takes it from a cable. Bring any cable that carries energy to any face of the case: J's Energy, or the Forge Energy (FE) of other mods ([](jsc:power_supplies)). J's Computers has no generator of its own, so the energy comes from another mod's.

## The monitor

A computer with no screen is not much use. Place a Monitor ([](jsc:monitors)) right against the case, and it is joined to the computer. Lay a [Peripheral Cable](jsc:peripheral_cables) when the monitor has to stand further away.

```scene
{"balloons": [{"number": 1, "part": {"x": 14, "y": 0, "z": 15}, "text": "The Personal Computer"}, {"detail": "Press it to turn the computer on.", "number": 2, "part": {"box": [12, 9, 15, 14, 12, 16], "x": 14, "y": 0, "z": 15}, "text": "Power button"}, {"number": 3, "part": {"x": 16, "y": 0, "z": 15}, "text": "The Monitor"}, {"detail": "It joins the monitor to the computer when the monitor cannot stand against the case.", "number": 4, "part": {"x": 15, "y": 0, "z": 15}, "text": "The Peripheral Cable"}], "blocks": [{"data": "{Hardware:{Size:15,Items:[{Slot:0,id:\"jsc:motherboard_atx_standard_lga1150\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4690k\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_970\",count:1},{Slot:10,id:\"jsc:psu_650g\",count:1},{Slot:11,id:\"jsc:disk_ssd_1t\",count:1}]},ManualOn:1b,Lamps:1}", "state": "jsc:personal_computer[facing=south]", "x": 14, "y": 0, "z": 15}, {"data": "{Lit:1b,SwitchedOn:1b}", "state": "jsc:monitor[facing=north,button=true,lit=true,on=true]", "x": 16, "y": 0, "z": 15}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,4116,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 15}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,40,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 14}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2072,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 14}], "caption": "A Personal Computer with its Monitor, joined by a Peripheral Cable. Drag it to see the back.", "height": 120}
```

You use the system and its programs at the monitor, not in the window of the case: use the monitor's glass to sit down at the computer.

## Turning it on

A new computer has no system, so the first thing you do with it is install one. The systems of the Standard era, such as Frames 10, come on a USB stick. You find the stick in abandoned buildings, buy it from a Programmer, or take it from the creative tab.

> [!DEFINE] Install medium
> The floppy, CD, DVD or USB stick a system is installed from. The installer is the program on it.

1. Hold the stick with the installer of Frames 10, and use a USB port on the front of the case to plug it in ([](jsc:case_front)). A Dock Station joined to the computer reads it too ([](jsc:dock_station)).
2. Press the power button on the front of the case, and watch the monitor ([](jsc:turning_on)).
3. The disk has no system yet, so the computer opens its Setup. Pick the stick there and press [[Enter]] to start the installer, then follow it ([](jsc:installing)).

You are done when the monitor shows the desktop. From then on, the power strip on the left of the monitor's screen has two buttons, Shut down the PC and Restart the PC.

## If something goes wrong

> [!PROBLEM] The POWER button's tooltip says "Not a computer yet".
> A build needs a motherboard, a processor, memory and a power supply. The tooltip also names a disk: put one in as well, so the computer has a system to start from.

> [!PROBLEM] Nothing happens when you press the power button.
> No energy reaches the computer. Bring a cable that carries energy to any face of it ([](jsc:power_supplies)).

> [!PROBLEM] The fans turn, but the monitor says the motherboard has no firmware.
> The board came from a bench. Take it to a Preinstaller, which writes the firmware onto it ([](jsc:firmware)).

> [!PROBLEM] The switch goes on, but the computer does not run.
> The build is refused. Check the parts against each other: the socket, the era, the memory generation and the power ([](jsc:build_refusals)).

> [!PROBLEM] The computer gets slow, then switches itself off.
> It is too hot. Put a cooler over the processor and fans in the case ([](jsc:cooling)).

> [!PROBLEM] The monitor says "No computer found in range over a Peripheral Cable".
> Put the monitor right against the case, or lay a Peripheral Cable between them ([](jsc:peripheral_cables)).

> [!PROBLEM] The monitor says "The computer has no video output: install a graphics card".
> Put a graphics card in the case, or use a processor with graphics built in ([](jsc:graphics_cards)).

> [!PROBLEM] The monitor says "No signal - the computer is powered off".
> Press the power button on the front of the case ([](jsc:case_front)).

> [!PROBLEM] The monitor says that the computer's parts do not make a computer.
> A computer up to the Transition era beeps an error too. A part is missing or does not fit, or the power supply gives less than the parts draw. Open the computer, and check it against the list of refusals ([](jsc:build_refusals)).

> [!PROBLEM] A processor or a memory module does not go into its slot.
> Check the board: the socket, the era and the memory generation must match ([](jsc:motherboards)).

> [!PROBLEM] The firmware reports that no system can start.
> No system is on a disk yet. Install one ([](jsc:installing)).

> [!SEE] jsc:turning_on, jsc:installing
