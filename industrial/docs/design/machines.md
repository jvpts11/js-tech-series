# Machines

What every machine has, the upgrades, the rules of multiblocks, and the machines of each tier. The machines of the
energy grid are in [Energy](energy.md); the chemical and petroleum machines in [Chemistry](chemistry.md); pipes, tanks
and pumps in [Fluids and gases](fluids-and-gases.md); conveyors in [Conveyors](conveyors.md); the Clean Room in
[Clean Room](clean-room.md); accelerators and research in [Science](science.md); reactors in [Nuclear](nuclear.md).

The machines follow the real history of industry: each tier has the machines of its time, with their real names.
Their processes and names follow history; their look is the series' own, that of today's industry, in every tier.

## What exists today

- J's Core has a **processing machine** for any mod: input and output slots, tanks, upgrade slots, and the recipes every
  kind of machine shares. Pipes put into its inputs and its upgrade slots and take from anywhere. A mod says how its
  upgrades come together and what damage does.
- J's Core has **multiblocks**: a shape drawn in layers, a terminal that checks the blocks in the world make it, in
  any of the four horizontal directions, ports and entries at the places of the shape, and a slice that repeats. The
  shapes are data.
- J's Industrial's machines keep its contract: each says its tier, the class of its port and its power; it has the
  upgrade slots of its tier, whose gains add up and whose savings multiply; damaged, it runs at half speed and draws a
  quarter more, its upgrades idle; it gives off what it declares as it works, its radiation held in by a shielding in
  its upgrade slots (no machine gives off anything yet); and a wrench takes it away whole.
- J's Industrial's multiblocks keep their rules: a material of their time (brick, wood or iron before the T3, steel
  from it), what their size gives, and a terminal that is the whole screen and keeps what it holds. The Computational
  Research Centre is the first ([Science](science.md)).
- A machine of J's Industrial may have an **air port**: the Compressed Air Line fills it with air, and while it holds a
  tick's air the machine spends it and works 15% faster, a gain added beside its upgrades'. No machine has one yet:
  the presses and assemblers that will are still to be built, with the Compressed Air Plant.
- J's Industrial has the **Electric Furnace**, the **Macerator** and the **Compressor**, and the Coal Generator
  ([Energy](energy.md)), all of the T1 at low voltage.

## To build

### What every machine has

- **Resources.** A machine takes and gives **items**, **liquids**, **gases**, **plasmas**, **supercritical fluids**,
  **slurries**, **exotic matter** ([Materials](materials.md)) and **heat**, and energy through its port, which has a
  voltage class ([Energy](energy.md)).
- **Sides.** Each face of a machine takes, gives, does both or does nothing, for each resource. **Auto-output** pushes
  what it makes into the inventory or the pipe next to it. A one-block machine has its **power at the back**, its
  **items in on the left and out on the right**; its liquids and gases come in and go out where the machine says
  (water on top, for example). Entries have one look across the series and show their state steadily: their arrows do
  not blink. The T0 blocks worked by hand (the Bloomery, the bellows) have no entries.
- **Redstone.** A machine runs always, with a signal, without one, or ignores redstone. A comparator reads its progress
  or how full it is.
- **Its state is always in view.** The screen says whether it is working, waiting for input, has its output full, has no
  energy, is on undervoltage, has a blown fuse, is damaged or is turned off by redstone. In the world, a working machine
  shows it: its front lights up and it moves.
- **Its screen shows its work** as the real process, in named stages (the lathe: chucking, roughing, finishing,
  threading, parting off), with a power meter, three status lamps (run, wait, fault), an on/off switch and a sight
  glass for each fluid; the material runs from its port into the machine and the product out to its port.
