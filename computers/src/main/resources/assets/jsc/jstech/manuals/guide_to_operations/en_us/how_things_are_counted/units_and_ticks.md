---
section: how_things_are_counted
order: 14
---
# Units and ticks

Several units appear in this manual and on the screens. This page explains each one, so the numbers mean something to you. Come back to it whenever a number puzzles you.

Table: The units of this book

| Unit | What it measures |
| --- | --- |
| `item` | One unit of everything the network keeps. Disk room is counted in items. |
| `mB` | A thousandth of a bucket of fluid. |
| `KB, MB, GB, TB, PB` | The size of a disk, a memory module or a program: kilobytes, megabytes, gigabytes, terabytes and petabytes, each 1,024 times the one before. |
| `it/t` | Items a tick: what a processor handles, and what a cable carries. |
| `W, kW` | Watts and kilowatts: how much power a power supply gives, and how much a part draws. |
| `J, kJ, MJ` | Joules: an amount of energy, as a battery holds it. |
| `FE, FE/t` | Forge Energy, the energy most mods share, and how much of it goes by each tick. |
| `GHz, MHz` | How fast a processor's clock beats. |
| `°C` | How warm a part or a computer is. |
| `s` | Seconds. The boot manager counts down in them. |

> [!DEFINE] Tick
> One of the game's beats. 20 ticks make a second, so a tick is one twentieth of a second.

> [!DEFINE] Items a tick (it/t)
> How many items a processor handles in one tick. A faster processor handles more items each tick.

The game counts time in ticks, too. The boot manager waits 5 seconds, which is 100 ticks ([](jsc:boot_menu)).

Watts are what a machine takes each second, and FE/t is what it takes each tick. So 20 W are 1 FE/t, and a computer that takes 400 W from its line asks another mod's generator for 20 FE/t ([](jsc:power_supplies)).

Memory is counted in items as well. Each memory module's buffer holds one item for every 4 MB of its size, and the disks count by the era of each disk ([](jsc:items_as_data)).

> [!SEE] jsc:items_as_data, jsc:boot_menu
