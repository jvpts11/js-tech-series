---
section: iql_recipe_list
order: 413
icon: jsc:standard_redstone_interface
---
# A redstone door

This recipe opens and closes a door from a computer's prompt. It uses a Redstone Interface, a small block that lets a computer read a redstone signal, or send one. You place it, link it to the computer with a peripheral cable, and it reads or emits a signal at the face it looks at ([](jsc:redstone_interfaces)).

> [!DEFINE] Redstone signal
> The on-or-off power of redstone, with a strength from 0 to 15. Strength 15 is the strongest.

A SET REDSTONE line makes the interface emit a strength. A door in front of it receives that signal and opens, as it would beside a lever. A strength of 15 is the strongest, and 0 turns the signal off.

Table: What the recipe needs

| Need | What it takes |
| --- | --- |
| Interface | A Redstone Interface of any era, made at an electronics workbench |
| Link | A peripheral cable from the back of the interface to the computer |
| Network | The computer on a network whose Mainframe runs an engine, which reads the line |
| Program | None: you type the line at the prompt ([](jsc:where_to_type_iql)) |

1. Look at the door and place the Redstone Interface, as you would an observer: its lens points to the door, and its back faces you.
2. Link its back to the computer with a peripheral cable ([](jsc:peripheral_cables)).
3. Click the interface to open its window, and give it a name you can type, such as Gate ([](jsc:redstone_interfaces)).
4. Type iql SET REDSTONE 'Gate' OUT 15 at the prompt, to send the strongest signal. The door opens.
5. Type iql SET REDSTONE 'Gate' OUT 0 at the prompt, to turn the signal off. The door closes.

{{table}} shows the lines of SET REDSTONE.

Table: Lines of SET REDSTONE

| Line | What it does |
| --- | --- |
| `SET REDSTONE 'Gate' IN` | Reads the signal at its lens. |
| `SET REDSTONE 'Gate' OUT 15` | Emits the strongest signal, 15. |
| `SET REDSTONE 'Gate' OUT 0` | Emits no signal. |

The reply names the interface and what it did, such as "Redstone Interface Gate emits 15". Quote the name in single quotes when it has a space. An iron door is the one to try this with, since nothing else opens it by hand.

To open the door at an hour of the day, make a job of the line. A job runs on the Mainframe, so the interface has to be linked to the Mainframe itself: CREATE JOB open_gate AS SET REDSTONE 'Gate' OUT 15 WHEN clock = '06:00' ([](jsc:iql_jobs)). To have the computer decide by a signal it reads, write a program ([](jsc:redstone_programs)).

## If something goes wrong

> [!PROBLEM] The reply reads "no Redstone Interface named Gate is linked to this machine".
> The name is spelled differently, or the interface is not linked to this computer. Check the name in its window, and the cable.

> [!PROBLEM] The reply reads "SET REDSTONE needs IN, or OUT and a strength from 0 to 15".
> You wrote OUT without a strength. Add a number from 0 to 15.

> [!PROBLEM] The reply reads "not a redstone strength, which runs from 0 to 15: 16".
> Use a strength from 0 to 15.

> [!PROBLEM] The reply reads "SET REDSTONE needs the interface's name, in quotes when it has spaces".
> Write the name right after SET REDSTONE, in single quotes when it has a space.

> [!PROBLEM] The reply says it emits, and the door does not move.
> The lens points somewhere else: only the face it looks at gives the signal. Break the interface, look at the door, and place it again.

> [!PROBLEM] The interface reads and emits nothing.
> Its cable has no computer at its other end. Link the interface to a computer.

> [!SEE] jsc:redstone_interfaces, jsc:peripheral_cables, jsc:set_redstone, jsc:where_to_type_iql