- **No wear.** A machine doesn't wear out with use. It is only damaged by overvoltage, an explosion or sabotage, or by
  overheating ([Upgrades](#upgrades)).
- **Damage and repair.** A damaged machine looks cracked, runs at half speed, spends 25% more and takes no upgrades. It
  is repaired the way Factorio's repair packs work: the **Repair Kit** (T1, plates and wire) is held and used on the
  machine, and repairs it over a few seconds, spending itself as it goes. The **Maintenance Kit** (T3) carries more and
  is refilled with materials of the machine's tier.
- **The Wrench** takes a machine away whole: its contents, upgrades and settings go with it. A pickaxe breaks it and
  drops what it held.
- **One screen for all.** Every machine of the series has the same tabs, from J's Core's screen toolkit: **Main**,
  **Sides**, **Redstone**, **Upgrades** and **Protection** (the fuse and the battery slot, [Energy](energy.md)).
- With J's Computers installed, machines join its network through the Industrial Controller Computer
  ([Computers](computers.md)).

### Upgrades

Upgrades are real parts installed in the machine. They are never used up, except the catalyst.

- **Slots are few:** 2 on a T1 machine, 3 on T2 and T3, 4 from T4. Each upgrade takes one, so a machine is fast or
  thrifty, hardly both: whoever wants both builds more machines.
- **Speed costs energy per item.** Speed adds up and savings multiply: four motors make a machine 3 times as fast and
  spend a third more per item; four drives leave it at 41% of its energy. Packing a factory tight costs energy;
  spreading it out costs room and materials. Both are fair ways to play.

| Upgrade | Tier | Effect | Most per machine |
| --- | --- | --- | --- |
| Motor Upgrade (brushed, induction, brushless) | T1, T3, T4 | +50% speed, +75% energy | 4 |
| Variable Frequency Drive | T3 | −20% energy | 4 |
| Parallel Line | T3 | +1 recipe at once; energy grows in proportion | 4 |
| Advanced Parallel Line | T5 | +2 recipes at once | 4 |
| Gas Recovery Unit | T3 | −15% gases | 4 |
| Solvent Recovery Unit | T3 | −15% liquids | |
| Precision Tooling | T4 | +10% yield | 2 |
| Overdrive | T4 | +100% speed, double the energy, and it **heats** | 2 |
| Muffler | T1 | the machine is silent | |
| Thermal Insulation | T2 | −25% energy in recipes that heat (furnaces, kilns, chemical reactors) | |
| Cooling Fan | T2 | takes some heat away: a machine with one Overdrive needs no other cooling | |
| Expanded Buffers | T2 | double the input and output slots and tanks | |
| Byproduct Separator | T3 | +50% byproducts | |
| Lead Shielding | T3 | no radiation leaves the machine while it processes radioactive materials | |
| Catalyst Cartridge | T3 | chemical machines only: +50% speed; it wears out slowly, as real catalysts do (platinum, palladium, zeolites) | |

An empty "most per machine" means the slots are the only limit.

**Overdrive heats.** A machine in Overdrive needs its heat taken away through its heat port, or it overheats and is
**damaged**, as on overvoltage.

**Nothing works within a radius.** What serves many machines reaches each one through a pipe or a line, as in a real
factory:

- the **Central Cooling Plant** (T3, multiblock) takes heat from machines through **heat pipes**, spends water and vents
  **low-pressure steam** into the air, a plume you can see. It makes no electricity. Every kilogram of water it
  evaporates carries away 2.26 MJ of heat;
- the **Compressed Air Plant** (T2, multiblock, low voltage, 37 kW while it compresses) draws air through an open face
  (blocked, it stops and shows a fault), compresses it into an **air receiver** of 14,000 mB, cutting in at 6 bar and
  out at 7, 100 mB a second of free air, and sends it through its own **pressurised air line**, which carries air at 7
  bar and nothing else ([Fluids and gases](fluids-and-gases.md)). Machines with an air port spend air and work **15%
  faster** with it; **Air Stations** on the line fill the pneumatic tools.

### Multiblocks

- **One block or multiblock.** A machine is a multiblock when the real one is a structure you walk round and its shape
  is its identity: a tower, a pumpjack, a row of drums, a long kiln, a plant. A machine the size of an appliance is one
  block. A multiblock replaces the one-block machine: the same machine is never both. From the T2 on, process machines
  are multiblocks by default.
- **Materials of their time:** brick, wood and iron before the T3; steel from the T3 ([Metallurgy](metallurgy.md)).
- **Each multiblock is built of blocks of its own and its terminal**, as every multiblock of the series, so each
  machine looks like itself: its own silhouette, colour and a signature moving part or effect, known from afar. It is
  built of a few blocks of its own and of the series' shared structural blocks (casings, frames, platforms, ladders,
  headers); a structural block looks the same on every face, a working part has its own model and animation, and the
  built shape is one connected piece on the world grid.
- **Big blocks.** Some are a big block of J's Core instead, placed whole with one model and no shape to build: the Salt
  Evaporation Pond, the grid's Control Panel, the Pneumatic Station.
- **Its entries are blocks** the player places on the places the multiblock declares for them, as the valves and
  hatches of a real plant, on the faces where the real machine has its connections: the connection goes where the
  pipe arrives. There is one for each resource, the energy entry (with its class), the compressed air entry, and an
  **optional redstone entry** that reads and gives signals; each multiblock says how many of each it takes. An entry
  sits on a whole block of the model, at the place where the real connection is, never floating on a face.
- **Once formed, a multiblock becomes one detailed, animated model**: the turbine spins, the Steam Engine's flywheel
  turns, the tower lets out steam. The entries stay visible where they were placed. Breaking one block undoes the
  structure; the terminal keeps what it held.
- **Help to build:** the manual shows the structure layer by layer, in 3D, and the **Structure Projector** shows the
  missing blocks in the world as ghosts, with a count of what is missing.
- **Size can vary**, by machine: a longer Coke Oven is a battery of more ovens, a bigger Blast Furnace takes more at
  once, a longer potline has more cells; storage grows its capacity with its size. Each multiblock says what its size
  gives.
- **The terminal is the multiblock's screen**, with the same tabs as every machine, upgrades and protection included.

### By hand, before electricity (T0)

The **Forge Hammer**, the **Draw Plate**, the **Mortar** and the clay **Bloomery** ([Metallurgy](metallurgy.md)). The
hand tools stand in the crafting grid and wear a use each time. The Bloomery is two blocks tall, its **bellows** a
block of their own beside it, worked by hand: 3 raw iron and 3 charcoal dust make 2 blooms in 30 seconds, and the
player beats each bloom into wrought iron with the Forge Hammer. These blocks take no entries; they are loaded through
their screen.

### T1: the electric industry is born (1880 to 1920)

All on low voltage.

| Machine | What it does | Power |
| --- | --- | --- |
| Electric Furnace | smelts: the first level of ore processing; refines the game's iron into **wrought iron**, with no oxygen; vulcanises rubber; at the T2 it reduces roasted ores, oxides and carbonates with coke dust (the third level) | 3 kW |
| Macerator | a mineral into 2 dusts and a little of its byproducts, 5 s an ore: the second level; at its **crushing** setting a raw ore into 2 crushed ore, for the third level; a log into 4 wood chips | 5 kW |
| Compressor | ingot into plate | 4 kW |
| Wire Drawer | ingot into 2 wires | 3 kW |
| Lathe | an ingot into 2 rods, rod into bolts | 3 kW |
| Coil Winder | wire into coils and springs: the relays, the transformers' and motors' windings | 2 kW |
| Assembler | parts of several ingredients; mechanical and electromechanical circuits in quantity, two from the parts of one by hand ([Tiers and circuits](tiers-and-circuits.md)) | 2 kW |
| Basic Electrolyser | water into hydrogen and oxygen | 5 kW |
| Mixer | dusts and liquids: bronze, solder, simple alloys | 2 kW |
| Extractor | rubber from resin, liquids from items: vegetable oil from seeds | 1.5 kW |
| Water Pump | endless water from a source next to it, 1,000 mB a second | 1 kW |
| Sawmill | a log into 8 planks and 2 sawdust, of every wood (4 planks by hand) | 4 kW |
| Paper Machine | sawdust or pulp into paper (3 sawdust into 2 paper, 2 pulp into 3); the oiled paper of the Paper-Insulated Lead Cable (the Fourdrinier machine, 1807) | 3 kW |
| Electroplating Tank | coats parts with tin, zinc, nickel, copper, silver or gold: tinplate, galvanised iron, gold contacts | 2 kW |
| Tar Still | coal tar into creosote, pitch and naphthalene; the pitch comes back as the binder of graphite electrodes | 2 kW |
| Wood Treatment Tank | wood and creosote into treated wood: the Wooden Pole, railway sleepers | 1 kW |
| Cable Machine | wire and insulation into cable, with more yield than by hand; strands the Copper Overhead Line (8 copper wires into a coil); it gains steps in the T2 (PVC, the lead sheath, the stranded aluminium line) and T3 (XLPE extrusion, armour) | 4 kW |
| Ice Machine | water into ice, 1,000 mB into an ice in 10 s: the cold side of the Thermoelectric Generator anywhere (Linde's refrigeration, 1876) | 3 kW |
| Coke Oven (brick multiblock, variable size) | coal into coke, coal tar, coke oven gas and ammonia liquor; logs into charcoal and wood tar; one oven a block of its length, 2 to 16 ovens, 4 blocks deep, a coal bunker at one end, the coke bin and the tar box at the other: a battery of ovens, as real ones | burns fuel |
| Kiln (multiblock, 5 x 4 x 6: a shuttle kiln, an iron casing lined with firebrick, a car carrying the ware in and out) | fires porcelain (the insulators and fuse carriers of [Energy](energy.md)), firebricks, silica bricks, carbon anodes and ceramics | gas burners, and 6 kW of low voltage for its door and controls |

Rubber is **vulcanised** in the Electric Furnace (rubber and sulfur, heated, as Goodyear did in 1839): it is the rubber
of the Insulated Copper Cable.

### T2: chemistry and petroleum (1920 to 1950)

Metal forming ([Metallurgy](metallurgy.md)), the vacuum tube line ([Tiers and circuits](tiers-and-circuits.md)) and
the greenhouse, all on low voltage:

| Machine | What it does | Power |
| --- | --- | --- |
| Hydraulic Press | plates from ingots with no die, faster than the Compressor (1 into 1); with a die, bolts (a rod into 4) and gears (a plate into one); the crankshaft forged in its die | 8 kW |
| Rolling Mill | a plate into 2 sheets, a sheet into 4 foils, a scrap one time in eight | 10 kW |
| Extruder | an ingot into 2 rods; profiles with the profile die | 12 kW |
| Etching Tank | a printed board etched in ferric chloride, 100 mB a board, the spent bath out of its back | 3 kW |
| Vacuum Pump | takes the air out of a tube; the Dewar flask's vacuum | 2 kW |
| Wave Soldering Machine | solders a whole board at once | 6 kW |
| Industrial Greenhouse | a sapling kept in its slot and 1,000 mB of water into 6 logs a minute: every wood of the game and the rubber tree ([The world](world.md)) | 4 kW |

**Dies** decide what the Press and the Extruder shape: a die serves both and wears after 1,000 parts. At the T2 they
are of hard metal (tungsten carbide), ground to the part each copies in an iron case ([Metallurgy](metallurgy.md)).
**Moulds** decide the Injection Molder's part, one mould a part, worn after 1,000.

**The third level of ore processing opens**, the real process of each family ([Metallurgy](metallurgy.md)):

| Machine | What it does | Class and power |
| --- | --- | --- |
| Vibrating Screen | sorts crushed ore by size, before flotation | low, 3 kW |
| Flotation Cell | separates sulfides from the waste rock with froth | low, 15 kW |
| Roasting Furnace (multiblock) | roasts sulfides and arsenides into calcines; their gas, by the sulfur each holds, goes up its chimney | low, 20 kW |
| Electrostatic Precipitator | sits on the chimneys of the Roasting Furnace and of boilers and catches their dust, as from real flue dust (Cottrell, 1907): the copper roaster's selenium and tellurium, the lead roaster's thallium and cadmium, the zinc roaster's zinc residue, the boiler's germanium and fly ash, and arsenic; the sulfur dioxide goes on to sulfuric acid | low, 5 kW |
| Calciner (multiblock) | carbonates into oxides and carbon dioxide; slaked lime back into quicklime | low, 20 kW |
| Leaching Tank and Electrowinning Cell | dissolve copper, zinc or nickel in acid (500 mB a calcine, the residue out of the bottom) and lay it pure on cathodes (250 mB a cathode, 225 mB of acid back), as at Chuquicamata, 1915 | low, 5 kW the tank, 25 kW the cell |
| Bayer Digester (multiblock) | bauxite and caustic soda into alumina (1888), its red mud an item | low, 20 kW |
| Hall-Héroult Potline (multiblock, four pots side by side) | alumina in molten cryolite into aluminium (1886), the carbon anodes and the cryolite fed by its entries, the aluminium out as ingots: the aluminium of the T2 lines | medium, 1 MW a cell |
| Submerged Arc Furnace (multiblock) | quartz, charcoal and wood chips into metallurgical silicon, with microsilica; chromite and coke into ferrochrome | medium, 2 MW |

**Powders, heat and parts:**

| Machine | What it does | Class and power |
| --- | --- | --- |
| Sintering Furnace | pressed powders into sintered parts under hydrogen (100 mB a batch): the **tungsten filament** of vacuum tubes (Coolidge, 1910) and **hard metal**, tungsten carbide cemented with cobalt (1926) | low, 30 kW |
| Induction Furnace | melts metals and alloys fast and clean: Kovar, nichrome (of nickel and ferrochrome), chromel, alumel, Alnico, phosphor bronze, platinum; carburises tungsten for hard metal; casts iron with coke into cast iron | medium, 200 kW |
| Magnetizer | permanent magnets: Alnico (1931); ferrite (1952) from the T3 | low, 10 kW |
| Injection Molder | plastic or glass and a mould into parts: cases, insulators, plugs; the glass insulator | low, 15 kW |
| Glass Furnace (multiblock, 3 wide, 3 high, 4 to 8 long) | sand, soda ash and lime into molten glass | fuel gas, or medium, 100 kW; both, faster |
| Bulb Machine | molten glass into bulbs, the bulbs of vacuum tubes (Corning's Ribbon Machine, 1926, blew thousands an hour) | low, 8 kW |
| Centrifuge | separates liquids and slurries by density | low, 10 kW |

### T3: steel and the big multiblocks (1950 to 1970)

**Steel and heavy metal** ([Metallurgy](metallurgy.md)):

| Machine | What it does | Class and power |
| --- | --- | --- |
| Blast Furnace (variable size) | pig iron; a bigger one takes more at once | medium, 2 MW (its blowers) |
| Oxygen Converter | pig iron and oxygen into steel | medium, 1 MW |
| Electric Arc Furnace | scrap and special alloys | **high, 50 MW**, straight on the line |
| Continuous Caster | molten steel into slabs and billets, without ingots | medium, 2 MW |
| Hot Strip Mill | steel sheet at scale | medium, 10 MW |
| Heavy Forging Press | plates in batches and big forged parts (the presses of 50,000 tonnes of 1955) | medium, 5 MW |
| Industrial Wire Drawer | special wires, the superconducting ones | medium, 500 kW |
| Vacuum Furnace | reactive metals: titanium, zirconium | medium, 1 MW |
| Kroll Reactor | titanium, reduced with magnesium (1948) | medium, 500 kW |
| Hall-Héroult Potline (variable size: more cells in a row) | aluminium at scale | **high, up to 300 MW** |
| Ball Mill (variable size: a longer drum grinds more ore at once) | grinding at scale | medium, 1 MW |

**Precision and materials:**

| Machine | What it does | Class and power |
| --- | --- | --- |
| Precision Assembler | T3 circuits, boards, fine parts ([Tiers and circuits](tiers-and-circuits.md)) | low, 50 kW |
| Czochralski Furnace | single crystals of silicon and germanium | low, 100 kW |
| Zone Refiner | purifies germanium, silicon and metals to semiconductor grade (Pfann, 1952) | low, 30 kW |
| NC Milling Machine | precision parts (turbine blades, fine gears), programmed on **punched tape** (MIT, 1952) | low, 40 kW |
| Autoclave | pressure and heat: synthetic quartz crystals (the oscillators of electronics), fibre composites | medium, 500 kW |
| HPHT Diamond Press | synthetic diamond for drill bits, saws and cutting tools (General Electric, 1954) | medium, 1 MW |
| Float Glass Line (variable size) | flat glass: solar panels, windows, screens (Pilkington, 1959) | medium, 5 MW |

**Mining:** the **Mining Excavator**, the electric shovels of open-pit mines, digs a marked area (up to 64 by 64) layer
by layer, spends energy for each block and uses nothing else. Medium, 2 MW.

**Cooling:** the **Cooling Tower** (variable size) and the Central Cooling Plant.

### T4: microelectronics and nuclear (1970 to 1990)

| Machine | What it does | Class and power |
| --- | --- | --- |
| Laser Cutter | cuts plates and sheets into precise parts; spends carbon dioxide slowly (the CO₂ laser, 1964) | low, 100 kW |
| CNC Machining Center | five axes, complex parts | low, 60 kW |
| Electron Beam Furnace | melts refractory metals (niobium, tantalum, molybdenum) to ultra-pure: the niobium of NbTi | medium, 2 MW |
| Carbon Fibre Line (variable size) | precursor fibre into carbon fibre through a row of furnaces: the blades of the Wind Turbine, light structures | medium, 3 MW |
| Fibre Drawing Tower | draws optical fibre and glass fibre from a preform (Corning's low-loss fibre, 1970) | medium, 500 kW |
| Waterjet Cutter | cuts any material with water and **garnet** abrasive | low, 100 kW |
| 3D Printer | stereolithography: resin into plastic parts, moulds and dies for the Extruder and the Hydraulic Press (Chuck Hull, 1984) | low, 5 kW |
| In-Situ Leach Field | takes uranium or copper out of permeable sandstone deposits **without digging**: it pumps a solution in and back out | medium, 1 MW |

### T5: nanotechnology (1990 to 2030)

| Machine | What it does | Class and power |
| --- | --- | --- |
| Metal 3D Printer | metal powder into complex parts: turbine blades with cooling channels, rocket engine parts (selective laser melting) | low, 50 kW |
| Fibre Laser Cutter | faster than the Laser Cutter, and spends no gas (ytterbium fibre lasers) | low, 50 kW |
| CVD Diamond Reactor | laboratory diamond: heat spreaders for chips, windows, gems | medium, 500 kW |
| Nanomaterials Furnace | graphene and carbon nanotubes by vapour deposition | medium, 1 MW |
| REBCO Tape Line (variable size) | the superconducting tape of the REBCO cable and of the Tokamak's magnets, as today's compact tokamaks use | medium, 2 MW |
| Battery Cell Line (variable size) | lithium and solid-state cells in quantity, as the gigafactories | medium, 10 MW |

### T6 to T9

The machines of transcendence are decided with [Exotic materials](exotic-materials.md): the microgravity and antimatter
chambers, the dimensional portal, the reality anchor, the dark energy collector, the refiners of the exotic elements,
the reality projector, the Creation Forge, and the **Orion Miner**, which mines by teleportation.

### Machines of other mods

Decorative machines belong to **J's Civil Works**, which makes the blocks they serve: the stone cutter, the panel press,
the joinery, the decorative ceramics kiln and glass furnace, the upholstery bench, the lighting line, the appliance
line, the customization centre, the blueprint burner and the construction printer. The loom goes with the textiles, to
J's Civil Works or J's Agriculture. The gravitational interferometer and the megastructure assembler are **J's
Space**'s; the construction aerobots, **J's Robotics**'.
