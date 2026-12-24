---
section: mod_integrations
order: 162
covers_family: jsc:create
---
# Create

Create is a mod of machines that turn, and of contraptions: blocks that a bearing, a piston, a pulley or a train carries off and sets down again. Create is optional. With it, J's Computers does three things more: its computers ride contraptions while they run, five new blocks join your network to Create's shafts, trains and logistics, and your queries read and drive Create's machines.

It works with the versions of Create it is tested with, from version 6.0.10 up to, but not including, version 6.1. With another, the log says so and this work stays off ([](jscore:create_and_sable)).

## Computers on contraptions

A contraption carries a computer running, as if it were not carried at all. Its system goes on, with its programs and its open windows, and you use it aboard as on the ground. A whole network aboard works while the contraption moves, and its Wi-Fi reaches from where the contraption is now ([](jsc:wireless)). Where the contraption sets it down, the computer comes down still running.

A computer that copies files or installs a system is not carried until it is done. If the contraption starts from it, or moves into it, Create says the block cannot be moved and the contraption does not assemble. If it is only glued on beside, it stays where it is.

The big machines ride whole: the Mainframe, the Server Rack, the Mining Computer and the WAN Gateway. A contraption that takes one of their blocks takes them all, and they come down working.

The blocks of J's Core, J's Industrial and J's Space ride contraptions too: a machine goes on with its work, and a network aboard works through its own cables and power.

## Computers on ships

Create Aeronautics builds ships that fly with their blocks. A computer aboard keeps running in flight. A ship talks to the ground by Wi-Fi: a computer aboard with a Wi-Fi card joins an access point on the ground within its reach, and an access point aboard reaches computers on the ground. A data cable never crosses between them.

## The blocks for Create

Create brings five blocks to J's Computers, from the Vintage era on. You make each at the Vintage Electronics Workbench ([](jsc:electronics_workbench)), from the part of Create it works with, an etched board and a controller chip; the recipe viewer shows what each takes. Each is a device a program finds by the name you type into its screen.

{{table}} shows the blocks for Create.

Table: The blocks for Create

| Block | What it does |
| --- | --- |
| Rotational Interface | On a computer's Peripheral Cable, with a shaft out of its face. It drives its kinetic network at a speed from -256 to 256 RPM and the capacity you set, or it reads it. |
| Rotational Scanner | In line on a kinetic network by its shaft, it reads every block of that network and draws it on its scope. |
| Station Monitor | Against a Train Station, its lens toward it. It shows the next trains and the schedule of the one at the platform, and holds it or sends it on. |
| Portable Computational Interface | Two of them face to face on contraptions, up to two blocks apart, dock and join the cables at their backs. |
| Logistics Uplink | With a Create Packager and a Stock Link against its item face, the network's storage becomes stock of Create's logistics network. |

## Turning a shaft from a computer

1. Place a Rotational Interface so that the shaft out of its face meets the shaft or the cogwheel you want to turn.
2. Run a Peripheral Cable from it to a computer ([](jsc:peripheral_cables)), and switch the computer on.
3. Right-click the interface to open its screen, and type a name for it.
4. Set the rocker to DRIVE, turn the knob to the speed you want, and set the capacity with the thumbwheels. The shaft turns at once.

The interface gives the capacity you set for nothing, so one of them can run a whole workshop. From then on a query or a program can set it by its name.

The Rotational Interface's screen is a steel panel. The rocker chooses DRIVE or READ. A click on the knob turns the speed a notch of 8 RPM, and Shift or the mouse wheel turns it a single RPM. A click on a thumbwheel's upper half turns it up, on its lower half down.

## Holding a train

Stand a Station Monitor against a Train Station, and join it to a computer with a Peripheral Cable. The Station Monitor's HOLD lever holds the train at the platform, and SEND sends it on. Edit opens the train's schedule in Create's editor; your hand must be empty.

## Joining a train or a ship by cable

Two Portable Computational Interfaces docked join two data cables in a federation, or let a Peripheral Cable reach across. A connector only meets a connector that carries the same kind of cable.

Long-distance cables from the ports of two WAN Gateway Computers, one at each interface's back, become one line while the two stay docked. The gateways link as they would over one cable, and each port's BorderLink settings decide what the other network may do. A train that carries a gateway federates its network with the station's this way while it stands at the platform, and the two part as it leaves.

## Create's logistics network

The Logistics Uplink's window has four tabs. CONFIGURE sets what Create sees of the network, how many of each item it keeps and never sends away, whether it takes Create's orders, and whether a craft of the network orders from Create what it lacks. CREATE STOCK shows what Create holds and orders it. ACTIVITY lists each package as an Operation.

Create also sees what the networks federated with yours let your network see, and a package takes from them what they let your network take, across the line at once. You set both on the BorderLink port of the network the items are on, as for any federated Operation.

## Create on the network

The network lists what Create's blocks tell it in tables of IQL ([](jsc:the_network)).

{{table}} shows Create's tables:

Table: Create's tables

| Table | What it holds |
| --- | --- |
| `create_kinetics` | Every turning block a Rotational Scanner reads, or J's Industrial's industrial control cable: its speed, the stress on its network, the capacity of that network, whether it is overstressed, and what it asks of the network. |
| `create_machines` | Every machine of a scanned network that works on something: whether it runs, how far along it is, and what it holds. |
| `create_trains` | Every train a Station Monitor watches: where it goes, when it comes, its cargo and whether it is held. |
| `create_schedule` | The schedules of those trains, a card a row. |
| `create_stock` | What Create's logistics network holds, through a Logistics Uplink. |

These statements read and drive Create's machines from IQL:

Table: Create in IQL

| Statement | What it does |
| --- | --- |
| `SET ROTATION 'North lift' DRIVE 64 2048` | Drives the Rotational Interface named North lift at 64 RPM, giving 2048 su. |
| `UPDATE create_trains SET held = yes WHERE train = 'Ore Express'` | Holds that train at its platform. |
| `UPDATE create_schedule SET what = 'Smeltery' WHERE train = 'Ore Express' AND entry = 2` | Points the journey of that train's second entry at the Smeltery. |
| `ORDER 64 'Copper Ingot' FROM CREATE` | Orders 64 copper ingots from Create's logistics network. |
| `UPDATE create_kinetics SET target_speed = 64` | Aims every Rotation Speed Controller it keeps at 64 RPM. |

Clutches and gearshifts are worked by redstone. Use a Redstone Interface for them ([](jsc:redstone_interfaces)).

> [!DEFINE] Contraption
> A group of blocks that Create moves together and sets down again.

> [!DEFINE] RPM
> Turns a minute: how fast a Create block turns.

> [!DEFINE] Stress unit (su)
> Create's measure of how much a kinetic network carries and how much it can carry.

## If something goes wrong

> [!PROBLEM] A bearing does not assemble, and Create says a computer cannot be moved.
> The computer is copying files or installing a system. Wait until it is done, then start the bearing again.

> [!PROBLEM] The Rotational Interface does not turn its shaft.
> It turns only while its computer is on, linked by its Peripheral Cable, and set to DRIVE.

> [!PROBLEM] The Logistics Uplink's lamp is red.
> No Create Packager with a Stock Link stands against its item face. Put one there, as on a chest.

> [!PROBLEM] The network says "that is only there with Create".
> Create is not installed, or its version is not one J's Computers works with. The log says which.

> [!SEE] jsc:wireless, jsc:redstone_interfaces, jsc:peripheral_cables, jsc:ae2_and_refined_storage
