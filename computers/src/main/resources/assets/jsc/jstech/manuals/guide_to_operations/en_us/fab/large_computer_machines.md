---
section: fab
order: 45
icon: jsc:heavy_robot_arm
covers: [jsc:gantry_beam, jsc:heavy_robot_arm, jsc:kitting_table, jsc:assembly_rail, jsc:chassis_dock, jsc:scanner_bar, jsc:media_library, jsc:disc_lift, jsc:plug_head, jsc:console_tower, jsc:large_prebuilder_terminal, jsc:large_preinstaller_terminal]
---
# The Large Prebuilder and the Large Preinstaller

These two do for the machines of several blocks what the [Prebuilder and the Preinstaller](jsc:computer_making_machines) do for a Personal Computer: one puts the machine together from its parts, the other writes what it runs. You can do without the Large Prebuilder, for you can place a [Mainframe](jsc:mainframes) and fill it by hand. It is there for when you build many, or want the network to build them.

Both are seven blocks wide, five tall and six deep, with an open middle where the machine is worked on. They are built from the Vintage on, and work on the machines of every era.

```table
{"caption": "How long each takes, and its draw", "heads": ["Machine", "Time", "Draw"], "rows": [[{"words": "Large Prebuilder"}, {"words": "10 s, and half a second a part"}, {"amount": 3000, "unit": "W"}], [{"words": "Large Preinstaller"}, {"words": "14 s, and a second for every 100 MB it writes"}, {"amount": 3000, "unit": "W"}]]}
```

## The Large Prebuilder

Give it one empty cabinet, in the slot marked CASE, and the parts that go in it, in any order. Each of the 16 other slots takes up to eight of one part. {{table}} says what it builds.

Table: What the Large Prebuilder builds

| The cabinet | What goes in it |
| --- | --- |
| Mainframe | its board, processors, coolers, memory, cards, supply and disks |
| Subframe | the same, and its second supply |
| WAN Gateway | the same as a Mainframe's |
| Floor Server | its server's parts, and the drives of its bays |
| Storage, Card Expansion or Memory Expansion Module | its disks, its cards or its memory |

The cabinet rolls out of the housing on its rails, and the two arms bring the parts from the tables to their seats, the board first. A lamp on the sign over the shutter comes on for each share of them that is in. At the end the scanner's bar passes over the machine, and it rolls back in.

What comes out is one item, the machine with every part inside. Place it as you would an empty one, and it stands assembled. Break it, and it gives back its cabinet and its parts apart, as always.

What the cabinet has no room for stays in the slots for the next one. When it cannot take a part at all, the machine builds nothing and says why.

```multiblock
id: jsc:chain/large_prebuilder
caption: The Large Prebuilder, built
height: 180
```

```recipes
type: minecraft:crafting
making: jsc:large_prebuilder_terminal
```

## The Large Preinstaller

It takes a Mainframe, a Subframe or a WAN Gateway with its parts inside, in the slot marked WORK, and the install media in the eight others. It writes the board's [firmware](jsc:firmware), then the system, then the programs, and reads the media without using them up.

The machine rolls out between the two towers, and the head comes down from the bridge and plugs into its front. The lift brings the disc down from the shelves to the reader, and the console on the right tower shows how much of the firmware, the system and the programs is written, and which of the machine's disks have the system.

A machine you filled by hand and placed is not an item any more, and does not fit in it: install that one from its monitor ([](jsc:installing)). A Floor Server's firmware is written on its board before the board goes in, in the small Preinstaller.

```multiblock
id: jsc:chain/large_preinstaller
caption: The Large Preinstaller, built
height: 180
```

```recipes
type: minecraft:crafting
making: jsc:large_preinstaller_terminal
```

Put a Crafting Interface against the inlet of each, and the network's autocrafting builds Mainframes ready to place ([](jsc:crafting_interfaces)).

## If something goes wrong

> [!PROBLEM] The Large Prebuilder says there is no empty cabinet among its parts.
> The machine in the slot has parts inside already, or it is one it does not build: a computer of one block goes in the small Prebuilder, and a module that holds no parts, such as the Power Module, is ready as it is.

> [!PROBLEM] The shape does not form.
> The middle stays open: look for a block left inside. The preview above shows each layer.

> [!PROBLEM] The Large Preinstaller refuses a system.
> The machine is of an earlier era than the system needs, its processor does not run it, its disk is too small, or one of the system's install disks is missing from the slots.

> [!SEE] jsc:computer_making_machines, jsc:mainframes, jsc:subframes, jsc:mainframe_modules
