---
section: fab
order: 43
icon: jsc:hybrid_bonder_bond_head
covers: [jsc:hybrid_bonder_bond_head, jsc:hybrid_bonder_plasma_chamber, jsc:hybrid_bonder_anneal_oven, jsc:hybrid_bonder_terminal, jsc:fibre_draw_tower_draw_furnace, jsc:fibre_draw_tower_diameter_gauge, jsc:fibre_draw_tower_coater, jsc:fibre_draw_tower_capstan, jsc:fibre_draw_tower_winder, jsc:fibre_draw_tower_terminal, jsc:hbm4_stack, jsc:pim_stack, jsc:co_packaged_optic, jsc:silica_capillary, jsc:hollow_core_preform, jsc:hollow_core_fibre]
---
# The Exa's own machines

Most of the Exa is made where the earlier eras are: its wafers in the chip factory, its boards and screens on the same lines, its titanium in the Chemical Reactor ([](jsc:ore_and_metal_machines)). Two things need a machine of their own, because no older one makes them: dies joined with no solder between them, and fibre with a hollow heart.

```table
{"caption": "Each machine's size, its step and its draw", "heads": ["Machine", "Size", "Step", "Draw"], "rows": [[{"words": "Hybrid Bonder"}, {"words": "3 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Fibre Draw Tower"}, {"words": "2 × 6 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 5000, "unit": "W"}]]}
```

## The Hybrid Bonder

> [!DEFINE] Hybrid bonding
> Joining two dies face to face, copper to copper, with no solder. The contacts are so small and so close that the two work as one chip.

Bring the dies and what goes with them to its Item Inlet. The Hybrid Bonder cleans their faces in its plasma chamber, lays one die on the other under its bond head and bakes the pair in its anneal oven, until the copper of one grows into the copper of the other.

It makes the Exa's processors, whose cores come on several dies. Each takes its processor chips from the Packaging Line, a controller chip, a titanium plate, a nickel foil, a gold nugget and its socket. It also makes three parts the rest of the era is built with: the HBM4 stack of the AI Racks' accelerators, the PIM stack of memory that computes, and the co-packaged optic of the Exa's fibre cables.

```multiblock
id: jsc:chain/hybrid_bonder
caption: The Hybrid Bonder, built
height: 160
```

```recipes
type: jsc:hybrid_bonder
making: jsc:hbm4_stack
```

```recipes
type: jsc:hybrid_bonder
making: jsc:pim_stack
```

```recipes
type: jsc:hybrid_bonder
making: jsc:co_packaged_optic
```

## The Fibre Draw Tower

The tower stands six blocks tall, because fibre is pulled downward from a rod of glass that melts at its top. Its furnace softens the rod, the gauge measures the thread, two coaters cover it, and the capstan and the winder take it in at the foot. You make the fibre of the Hollow-Core Fibre Cable in it, in three steps:

1. Glass, drawn into silica capillaries, tubes as thin as a hair: 16 of them from 4 glass.
2. Sixteen capillaries stacked in glass, drawn into a hollow-core preform.
3. The preform, drawn into 32 hollow-core fibres with a coat of epoxy, while 100 mB of helium from the Gas Inlet keep the furnace clean.

An Air Separation Unit gives 1 mB of helium every 10 seconds, so that helium is some 17 minutes of one. Start it early, or build several ([](jsc:chemistry_machines)).

```multiblock
id: jsc:chain/fibre_draw_tower
caption: The Fibre Draw Tower, built
height: 180
```

```recipes
type: jsc:fibre_draw_tower
making: jsc:silica_capillary
```

```recipes
type: jsc:fibre_draw_tower
making: jsc:hollow_core_preform
```

```recipes
type: jsc:fibre_draw_tower
making: jsc:hollow_core_fibre
```

The plain optical fibre of the Standard still comes from the Optical Polisher ([](jsc:board_machines)).

## If something goes wrong

> [!PROBLEM] The tower draws capillaries but no hollow-core fibre.
> The last step takes helium. The Air Separation Unit gives it, a little at a time ([](jsc:chemistry_machines)): bring it to the Gas Inlet at the tower's crown.

> [!PROBLEM] The Hybrid Bonder does not take a processor chip.
> Each processor takes one class of its chip. The recipe viewer says which ([](jsc:chip_factory_machines)).

> [!SEE] jsc:building_chain_machines, jsc:chip_factory_machines, jsc:lithography_stations
