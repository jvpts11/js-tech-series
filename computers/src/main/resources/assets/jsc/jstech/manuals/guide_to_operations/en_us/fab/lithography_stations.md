---
section: fab
order: 42
icon: jsc:lithography_wafer_stage
covers: [jsc:lithography_wafer_stage, jsc:lithography_glass_optics, jsc:lithography_mercury_lamp, jsc:lithography_krf_laser, jsc:lithography_arf_laser, jsc:lithography_fluoride_optics, jsc:lithography_euv_source, jsc:lithography_mirror_optics, jsc:lithography_high_na_optics, jsc:lithography_vintage_terminal, jsc:lithography_legacy_terminal, jsc:lithography_arf_terminal, jsc:lithography_advanced_terminal, jsc:lithography_exa_terminal]
---
# The Lithography Stations

A Lithography Station exposes a wafer through its chip's mask: it prints the chip's drawing on the silicon with light, the first step of every chip. The chip factory's machines do the rest ([](jsc:chip_factory_machines)).

Each era has its own, the same body lit its era's way:

- The Vintage's has a mercury lamp.
- The Legacy's has a krypton fluoride laser.
- The ArF Lithography Station has an argon fluoride laser and exposes under water. It works both the Transition's recipes and the Standard's.
- The Advanced's has a source of extreme ultraviolet light and mirrors for lenses.
- The Exa's has the same source through optics of a high numerical aperture, which draw finer lines.

Each station's laser or source is made at the bench of the era before: the krypton fluoride laser at the Vintage bench, the argon fluoride one at the Legacy's, the extreme ultraviolet source at the Standard's. An era's own bench takes chips only its own station makes, so this is how you climb from one era to the next.

## Exposing a wafer

1. Build the station ([](jsc:building_chain_machines)).
2. From the Legacy on, lay a [peripheral cable](jsc:peripheral_cables) from its Peripheral Port to a computer, and switch the computer on. The Vintage station needs none.
3. Put a mask of the chip you want in its mask slot. You write it on a Mask Blank, once, and it is never used up ([](jsc:mask_writing)).
4. Bring the liquids and the gas of its era to its inlets, and wafers to its Item Inlet ([](jsc:silicon_machines)).
5. In 20 seconds an exposed wafer comes out, named after its chip, ready for the Plasma Etcher.

{{table}} shows what one wafer takes.

Table: What exposing a wafer takes

| Recipes of | Photoresist | Besides |
| --- | --- | --- |
| Vintage | 200 mB | nothing |
| Legacy | 300 mB | 30 mB of krypton |
| Transition | 400 mB | 400 mB of ultrapure water, 40 mB of argon |
| Standard | 600 mB | 600 mB of ultrapure water, 60 mB of argon |
| Advanced | 800 mB | 2 tin nuggets, melted into the light's plasma |
| Exa | 800 mB | 2 tin nuggets, melted into the light's plasma |

Photoresist and ultrapure water come from the Chemical Reactor, krypton and argon from the Air Separation Unit ([](jsc:chemistry_machines)).

## The computer it works through

From the Legacy on, a station works only linked to a computer of the era before the recipe's, or of a later one, switched on and running. The computer runs the exposure as its litho process and holds memory for it while it does, which you see among its processes ([](jsc:process_lists)). A computer two eras newer than the one asked for exposes in half the time.

```table
{"caption": "What the recipes of each era ask for", "heads": ["Recipes of", "Computer", "Memory", "Draw"], "rows": [[{"words": "Vintage"}, {"words": "none"}, {"words": "none"}, {"amount": 4000, "unit": "W"}], [{"words": "Legacy"}, {"words": "Vintage or later"}, {"amount": 2, "unit": "MB"}, {"amount": 9000, "unit": "W"}], [{"words": "Transition"}, {"words": "Legacy or later"}, {"amount": 32, "unit": "MB"}, {"amount": 16000, "unit": "W"}], [{"words": "Standard"}, {"words": "Transition or later"}, {"amount": 256, "unit": "MB"}, {"amount": 36000, "unit": "W"}], [{"words": "Advanced"}, {"words": "Standard or later"}, {"amount": 2048, "unit": "MB"}, {"amount": 80000, "unit": "W"}], [{"words": "Exa"}, {"words": "Advanced or later"}, {"amount": 16384, "unit": "MB"}, {"amount": 120000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/lithography_vintage
caption: The Vintage Lithography Station, built
height: 160
```

```recipes
type: jsc:vintage_lithography
making: jsc:exposed_wafer_memory_vintage
```

```multiblock
id: jsc:chain/lithography_legacy
caption: The Legacy Lithography Station, built
height: 160
```

```recipes
type: jsc:legacy_lithography
making: jsc:exposed_wafer_memory_legacy
```

```multiblock
id: jsc:chain/lithography_arf
caption: The ArF Lithography Station, built
height: 160
```

```recipes
type: jsc:transition_lithography
making: jsc:exposed_wafer_memory_transition
```

```recipes
type: jsc:standard_lithography
making: jsc:exposed_wafer_memory_standard
```

```multiblock
id: jsc:chain/lithography_advanced
caption: The Advanced Lithography Station, built
height: 160
```

```recipes
type: jsc:advanced_lithography
making: jsc:exposed_wafer_memory_advanced
```

```multiblock
id: jsc:chain/lithography_exa
caption: The Exa Lithography Station, built
height: 160
```

```recipes
type: jsc:exa_lithography
making: jsc:exposed_wafer_memory_exa
```

```table
{"caption": "Each station's size and its step", "heads": ["Station", "Size", "Step"], "rows": [[{"words": "Vintage Lithography Station"}, {"words": "3 × 3 × 2"}, {"amount": 20, "unit": "s"}], [{"words": "Legacy Lithography Station"}, {"words": "3 × 3 × 2"}, {"amount": 20, "unit": "s"}], [{"words": "ArF Lithography Station"}, {"words": "3 × 3 × 2"}, {"amount": 20, "unit": "s"}], [{"words": "Advanced Lithography Station"}, {"words": "3 × 3 × 2"}, {"amount": 20, "unit": "s"}], [{"words": "Exa Lithography Station"}, {"words": "3 × 3 × 2"}, {"amount": 20, "unit": "s"}]]}
```

## If something goes wrong

> [!PROBLEM] The station stands formed but exposes nothing.
> Its computer is off, of an older era than the recipe asks for, not linked to its Peripheral Port, or short of the memory the exposure holds. If the computer is right, look at what the station holds: the mask, the wafer, the photoresist and the rest of the table above.

> [!PROBLEM] The station exposes very slowly.
> It draws more than its line brings: an Exa's exposure draws 120,000 W, twelve times what one Insulated Copper Cable carries. Give it more lines, or another mod's stronger cable.

> [!SEE] jsc:building_chain_machines, jsc:chip_factory_machines
