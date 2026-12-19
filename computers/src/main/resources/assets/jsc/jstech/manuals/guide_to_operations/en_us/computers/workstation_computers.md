---
section: computers
order: 54
icon: jsc:vintage_workstation_computer
covers_family: jsc:workstation_computers
---
# Workstation Computers

A Workstation Computer is a Personal Computer built for heavier work: you install a system on it, run programs and reach the network from it as from any PC ([](jsc:personal_computers)), but its case holds more. It takes two processors side by side, eight memory modules, seven expansion cards and four disks, and the two-socket EATX boards a Personal Computer no longer takes. The professional programs ask for its two processors: Midsoft Lithography, Nextgre Planner Studio and AutodeckCAD ([](jsc:autodeckcad)).

```scene
{"blocks": [{"state": "jsc:sun_sparkstation_20[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "The Sun SPARKstation 20, a pizza box with its monitor's room on top. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

There is one Workstation Computer of each era, from the Vintage to the Exa, each a sober tower of its era. Its front's bays take the internal drives: two on the Vintage's, two behind the Legacy's door, two on the Transition's, one on the Standard's, none on the Advanced's and the Exa's.

Make one of its case, empty: steel, aluminium, the era's etched board, copper wire, two of the era's case fans and its own bezel. The board and the parts go in afterwards.

## Sun's and Pakard's workstations

Sun and Pakard make workstations of their own, each drawn from the real machine it parodies. They are Workstation Computers in every way but their hardware, which is closed: each machine takes only its own board, and that board goes in no other case. The memory, the disks and the bay drives are the common ones.

Table: Sun's and Pakard's workstations

| Machine | Era | Processors | Memory | Slots | Disks | Bays |
| --- | --- | --- | --- | --- | --- | --- |
| Sun SPARKstation 1 | Vintage | the SPARC 25, soldered on | 8 SIMMs | 3 SBus | 2 | None |
| Sun SPARKstation 5 | Vintage | the microSPARK II 110, soldered on | 8 SIMMs | 3 SBus | 2 | 1 |
| Sun SPARKstation 20 | Vintage | 4 MBus modules | 8 SIMMs | 4 SBus | 2 | 1 |
| Sun Ultra 1 | Vintage | 2 UPA modules | 8 SIMMs | 4 SBus | 2 | 1 |
| Sun Ultra 60 | Vintage | 2 UPA modules | 16 SDRAM modules | 4 PCI | 2 | 2 |
| Sun Blade 1000 | Legacy | 2 Fireplane modules | 8 SDRAM modules | 4 PCI | 2 | 1 |
| Pakard zx6000 | Legacy | 2 Itanic 2 | 12 DDR modules | 4 PCI | 4 | 1 |

The Sun-4c board of the SPARKstation 1 and the SPARKstation 5's board carry their processor soldered on them. The processor's seat shows it under a padlock: it comes with the board, and the seat takes no other. Make these boards of the microSPARK die in place of a socket.

Sun's older machines take their cards on the SBus, a bus of Sun's own. Four SBus graphics cards fit them: the CG3, a plain colour frame buffer; the GX and the TurboGX, accelerated; and the ZX, Sun's 3D card. No PCI card goes in an SBus slot, and no SBus card in a PCI slot.

Sun's processor modules carry their own heat sinks, and Pakard fixes a copper sink over each Itanic 2, so these machines take no cooler: their cooling face has only their case fans, one in a pizza box and two in a tower.

The SPARKstations and the Ultra 1 are pizza boxes: low cases that stand under their monitor. Their lid comes off from the top, where a tower's side does, and their power switch is at the back. The Ultra 60, the Blade 1000 and the zx6000 are towers, their power button on their front.

Make a Sun or Pakard machine of its case alone: steel, the era's etched board, copper wire, its case fans and its own bezel, moulded of PVC. Its board and its parts go in afterwards, as in every computer.

## Quince's Pro machines

Quince's Pro machines are Workstation Computers too: the Russet Power G4 of the Legacy, and the Russet Pro of the Transition and of the Standard. Each keeps its own case and takes only its own Quince logic board, with the processors, memory and cards that board takes ([](jsc:quince_computers)).

## If something goes wrong

> [!PROBLEM] A motherboard will not go in.
> Sun's and Pakard's machines take only their own board, and their boards go in no other case. A Workstation Computer takes the two-socket EATX boards; a Personal Computer does not.

> [!PROBLEM] A processor will not go in a SPARKstation's board.
> The Sun-4c and SPARKstation 5 boards have their processor soldered on. The seat shows it under a padlock.

> [!PROBLEM] A graphics card will not go in a Sun board.
> A board with SBus slots takes only SBus cards: the CG3, the GX, the TurboGX or the ZX.

> [!SEE] jsc:personal_computers, jsc:motherboards, jsc:graphics_cards
