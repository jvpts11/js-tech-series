---
section: library_machine
order: 455
---
# Create's blocks from a program

With Create installed, J's Computers has blocks for it, and your program reaches four of them: Rotation for a Rotational Interface, Scanner for a Rotational Scanner, Train for a train a Station Monitor watches, and Uplink for a Logistics Uplink. The blocks themselves are explained in [](jsc:create).

They live in the namespace External.Create, so a file that uses them starts with `using External.Create.*;`. `Create.Present` says whether Create is installed in this world: ask it first, because reaching for a block of a mod that is not there stops the program.

Rotation, Scanner, Train and Uplink used to be in System. They moved to External.Create, so a program written before that needs the `using` line of its namespace added.

A Rotational Interface, a Rotational Scanner and a Station Monitor are linked to the machine by cable, as a Redstone Interface is. A Logistics Uplink belongs to the whole network. Each is found by the name typed into its window, ignoring capitals.

> [!DEFINE] su
> Stress units: what Create's machines take from a kinetic network, and what the network can give, its capacity.

{{table}} shows the members of Rotation.

Table: Rotation members

| Member | What it does |
| --- | --- |
| `Rotation.Named(name)` | The Rotational Interface with that name, or null when none linked to this machine answers to it. |
| `Rotation.Name` | The name of the interface. |
| `Rotation.Drive(speed, capacity)` | Sets the interface to drive its shaft at that speed in RPM, from -256 to 256, giving that capacity in su. A minus sign turns it the other way. |
| `Rotation.Read()` | Sets the interface to read its shaft. It stops driving. |
| `Rotation.Speed` | The speed of its shaft, in RPM. |
| `Rotation.Stress` | The stress its kinetic network carries, in su. |
| `Rotation.Capacity` | The capacity of its kinetic network, in su. |
| `Rotation.Overstressed` | Whether its network carries more stress than its capacity. |

Drive and Read give the interface back, so calls can follow one another. The last one you call wins, and each setting is marked with the name of the program that made it. The interface drives only while the machine is running.

{{table}} shows the members of Scanner.

Table: Scanner members

| Member | What it does |
| --- | --- |
| `Scanner.Named(name)` | The Rotational Scanner with that name, or null when none linked to this machine answers to it. |
| `Scanner.Name` | The name of the scanner. |
| `Scanner.Blocks` | How many blocks its kinetic network has. |
| `Scanner.Speed` | The speed of its shaft, in RPM. |
| `Scanner.Stress` | The stress its network carries, in su. |
| `Scanner.Capacity` | The capacity of its network, in su. |
| `Scanner.Overstressed` | Whether its network carries more stress than its capacity. |

A scanner reads its network once a second, and shows nothing while the machine it is linked to is not running ({{table}}).

{{table}} shows the members of Train:

Table: Train members

| Member | What it does |
| --- | --- |
| `Train.Named(name)` | The train with that name that one of this machine's Station Monitors watches, or null. |
| `Train.Name` | The name of the train. |
| `Train.Hold()` | Holds the train at its platform. It gives the train back. |
| `Train.Release()` | Lets the train go. It gives the train back. |
| `Train.Send()` | Sends the train on from its platform now: true when it went. |
| `Train.Destination(entry, station)` | Points the journey of that entry of the train's schedule, counted from 1, at that station: true when it did. |
| `Train.AtPlatform` | Whether the train stands at the platform. |
| `Train.Held` | Whether the train is held there. |
| `Train.Eta` | The seconds until the train arrives, or -1 when it is not known. |
| `Train.Carriages` | How many carriages the train has. |

A Logistics Uplink orders from Create's logistics network through these members:

Table: Uplink members

| Member | What it does |
| --- | --- |
| `Uplink.Named(name)` | The Logistics Uplink of this machine's network with that name, or null. |
| `Uplink.Name` | The name of the uplink. |
| `Uplink.Order(item, count)` | Orders that many of the item from Create's logistics network, packed for its Packager's address: true when the order went out. |
| `Uplink.Keep(count)` | Sets how many of each item the uplink keeps and never sends away. It gives the uplink back. |
| `Uplink.Stock(item)` | How many of the item Create's logistics network holds, not counting your network's. |

An item is named by its id, such as copper_ingot, or by the name the game shows for it, such as Copper Ingot, when Create's stock holds it.

An interface with no name of its own answers to Rotational Interface, a scanner to Rotational Scanner and an uplink to Logistics Uplink.

## If something goes wrong

> [!PROBLEM] The program stops and says the number is not a speed a shaft turns at.
> Give Drive a speed from -256 to 256.

> [!PROBLEM] The program stops and says no block with that name is linked to this machine.
> Link the block to the machine with cable, and check its name in its window. A train must be watched by one of this machine's Station Monitors, and an uplink must be on this machine's network.

> [!PROBLEM] The program stops and says Create is not installed in this world.
> Ask `Create.Present` before reaching for the blocks, and leave them alone when it is false.

> [!PROBLEM] Named gives null.
> No block of the machine has that name. Check the name in the block's window.

> [!PROBLEM] Uplink.Order gives false.
> The uplink has no Packager with a Stock Link against it, the order asks for none of the item, or the item is not one Create's logistics network can send.

> [!SEE] jsc:create, jsc:redstone_interfaces
