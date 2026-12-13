# Manuals

The player learns J's Industrial in **Plant Drawings**, its manual, a binder of plant drawings. J's Core draws the book,
numbers it, builds the index and the search, and opens it at an item's page; J's Industrial writes the pages of its
chapter, which also shows in the series' Technical Reference.

## What exists today

Plant Drawings exists, with its chapter in the Technical Reference. All the sections of the table below are declared,
each numbering its drawings by the letters of its trade, as a real set does (JI-GS-001); a section shows once it has
its first drawing, and the drawing list heads each section's drawings with its title. Those with drawings today:

| Section | Letters | Entries |
| --- | --- | --- |
| Reading the drawings | GN | How to read these drawings; Reading single-line diagrams; Reading P&IDs; Reading geological sections |
| Getting Started | GS | Coal Generator, Hand tools, Macerator, Electric Furnace |
| Metallurgy | MT | Materials: dust, ingots, plates |
| Power | EL | Power: making it and moving it |
| Machines | MC | Compressor |
| Fluids and Gases | PI | Tank |

The others are lettered GE (The World), CH (Chemistry), CV (Conveyors), CR (Clean Room), SC (Science), NU (Nuclear), TR
(Transcendence), AL (The Aleph) and TA (Tools and Armour).

- **Machines show as their model**, the block in a scene the reader turns and brings closer, with its balloons on it.
- **The drawings of the trades** are J's Industrial's own, drawn in the sheet's colours: single-line diagrams in the
  symbols of IEC 60617, P&IDs in those of ISA 5.1, and geological sections in the hatching of each kind of rock.
  Reading the drawings has a sheet for each, with its symbols and a small example. A switch over the example shows a
  single-line diagram or a P&ID as the scene of its blocks, and a geological section in the rocks' own colours, each
  layer in its block's texture; a part of a P&ID the mod does not have yet stands in its scene as a plain block.

## To build

### The sections

The sections follow the pages of this design, each in the style of drawing its real field uses:

| Section | What it holds | Its drawings |
| --- | --- | --- |
| Getting Started | the hand tools, the first generators, the furnace and the macerator | |
| The World | ores, veins, prospecting, reservoirs | **geological cross-sections** |
| Metallurgy | forms, alloys, the steel chain | |
| Power | voltage classes, cables and lines, generators, storage | **single-line diagrams**, the real drawings of electric grids |
| Machines | every machine and multiblock | the **model** of the block or of the multiblock, multiblocks **layer by layer in 3D** |
| Fluids and Gases | pipes, tanks, valves, the air, cryogenics | **P&IDs**, the piping and instrumentation diagrams of chemical plants |
| Chemistry | reactions, with their equations, and the plants | P&IDs |
| Conveyors | belts, pneumatic tubes | |
| Clean Room | the room, the process, lots | |
| Science | discoveries (the whole tree, visible), instruments, accelerators | |
| Nuclear | the fuel cycle, reactors, protection | |
| Transcendence | exotic matter, antimatter, portals | |
| The Aleph | its laws, biomes and beings, as a **field notebook** that fills in as the Aleph is explored; what hasn't been seen shows as "not observed" | |
| Tools and Armour | | |

**A drawing's two sheets.** Sheet 1 is the drawing, with a switch between the scene and the sheet's colours and its
parts numbered by balloons; sheet 2 is the words, in two columns: what it is, what it is for, how to get it, how to
use it and what can go wrong. A one-block machine shows as its model with its balloons, a multiblock layer by layer.
The drawing list has a **tier column**, and its sections run in tier order; the title block's sheet cell is wide
enough for the long numbers.

- **More manuals, as J's Computers has.** Plant Drawings stays the binder of everything drawn: machines, multiblocks,
  grids, P&IDs, conveyors and the drawing list. Beside it, each trade has its own book, dressed as its field's real
  literature and linking to the drawings. For the T0 to T2:
  - **The Prospector's Field Book**, green cloth with a hammer and a lens on the cover and an elastic band: ores and
    minerals a page each, veins, prospecting, reservoirs;
  - **The Chemist's Handbook**, a thick red handbook with a thumb index: every reaction with its equation, and the
    tables of properties;
  - **The Electrician's Handbook**, a navy pocket book with tabs by voltage class: the classes, the cable tables,
    protection, transformers, generators, sizing a grid;
  - **Metals and Alloys**, grey cloth with a micrograph on the cover: each metal and alloy, its composition by weight,
    how it is made, its forms and its finish;
  - **Safety Data Sheets**, a red ring binder (below).

  Later books come with their tiers: the Laboratory Notebook of the discoveries (T3), the Reactor Operator's Manual
  and the Clean Room's process book. The Aleph will likely be one too, a field notebook drawn as a ruled notebook
  written in pencil, what has not been seen marked NOT OBSERVED.
- **Safety data sheets.** The **Safety Data Sheets** manual has a sheet for each hazardous material, in the style of
  real safety data sheets: identification, the hazards and the signal word, first aid, fire, the gear that protects
  from it ([Tools and armour](tools-and-armour.md)) and the instrument that detects it (chlorine: the ABEK filter, the
  Gas Detector at 0.5 and 1.5 ppm, IDLH 10 ppm), with the **GHS pictograms**, drawn as red diamonds. The pictograms come from the
  material's hazard classes ([Materials](materials.md)), so the tooltip shows them too, which it does today:
  - **the nine of the GHS**: explosive, flammable, oxidising, gas under pressure, corrosive, toxic (the skull), harmful
    (the exclamation mark, for irritants and the fourth category of toxicity), health hazard and hazardous to the
    environment; the exclamation mark gives way to the skull, as the GHS says;
  - **gas under pressure is the container's**, not the material's: it shows for a gas held above the open air's
    pressure, a cylinder of hydrogen, never for hydrogen in a room;
  - **the hazards outside the GHS** a real sheet marks on their own: an asphyxiant gas, and radioactivity with its
    trefoil.
- **The manual shows everything**, including what hasn't been researched, marked with the discovery it needs
  ([Science](science.md)). The only exception is the Aleph, which reveals itself as it is explored.

### Where things are found

J's Industrial's creative tabs go by tier. The tab "J's Industrial" keeps what has no tier (the manuals' shelf,
research data, controllers); then one tab a tier, "J's Industrial - T0 Mechanical", "J's Industrial - T1
Electromechanical", "J's Industrial - T2 Vacuum Tube" and on to "J's Industrial - T9 Omniversal" as content arrives,
each with its tier's circuit as its icon. Inside, the sections run machines, multiblock blocks, power, fluids and
logistics, tools and armour (with modules and upgrades), and parts and circuits. Each thing sits in the tier it is
first made at. The materials' generated families stay on J's Core's J's Tech tab.
