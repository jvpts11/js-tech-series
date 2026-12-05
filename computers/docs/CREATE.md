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

A [Rotational Scanner](#the-rotational-scanner) reads every block of the kinetic network it stands in; with
[J's Industrial](../../industrial/README.md) installed as well, its industrial control cable reads Create's turning
blocks (a motor, a shaft, a gearbox, a Rotation Speed Controller...) for the computer with a fieldbus card it is linked
to. The network lists what both read in the `create_kinetics` table:

| Column | What it holds |
| --- | --- |
| `block` | The block's name. |
| `speed` | How fast it turns, in RPM; negative the other way. |
| `stress` | The stress its kinetic network carries, in stress units (su). |
| `capacity` | The stress that network can carry, in su. |
| `overstressed` | Whether it carries more than it can: yes or no. |
| `target_speed` | On a Rotation Speed Controller, the speed it aims at, in RPM. |
| `impact` | What the block itself asks of its network, in su; what it gives, for a source. |
| `at` | Where it stands. |

```
QUERY create_kinetics WHERE overstressed = yes
UPDATE create_kinetics SET target_speed = 64 WHERE block = 'Rotation Speed Controller'
```

`UPDATE create_kinetics SET target_speed = ...` aims every Rotation Speed Controller its `WHERE` keeps at that speed,
from -256 to 256 RPM; a block it keeps that is no Rotation Speed Controller is left as it is, and the reply counts it.
Clutches and gearshifts are worked by redstone: a [Redstone Interface](SIGMA.md#redstone-redstone) works them.

## The blocks for Create

Five blocks of J's Computers are made for Create. Each is shown in the creative tab and made only when Create is
installed, from the Vintage era on, and each is a computer's device as the [Redstone Interface](SIGMA.md#redstone-redstone)
is: a program finds it by the name typed into its screen. Each is made at the Vintage Electronics Workbench from the
part of Create it works with, an etched board and a controller chip:

| Block | Made of |
| --- | --- |
| Rotational Interface | Andesite Casing, Shaft, Electric Motor, Etched Board, Controller Chip |
| Rotational Scanner | Shaft, Stressometer, PVC Sheet, Etched Board, Controller Chip |
| Station Monitor | Train Casing, Display Link, Glass Lens, Etched Board, Controller Chip |
| Portable Computational Interface | Andesite Casing, Electric Motor, 2 Copper Wire, Etched Board, Controller Chip |
| Logistics Uplink | Stock Link, Steel Plate, Etched Board, Controller Chip |

### The Rotational Interface

A peripheral of a computer, on its peripheral cable, with a shaft out of its face. It **drives** its kinetic network,
as a Creative Motor does, at a speed from -256 to 256 RPM and the capacity it is set to give, or it **reads** it: the
speed its shaft turns at, the stress its network carries and the capacity it has. Its screen is a steel panel: the
tachometer and the speed on its LCD, the gearbox with its cog turning, the stress meter, the DRIVE and OVER lamps, the
rocker between DRIVE and READ, the knob of the speed (a click a notch of 8 RPM, Shift or the wheel a single RPM) and
the thumbwheels of the capacity (a click on a drum's upper half turns it up, on its lower half down).

```
SET ROTATION 'North lift' DRIVE 64 2048
SET ROTATION 'North lift' READ
```

### The Rotational Scanner

In line on a kinetic network by its shaft, it reads every block of that network: its scope draws them as they stand,
seen from above, the block picked read out on its LCD, with the network's stress against its capacity. What it reads
joins the `create_kinetics` table, and every machine of the network that works on something (a press, a mixer and its
basin, a deployer, a belt, a saw, a millstone, a fan) joins the `create_machines` table:

| Column | What it holds |
| --- | --- |
| `block` | The machine's name. |
| `state` | What it is doing: `running` or `idle`. |
| `progress` | How far along it is, in percent. |
| `holds` | What it holds, written out. |
| `at` | Where it stands. |

### The Station Monitor

Stood against a Train Station, with its lens toward it, it watches the station's trains. Its screen is the station's
board: the departure board with the station's name and the next two trains, where each goes and when it comes, the
train standing at the platform, and that train's schedule (or the next one's) as Create's cards, the current one
marked. The HOLD lever holds that train at the platform or lets it go, SEND sends the train at the platform on, and
Edit opens its schedule in Create's own editor, with an empty hand. The network lists the trains in `create_trains`
(`train`, `station`, `at_platform`, `destination`, `eta`, `carriages`, `items`, `fluid`, `cargo`, `passengers`,
`held`, `waiting`) and their schedules in `create_schedule` (`train`, `step`, `entry`, `kind`, `what`, `current`,
`done`):

```
UPDATE create_trains SET held = yes WHERE train = 'Ore Express'
UPDATE create_trains SET at_platform = no WHERE train = 'Ore Express'
UPDATE create_schedule SET what = 'Smeltery' WHERE train = 'Ore Express' AND entry = 2
```

### The Portable Computational Interface

The Portable Storage Interface's kin for J's Computers' cables. In Create's andesite casing, its back takes a data
cable or a peripheral cable; when a contraption brings one face to face with another, up to two blocks apart, each
pushes its connector out to meet the other's, and while they stay docked the cables at their backs are joined: two
data cables join their networks in a federation, everything each may ask of the other allowed, and a peripheral cable
reaches across to the devices on the other side. A connector carries only the same kind of cable as the other's.

Long-distance cables laid from WAN Gateway Computers' ports to the two backs are one line while the interfaces stay
docked: the two gateways link as if one run were laid between them, its length the two runs' together, and their
ports' BorderLink settings say what each network may do on the other, as on any line (added 2026-12-03). A train
that carries a gateway federates its network with the station's while it stands at the platform.

### The Logistics Uplink

The door between the network and Create's logistics. Stand a Create Packager against its item face and put a Stock
Link on the Packager, as on a chest, and lay a data cable to its back: the network's storage becomes stock of that
logistics network, so a Stock Keeper orders from it, and the network sees Create's stock in the `create_stock` table
(`item`, `count`, `uplink`) and orders from it. A craft of the network that lacks something Create holds orders it
from Create, unless the uplink is told not to. Its window, in the buses' look, has four tabs: CONFIGURE (its name, the
way it is joined, what Create is shown, how many of each it keeps and never sends away, whether it takes Create's
orders, whether crafts order from Create), CREATE STOCK (Create's stock, ours left out, and an order), ACTIVITY (each
package, an Operation of the network) and SOFTWARE.

Create sees the networks federated with the uplink's too: what each lets the uplink's network see, and a Packager takes
from them what each lets it take, set on their BorderLink ports as for any federated Operation. A Packager takes at
once, so what it takes of a federated network crosses the line at once, written down in both networks' logs as an
Operation of the line. It takes from the uplink's own network first, then from the federated ones in its ports'
order, and never what a craft holds reserved (added 2026-12-03).

```
QUERY create_stock WHERE item = 'Copper Ingot'
ORDER 64 'Copper Ingot' FROM CREATE VIA 'Depot uplink'
SET UPLINK 'Depot uplink' KEEP 64
SET UPLINK 'Depot uplink' ORDERS REFUSE
SET UPLINK 'Depot uplink' CRAFTS OFF
```

In [Sigma](SIGMA.md), `rotation("North lift")`, `scanner("Mill")`, `train("Ore Express")` and
`uplink("Depot uplink")` reach the same blocks.
