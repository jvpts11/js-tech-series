---
section: fab
order: 44
icon: jsc:assembly_vintage_placement_head
covers: [jsc:assembly_feeder_bank, jsc:assembly_wave_solder, jsc:assembly_vintage_placement_head, jsc:assembly_legacy_placement_head, jsc:assembly_transition_reflow_oven, jsc:assembly_transition_placement_head, jsc:assembly_standard_reflow_oven, jsc:assembly_standard_placement_head, jsc:assembly_advanced_reflow_oven, jsc:assembly_advanced_placement_head, jsc:assembly_vintage_terminal, jsc:assembly_legacy_terminal, jsc:assembly_transition_terminal, jsc:assembly_standard_terminal, jsc:assembly_advanced_terminal, jsc:assembly_exa_placement_head, jsc:assembly_exa_reflow_oven, jsc:assembly_robot_cell, jsc:assembly_exa_terminal]
---
# The Electronics Assembly Lines

An Electronics Assembly Line assembles on its own what you assemble by hand at a bench ([](jsc:electronics_workbench)): the parts of its era and of every era before it, by the same recipes, in the same time and at its era's bench's draw. A bench is yours alone and takes nothing through its sides, so this is the machine the network's autocrafting assembles parts with.

Each era's line has the machines of its time: axial insertion and wave soldering in the Vintage, DIP insertion and wave soldering in the Legacy, a chip shooter and reflow in the Transition, a gantry and optical inspection in the Standard, two gantries and X-ray inspection in the Advanced, and in the Exa a reflow oven under nitrogen and a robot cell at its end, whose arm lifts each part into its tray. The Feeder Bank is the same in every line, and the Vintage and the Legacy share the Wave Solder.

## Working one

1. Build the line, and bring energy to its Power Entry ([](jsc:building_chain_machines)).
2. Lay the ingredients of one part in through its Item Inlet, in any order. As at a bench, it assembles only when its slots hold that part's ingredients and nothing else.
3. Take the parts from its Item Outlet.

With a Crafting Interface against its inlet and a Crafting Receiving Bus against its outlet, the network does all of that for you, one part after another, while you do something else ([](jsc:crafting_interfaces)). Unlike a bench, a line takes upgrades, and motors in it make it faster ([](jscore:upgrades)).

{{table}} shows each line's size, its step and its draw.

```table
{"caption": "Each line's size, its step and its draw", "heads": ["Line", "Size", "Step", "Draw"], "rows": [[{"words": "Vintage Electronics Assembly Line"}, {"words": "3 × 2 × 2"}, {"words": "the recipe's"}, {"amount": 40, "unit": "W"}], [{"words": "Legacy Electronics Assembly Line"}, {"words": "3 × 2 × 2"}, {"words": "the recipe's"}, {"amount": 60, "unit": "W"}], [{"words": "Transition Electronics Assembly Line"}, {"words": "3 × 2 × 2"}, {"words": "the recipe's"}, {"amount": 300, "unit": "W"}], [{"words": "Standard Electronics Assembly Line"}, {"words": "3 × 2 × 2"}, {"words": "the recipe's"}, {"amount": 80, "unit": "W"}], [{"words": "Advanced Electronics Assembly Line"}, {"words": "3 × 2 × 2"}, {"words": "the recipe's"}, {"amount": 120, "unit": "W"}], [{"words": "Exa Electronics Assembly Line"}, {"words": "3 × 2 × 2"}, {"words": "the recipe's"}, {"amount": 180, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/assembly_vintage
caption: The Vintage Electronics Assembly Line, built
height: 160
```

```multiblock
id: jsc:chain/assembly_legacy
caption: The Legacy Electronics Assembly Line, built
height: 160
```

```multiblock
id: jsc:chain/assembly_transition
caption: The Transition Electronics Assembly Line, built
height: 160
```

```multiblock
id: jsc:chain/assembly_standard
caption: The Standard Electronics Assembly Line, built
height: 160
```

```multiblock
id: jsc:chain/assembly_advanced
caption: The Advanced Electronics Assembly Line, built
height: 160
```

```multiblock
id: jsc:chain/assembly_exa
caption: The Exa Electronics Assembly Line, built
height: 160
```

A motherboard is assembled on its jig. A job lends the jig to the line and takes it back, and a jig is never used up. The bodies, frames, bezels and jackets that parts ask for come from the Injection Moulder, and you cut its moulds on a Mould Blank ([](jsc:board_machines), [](jsc:mould_cutting)). A motherboard comes off the line with no firmware on it, as off a bench: the Preinstaller writes it ([](jsc:computer_making_machines)).

## If something goes wrong

> [!PROBLEM] The line has every ingredient and does not start.
> Something else lies in its slots, or the part is of a later era than the line. Empty the slots of what the part does not take.

> [!SEE] jsc:building_chain_machines, jsc:electronics_workbench, jsc:computer_making_machines
