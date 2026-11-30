---
section: fab
order: 41
icon: jsc:ion_implanter_analyzer_magnet
covers: [jsc:plasma_etcher_etch_chamber, jsc:ion_implanter_end_station, jsc:ion_implanter_analyzer_magnet, jsc:deposition_chamber_sputter_chamber, jsc:packaging_line_mould_press, jsc:packaging_line_wire_bonder, jsc:plasma_etcher_terminal, jsc:ion_implanter_terminal, jsc:deposition_chamber_terminal, jsc:packaging_line_terminal]
---
# The chip factory

A chip is made in one pass on its wafer, each step a recipe that turns one wafer into the next: a Lithography Station exposes it through the chip's mask ([](jsc:lithography_stations)), and you take it through these machines for the rest.

The Plasma Etcher etches the exposed wafer, with hydrofluoric acid up to the Legacy and a chlorine plasma with argon after. The Ion Implanter dopes it with a phosphorus or a boron dust. The Deposition Chamber lays its wiring on, which finishes it, and lays the magnetic layer of platters and floppy film, the chromium of a mask blank and the gold electrodes of oscillator crystals. The Packaging Line cuts a finished wafer into its dies and packages each: in ceramic in the Vintage, in epoxy with pins later, on solder balls from the Transition.

A newer era's chip is more work in the same time, so the Plasma Etcher, the Ion Implanter and the Deposition Chamber draw more for its wafer: twice their base draw for a Vintage chip's, three times for a Legacy's, four for a Transition's, six for a Standard's and eight for an Advanced's. A wafer of light takes their base draw.

```table
{"caption": "Each machine's size, its step and its draw", "heads": ["Machine", "Size", "Step", "Base draw"], "rows": [[{"words": "Plasma Etcher"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Ion Implanter"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Deposition Chamber"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Packaging Line"}, {"words": "3 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

> [!SEE] jsc:building_chain_machines, jsc:lithography_stations
