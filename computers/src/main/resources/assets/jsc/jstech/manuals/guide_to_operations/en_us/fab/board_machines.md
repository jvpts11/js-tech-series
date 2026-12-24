---
section: fab
order: 43
icon: jsc:laminator_hot_platen
covers: [jsc:laminator_hot_platen, jsc:laminator_press_crown, jsc:board_etcher_etchant_sump, jsc:board_etcher_spray_tunnel, jsc:ceramic_kiln_kiln_car, jsc:ceramic_kiln_kiln_chamber, jsc:coil_winder_supply_spool, jsc:coil_winder_winding_head, jsc:optical_polisher_polishing_lap, jsc:optical_polisher_draw_tower, jsc:display_line_fill_chamber, jsc:display_line_test_stand, jsc:display_line_gantry, jsc:board_etcher_terminal, jsc:ceramic_kiln_terminal, jsc:coil_winder_terminal, jsc:display_line_terminal, jsc:laminator_terminal, jsc:optical_polisher_terminal, jsc:injection_moulder_clamp, jsc:injection_moulder_injection_unit, jsc:injection_moulder_terminal]
---
# Boards, parts, glass and screens

What goes round the chips is made here: you get the boards they sit on, the parts beside them, the glass and the screens. Seven machines share the work.

## How a board is made

1. The Laminator presses paper with phenolic resin, or glass fibre with epoxy resin, clad in copper foil: the FR-2 laminate of the Vintage, and the FR-4 of every era after it.
2. The Board Etcher etches the laminate into a board's traces with 250 mB of ferric chloride, through its era's phototool, a film with the drawing of the traces. A phototool is lent to the etcher and never used up. The Vintage's is made at the bench from a Blank Film, and the later ones are printed by a computer's printer ([](jsc:film_printing)).
3. At the Electronics Workbench, controller chips, an oscillator, capacitors and inductors make of the etched board a populated board, which the parts of a computer are built on ([](jsc:electronics_workbench)).

The Vintage's and the Legacy's board take 1 laminate, the Transition's 2, the Standard's 3, and the Advanced's and the Exa's 4.

## What the other machines make

- The Ceramic Kiln fires the chips' ceramic packages, ceramic and tantalum capacitors, and ferrites, its door shut while it fires.
- The Coil Winder winds wire into coils, inductors, transformers, motors and magnetic heads.
- The Optical Polisher polishes quartz into mask plates, glass and calcium fluoride into lenses, and polycarbonate into blank discs. It also draws glass fibre and optical fibre from its tower.
- The Display Line makes the screens: tubes with their phosphor, flat screens with indium tin oxide, and LED panels. It takes liquid crystal and mercury through its two liquid inlets, one each, and makes the lamps that light the first flat screens.
- The Injection Moulder moulds plastic in a steel mould: its Clamp closes the mould, its Injection Unit shoots the molten plastic in, and the part comes out onto the belt. It needs the mould first ([](jsc:mould_cutting)), and the plastic, a sheet of PVC or of polycarbonate, from the Chemical Reactor ([](jsc:chemistry_machines)).

```table
{"caption": "Each machine's size, its step and its draw", "heads": ["Machine", "Size", "Step", "Draw"], "rows": [[{"words": "Laminator"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1500, "unit": "W"}], [{"words": "Board Etcher"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1500, "unit": "W"}], [{"words": "Ceramic Kiln"}, {"words": "2 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Coil Winder"}, {"words": "3 × 2 × 1"}, {"amount": 4, "unit": "s"}, {"amount": 500, "unit": "W"}], [{"words": "Optical Polisher"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1000, "unit": "W"}], [{"words": "Display Line"}, {"words": "3 × 3 × 2"}, {"amount": 30, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Injection Moulder"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/injection_moulder
caption: The Injection Moulder, built
height: 160
```

```recipes
type: jsc:injection_moulder
making: jsc:body_power_atx24
```

```multiblock
id: jsc:chain/laminator
caption: The Laminator, built
height: 160
```

```recipes
type: jsc:laminator
```

```multiblock
id: jsc:chain/board_etcher
caption: The Board Etcher, built
height: 160
```

```recipes
type: jsc:board_etcher
```

```multiblock
id: jsc:chain/ceramic_kiln
caption: The Ceramic Kiln, built
height: 160
```

```recipes
type: jsc:ceramic_kiln
```

```multiblock
id: jsc:chain/coil_winder
caption: The Coil Winder, built
height: 160
```

```recipes
type: jsc:coil_winder
```

```multiblock
id: jsc:chain/optical_polisher
caption: The Optical Polisher, built
height: 160
```

```recipes
type: jsc:optical_polisher
```

```multiblock
id: jsc:chain/display_line
caption: The Display Line, built
height: 160
```

```recipes
type: jsc:display_line
```

## Jigs, bodies, frames, bezels and jackets

The Injection Moulder makes more than parts of plastic. Every motherboard is assembled on the jig of its form factor, "Board Jig (ATX)": one each for AT, Baby-AT, ATX, EATX, EEB, MTX and MNG, one for the EATX boards with two processor sockets, and one for each board of Quince, Sun, Prophet and Pakard. A jig is a steel tool cut on a Mould Blank at the moulder, listed in the Lithography program's Jigs list, and never used up: a job lends it to the assembly and takes it back ([](jsc:mould_cutting)).

The same way, each socket, slot and connector has its own plastic body, each era's case fan its own frame, every case, monitor, mainframe and rack its own bezel, and every cable its own jacket, which the moulder extrudes through the cable's own extrusion die, cut on a Mould Blank like a mould. Each is moulded in its own mould, so cut the mould first.

## If something goes wrong

> [!PROBLEM] The Board Etcher has laminate and does nothing.
> It wants the phototool of the board's era in its second slot, the ferric chloride in its tank, and as many laminates as that era's board takes.

> [!PROBLEM] The Injection Moulder has plastic and does nothing.
> There is no mould in its mould slot, or the mould is of a part that takes the other plastic. The recipe viewer shows the plastic of each part.

> [!SEE] jsc:building_chain_machines, jsc:electronics_assembly_lines
