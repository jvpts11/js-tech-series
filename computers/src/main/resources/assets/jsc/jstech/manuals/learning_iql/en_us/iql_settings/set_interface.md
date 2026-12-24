---
section: iql_settings
order: 376
---
# SET INTERFACE, SET ROUTER, RENAME, PAUSE and RESUME

A Crafting Interface is the cable part that works a machine for the network: it holds the machine's patterns, and puts the ingredients in when a craft needs them ([](jsc:crafting_interfaces)). A Crafting Input Router sits on an interface's own cable, against one input face of the machine, and carries the inputs that face takes ([](jsc:input_routers_and_receiving_buses)).

These statements change what you would change in the window of either: their settings, their names, and which router an input goes through. Use them to set many machines alike, or in a job, such as one that pauses a machine at night.

1. Name the interface or the router in its window. IQL finds it by that name, in any mix of capitals.
2. Type iql and the statement at a prompt of the network. When a name has spaces, write it in quotes.
3. Read the reply: "Kiln A set" means the change is made.

{{table}} shows the statements for interfaces and routers:

Table: The statements for interfaces and routers

| Statement | What it does |
| --- | --- |
| `SET INTERFACE 'x' EXCLUSIVE ON` | The interface works one recipe at a time. |
| `SET INTERFACE 'x' EXCLUSIVE OFF` | The interface may work several recipes at once. |
| `SET INTERFACE 'x' MAX JOBS 4` | At most 4 jobs at a time, out of 64 at most. 0 means as many as the machine takes. |
| `SET INTERFACE 'x' MAX JOBS AUTO` | The same as 0. |
| `SET INTERFACE 'x' ROUTE 'pattern' INPUT item TO ROUTER 'router'` | Sends that input of the pattern through the router you name. |
| `SET INTERFACE 'x' ROUTE 'pattern' INPUT item AUTO` | Sends that input through the router whose filter lists it, as before you chose one. |
| `SET ROUTER 'x' setting` | Sets a Crafting Input Router with a setting of SET BUS ([](jsc:set_bus)). |
| `PAUSE INTERFACE 'x'` | The interface takes no new job. |
| `RESUME INTERFACE 'x'` | Starts the paused interface again. |
| `RENAME INTERFACE 'x' TO 'new name'` | Gives the interface a new name. RENAME ROUTER does the same for a router. |

The setting a router needs most is its filter, which says what its face takes: SET ROUTER 'North' FILTER ONLY gravel, coal.

The network answers each statement with one of these replies:

Table: The replies

| Reply | What it means |
| --- | --- |
| `<name> set` | The change is saved. |
| `<old> is now called <new>` | The rename worked. |
| `no Crafting Interface named <name> on this network` | No interface of that name is on the network. |
| `no Crafting Input Router named <name> on this network` | No router of that name is on the network. |
| `the interface <name> holds no pattern called <pattern>` | The interface has no pattern of that name. |
| `<input> is not an input of <pattern>` | Name one of the pattern's inputs. |
| `no router named <router> on the cable of the interface <name>` | The router is not on the cable of that interface. |

## If something goes wrong

> [!PROBLEM] no Crafting Interface named <name> on this network
> Check the name in the interface's window. The network finds only the interfaces on the crafting cable of one of its Crafting Computers, so that cable has to reach one.

> [!PROBLEM] SET INTERFACE needs the interface's name, in quotes when it has spaces
> Type the interface's name after INTERFACE.

> [!PROBLEM] SET ROUTER needs the router's name, in quotes when it has spaces
> Type the router's name after ROUTER.

> [!PROBLEM] SET INTERFACE needs a setting: EXCLUSIVE, MAX JOBS or ROUTE
> Add one of those three settings after the name.

> [!PROBLEM] an interface has no setting <word>
> Use EXCLUSIVE, MAX JOBS or ROUTE.

> [!PROBLEM] RENAME needs TO and the new name
> Write TO and the new name after the old name.

> [!PROBLEM] expected the pattern's name
> Type the pattern's name after ROUTE.

> [!PROBLEM] expected one of the pattern's inputs
> Type the item of the input after INPUT, by its id.

> [!PROBLEM] expected the router's name
> Type the router's name after TO ROUTER, or write AUTO.

> [!SEE] jsc:crafting_interfaces, jsc:pattern_encoders, jsc:set_bus
