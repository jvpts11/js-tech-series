---
section: fab
order: 43
icon: jsc:laminator_hot_platen
covers: [jsc:laminator_hot_platen, jsc:laminator_press_crown, jsc:board_etcher_etchant_sump, jsc:board_etcher_spray_tunnel, jsc:ceramic_kiln_kiln_car, jsc:ceramic_kiln_kiln_chamber, jsc:coil_winder_supply_spool, jsc:coil_winder_winding_head, jsc:optical_polisher_polishing_lap, jsc:optical_polisher_draw_tower, jsc:display_line_fill_chamber, jsc:display_line_test_stand, jsc:display_line_gantry, jsc:board_etcher_terminal, jsc:ceramic_kiln_terminal, jsc:coil_winder_terminal, jsc:display_line_terminal, jsc:laminator_terminal, jsc:optical_polisher_terminal, jsc:injection_moulder_clamp, jsc:injection_moulder_injection_unit, jsc:injection_moulder_terminal]
---
# Boards, parts, glass and screens

What goes round the chips is made here: you get the boards they sit on, the parts beside them, the glass and the screens.

The Injection Moulder moulds plastic in a steel mould: its Clamp closes the mould, its Injection Unit shoots the molten plastic in, and the part comes out onto the belt. The plastic and the mould go in on its right, the parts come out on its left, and the computer on the Peripheral Port behind its tower cuts its moulds from a Mould Blank.

The Laminator presses paper or glass fibre with resin, clad in copper foil, and the Board Etcher etches the clad laminate into a board's traces with its ferric chloride, through its era's phototool, a film a computer's printer prints, which the job lends the etcher and never uses up. The Ceramic Kiln fires alumina packages, ceramic capacitors and ferrites, its door shut while it fires. The Coil Winder winds wire into coils, motors and magnetic heads.

The Optical Polisher polishes quartz into mask plates, glass and calcium fluoride into lenses and polycarbonate into blank discs, and draws glass fibre and optical fibre from its tower. The Display Line makes the screens: tubes with their phosphor, flat screens with indium tin oxide, and LED panels, taking liquid crystal and mercury through its two liquid inlets.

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

The Injection Moulder makes more than parts of plastic. Every motherboard is assembled on the jig of its form factor, "Board Jig (ATX)": one each for AT, Baby-AT, ATX, EATX, EEB, MTX and MNG, and one for each of Quince's logic boards. A jig is a steel tool cut on a Mould Blank at the moulder, listed in the Lithography program's Jigs list, and never used up: a job lends it to the assembly and takes it back ([](jsc:mould_cutting)).

The same way, each socket, slot and connector has its own plastic body, each case fan its own frame, every case, monitor, mainframe and rack its own bezel, and every cable its own jacket, which the moulder extrudes through the cable's own extrusion die, cut on a Mould Blank like a mould. Each is moulded from the plastic the part took before, in its own mould, so cut the mould first.

> [!SEE] jsc:building_chain_machines, jsc:electronics_assembly_lines
