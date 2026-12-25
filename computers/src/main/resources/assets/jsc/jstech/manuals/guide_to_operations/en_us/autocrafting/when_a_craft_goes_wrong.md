---
section: autocrafting
order: 151
---
# When a craft goes wrong

A craft can fail before it starts, or while it runs, and it always says why. Open it on the Operations tab of the Network window ([](jsc:network_interactor)), and read the line under its state. This page lists what that line can say, and what you do about each.

In the messages, `<item>` stands for the thing being made, `<machine>` for the name of a machine, and N and M for numbers.

Table: Before a craft starts

| What you see | What it means | The fix |
| --- | --- | --- |
| No craft starts. | A craft starts only while the Mainframe is running and has an operating system. | Switch the Mainframe on, and install its operating system. |
| The craft stays waiting. | Every Crafting Computer is busy, as each one runs one craft at a time, or another Operation holds what this one needs. | Let it wait its turn. More Crafting Computers, or a Supercomputer, let more crafts run at once. |
| `nothing on the network knows how to make <item>` | No pattern on the network makes the item. | Add a bench, machine or multi-stage pattern for it ([](jsc:patterns)). |
| `short of N <item>, which nothing on the network makes` | The craft comes down to a raw thing the network lacks, and no pattern makes it. | Put that much of it into storage, or give the network a pattern for it. |
| `the Mainframe went off before it could make the <item>` | The Mainframe stopped while it worked out the plan. | Switch it on, and ask again. |
| The craft goes on, but slowly, with its machines standing idle now and then. | Its Crafting Computer has more to do than its speed allows: the parts of a new era are a lot of work. | Give it more Crafting Cards or a faster processor, build more Crafting Computers, or a Supercomputer that puts them all on the same craft ([](jsc:crafting_cards)). |
| The recipe does not appear in the plan. | The recipe is kept by a Crafting Computer that is not running. | Switch that Crafting Computer on. |

## While a craft runs

{{table}} lists what a craft says when it stops halfway. A craft of many steps names the machine and the step, counted as its details list them.

Table: While a craft runs

| What you see | What it means | The fix |
| --- | --- | --- |
| `<machine> stopped taking anything at step N of M` | The machine took nothing and gave nothing back for the whole timeout of its pattern. | Look at the machine: make room in it, and put a Crafting Receiving Bus against its output. |
| `<machine> has no power, so it stopped at step N of M` | The machine takes energy, and holds none. | Bring it energy. |
| `no Crafting Interface held step N of M` | No interface holds the pattern of that machine step. | Put the machine's pattern into a Crafting Interface that a Crafting Computer drives. |
| `the ingredients for the <item> ran out` | The craft used up an ingredient that is not in storage any more. | Stock more of that ingredient. |
| `the network has no storage online for the <item>: its servers are dark or gone` | No server or disk of the network answers. | Switch the servers and their racks on, and check their cables. |
| `another Operation was holding the <item> it needed` | It waited a minute with nothing moving, and gave up. | Ask again once the other Operation is over. |
| `the <item> could not be planned again once the world loaded: nothing makes it now` | The game was restarted in the middle of the craft, and its pattern is not there any more. | Load the pattern again, and ask again. |

A single machine recipe, or a stage of a multi-stage pattern, says it in its own words:

Table: What a machine recipe or a pipeline says

| What you see | What it means | The fix |
| --- | --- | --- |
| `the machine making the <item> stopped taking anything` | Nothing moved on its interface for the whole timeout. | Check the room in the machine and its output. A Crafting Receiving Bus must face the output. |
| `the machine making the <item> stopped:` then a reason | A machine of this series says what is wrong with it, as its lamp does. | Fix what it names. |
| `the machine making the <item> has no power` | The machine takes energy, and holds none. | Bring it energy. |
| `the machine making the <item> got no more`, then an ingredient | The machine had room, but the network ran out of that ingredient. | Stock more of it. |
| `no Crafting Interface holds the recipe for the <item>` | No interface holds the machine's pattern. | Put the pattern into a Crafting Interface that a Crafting Computer drives. |
| `the Crafting Interface holding the recipe for the <item> feeds no machine` | The interface that has the pattern faces nothing it can feed. | Move it against the machine, or give its cable routers ([](jsc:crafting_interfaces)). |
| `the pattern has no stages in it` | A multi-stage pattern holds no stages. | Add stages to the pipeline. |
| `stage N of M could not be started` | A bench stage had nothing to start with. | Stock its ingredients, and ask again. |
| `stage N of M failed` | The stage ended without making anything. | Check the stage's machine for power and room, and that its output faces a Crafting Receiving Bus. |

## How a craft ends

A craft that makes part of what it asked for is partial, and the part is kept. A craft that makes nothing has failed. Nothing is lost either way: what the craft had gathered or half made goes back to the network's storage.

What it had put into a machine is another matter. A machine of this series gives back what no recipe used. Another mod's machine keeps it, so look inside before the next craft, and take out what does not belong there.

The eight states of an operation are listed in [](jsc:operation_states).

Table: How a craft ends

| The result | What it means | The fix |
| --- | --- | --- |
| `delivered N of M` | A partial craft: some of the amount was made. | Ask for the rest once the missing items are in storage. |
| `timed out waiting on a locked resource` | Another operation held what this craft needed. | Ask again once that other operation has settled. |
| `failed` | The craft made nothing. | Read the step that failed, and fix it first. |

## Timeouts

A machine job waits for its outputs, and its clock counts only while nothing moves on its interface. A machine of this series that says it is working is never given up on, however long its recipe takes. When the timeout passes, the job gives up. A machine pattern's timeout is 200 ticks by default, which is 10 seconds: for another mod's machine that takes longer over one piece, set a longer one in the pattern ([](jsc:patterns)).

Outputs that come late are still credited for a few seconds after a job ends. After that, they go to the network as unexpected.

An interface waits until its owed outputs are in before a new recipe goes in. Its log shows draining until then.

## The interfaces and the cables

Table: Interfaces and cables

| What you see | What it means | The fix |
| --- | --- | --- |
| The screen says "Driven by no Crafting Computer". | The interface is not on a cable that a Crafting Computer drives, or the cards drive fewer interfaces than the cable reaches. | Put it on a cable that a Crafting Computer drives, switch the computer on, or give the computer another card. |
| The screen says "no router on its cable takes it: this pattern cannot run". | No router on the interface's cable takes one of the inputs. | Put a Crafting Input Router on that cable, with a filter that takes the input ([](jsc:input_routers_and_receiving_buses)). |
| The screen says "No Crafting Computer on this crafting cable: nothing drives it." | No Crafting Computer touches the crafting cable the interface is on. | Lay the crafting cable so that it touches a Crafting Computer. |

The other messages of the routers and the buses are listed in [](jsc:input_routers_and_receiving_buses). The red boxes in an interface's own window, and how you fix each one, are in [](jsc:crafting_interfaces).

## If something goes wrong

> [!PROBLEM] A craft does not start at all.
> Check that the Mainframe is running with an operating system, and that a Crafting Computer is switched on with a card.

> [!PROBLEM] The Mainframe runs, but every craft is refused.
> The engine that plans the crafts is stopped or being replaced. Start it again ([](jsc:engines)).

> [!PROBLEM] A craft makes less than you asked.
> The craft settled as partial. Ask for the rest once the missing items are in storage, or look at the plan first in the Craft Planner ([](jsc:craft_planner)).

> [!SEE] jsc:asking_for_a_craft, jsc:crafting_interfaces, jsc:input_routers_and_receiving_buses, jsc:craft_planner, jsc:operation_states, jsc:network_manager
