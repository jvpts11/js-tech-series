---
section: autocrafting
order: 140
icon: jsc:crafting_cable
covers: [jsc:crafting_cable]
---
# How autocrafting works

You ask for 512 pistons. The network works out every step from what it has: how many planks, how much cobblestone, iron and redstone it needs, and what it must make first. It also decides on which machines and in which order. Then it runs the crafting table recipes and the machines, and puts the pistons in storage. That is autocrafting.

To do it, the network must know the recipes. A recipe it knows is a pattern, and there are three kinds: a bench pattern, a 3x3 grid like a crafting table's with its result; a machine pattern, what goes into a machine and what comes back; and a multi-stage pattern, steps of both kinds in order ([](jsc:patterns)).

> [!DEFINE] Autocrafting
> The network making what it lacks, by running the recipes it knows on what it holds.

> [!DEFINE] Pattern
> A recipe the network knows: a bench grid, a machine's inputs and outputs, or several of those in order.

## What you need

A Crafting Computer runs the crafts ([](jsc:crafting_computers)), and a Crafting Card in it is what lets it craft at all ([](jsc:crafting_cards)). Two programs write the patterns and load them: the Pattern Studio and the Crafting Manager ([](jsc:pattern_studio), [](jsc:crafting_manager)). Both are Autodeck's, no system comes with them, and their discs turn up in abandoned buildings, are sold by a Programmer, or come by name from your network's Mirror ([](jsc:programs)).

That is all you need for crafting table recipes. For the recipes of machines, you also run the Crafting Cable from the computer to the machines, and put on it the parts that feed each machine and take back what it makes.

```scene
{"balloons": [{"detail": "It runs the crafts and holds the Crafting Card.", "number": 1, "part": {"x": 0, "y": 0, "z": 1}, "text": "The Crafting Computer"}, {"number": 2, "part": {"x": 2, "y": 0, "z": 1}, "text": "The Crafting Cable"}, {"detail": "It holds the machine's patterns and feeds the machine.", "number": 3, "part": {"box": [6, 1, 1, 16, 15, 15], "x": 3, "y": 0, "z": 1}, "text": "The Crafting Interface"}, {"detail": "Put one against each input face of a machine that has several.", "number": 4, "part": {"box": [1, 1, 6, 15, 15, 16], "x": 4, "y": 0, "z": 0}, "text": "The Crafting Input Router"}, {"detail": "Put it against the machine's output.", "number": 5, "part": {"box": [1, 1, 0, 15, 15, 10], "x": 4, "y": 0, "z": 2}, "text": "The Crafting Receiving Bus"}, {"number": 6, "part": {"x": 4, "y": 0, "z": 1}, "text": "The machine"}], "blocks": [{"data": "{Hardware:{Size:15,Items:[{Slot:0,id:\"jsc:motherboard_atx_standard_1155\",count:1},{Slot:1,id:\"jsc:cpu_integra_celer_g530\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:6,id:\"jsc:crafting_card_pcie3\",count:1},{Slot:10,id:\"jsc:psu_850g\",count:1},{Slot:11,id:\"jsc:disk_ssd_500g\",count:1}]}}", "state": "jsc:crafting_computer[facing=south]", "x": 0, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,4144,0,0,0]}", "state": "jscore:cable", "x": 1, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,48,0,0,0]}", "state": "jscore:cable", "x": 2, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,28,0,0,0],Parts:[{Face:5b,Type:\"jsc:crafting_interface\",Data:{}}]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,40,0,0,0]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,36,0,0,0]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 2}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,16,0,0,0],Parts:[{Face:3b,Type:\"jsc:crafting_input_router\",Data:{}}]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,16,0,0,0],Parts:[{Face:2b,Type:\"jsc:receiving_bus\",Data:{}}]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 2}, {"state": "minecraft:furnace[facing=south]", "x": 4, "y": 0, "z": 1}], "caption": "The whole line: a Crafting Computer, the Crafting Cable, and a furnace with the parts that feed it and take back what it makes. Drag it to see the back.", "height": 130, "view": {"zoom": 1.35}}
```

> [!DEFINE] Crafting Cable
> The cable that joins a Crafting Computer to the machines it feeds, and carries the crafting parts on it.

