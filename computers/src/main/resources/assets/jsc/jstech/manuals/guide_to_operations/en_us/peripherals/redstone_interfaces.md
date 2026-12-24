---
section: peripherals
order: 76
icon: jsc:standard_redstone_interface
shows: [jsc:standard_redstone_interface]
covers_family: jsc:redstone_interfaces
---
# Redstone Interfaces

A Redstone Interface is a small block that lets a program read the redstone signal at one of its faces, or emit a signal from that face. With one, a program opens a door, starts a machine or notices a lever pulled. Redstone is the wiring of Minecraft. A computer reaches the interface through a peripheral cable, as it reaches its other devices ([](jsc:peripheral_cables)), and the programs that use it are written in IQL or in Sigma ([](jsc:redstone_programs)).

```scene
{"balloons": [{"detail": "It reads or emits the redstone signal at the face it looks at.", "number": 1, "part": {"box": [5, 1, 15, 11, 7, 16], "x": 12, "y": 0, "z": 11}, "text": "The lens"}, {"number": 2, "part": {"x": 12, "y": 0, "z": 11}, "text": "The Redstone Interface"}, {"detail": "It lights while the interface emits a signal.", "number": 3, "part": {"x": 12, "y": 0, "z": 12}, "text": "A redstone lamp"}, {"detail": "It plugs into the back of the interface.", "number": 4, "part": {"x": 12, "y": 0, "z": 10}, "text": "The Peripheral Cable"}, {"number": 5, "part": {"x": 14, "y": 0, "z": 10}, "text": "The computer"}], "blocks": [{"state": "jsc:personal_computer[facing=south]", "x": 14, "y": 0, "z": 10}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,8240,0,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 0, "z": 10}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2088,0,0,0,0,0]}", "state": "jscore:cable", "x": 12, "y": 0, "z": 10}, {"data": "{Emits:1b,Strength:15,LinkedOwner:3848290738176L}", "state": "jsc:standard_redstone_interface[facing=south]", "x": 12, "y": 0, "z": 11}, {"state": "minecraft:redstone_lamp[lit=true]", "x": 12, "y": 0, "z": 12}], "caption": "A Redstone Interface, its lens toward a redstone lamp that it lights, cabled to its computer. Drag the scene to see the back.", "height": 110}
```

> [!DEFINE] Lens
> The face of the block that reads or emits a signal. It points the way you look as you place the block, away from you.

Place it the way you place an observer. Its lens points toward what you look at. Its back, where the cable plugs in, faces you. Only the lens reads or emits. In front of a sensor or a machine of the series, the lens also reads the strength it reports, as a comparator would, though it gives no redstone of its own.

The interface has two modes. Its signal strength runs from 0 to 15 in either mode.

> [!DEFINE] Signal strength
> How strong a redstone signal is, from 0 to 15.

{{table}} shows the two modes.

Table: The two modes

| Mode | What it does | What the window shows |
| --- | --- | --- |
| IN | Reads the signal that comes into its lens. | Reads, with the strength |
| OUT | Emits a signal from its lens. | Emits, with the strength |

A program sets the mode and the strength. The window says which program set them last.

You can set them by hand too. Click the interface to open its window, then click IN or OUT. While the interface is linked and emits, click a cell of the STRENGTH row to set the strength it emits. A setting you make clears the mark of the program that set it last. Emitting, the interface powers the block in front of its lens strongly, as a lever powers the block it stands on.

Name the interface in its window, with up to 32 characters. The name is taken when you close the window. Programs find an interface by that name, whatever the case of its letters, and no two interfaces of one computer can share a name. Until you name it, it answers to "Redstone Interface".

The interface has no power of its own: it takes it from the computer, through the cable. With no computer at the other end of its cable, or when the computer has disabled it ([](jsc:disable_device)), its window says "Off, no power", and it reads and emits nothing. It keeps its mode and its strength until a computer is linked to it again. A computer that is switched off still powers it, so what it emits stays as the program left it.

## The window

Table: Part of the window

| Part | What it shows |
| --- | --- |
| NAME | The name of the interface. Programs find it by this name. |
| COMPUTER | The computer the interface is linked to, or "None". |
| SIGNAL | Whether the interface reads or emits, with the strength. |
| STRENGTH | The signal strength, from 0 to 15, and the row of cells you click to set it while the interface emits. |
| MODE | IN or OUT, two buttons you click. Beside them, "Set by" and the name of the program that last set the mode and the strength. |
| SOFTWARE | The IQL statement and the Sigma call that set the interface as it stands now, as a program would write them. |

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_redstone_interface
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_redstone_interface
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_redstone_interface
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_redstone_interface
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_redstone_interface
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_redstone_interface
```

## If something goes wrong

> [!PROBLEM] It reads and emits nothing.
> Its window says "Off, no power". Join the interface to a computer with a peripheral cable ([](jsc:peripheral_cables)), or enable it again if the computer has disabled it.

> [!PROBLEM] The name is refused: "Another interface already has this name".
> Pick another name for this interface, in its window.

> [!PROBLEM] A program cannot find the interface.
> Check the name in its window. Programs find an interface only by its name.

> [!SEE] jsc:redstone_programs, jsc:redstone_library
