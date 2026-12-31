---
section: hardware
order: 24
icon: jsc:psu_200
covers_family: jsc:power_supplies
---
# Power supplies

Most parts draw power, and the power supply gives it. The processors, the memory, the graphics cards, the disks and the expansion cards each draw watts. The supply has to give at least their total.

A supply makes no energy of its own. It takes it from a cable, and this mod has no generator: the energy comes from any mod that makes J's Energy or FE. Bring the cable to any face of the computer.

There are seventeen supplies, from 200 W to 33,000 W, each with its own efficiency. Unlike a processor or a disk, a supply of any era goes in any computer. You make one at the Electronics Workbench of its era ([](jsc:electronics_workbench)).

> [!DEFINE] Efficiency
> The share of the power a supply takes from the line that reaches the parts: 300 W of parts on an 80% supply take 375 W from the line. The build check does not use it.

{{table}} shows the power supplies.

Table: The power supplies

| Power supply | Era | Power | Efficiency |
| --- | --- | --- | --- |
| MF PowerBasic 200 | Vintage | 200 W | 80% |
| MF PowerBasic 300 | Vintage | 300 W | 80% |
| MF PowerBasic 350 | Legacy | 350 W | 80% |
| MF PowerBasic 500B | Legacy | 500 W | 80% |
| MF PowerBasic 450B | Transition | 450 W | 85% |
| MF PowerGold 650G | Standard | 650 W | 90% |
| MF PowerGold 850G | Standard | 850 W | 90% |
| MF PowerGold 1000G | Advanced | 1,000 W | 90% |
| MF PowerPlat 1200P | Advanced | 1,200 W | 92% |
| MF PowerPlat 1600P | Advanced | 1,600 W | 92% |
| MF ServerPSU 2000P | Advanced | 2,000 W | 94% |
| MF ServerPSU 3000P (Redundant) | Advanced | 3,000 W | 94% |
| MF PowerTitan 1600T | Exa | 1,600 W | 94% |
| MF PowerTitan 2200T | Exa | 2,200 W | 94% |
| MF ServerPSU 5500T (Redundant) | Exa | 5,500 W | 96% |
| MF ServerPSU 12000T (Redundant) | Exa | 12,000 W | 96% |
| MF ServerPSU 33000T (Redundant) | Exa | 33,000 W | 97% |

## Choosing one

The build adds up the draw of the processors, the memory, the disks and the expansion cards. If the sum is more than the supply gives, the build is refused and the computer does not start ([When the build is refused](jsc:build_refusals)).

You need not add it up yourself. Every computer's assembly screen has a DRAW readout: the draw against the supply's watts, its gauge amber past four fifths of the rating and red past it, so you can see the sum while you choose. Its tooltip gives the watts the supply takes from the line, in FE a tick too.

Leave room to spare: a supply that runs at half its rating or less lasts eight times as long, as the last part of this page explains.

## The energy a computer takes

A running computer draws its energy from the line through its supply: its parts' watts over the supply's efficiency, as J's Energy in the low voltage class or as FE, from any cable that brings energy. At rest its parts draw about a third of their watts, and all of them when the computer works its hardest, so size your generator by the DRAW readout, not by what a quiet computer takes. A UPS the computer stands against feeds it too ([](jsc:upses)).

Without energy it does not start. When energy stops reaching it, it goes dark at once, and the network's event log says so. A server can turn the draw off, so that computers run free: draw_energy, under [power] in jscomputers-server.toml.

## When the power goes

A computer that loses its power instead of being switched off shuts down suddenly. A line that still brings something, but less than the computer draws, is unstable power: the system goes down on its red page first, and a supply that fails puts up its own. What the Mainframe's Operations were carrying is lost, and the log says what. The next time the system starts, it checks the disks it had in use: two seconds with a journal, up to a minute without one, and nothing on MC-DOS. Switch your computers off with their button and you lose nothing.

A UPS keeps them running through a power cut, or shuts them down cleanly when its battery runs low ([](jsc:upses)).

## A supply wears out

A supply wears out while it is on, and in the end fails. The nearer its rating the parts come, the faster it wears: up to half its rating it lives eight times as long as at full load, up to four fifths three times. {{table}} shows how long each model lasts at full load, a fifth more or less.

Table: How long a supply lasts at full load

| Model | At full load | At half its rating or less |
| --- | --- | --- |
| MF PowerBasic | 60 game days | 480 game days |
| MF PowerGold | 100 game days | 800 game days |
| MF PowerPlat and PowerTitan | 150 game days | 1,200 game days |
| MF ServerPSU, Advanced | 250 game days | 2,000 game days |
| MF ServerPSU, Exa | 300 game days | 2,400 game days |

Heat halves these lives: a computer slowed down by its heat, or in a rack that runs too hot, wears its supply twice as fast ([](jsc:cooling)).

The wear shows as a bar under the supply, as an item's durability does, and it stays on the supply when you take it out. From 80% worn the supply is degraded, and you are warned at every boot; at 100% it fails, and the computer goes dark until you put in a new one. Do not throw the failed one away: the Crusher breaks it down into iron dust and copper nuggets, sometimes with aluminium and tin, and twice as much from a supply of two units. The 3000P and the Exa's ServerPSUs have two units: one can fail, and the other carries the load. A server can turn the wear off: psu_failures, under [hardware] in the same file.

## If something goes wrong

> [!PROBLEM] The computer does not start, or the build says "PSU insufficient".
> Its parts draw more than its supply gives. Use a supply with more watts.

> [!PROBLEM] The computer does not start, and its DRAW readout says NO POWER.
> No energy reaches it. Run a cable to it from a generator or a battery.

> [!PROBLEM] The computer went dark, and its power button says "PSU failure".
> Its supply wore out. Put in a new supply, and run it further under its rating.

> [!PROBLEM] The computer goes down on a red page about unstable power.
> The line gives it less than it draws. Add a generator or a battery, or take machines off the line.

> [!PROBLEM] The computer starts with a long check of its disk.
> It went dark suddenly the last time. Let it finish: the check erases nothing.

> [!SEE] jsc:upses, jsc:build_refusals, jsc:disks, jsc:processors
