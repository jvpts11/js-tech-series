---
section: autocrafting
order: 145
icon: jsc:crafting_interface
shows: [jsc:crafting_interface]
covers_family: jsc:crafting_interfaces
---
# Crafting Interfaces and the machine line

A machine line is how the network runs a machine. You build it on the Crafting Cable, and it has three parts: the Crafting Interface, the Crafting Input Routers and the Crafting Receiving Bus.

> [!DEFINE] Crafting Input Router
> A cable part that sits on an interface's cable against one input face of a machine, and carries the inputs that face takes.

The Crafting Interface sits on the cable against the machine. It holds that machine's patterns, and it feeds the machine directly when it sits against it. It can also feed the machine through a cable of its own, coloured apart from the main one.

To place it, hold the interface and right-click the Crafting Cable on the face against the machine, or right-click the machine itself: the interface then mounts on the cable beside the machine, facing it. A crafting part mounts only on Crafting Cable, and a face that already holds a part takes no other.

For a cable of its own, put the interface on a face of the crafting cable where the cable runs on. The interface cuts the wire there, and the crafting cable beyond it is its own. Dye your main run and the interface's own run in two different colours wherever they could touch, because a wire with no colour joins every colour ([](jsc:data_cable_colours)). Each interface needs a cable of its own, its routers must all face one machine, and the interface follows its own cable for up to 128 cable blocks.

A machine of several blocks, formed from its shape, counts as one machine: put the interface or its routers against the machine's inlets, and the Crafting Receiving Bus against its outlet ([](jsc:building_chain_machines)).

{{table}} shows the pattern files one interface holds.

Table: Pattern files one interface holds

| Era | Pattern files it holds |
| --- | --- |
| Vintage | 3 |
| Legacy | 6 |
| Transition | 8 |
| Standard | 9 |
| Advanced | 12 |
| Exa | 16 |

For a machine that takes inputs on more than one face, a Crafting Input Router goes against each input face, on the interface's own cable ([](jsc:input_routers_and_receiving_buses)). The Crafting Receiving Bus goes against the machine's output: it takes back what comes out, and it credits it to the craft that fed the machine.

1. Lay Crafting Cable from the Crafting Computer to the machine.
2. Put a Crafting Interface on the cable against the machine.
3. For a machine with several input faces, put a Crafting Input Router against each one.
4. Put a Crafting Receiving Bus against the machine's output.
5. Load the machine's pattern into the interface, from the Crafting Manager ([](jsc:crafting_manager)).

An interface works one recipe at a time, or several jobs at once. Its mode decides which.

{{table}} shows the modes of an interface.

Table: The modes of an interface

| Mode | What it does |
| --- | --- |
| EXCLUSIVE | One recipe at a time on this machine, as its routers need; jobs of the same pattern run together. |
| NOT EXCLUSIVE | Several jobs at once, different recipes too, as far as the machine takes them. |

Until you choose a mode, an interface that feeds through routers is EXCLUSIVE, because the inputs of two recipes would mix there, and an interface against its machine is NOT EXCLUSIVE. Two interfaces against one machine take turns on it.

MAX JOBS sets how many jobs the interface runs at once, from 0 to 64 jobs. Auto (0) lets the interface take as many jobs as its machine accepts. A paused interface takes no new job. You name the interface too, with a name of up to 32 characters.

The same pattern can be in the interfaces of several machines. A craft then shares that step among those machines, one share for each, as far as its computer's threads go. Two kilns with the same recipe each fire half the stone.

An interface is driven when a Crafting Computer drives the cable it sits on. A card drives the interfaces of its cable in cable order.

Interfaces beyond what the cards can drive wait, driven by no computer, until another card goes in. The screen reads "Driven by a Crafting Computer" or "Driven by no Crafting Computer".

{{table}} shows the jobs log of an interface.

Table: The jobs log of an interface

| Line in the log | What it means |
| --- | --- |
| No jobs yet. | The interface has run no job. |
| 3 of 8 made | How many pieces of a job's output the machine has made, out of how many it must make; the numbers shown are an example. |
| the machine gave none of the expected outputs | The job ended with none of the outputs its pattern lists. |
| unexpected outputs, sent to the network | The machine made outputs that its pattern does not list, and they went to the network. |
| draining: the recipe changes | The interface waits for the outputs still owed before a new recipe goes in. |

