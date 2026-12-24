---
section: starting_a_computer
order: 3
icon: jsc:personal_computer
---
# Turning the computer on

Turning a computer on starts a sequence that you can watch on its monitor. It begins with a check of the hardware, then it looks for a system to start, and then the system loads.

The check is the power-on self-test (POST). The firmware ([](jsc:firmware)) checks each part it finds. This is also your one moment to reach the firmware's own screens, so keep your eye on it.

You need a computer whose build stands ([](jsc:first_computer)), energy reaching it ([](jsc:power_supplies)), and a monitor joined to it ([](jsc:monitors)).

## Pressing the button

1. Press the power button on the front of the case ([](jsc:case_front)).
2. Use the monitor's glass, and watch while the self-test runs.
3. Press [[DEL]] during the self-test to enter the Setup, or [[F12]] to open the Boot Menu. Press nothing, and the computer goes on to its system.

If you switch the computer off during its self-test, its screen stays up until you press [[Esc]].

Table: The keys while the computer starts

| Key | What it does |
| --- | --- |
| `DEL` | Enters the Setup, while the self-test runs. |
| `F12` | Opens the Boot Menu, when a disk or medium can start the computer. |
| Any key | After a self-test that finds nothing to start, goes to the Setup. |

## What the start-up screen shows

The older boards write what they find, a line at a time: the Vintage, the Legacy and the Transition. A new line appears about every 0.15 seconds, and one short beep at the end says that all is well. {{table}} shows the lines, in order.

```drawing jsc:post 97 A Vintage machine's self-test.
{"era":"vintage","at":90}
```

```table
{"caption": "The lines of the start-up", "heads": ["Line", "What it tells you"], "rows": [[{"literal": "Processor :"}, {"words": "The processor's name and its cores and clock speed, or \"not detected\". Legacy and Transition machines say Main Processor."}], [{"literal": "Board     :"}, {"words": "The motherboard's name. Legacy and Transition machines print it beside the computer's name instead."}], [{"literal": "Memory    :"}, {"words": "The memory counted so far, which climbs while it is tested, and then OK. Legacy and Transition machines say Memory Testing."}], [{"literal": "Video     :"}, {"words": "The graphics card's name, or none when there is no card. Legacy and Transition machines say Video Adapter."}], [{"literal": "Detecting drives"}, {"words": "The firmware looks for disks and drives, and lists each one it finds."}], [{"literal": "Booting from"}, {"words": "The disk the computer starts from, once it has found a system to start."}]]}
```

From the Standard on, the firmware hides all that behind a picture: its mark, the computer's name and a bar that fills. The parts are summed up in one line at the foot, on the left, and the two keys blink on the right.

```drawing jsc:post 97 A Standard machine's self-test.
{"era":"standard","at":90}
```

On every board, a part that needs your care brings a warning here: a worn power supply ([](jsc:power_supplies)), a computer that switched itself off from the heat ([](jsc:cooling)), or an overclock that failed ([](jsc:overclocking)). The start-up goes on after it.

## How long it takes

The self-test takes between 2 and 12 seconds. The more memory modules and devices it finds, the longer it takes, and a newer era finishes sooner.

After the self-test the system loads, which takes between 2 and 20 seconds. A big system, a slow disk and short memory make it longer. Shutting down takes a third of the boot time, but never less than 1 second or more than 5 seconds.

> [!DEFINE] Power-on self-test (POST)
> The check the firmware runs each time the computer starts, part by part, before it looks for a system.

> [!DEFINE] Setup
> The firmware's own settings screens. Its pages show the disks and the hardware the firmware found.

> [!DEFINE] Boot Menu
> The list the firmware opens with F12 to start a disk or medium, for this start only.

## If something goes wrong

> [!PROBLEM] Nothing starts when you press the power button.
> No energy reaches the computer, or it is still too hot after it switched itself off. Bring it an energy cable ([](jsc:power_supplies)), or let it cool down ([](jsc:cooling)). With no motherboard or no power supply in it, nothing comes on either ([](jsc:first_computer)).

> [!PROBLEM] The switch goes on, but the computer does not run.
> The parts do not make a valid build. See what each refusal means in ([](jsc:build_refusals)).

> [!PROBLEM] The fans turn, but there is no picture.
> The motherboard has no firmware, or the computer has no video output. The line over your hotbar says which when you use the monitor ([](jsc:firmware), [](jsc:graphics_cards)).

> [!PROBLEM] DEL does nothing.
> DEL works only while the self-test runs. Turn the computer off and on again, and press DEL in time.

> [!PROBLEM] F12 does nothing.
> The Boot Menu opens only when a disk or medium can start the computer ([](jsc:no_bootable_device)).

> [!SEE] jsc:firmware, jsc:setup_utility, jsc:boot_menu
