---
section: buses_and_eras
order: 124
icon: jsc:import_bus
shows: [jsc:import_bus, jsc:export_bus]
covers_family: jsc:buses
---
# Buses

Buses are thin parts you put on the face of a data cable, against a chest or a machine, so the network can reach it without you. With them, a mine's chest empties itself into the network, and a furnace never runs out of ore.

```scene
{"balloons": [{"detail": "It takes items from the chest above it and puts them into the network.", "number": 1, "part": {"box": [2, 11, 2, 14, 16, 14], "x": 1, "y": 0, "z": 1}, "text": "The Import Bus"}, {"detail": "It takes items from the network and puts them into the furnace above it.", "number": 2, "part": {"box": [2, 11, 2, 14, 16, 14], "x": 5, "y": 0, "z": 1}, "text": "The Export Bus"}, {"number": 3, "part": {"x": 1, "y": 1, "z": 1}, "text": "The chest"}, {"number": 4, "part": {"x": 5, "y": 1, "z": 1}, "text": "The furnace"}, {"detail": "It carries the buses' work to the network.", "number": 5, "part": {"x": 3, "y": 0, "z": 1}, "text": "The data cable"}], "blocks": [{"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;32,0,0,0,0,0,0,0,0],Parts:[{Face:1b,Type:\"jsc:import_bus\",Data:{}}]}", "state": "jscore:cable", "x": 1, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;48,0,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 2, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;48,0,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;48,0,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;16,0,0,0,0,0,0,0,0],Parts:[{Face:1b,Type:\"jsc:export_bus\",Data:{}}]}", "state": "jscore:cable", "x": 5, "y": 0, "z": 1}, {"state": "minecraft:chest[facing=south]", "x": 1, "y": 1, "z": 1}, {"state": "minecraft:furnace[facing=south,lit=false]", "x": 5, "y": 1, "z": 1}], "caption": "An Import Bus on one cable face pulls items out of a chest, and an Export Bus on another face fills a furnace. The cable between them joins both to the network. Drag it to look at the buses from the side.", "height": 120, "view": {"pitch": 30.0, "zoom": 1.35}}
```

> [!DEFINE] Bus
> A thin part on one face of a data cable that moves items between the network and the block it touches.

Every move a bus makes is an Operation ([](jsc:what_operations_are)) that the network's Mainframe runs. So no bus moves while its network has no Mainframe ([](jsc:mainframes)).

There are three kinds of bus. Each one reaches one block, the chest, tank or machine it faces.

Table: The kinds of bus

| Kind | What it does |
| --- | --- |
| Import Bus | Takes items from the block it faces and puts them into the network. |
| Export Bus | Takes items from the network and puts them into the block it faces. |
| External Storage Bus | Moves nothing itself: the network uses the inventory it faces as storage of its own. |

> [!DEFINE] Import Bus
> A bus that takes items from the block it faces and puts them into the network.

> [!DEFINE] Export Bus
> A bus that takes items from the network and puts them into the block it faces.

Buses move fluids too ([](jsc:fluids)). The External Storage Bus has its own page ([](jsc:external_storage_bus)).

## Putting a bus on a cable

1. Run a data cable of your network past the chest or the machine, so that one face of the cable touches it ([](jsc:data_cables)).
2. Hold the bus in your hand.
3. Right-click the data cable on the face where the bus should sit.
4. Right-click the placed bus to open its window ([](jsc:bus_window)).
5. Tell it what to move. An Import Bus takes everything until you list something, and an Export Bus sends nothing until you do ([](jsc:bus_filters_and_tags)).

You know it works when the ACTIVITY tab of its window lists a move as COMPLETED ([](jsc:bus_activity)).

If the face you click touches nothing, and only one other face of the cable touches a chest or a machine, the bus goes on that one. You can also click the chest or the machine itself. The bus then goes on the cable against that face, or on one against another of its sides.

A bus mounts only on an access or a backbone cable of its own era or of an earlier one ([](jsc:data_cables), [](jsc:eras)). On any other cable it does not fit. One face holds one part, and a face that a wire crosses holds none.

To take a bus off, sneak and use a wrench on it, such as the Basic Wrench ([](jscore:basic_wrench)), or break it by hand. The bus comes back into your inventory, and the cable stays.

## When a bus moves

A bus moves only when every requirement in this table holds. Check them in the bus's window when a bus stays still.

{{table}} shows what a bus needs before it moves.

Table: What a bus needs before it moves

| Requirement | What it means |
| --- | --- |
| The cable is on a network | A cable on no network moves nothing, and the window's lamp says OFFLINE. |
| The network has a Mainframe | Without a Mainframe that is on and has a system, no bus moves. |
| It has something to move | The Export Bus needs the item in its filter and in the network, and the Import Bus needs room in the network. |
| The bus is ON | A bus set to OFF stays still until you turn it ON. |
| Its mode allows it | A bus on ON DEMAND moves only while its cable's block has a redstone signal. |
| Its conditions hold | A condition that does not hold makes the bus wait. |

> [!DEFINE] Condition
> A rule a bus checks before it moves, such as a stock count or an hour of the day.

You can see from outside whether a bus works: its lamps blink while it has moved something in the last 60 ticks, which is 3 seconds.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_import_bus
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_import_bus
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_import_bus
```

```recipes
type: jsc:standard_electronics
making: jsc:import_bus
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_import_bus
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_import_bus
```

## If something goes wrong

> [!PROBLEM] The message "Storage buses mount on access and backbone cables of their era or an earlier one" appears on the action bar.
> Use an access or a backbone cable of the bus's era or of an earlier era ([](jsc:data_cables)).

> [!PROBLEM] The message "Every face of the cable there already holds a part or has a wire crossing it" appears.
> There is no face left for the bus. Take a part off that cable, or lay one more cable beside the chest and use that one.

> [!PROBLEM] The message "Parts mount on a cable: lay one beside the block, then click the cable or the block" appears.
> You clicked a chest or a machine that no cable touches. Bring a data cable to it first.

> [!PROBLEM] The bus moves nothing.
> Check the requirements in {{table:-1}}. The ACTIVITY tab shows what held the bus back, and why ([](jsc:bus_activity)).

> [!PROBLEM] The bus is on the wrong face.
> Take it off, and click the face that touches the chest or the machine.

> [!SEE] jsc:bus_filters_and_tags, jsc:buses_by_era