## The interface's window

Right-click the interface to open its window. It has three tabs: CONFIGURE, ACTIVITY and SOFTWARE. The lamp at the top is lit while a Crafting Computer drives the interface, and its tooltip says which of the two it is. ACTIVITY holds the jobs log above. SOFTWARE shows how programs reach the interface, and what they set is marked in CONFIGURE too.

{{table}} shows the rows of the CONFIGURE tab.

Table: The rows of the CONFIGURE tab

| Row | What you do there |
| --- | --- |
| NAME | Type the interface's name. Software finds the interface by it. |
| PATTERNS | The pattern files it holds, out of how many it can hold. Click one to see its inputs. You place and move them in the Crafting Manager. |
| INPUTS OF, then the pattern | Each input of the pattern you clicked. When the interface feeds through routers, click the router beside an input for the next router on its cable, and right-click for the one its filter picks. |
| MODE | Click EXCLUSIVE or NOT EXCLUSIVE. |
| FEEDS | The machine it feeds, directly against it or through its own cable. |
| RECEIVING | The Crafting Receiving Bus that takes back the machine's outputs, tied by itself or by hand. |
| STATE | Click RUNNING or PAUSED. |
| MAX JOBS | The minus and plus buttons set how many jobs run at once. Auto takes as many as the machine accepts. |
| NOW | What the interface is doing now. |

What keeps the interface from working shows in red boxes on the CONFIGURE tab. The problems below say how to fix each one.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_crafting_interface
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_crafting_interface
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_crafting_interface
```

```recipes
type: jsc:standard_electronics
making: jsc:crafting_interface
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_crafting_interface
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_crafting_interface
```

## If something goes wrong

> [!PROBLEM] A machine is never fed.
> Put the interface on a cable that a Crafting Computer drives, switch the computer on, or give the computer another card.

> [!PROBLEM] The output never comes back.
> Put a Crafting Receiving Bus against the machine's output.

> [!PROBLEM] The action bar says "Crafting parts mount on crafting cables".
> You clicked a data cable. Lay Crafting Cable beside the machine, and put the part on it.

> [!PROBLEM] The action bar says "Parts mount on a cable: lay one beside the block, then click the cable or the block".
> Lay Crafting Cable beside the machine first, then click the cable or the machine with the part.

> [!PROBLEM] The action bar says "Every face of the cable there already holds a part or has a wire crossing it".
> Take a part off that cable, or lay another block of Crafting Cable against another face of the machine.

> [!PROBLEM] The screen says "Feeds nothing: place it against a machine, or run its own cable to routers."
> Move the interface to a face against the machine, or lay its own cable with a Crafting Input Router against each input face of the machine.

> [!PROBLEM] The screen says the interface's cable reaches the crafting network at a place, and gives that place.
> Its own cable touches the main crafting cable there. Dye both runs, each in its own colour, or move them apart.

> [!PROBLEM] The screen says "Another interface sits on its cable: each interface needs a cable of its own."
> Give each interface a separate run of cable, kept apart from the others by its colour.

> [!PROBLEM] The screen says "Its routers face more than one machine: they must all feed one."
> Move the routers so that every router on the interface's own cable faces the same machine.

> [!PROBLEM] The screen says "Its own cable has no routers on it: put one against each input face of the machine."
> Put a Crafting Input Router on the interface's own cable against each input face of the machine ([](jsc:input_routers_and_receiving_buses)).

> [!PROBLEM] The screen says "No Crafting Computer on this crafting cable: nothing drives it."
> Lay the crafting cable so that it touches a Crafting Computer.

> [!PROBLEM] The screen says "Not driven: the Crafting Cards on this cable drive no more interfaces. Another card drives more."
> Put another Crafting Card in the Crafting Computer, or move the interface to the cable of another Crafting Computer ([](jsc:crafting_cards)).

> [!PROBLEM] The screen says "No Receiving Bus takes its machine's outputs: put one against the machine's output."
> Put a Crafting Receiving Bus against the machine's output, on the crafting cable.

> [!SEE] jsc:input_routers_and_receiving_buses, jsc:crafting_manager, jsc:patterns, jsc:data_cables, jsc:crafting_cards
