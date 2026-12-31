---
section: psg_eras_climb
order: 5
icon: jsc:exa_electronics_workbench
---
# To the Advanced and the Exa

The last two steps draw with extreme ultraviolet light. No lens lets it through, so these stations use mirrors, and they make their light by melting tin. They take no gas and no water any more, only tin nuggets and photoresist.

## To the Advanced

1. At the Standard bench, make the EUV Source of molybdenum plates, a tin ingot, two transformers, a Clean Room Casing and an etched board.
2. At a crafting table, make the Mirror Projection Optics of molybdenum plates and silicon wafers.
3. Build the Advanced station and bring it 80,000 W, which is eight Insulated Copper Cables.
4. Link it to a Standard computer with 2,048 MB of memory free, and write the Controller Mask (Advanced).
5. Each wafer takes 800 mB of photoresist and 2 tin nuggets. The Deposition Chamber asks for cobalt and ruthenium.
6. Print the Phototool (Advanced). An Advanced board takes four laminates.
7. Make LEDs, whose mask is in the Standard's Light list, and of them a Self-Lit Panel in the Display Line.
8. At the Standard bench, make the Advanced Electronics Workbench.

```recipes
type: jsc:standard_electronics
making: jsc:lithography_euv_source
```

```multiblock
id: jsc:chain/lithography_advanced
caption: The Advanced Lithography Station, built
height: 160
```

```recipes
type: jsc:standard_electronics
making: jsc:advanced_electronics_workbench
```

## To the Exa

1. At a crafting table, make the High-NA Optics: molybdenum plates, silicon wafers and ruthenium. The light is the same EUV Source.
2. Build the Exa station and bring it 120,000 W.
3. Link it to an Advanced computer with 16,384 MB free, and write the Controller Mask (Exa).
4. Make titanium of ilmenite, its ore, in the four steps the metals' page tells, and roll it into plates ([](jsc:ore_and_metal_machines)).
5. Print the Phototool (Exa) and etch the board, of four laminates again.
6. At the Advanced bench, make the Exa Electronics Workbench.

```recipes
type: jsc:advanced_electronics
making: jsc:exa_electronics_workbench
```

Two things of the Exa come from machines that no other era has. The Hybrid Bonder makes its processors, joining their dies copper to copper, and the Fibre Draw Tower draws the hollow fibre of its cables ([](jsc:exa_machines)).

## At the top

There is no era after the Exa, so from here you build outward. A supercomputer, an AI rack or a quantum computer each asks for more of what you already know how to make. If you have not joined your machines to a network yet, do it now: its autocrafting works the chain while you do something else ([](jsc:first_network)).

## If something goes wrong

> [!PROBLEM] The station does not start, though it has photoresist, a mask and a wafer.
> It wants tin: 2 nuggets for each wafer, at its Item Inlet.

> [!PROBLEM] The computer is new enough, and the program still refuses.
> The exposure holds memory while it works, 2,048 MB in the Advanced and 16,384 MB in the Exa. Close programs, or add memory to the computer.

> [!SEE] jsc:psg_climb, jsc:exa_machines, jsc:lithography_stations
