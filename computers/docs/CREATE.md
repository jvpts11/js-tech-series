# Create

[Create](https://modrinth.com/mod/create) is a mod of machines that turn, and of contraptions: blocks that a bearing,
a piston, a pulley or a train carries off and sets down again. J's Computers works with it when it is installed, on
the versions it is tested against (Create 6.0.11 and the 6.0 line after it); on another version this work stays off
and the log says so. Without Create, nothing here is there, and nothing else about the mod changes.

## Computers on contraptions

A computer rides a contraption **running**, as if it were not carried at all: on a bearing, a piston, a pulley, a
gantry, a minecart or a train. Its system goes on, its programs and its open windows with it, and you use it aboard as
on the ground, at its keyboard or through a monitor aboard, which shows its screen as it moves. Every block of J's
Computers the contraption takes rides so, and so do the blocks of J's Core and of the other mods built on it: a whole
network aboard, a Mainframe with its cables, its disks and its power, works while the contraption moves, and its
[Wi-Fi](NETWORK.md#wi-fi) reaches from where the contraption is now, so a train talks to the ground as it passes. Where
the contraption is set down, each block comes down where and as Create lays its own, still running.

While a contraption is out of every player's reach, a train running far away, what it carries waits as a machine waits
in a chunk that is not loaded, and goes on as it comes back into reach. Only the blocks of those mods ride so: a chest
or a block of another mod beside a computer stays among the contraption's own blocks, so a bus aboard reaches only what
rides with it.

A computer doing what it cannot lose is not carried: one copying files, or installing a system. When the contraption
starts from that computer, or moves into it, Create says the block cannot be moved and the contraption does not
assemble; the computer's own screens show what it is doing. Glued on beside, it is left where it stands, as Create
leaves any block it may not move.

The big machines ride whole: the Mainframe, the Server Rack, the Mining Computer and the WAN Gateway. Each of their
blocks holds on to the others, so a contraption that takes one takes them all, and they come down working, each part
still bound to the machine however the contraption turned it.

## Computers on ships

[Create Aeronautics](https://modrinth.com/mod/create-aeronautics) builds ships whose blocks stay real while they fly,
on Sable's sub-levels. A computer aboard keeps running in flight. A ship talks to the
ground by [Wi-Fi](NETWORK.md#wi-fi): a computer aboard with a Wi-Fi card joins an access point on the ground within
its reach, measured from where the ship flies now, and an access point aboard reaches computers on the ground the same
way. A data cable never crosses between them.

## Create's machines on the network

With [J's Industrial](../../industrial/README.md) installed as well, its industrial control cable reads Create's
turning blocks (a motor, a shaft, a gearbox, a Rotation Speed Controller...) for the computer with a fieldbus card it
is linked to, and the network lists them in the `create_kinetics` table:

| Column | What it holds |
| --- | --- |
| `block` | The block's name. |
| `speed` | How fast it turns, in RPM; negative the other way. |
| `stress` | The stress its kinetic network carries, in stress units (su). |
| `capacity` | The stress that network can carry, in su. |
| `overstressed` | Whether it carries more than it can: yes or no. |
| `target_speed` | On a Rotation Speed Controller, the speed it aims at, in RPM. |
| `at` | Where it stands. |

```
QUERY create_kinetics WHERE overstressed = yes
UPDATE create_kinetics SET target_speed = 64 WHERE block = 'Rotation Speed Controller'
```

`UPDATE create_kinetics SET target_speed = ...` aims every Rotation Speed Controller its `WHERE` keeps at that speed,
from -256 to 256 RPM; a block it keeps that is no Rotation Speed Controller is left as it is, and the reply counts it.
Clutches and gearshifts are worked by redstone: a [Redstone Interface](SIGMA.md#redstone-redstone) works them.
