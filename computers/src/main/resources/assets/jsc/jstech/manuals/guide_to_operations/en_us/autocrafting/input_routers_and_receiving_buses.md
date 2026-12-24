---
section: autocrafting
order: 146
icon: jsc:crafting_input_router
---
# Input routers and Receiving Buses

Two small cable parts work beside a Crafting Interface ([](jsc:crafting_interfaces)). The Crafting Receiving Bus stands against a machine's output and takes back what the machine makes: every machine line needs one. The Crafting Input Router stands against one input face of a machine that has several, and brings that face its ingredient: only such a machine needs routers.

```scene
{"balloons": [{"detail": "It stands against one input face of the machine.", "number": 1, "part": {"box": [6, 2, 2, 16, 14, 14], "x": 0, "y": 0, "z": 1}, "text": "The Crafting Input Router"}, {"detail": "It stands against the machine's output.", "number": 2, "part": {"box": [0, 2, 2, 10, 14, 14], "x": 2, "y": 0, "z": 1}, "text": "The Crafting Receiving Bus"}, {"number": 3, "part": {"x": 1, "y": 0, "z": 1}, "text": "The machine"}, {"number": 4, "part": {"x": 0, "y": 0, "z": 2}, "text": "The Crafting Cable"}], "blocks": [{"state": "minecraft:furnace[facing=south]", "x": 1, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,8,0,0,0],Parts:[{Face:5b,Type:\"jsc:crafting_input_router\",Data:{}}]}", "state": "jscore:cable", "x": 0, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,4,0,0,0]}", "state": "jscore:cable", "x": 0, "y": 0, "z": 2}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,8,0,0,0],Parts:[{Face:4b,Type:\"jsc:receiving_bus\",Data:{}}]}", "state": "jscore:cable", "x": 2, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,4,0,0,0]}", "state": "jscore:cable", "x": 2, "y": 0, "z": 2}], "caption": "An Input Router and a Receiving Bus on the crafting cable, each against a face of a furnace. Drag it to see them from behind.", "height": 110, "view": {"zoom": 1.2}}
```

You place either as you place an interface: hold it and right-click the cable on the face against the machine, or right-click that face of the machine. Right-click one that is placed to open its window. There is one design of each for every era.

## The Crafting Input Router

A router goes on the cable that leaves a Crafting Interface, never on the main crafting cable. An interface's own cable is coloured apart from the main crafting cable, which keeps the two runs apart ([](jsc:data_cables)). The interface sends each input of a pattern through the router chosen for it. A router moves nothing on its own: the interface feeds through it, and measures and accounts for every item.

Each router has a filter of five slots in its window. Click a slot with an item to list it there, and click it with nothing in hand to clear it; a bucket lists the fluid it holds. A router whose filter lists an input is the default for that input. A router with nothing in its filter takes anything. When several such routers stand on one cable, the interface sends an input through one against a face of the machine that takes that kind of input, as a liquid cannot go in through an item inlet.

So for most machines it is enough to list in each router what its face takes. To choose a router by hand instead, open the interface's window, and on its CONFIGURE tab click a pattern. Then click the router beside one of its inputs to step to the next router on the cable, and right-click it to go back to the one its filter picks. Each input then reads "chosen by hand", "its filter takes it" or "it takes anything".

Table: What the interface says about a router

| What the screen says | What it means |
| --- | --- |
| accepts here | The router takes this input for the machine on this face. |
| takes nothing here | The router takes no input for the face. |
| no machine on that face | Nothing is in front of the router. |
| is also taken by another router | Two routers take the same input, and the screen names the one that the interface uses. |
| Copper Ingot x3 for Bronze Ingot | A route: three Copper Ingots for the Bronze Ingot pattern. |

## The Crafting Receiving Bus

A Crafting Receiving Bus sits on the main crafting cable against a machine's output. It takes back what comes out of the machine and credits it to the craft that fed the machine. Its window has a filter as the router's has: with something in it, the bus takes back only that, and empty it takes everything.

The bus ties itself to the Crafting Interface that feeds its machine, either against it or through the routers of its own cable, so most of the time you have nothing to set. You can also tie it by hand, to one interface or to as many as 8 interfaces. That is how you handle an output that goes into a chest beside the machine: put the bus against the chest, and tie it to the interface.

Table: The tie texts of a bus

| The text | What it means |
| --- | --- |
| by itself: the interface that feeds this machine | The bus found the interface on its own. |
| by hand | You tied the bus to the interface yourself. |
| TIE TO INTERFACE... | The button that ties the bus to an interface by hand. |

To tie a bus by hand:

1. Right-click the bus to open its window.
2. Press the TIE TO INTERFACE... button, and a list of the interfaces on its crafting cable opens under the button.
3. Click an interface to tie the bus to it, and its box reads "[x]". Click it again to untie it.

A bus you untie from every interface ties itself again. Tied to several interfaces, the bus credits what arrives to them in the order it arrives.

While a job of its interfaces runs, what comes out of the machine is credited to that job, up to what the job fed in. What was in the machine before the job began stays there while the job runs. A fluid or a chemical that no pattern lists stays in the machine as its buffer. While none of its interfaces is at work, the bus sends whatever comes out of the machine to the network, as an Import Bus does ([](jsc:buses)): an ore you put in the machine by hand comes out crushed and goes to the network.

Table: The statuses on a bus

| Status | What it means |
| --- | --- |
| CREDITED | The output counts for the craft that fed the machine. |
| UNEXPECTED | The output is not on the pattern, so it goes to the network. |
| LATE | The job had already ended, so the output goes where the outputs of that job go. |
| NO JOB | The machine made it outside a job, from what you or a hopper put in, and it goes to the network. |

## How to make them

The Electronics Workbenches make both, from the Vintage one on ([](jsc:electronics_workbench)).

```recipes
type: jsc:vintage_electronics
making: jsc:crafting_input_router
```

```recipes
type: jsc:vintage_electronics
making: jsc:receiving_bus
```

## If something goes wrong

> [!PROBLEM] The interface says "no router on its cable takes it: this pattern cannot run".
> Put a Crafting Input Router on the interface's cable, against the input's face, with a filter that lists that input.

> [!PROBLEM] The screen says "Not on the cable of any interface: nothing uses it."
> Put the router on the cable that leaves an interface.

> [!PROBLEM] The screen says that an input is routed here, but the filter does not take it.
> Change the filter so that it takes that input, or pick another router.

> [!PROBLEM] An input goes in through the wrong face of the machine.
> A router with an empty filter takes anything. Give each router a filter that takes only the inputs of its face, or choose the router by hand in the interface.

> [!PROBLEM] The bus says "on no network".
> Put the bus on the crafting cable of a network, next to an interface.

> [!PROBLEM] The bus says "Not tied: no interface feeds this machine. Tie it to one by hand."
> Tie it to one interface by hand, with the TIE TO INTERFACE... button.

> [!SEE] jsc:crafting_interfaces, jsc:buses, jsc:data_cables, jsc:when_a_craft_goes_wrong
