---
section: systems_and_eras
order: 10
icon: jsc:vintage_personal_computer
shows: [jsc:vintage_personal_computer, jsc:legacy_personal_computer, jsc:transition_personal_computer, jsc:personal_computer, jsc:advanced_personal_computer, jsc:exa_personal_computer]
---
# The eras

Computers and parts of J's Computers belong to an era, a generation of hardware. The era tells you what a part fits with, how fast it is and how it looks. The eras run from Vintage to Exa, and each has its own word size, instruction set, firmware and media.

Table: The time each era stands for

| Era | Years | What it is like |
| --- | --- | --- |
| Vintage | The 1980s and 1990s | Beige cases, floppy disks and green text on a black screen. |
| Legacy | 2000 to 2004 | CDs, and the first Frames with windows. |
| Transition | 2005 to 2010 | DVDs, and the first 64-bit processors. |
| Standard | 2011 to 2016 | USB sticks, solid-state drives and mice in the firmware. |
| Advanced | 2017 to 2026 | The computers of today. |
| Exa | From 2027 | The computers of the years to come, with neural processors in every one. |

The word size is how much data a processor handles at once. Older computers had smaller words, so the room an item takes on a disk depends on the era ([](jsc:items_as_data)).

A disk's room is measured in megabytes (MB). The room per item is how many megabytes one item takes on a disk of that era.

{{table}} shows the eras:

```table
{"caption": "The eras", "heads": ["Era", "Word size", "Instruction set", "Room per item"], "rows": [[{"words": "Vintage"}, {"words": "16-bit"}, {"literal": "IA-16"}, {"amount": 1, "unit": "MB"}], [{"words": "Legacy"}, {"words": "32-bit"}, {"literal": "x86"}, {"amount": 16, "unit": "MB"}], [{"words": "Transition"}, {"words": "64-bit"}, {"literal": "x86-64"}, {"amount": 256, "unit": "MB"}], [{"words": "Standard"}, {"words": "64-bit"}, {"literal": "x86-64"}, {"amount": 256, "unit": "MB"}], [{"words": "Advanced"}, {"words": "64-bit"}, {"literal": "x86-64"}, {"amount": 256, "unit": "MB"}], [{"words": "Exa"}, {"words": "64-bit"}, {"literal": "x86-64 APX"}, {"amount": 256, "unit": "MB"}]]}
```

These are the instruction sets of the Integra and Velocion processors, which go in most computers. Quince, Sun and Pakard have others of their own ([](jsc:processors)).

Each era also has its own firmware and its own media:

Table: The firmware and the media of each era

| Era | Firmware | System medium | Application medium |
| --- | --- | --- | --- |
| Vintage | Text BIOS | Floppy Disk, in a Floppy Drive | Floppy Disk, in a Floppy Drive |
| Legacy | Blue BIOS | CD-ROM, in a CD Drive | CD-ROM, in a CD Drive |
| Transition | Grey BIOS, with tabs | DVD-ROM, in a DVD Drive | DVD-ROM, in a DVD Drive |
| Standard | UEFI | USB Flash Drive, in a Dock Station or a case's USB port | DVD-ROM for programs, USB Flash Drive for background services |
| Advanced | UEFI | USB Flash Drive, in a Dock Station or a case's USB port | Blu-ray for programs, USB Flash Drive for background services |
| Exa | UEFI | USB Flash Drive, in a Dock Station or a case's USB port | Blu-ray for programs, USB Flash Drive for background services |

## What fits with what

Parts do not mix freely across eras, so check the era of each part before you put it in; its tooltip says it. A Personal Computer takes only a motherboard of its own era. A processor, a memory module and a sound card must also match the era of the board. A graphics card is checked only for the bus it plugs into.

Some things do pass from one era to the next. A power supply of any era goes in any computer. A disk goes in a computer of its own era or a newer one, and an older one refuses it with "Too new for this computer:". A system runs on hardware of its era or newer ([](jsc:the_systems)).

## Moving up

A newer era is faster: its parts have more cores, higher clocks, more memory and faster disks. Its start-up also finishes sooner ([](jsc:turning_on)). To move up you need a new case, with a motherboard, a processor and memory of the new era. Your disks and your power supply come along, and so do the cards whose bus the new board still has.

Each era has an Electronics Workbench of its own, where you make its parts ([](jsc:electronics_workbench)). You also find parts in abandoned buildings, wherever you settle, though the Exa's lie only in its hyperscale datacenters ([](jsc:abandoned_buildings)). An IT Technician sells parts too, up to the Advanced ([](jsc:computer_villagers)). In creative, every era has its own tab, from J's Computers - Vintage to J's Computers - Exa.

> [!DEFINE] Instruction set (ISA)
> The language a processor understands. A program built for one runs on it and on every newer one, never on an older one: x86-64 runs x86 and IA-16 programs.

## If something goes wrong

> [!PROBLEM] A part does not go into the slot of a board from another era.
> The processor, the memory module or the sound card must have the era of its board ([](jsc:motherboards)).

> [!PROBLEM] The computer says a disk is too new for it.
> The disk is of a later era. Put it in a computer of its era or newer, or use an older disk here ([](jsc:disks)).

> [!SEE] jsc:items_as_data, jsc:motherboards
