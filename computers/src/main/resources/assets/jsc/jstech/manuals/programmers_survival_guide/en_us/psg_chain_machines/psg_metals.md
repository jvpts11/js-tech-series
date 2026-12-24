---
section: psg_chain_machines
order: 2
icon: jsc:chemical_reactor_vessel
---
# Metals and chemistry

With the Crusher running, build these machines, roughly in this order: each one uses what the ones above it make. Each one's page in the Technical Reference shows its shape and its recipes, and a Structure Projector shows the shape in your world ([](jscore:structure_projector)).

{{table}} shows the machines of metals and chemistry.

Table: The machines of metals and chemistry

| Machine | What it gives you |
| --- | --- |
| Grinder | dusts from ingots, wood pulp from logs |
| Rolling Mill | plates, sheets and foil |
| Wire Drawer | rods and wire, bonding wire |
| Coke Oven | coke and coal tar from coal; it needs no energy |
| Induction Furnace | steel from iron and coke, stainless steel, solder; the ingots of tantalum, chromium and tungsten; mercury; silicon from sand and coke; calcium carbide |
| Electrolytic Cell | hydrogen and oxygen from water; chlorine and caustic soda from salt; aluminium from alumina |
| Chemical Reactor | salt from water; the acids (hydrochloric, sulfuric, hydrofluoric); ferric chloride; phenol, methanol and phenolic resin; acetylene and PVC; photoresist; alumina; cultured quartz; phosphorus |
| Coil Winder | inductors, transformers, magnetic heads, copper coils |
| Ceramic Kiln | ferrite, ceramic and tantalum capacitors, chip packages |
| Laminator | the copper-clad board, from paper, phenolic resin and copper foil |
| Board Etcher | the etched board, through its phototool, in ferric chloride |

Gases go in Iron Gas Pipes and liquids in Copper Pipes, both J's Core's; each machine's entries say what they take.

> [!DEFINE] Phototool
> The film a board's traces are etched through. The Vintage's is made at your bench from a Blank Film, which is PVC and silver dust.

```multiblock
id: jsc:chain/induction_furnace
caption: The Induction Furnace, built
height: 160
```

## If something goes wrong

> [!PROBLEM] A recipe asks for something no machine of mine makes.
> It comes from an earlier step. The item's page, or its recipes in JEI or EMI, show the machine that makes it.

> [!PROBLEM] A machine stops with its work half done.
> Its energy is short, or an outlet is full: empty the outlet, or bring more energy. The Induction Furnace draws 4,000 W ([](jsc:psg_power)).

> [!SEE] jsc:ore_and_metal_machines, jsc:chemistry_machines, jsc:board_machines
