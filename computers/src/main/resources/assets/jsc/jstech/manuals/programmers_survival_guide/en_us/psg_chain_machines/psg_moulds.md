---
section: psg_chain_machines
order: 4
icon: jsc:mould_blank
---
# Moulds and plastic bodies

The sockets, slots and connectors of a board, the bezels of cases and monitors, the frames of fans and the jackets of cables are moulded in plastic, each in its own steel mould, by the Injection Moulder. Your first computer needs several, so cut their moulds before you start on its parts.

## Cutting a Vintage mould

1. Make a Mould Blank at your bench, of steel plates and a chromium nugget.
2. Put it in the moulder's mould slot.
3. Open the moulder's Pantograph tab, choose the family with its arrows, and pick the tool.
4. Press Cut. The moulder cuts it in ten seconds, as a pantograph copies a master.

```recipes
type: jsc:vintage_electronics
making: jsc:mould_blank
```

A mould is never used up: one mould serves every body of its part. With the mould in its slot, the moulder takes the plastic the recipe names and gives the body. The board jigs, which boards are assembled on, and the extrusion dies of the cables' jackets are cut the same way. From the Legacy on, a computer linked to the moulder cuts the moulds of the later eras.

```multiblock
id: jsc:chain/injection_moulder
caption: The Injection Moulder, built
height: 160
```

> [!SEE] jsc:mould_cutting, jsc:board_machines
