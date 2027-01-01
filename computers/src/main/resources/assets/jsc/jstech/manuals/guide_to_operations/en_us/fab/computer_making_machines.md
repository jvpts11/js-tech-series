---
section: fab
order: 45
icon: jsc:prebuilder_robot_arm
covers: [jsc:prebuilder_case_lift, jsc:prebuilder_robot_arm, jsc:prebuilder_parts_tray, jsc:preinstaller_cradle, jsc:preinstaller_console, jsc:preinstaller_disk_dock, jsc:preinstaller_board_fixture, jsc:prebuilder_terminal, jsc:preinstaller_terminal]
---
# The Prebuilder and the Preinstaller

These two machines make whole computers, ready to place and switch on, for you or for the network's autocrafting: the Prebuilder puts a computer together from its parts, and the Preinstaller writes what it runs.

You can do without the Prebuilder, for you can put a computer together by hand. The Preinstaller you need: every motherboard assembled at a bench or on an Electronics Assembly Line comes with no firmware on it, and a computer built on one only turns its fans ([](jsc:firmware)). The boards you find or buy have theirs.

```table
{"caption": "Each machine's size, its step and its draw", "heads": ["Machine", "Size", "Step", "Draw"], "rows": [[{"words": "Prebuilder"}, {"words": "3 × 3 × 2"}, {"words": "13 s, and 2 more every 3 parts"}, {"amount": 1000, "unit": "W"}], [{"words": "Preinstaller"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1000, "unit": "W"}]]}
```

## The Prebuilder

Give the Prebuilder one empty case, in the slot marked CASE, and the parts that go in it, in any order, up to 16 stacks of them. The case is a one-block computer, such as a Personal, a Crafting or a Cluster Management Computer, or a rack server. Notebooks it does not build, and Mainframes and every other machine of several blocks are the work of the larger one ([](jsc:large_computer_machines)). It puts every part in its seat by the same rules as the assembly screen ([](jsc:assembly_screen)), the board first, and gives you the computer with every part inside.

What the case has no room for, such as one memory module too many, stays in the machine for the next computer. When the case cannot take a part at all, it builds nothing and says why, on its terminal's screen and in its window.

```multiblock
id: jsc:chain/prebuilder
caption: The Prebuilder, built
height: 160
```

```recipes
type: minecraft:crafting
making: jsc:prebuilder_terminal
```

## The Preinstaller

The Preinstaller writes the firmware of the board's era, then a system and its programs onto the system disk, as an installer would ([](jsc:installing)). You lay the install media among its inputs, up to 8 of them: it reads them and leaves them there, never used up. The media are the ones you would install from by hand, found in abandoned buildings or bought from a Programmer ([](jsc:programs)).

It takes one thing to write onto at a time, in the slot marked WORK. {{table}} says what it writes onto each.

Table: What the Preinstaller writes

| You put in | It writes |
| --- | --- |
| A computer with its parts | its firmware, a system and programs |
| A loose motherboard | its firmware |
| A loose disk | a system and programs |
| A rack server | its firmware alone: put its drives in one by one, as loose disks |
| A notebook | nothing: take its disk out, and put that in |

A job takes the machine's step and a second more for every 100 MB it writes.

```multiblock
id: jsc:chain/preinstaller
caption: The Preinstaller, built
height: 160
```

```recipes
type: minecraft:crafting
making: jsc:preinstaller_terminal
```

Put a Crafting Interface against the inlet of each, and the network's autocrafting makes computers from the ore to the desktop ([](jsc:crafting_interfaces)).

## If something goes wrong

> [!PROBLEM] The Prebuilder builds nothing and names a part.
> That part has no seat left in the case, or the case's rules refuse it. Take it out, or give a case and a board that take it.

> [!PROBLEM] The Preinstaller says there is nothing to write.
> The board's firmware is written already, and no medium brings a system or a program the computer lacks.

> [!PROBLEM] The Preinstaller refuses a system.
> The system needs a computer of a later era, another processor, more room on the disk, or every one of its install disks among the inputs. It takes the media of one system at a time.

> [!PROBLEM] The Preinstaller says a program needs a system first.
> A program goes on a disk that has a system: put the system's medium in with the program's.

> [!PROBLEM] A program written onto a loose disk does not open, and says what the computer lacks.
> A loose disk is in no computer the Preinstaller could ask, so it writes what you give it. The computer you put the disk in looks as you open the program. Give it the processor or the memory the message names, or move the disk to a computer that has them.

> [!SEE] jsc:building_chain_machines, jsc:firmware, jsc:crafting_interfaces
