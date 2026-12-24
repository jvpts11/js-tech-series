---
section: library_reach
order: 468
---
# Navigation: flying the structure your computer stands on

A moving structure is a group of blocks that moves as one, with you and your computers aboard: a starship of J's Space, for one. A computer built onto one can fly it. Your program tells the structure's autopilot where to go, and reads what a flight sensor would read where the computer stands. You do both through Navigation, in System.Navigation, which came with version 3 of Sigma#.

The structures are J's Core's, and it is the other mods of the series that build them. A Create contraption and a ship of Create Aeronautics are not: a computer aboard one reads where it is, but cannot fly it ([](jscore:create_and_sable)).

```sgs Patrol.sgs
if (Navigation.Aboard && !Navigation.Piloted) {
    Navigation.HoldAltitude(120, 4);
}
```

These lines hold the structure at a height of 120 metres, going there at 4 metres a second at most, unless something flies it already. They work in any program: the autopilot goes on after a console program has ended. A program that has to decide on the way, as one that lands when it is low on fuel, stays up instead ([](jsc:sigma_entry_points)).

{{table}} shows the readings of Navigation:

Table: Navigation readings

| Member | What it gives |
| --- | --- |
| `Navigation.Aboard` | Yes when the computer stands on a moving structure. |
| `Navigation.Piloted` | Yes while an autopilot flies it. |
| `Navigation.X, Navigation.Z` | Where the computer is in the world, east and south, in metres. |
| `Navigation.Altitude` | How high it is, in metres. |
| `Navigation.Pressure` | The air pressure there, in kilopascals. |
| `Navigation.Speed` | How fast it goes, in metres a second. |
| `Navigation.Climb` | How fast it goes up, in metres a second; below nothing when it goes down. |
| `Navigation.Pitch, Navigation.Roll` | How far its nose is up and how far it leans to the side, in degrees. |
| `Navigation.Heading` | Where it looks, in degrees from north round by east. |
| `Navigation.AboveGround, Navigation.ClearAhead` | How far down the ground is, and how far ahead the first solid block is, in metres, up to 64 metres. |

A metre is a block. All the readings are doubles, but for Aboard and Piloted. To fly the structure, your program gives these commands:

Table: Navigation commands

| Member | What it does |
| --- | --- |
| `Navigation.GoTo(x, y, z, speed)` | Flies to that place of the world and holds there. |
| `Navigation.HoldAltitude(y, speed)` | Holds that height, and leaves the other controls to the helm. |
| `Navigation.FollowRoute(points, speed, loop)` | Flies to each point in turn: round again with loop yes, else holding at the last. |
| `Navigation.Dock(x, y, z, speed)` | Docks to the clamp of another structure at that place of the world. |
| `Navigation.Release()` | Takes the autopilot off. |

Each command gives yes when the computer stands on a structure to fly, and no on the ground, where the readings are those of the place the computer stands, still. A later command takes the place of the one before. A speed is the fastest the autopilot goes, from 0.01 to 100000 metres a second; any other stops your program. Each reading costs 5 instructions, and each command costs 100 instructions, so give a command once and not on every tick.

The autopilot flies straight at the place you name, and does not look for a way round what stands between. Read ClearAhead and AboveGround on the way, or send it up first and across after, with FollowRoute.

A route is a List<double> of points, each written as its x, y and z, with up to 256 points. Dock gives no when no other structure has a clamp at that place; the autopilot comes in slowly from off the clamp's face and lets go once the clamps hold. A pilot at the helm still steers whatever the autopilot does.

> [!DEFINE] Autopilot
> The part of a moving structure that works its engines towards a place, a height or a clamp, so that you need not hold the helm.

## If something goes wrong

> [!PROBLEM] Every command gives no.
> The computer is not on a moving structure. Build it onto one, and check Navigation.Aboard.

> [!PROBLEM] The structure does not move.
> It needs engines that push it the way it is told to go.

> [!PROBLEM] The program stops and says the number is not a speed an autopilot takes.
> Give a speed from 0.01 to 100000. To hold the structure where it is, send it with GoTo to the place it is at.

> [!PROBLEM] The program stops and says that a route is from 1 to 256 points, each written as its x, y and z.
> The list is empty, or its numbers do not come in threes. Add x, y and z for every point, in that order.

> [!SEE] jscore:create_and_sable, jsc:sensors_library, jsc:signals_library
