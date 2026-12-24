---
section: fab
order: 35
icon: jsc:vintage_electronics_workbench
covers_family: jsc:electronics_workbench
shows: [jsc:vintage_electronics_workbench, jsc:legacy_electronics_workbench, jsc:transition_electronics_workbench, jsc:standard_electronics_workbench, jsc:advanced_electronics_workbench, jsc:exa_electronics_workbench]
---
# The Electronics Workbench

Everything electronic in a computer starts at an Electronics Workbench, one for each era from the Vintage to the Exa. A bench assembles the parts of its era and of every era before it, and the bench of the next era. It is your own bench, used by hand: nothing reaches its trays through its sides, and no Crafting Interface works it.

```scene
{"blocks": [{"state": "jsc:vintage_electronics_workbench[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_electronics_workbench[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_electronics_workbench[facing=south]", "x": 2, "y": 0, "z": 0}, {"state": "jsc:standard_electronics_workbench[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:advanced_electronics_workbench[facing=south]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:exa_electronics_workbench[facing=south]", "x": 5, "y": 0, "z": 0}], "caption": "The Electronics Workbenches, from the Vintage's on the left to the Exa's. Drag them to turn them.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.5}}
```

> [!DEFINE] Electronics Workbench
> The bench of an era where the chain's parts are assembled by hand, from the ingredients laid in its nine trays.

{{table}} shows each bench, its draw while it works and where it is made.

Table: Each bench, its draw while it works and where it is made

| Bench | Draw | Made at |
| --- | --- | --- |
| Vintage Electronics Workbench | 40 W | a crafting table |
| Legacy Electronics Workbench | 60 W | the Vintage bench |
| Transition Electronics Workbench | 300 W | the Legacy bench |
| Standard Electronics Workbench | 80 W | the Transition bench |
| Advanced Electronics Workbench | 120 W | the Standard bench |
| Exa Electronics Workbench | 180 W | the Advanced bench |

![The Vintage Electronics Workbench](item:jsc:vintage_electronics_workbench)

## Assembling a part

1. Place the bench, and bring a cable with energy to the socket on its back. It takes energy nowhere else ([](jscore:fe_energy)).
2. Look up in your recipe viewer what the part takes ([](jsc:jei_and_emi)). Each era's parts are a kind of recipe of their own, shown with the benches that make them.
3. Use the bench to open it, and lay each ingredient in a tray of its own, in any tray and any order, with at least the count the part takes. Leave nothing else in the trays.
4. The part shows faded beside the trays once the bench knows it, and the groove fills in the colour of the era's tool as it comes.
5. Take the finished part from its tray.

The bench works as a furnace does: each part takes its time, and you may close its window meanwhile. The finished part waits in the part's tray until you take it, and the bench starts the next while the trays still hold enough.

A part that takes more of a thing than a stack asks for it in two trays: the biggest sockets take 64 copper foils in one and the rest in another.

The power strip on its window has a lamp lit while energy reaches the bench, what it draws, and the energy it holds. It draws only while it works.

## What to make first

At the Vintage bench, the first things to make are the cabinet of every chain machine's terminal and the electric motor:

```recipes
type: jsc:vintage_electronics
making: jsc:machine_terminal
```

```recipes
type: jsc:vintage_electronics
making: jscore:electric_motor
```

With them you build the Crusher, the first machine of the chain ([](jsc:building_chain_machines)).

## Jigs, bodies, frames, bezels and jackets

A motherboard is assembled on the jig of its form factor, "Board Jig (ATX)": at the bench the jig stays in its tray and is never used up. A socket, a slot or a connector asks for its own plastic body, a case fan for its own frame, a case, a monitor or a rack for its own bezel and a cable for its own jacket. The Injection Moulder makes them from the moulds and dies you cut ([](jsc:board_machines), [](jsc:mould_cutting)).

When a part is one you want many of, an Electronics Assembly Line works the same recipes with nobody at it ([](jsc:electronics_assembly_lines)).

## If something goes wrong

> [!PROBLEM] The bench does not start.
> A tray holds something the part does not take, an ingredient is short of its count, the part is of a later era than the bench, or no energy reaches its back.

> [!PROBLEM] The bench stopped with the part half done.
> The part's tray is full: take the finished parts out. Or the energy ran out: the bench keeps the part as it is and goes on when energy comes back.

> [!PROBLEM] A hopper puts nothing in the bench.
> It takes nothing through its sides: lay the ingredients in by hand.

> [!SEE] jsc:chain_parts