> [!DEFINE] Crafting Card
> A card that goes in an expansion slot of a Crafting Computer, and sets how many interfaces it drives and how many recipes it keeps.

> [!DEFINE] Crafting Interface
> A cable part that sits against a machine, holds the machine's patterns and feeds the machine ([](jsc:crafting_interfaces)).

> [!DEFINE] Crafting Receiving Bus
> A cable part that sits against a machine's output and takes back what the machine makes for a craft.

A machine works with the network when it offers item, fluid or chemical access, whatever mod it comes from.

## What happens when you ask

{{table}} shows the steps of a craft.

Table: The steps of a craft

| Step | What happens |
| --- | --- |
| The request | The Mainframe starts a craft only while it is running and has an operating system. |
| The plan | The network works out the plan, and the craft waits until the plan is ready. |
| The computer | The plan goes to a Crafting Computer that is switched on and holds a Crafting Card. |
| One at a time | A Crafting Computer runs one craft at a time at its bench, unless the network has a Supercomputer: then all the Crafting Computers work on the craft together, each on a step of its own. |
| The steps | Bench steps run on the Crafting Computer, from the recipes in its cards. |
| The machines | Machine steps run on the Crafting Interfaces that the computer drives. |
| The output | What a machine makes goes back to the network through the Crafting Receiving Bus tied to its interface. |

## Setting up autocrafting

1. Make sure your network has a running Mainframe with an operating system ([](jsc:mainframes)).
2. Build a Crafting Computer. Right-click its case to open the assembly screen, and put a Crafting Card in an expansion slot ([](jsc:assembly_screen)).
3. Join the Crafting Computer to a router of your network with the access cable of its era, at the back of its case, as you join a Personal Computer ([](jsc:first_network)). Bring it energy as you bring it to a Personal Computer, and switch it on.
4. Install a system with windows on it, and then the Pattern Studio and the Crafting Manager.
5. Lay Crafting Cable from the Crafting Computer to your machines. The Crafting Computer takes it on any face, and its wire has a lane of its own, so it can share a block with your data cable ([](jsc:data_cable_colours)).
6. On that cable, put a Crafting Interface against each machine, and a Crafting Receiving Bus against the machine's output ([](jsc:crafting_interfaces)).
7. Write your patterns in the Pattern Studio, and load them into the Crafting Computer.
8. Open the Network window, and look at its Crafting tab ([](jsc:network_interactor)). What your patterns make is listed there, so the network knows how to make it: ask for a craft ([](jsc:asking_for_a_craft)).

A pattern can also be written at another computer and carried to the Crafting Computer on a floppy, a disc or a USB stick, which a Pattern Encoder writes ([](jsc:pattern_encoders)).

## How far the cable goes

Several Crafting Computers can touch one crafting cable. Their cards then drive its interfaces between them, in the order the cable reaches them. A Repeater carries the crafting cable on, as it carries the data lines. The computers follow the crafting cable for up to 1,024 cable blocks, and a machine further along is out of their reach.

There is one Crafting Cable for every era, and the Electronics Workbenches make it, from the Vintage one on ([](jsc:electronics_workbench)).

```recipes
type: jsc:vintage_electronics
making: jsc:crafting_cable
```

## If something goes wrong

> [!PROBLEM] The craft fails with "nothing on the network knows how to make", and then the item's name.
> No pattern for that item is on the network. Write one, and load it into a card or an interface ([](jsc:patterns)).

> [!PROBLEM] No craft starts at all.
> Your Mainframe must be running with an operating system, and a Crafting Computer must be on your network, switched on, with a Crafting Card in it ([](jsc:when_a_craft_goes_wrong)).

> [!PROBLEM] You loaded a pattern, but the item is not on the Crafting tab of the Network window.
> The network knows only the patterns of the Crafting Computers that are on it and switched on. Switch the computer on, and check its cable to the router.

> [!PROBLEM] Machines far along the crafting cable are never used.
> The computers follow the crafting cable for up to 1,024 cable blocks. Shorten the run: bring those machines and the Crafting Computer closer together.

> [!SEE] jsc:crafting_computers, jsc:crafting_interfaces, jsc:pattern_encoders, jsc:asking_for_a_craft
