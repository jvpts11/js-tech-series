---
section: gateway
order: 168
---
# The jsc_gateway peripheral

A ComputerCraft program reaches the Gateway through its peripheral, which has the type jsc_gateway. This page lists every method it has, for you who write that program in Lua. The program wraps it with peripheral.find("jsc_gateway") and calls its methods. Each call counts against the call cap, except online, name, host and send ([](jsc:gateway_permissions)).

A call the Gateway refuses stops the program with an error, whose text says why. To go on instead, call it with pcall, as Lua does.

Names in the calls are the names the game uses. An item is an id such as iron_ingot, and the minecraft: namespace may be left out for vanilla items. A fluid is written fluid/ and its id, and a chemical chemical/ and its id. The other states of matter are written the same way, such as gas/jscore:hydrogen.

This short program asks how much iron your network holds, pulls 16 iron ingots into the Gateway's buffer, and waits until the pull settles:

```lua
local gw = peripheral.find("jsc_gateway")
print(gw.total("iron_ingot"))
local id = gw.pull("iron_ingot", 16)
local _, settled, status = os.pullEvent("jsc_operation")
print(settled, status)
```

It needs both switches on, reading for total and operations for pull ([](jsc:gateway_permissions)). The ingots wait in the buffer, where you take them out by hand or with a hopper ([](jsc:network_gateway)).

## Reading methods

Table: Reading methods, which need the read switch

| Method | What it does |
| --- | --- |
| `capacity()` | Returns a number: the capacity of the network. |
| `used()` | Returns a number: how much of the capacity is in use. |
| `types()` | Returns a table of each name and its total. |
| `total(name)` | Returns a number: how much of that name the network holds. |
| `find(name)` | Returns a list of entries, each with a server and the quantity it holds. |
| `servers()` | Returns a list of servers, each with its name, used and capacity, and whether it is online. |
| `computers()` | Returns a list of the other computers on the network, each with its name, label, operating system, type, online state and the folders it shares. |
| `operation(id)` | Returns the table of one operation, running or settled in the past hour, with its id, type, status, item, requested, moved and priority, or nil when there is none. |
| `operations()` | Returns a list of the operations running now, each as operation gives it. |
| `watch(name)` | Returns the total now, and watches the name, so that a jsc_stock event comes when it moves. A computer watches 32 names at most. |
| `unwatch(name)` | Returns true or false: true when the watch ends. |

## Operation methods

Table: Operation methods, which need the operations switch

| Method | What it does |
| --- | --- |
| `pull(name, quantity, priority)` | Starts a pull that brings items into the buffer, and returns the id of the operation. |
| `push(name, quantity, priority)` | Starts a push of items from the buffer to the network, and returns the id. |
| `craft(name, quantity, priority)` | Starts a craft of the item, and returns the id. |
| `cancel(id)` | Stops a running operation, and returns true when it stopped. |
| `run(computer, program, args...)` | Starts a program on another computer, and returns its process number. |

The priority argument is optional. The quantity 0 means all ([](jsc:gateway_permissions)).

An operation has a long id. You may give only its first letters, as long as no other operation starts with the same letters.

## Status and log methods

Table: Status and log methods

| Method | What it does |
| --- | --- |
| `online()` | Returns true when the Gateway is linked to a host. |
| `name()` | Returns the name of the Gateway. |
| `host()` | Returns the name of the host computer, or an empty text while not linked. |
| `send(text)` | Says a line to the host, for a program there that listens, and returns true. |
| `log(level, text)` | Writes a line to the Gateway's log. The level is info, warn or error. |

A line written to the log is cut at 96 characters, and the log keeps 40 entries.

## If something goes wrong

> [!PROBLEM] A pulled fluid or chemical starts an operation, but nothing arrives in the buffer.
> The buffer takes items only. Pull an item instead.

> [!PROBLEM] A push names a fluid or a chemical, and the text says "the buffer holds no fluid/<id>" or "the buffer holds no chemical/<id>".
> A push takes items from the buffer only. Push an item name.

> [!PROBLEM] Lua says the program tried to call a nil value.
> Either the method name is not one of those in the tables on this page, or peripheral.find found no Gateway. Check the spelling, then type peripherals to see that the computer reaches the Gateway ([](jsc:computercraft_side)).

> [!PROBLEM] The text says "more than one operation starts with" the letters you gave.
> Give more of the id, until only one operation starts with them.

> [!SEE] jsc:operations_catalogue
