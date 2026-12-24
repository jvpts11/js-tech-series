---
section: iql_settings
order: 377
---
# SET REDSTONE

A [Redstone Interface](jsc:redstone_interfaces) joins a computer to redstone signals in the world. SET REDSTONE tells it whether to read a signal or to emit one, and at what strength, so one line at a prompt opens a door or starts a machine ([](jsc:recipe_redstone_door)).

You need a Redstone Interface joined to the computer with a peripheral cable, and that computer on a network with an engine running, since the engine is what reads IQL. The interface belongs to the computer, not to the network: only the computer it is joined to can set it.

1. Give the interface a name in its window. Without one, it answers to "Redstone Interface".
2. At that computer's prompt, type iql SET REDSTONE, the name, and IN, or OUT and a strength. Put the name in quotes when it has spaces.
3. Read the reply, and look at the interface's window: it shows the mode, the strength and what set them.

{{table}} shows the two forms of SET REDSTONE.

Table: The two forms of SET REDSTONE

| Statement | What it does |
| --- | --- |
| `SET REDSTONE 'x' IN` | The interface reads a signal. |
| `SET REDSTONE 'x' OUT 15` | The interface emits a signal of the strength you type, from 0 to 15. |

The strength is a whole number from 0 to 15, where 0 is no signal. IQL sets the interface to read, but it cannot act on what it reads: a Sigma program does that ([](jsc:redstone_programs)).

A job can use SET REDSTONE too. A job runs on the Mainframe, so the interface has to be joined to the Mainframe itself ([](jsc:iql_jobs)).

{{table}} lists the replies.

Table: The replies of SET REDSTONE

| Reply | What it means |
| --- | --- |
| `Redstone Interface <name> reads` | The interface reads a signal now. |
| `Redstone Interface <name> emits <strength>` | The interface emits that strength now. |
| `no Redstone Interface named <name> is linked to this machine` | This computer has no interface of that name. |

## If something goes wrong

> [!PROBLEM] SET REDSTONE needs the interface's name, in quotes when it has spaces
> Type the interface's name after REDSTONE.

> [!PROBLEM] SET REDSTONE needs IN, or OUT and a strength from 0 to 15
> Add IN, or OUT followed by a number. A name with spaces that you did not quote gives this too.

> [!PROBLEM] not a redstone strength, which runs from 0 to 15: <text>
> Type a whole number from 0 to 15.

> [!PROBLEM] no Redstone Interface named <name> is linked to this machine
> Check the name in the interface's window, and that its peripheral cable reaches the computer you are typing at.

> [!SEE] jsc:redstone_interfaces, jsc:set_bus
