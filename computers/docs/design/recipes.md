# Recipes

What every block and item of J's Computers is made of, and where. The chain itself, the materials, the machines,
their numbers and how a chip is made, is in [Survival](survival.md). Every number is a first estimate, and every
recipe is data that JEI, EMI and the manuals show and that a modpack can change through KubeJS.

## The recipes

All of it exists: the data generation writes every recipe below from these tables, and the items that came after it
(the Tape Library, the Large Scale Printer, the scanners, the touch monitors, the Mining Computer and the 3D printers)
brought their recipes with them.

### How the recipes are written

- **Three kinds of station.** The vanilla Crafting Table makes what is mechanical: the machines' casings, entries
  and working blocks with no electronics in them, and the few blocks and items that need none. The Electronics
  Workbench of an era makes by hand what is electronic, and that era's Electronics Assembly Line makes the same
  recipes by itself, so the network's crafting patterns run every recipe but the bench's own. The chain's machines
  make the materials and the components.
- **One recipe, one result.** In one station a recipe gives one thing only: no two Crafting Table recipes take the
  same grid (a grid and its mirror count as one, as the game matches both, and no grid a vanilla recipe takes), no
  two bench recipes the same ingredients in the same counts, and no two recipes of a machine the same inputs in the
  same amounts. The same recipe may give something else in another station, and two recipes may give the same
  thing. A bench makes the recipes of its era and of every era before it, so bench recipes never repeat across the
  eras either.
- **What the chain is made of.** What is mined, grown and processed: no dye, no mob's drop, and no vanilla gadget
  standing in for a component (a hopper is not a pump, a comparator not a chip). Vanilla's mined and grown things are
  fine: iron, copper, gold, redstone, lapis lazuli, diamond, sand, coal, logs, glass, paper.
- **The chain can be switched off.** `survival.own_chain` off takes away the recipes of the chain's machines, from
  the ore to the chip, and its veins; the benches and their recipes stay ([Survival](survival.md)).
- **A bench takes its time.** A bench recipe takes 200 ticks unless its row says otherwise (an estimate).
- **Bigger takes more.** In a family, each bigger or faster member takes at least one more of something it counts
  (a chip, a contact, a battery), so no two members share a recipe and the order reads as the real one.
- **How a grid is written.** Its rows, top to bottom, separated by slashes, each cell by its code below and a dot
  for an empty one; a grid smaller than three by three fits anywhere in the table. A bench recipe is its list of
  ingredients, which its nine trays take in any order.

| Code | Item | Code | Item | Code | Item |
| --- | --- | --- | --- | --- | --- |
| `Fe` | iron ingot | `FeB` | block of iron | `n` | iron nugget |
| `Cu` | copper ingot | `Sn` | tin ingot | `Pb` | lead ingot |
| `Ni` | nickel ingot | `Mn` | manganese ingot | `Zn` | zinc ingot |
| `Au` | gold nugget | `D` | diamond | `R` | redstone |
| `w` | copper wire | `SP` | steel plate | `SR` | steel rod |
| `SS` | stainless steel plate | `AP` | aluminium plate | `AS` | aluminium sheet |
| `Mo` | molybdenum plate | `M` | electric motor | `Co` | copper coil |
| `T` | transformer | `Al` | alumina | `K` | coke |
| `PVC` | PVC sheet | `GF` | glass fibre | `G` | glass |
| `GP` | glass pane | `Gr` | polished granite | `B` | brick |
| `Oak` | oak planks | `CT` | crafting table | `L` | glass lens |
| `CaF` | calcium fluoride lens | `Hg` | bucket of mercury | `Si` | silicon wafer |
| `MC` | Machine Casing | `RC` | Refractory Casing | `LC` | Lined Casing |
| `VC` | Vacuum Casing | `CC` | Clean Room Casing | `LI` | Liquid Inlet |
| `LO` | Liquid Outlet | `St` | steel sheet | `P` | paper |
| `FD` | floppy disk | `So` | solder | `Pl` | planks of any wood |

### The benches

The Vintage Electronics Workbench at the Crafting Table, its oak top, its steel drawers, its lens and its
soldering iron: `Oak Oak Oak / Fe CT GP / Fe Cu Fe`.

Each next bench at the bench of the era before, with its era's etched board and controller chip and what its
model shows: the soldering station (the transformer), the mat (PVC), the hot air gun (the motor), the
multimeter (the liquid crystal screen), the microscope (the lenses), the ring of LEDs and the tablet:

| Bench | Made at | Of |
| --- | --- | --- |
| Legacy | the Vintage bench | 1 Vintage Electronics Workbench, 4 steel plates, 1 Legacy etched board, 1 Legacy controller chip, 1 transformer and 1 PVC sheet |
| Transition | the Legacy bench | 1 Legacy Electronics Workbench, 4 steel plates, 1 Transition etched board, 1 Transition controller chip, 1 electric motor, 1 liquid crystal screen and 1 PVC sheet |
| Standard | the Transition bench | 1 Transition Electronics Workbench, 4 aluminium plates, 1 Standard etched board, 1 Standard controller chip, 2 calcium fluoride lenses and 1 PVC sheet |
| Advanced | the Standard bench | 1 Standard Electronics Workbench, 4 aluminium plates, 1 Advanced etched board, 1 Advanced controller chip, 8 LEDs and 1 self-lit panel |

### The blocks of the machines

Every machine is its casing, its entries, its terminal and its working blocks ([Survival](survival.md)). The
casing and the entries are the same for every machine, so a machine is told by its working blocks; formed, it
shows its own sculpted model in its own colour.

**The casings, by duty.** Five, each for the work it stands, at the Crafting Table, 4 a recipe:

| Casing | Recipe | For | Machines |
| --- | --- | --- | --- |
| Machine Casing | `Zn Fe Zn / Fe . Fe / Zn Fe Zn` | galvanised steel: mechanical work | Crusher, Grinder, Rolling Mill, Wire Drawer, Coil Winder, Wafer Saw, Laminator, Optical Polisher, Packaging Line, Electronics Assembly Line, Prebuilder, Preinstaller |
| Refractory Casing | `B Fe B / Fe B Fe / B Fe B` | refractory brick: heat | Coke Oven, Induction Furnace, Ceramic Kiln, Crystal Puller, Siemens Reactor |
| Lined Casing | `Fe G Fe / G . G / Fe G Fe` | glass-lined steel: corrosion | Chemical Reactor, Board Etcher; the Electrolytic Cell's Cell Stacks |
| Vacuum Casing | `Cu SS Cu / SS . SS / Cu SS Cu` | stainless steel with sealed flanges: vacuum and gases | Plasma Etcher, Ion Implanter, Deposition Chamber, Display Line, Air Separation Unit |
| Clean Room Casing | `AP GF AP / GF . GF / AP GF AP` | a clean room panel with its filter: lithography | Lithography Station, every era |

The Vacuum Casing is of stainless steel, the Clean Room Casing of aluminium and glass fibre; the casings of
the first step are only iron, zinc, brick and glass, which exist before any machine.

**The entries and the energy**, the same for every machine, at the Crafting Table. The shape tells the way: a
mouth up takes in, a mouth down gives out. Iron for items, copper for liquids, and a gas entry is a liquid one
with its valve.

| Block | Recipe | Gives | Of |
| --- | --- | --- | --- |
| Item Inlet | `Fe . Fe / Fe . Fe / . Fe .` | 2 | iron, its mouth up |
| Item Outlet | `. Fe . / Fe . Fe / Fe . Fe` | 2 | iron, its mouth down |
| Liquid Inlet | `Cu . Cu / Cu . Cu / . Cu .` | 2 | copper, its mouth up |
| Liquid Outlet | `. Cu . / Cu . Cu / Cu . Cu` | 2 | copper, its mouth down |
| Gas Inlet | `Fe / LI` | 1 | the liquid one and its iron valve |
| Gas Outlet | `Fe / LO` | 1 | the liquid one and its iron valve |
| Power Entry | `. Cu . / Cu Fe Cu / . Cu .` | 1 | four copper ingots round an iron one |

**The terminal and the peripheral port** are electronic, so they are bench recipes: made by hand at the
Vintage bench until the Vintage Electronics Assembly Line exists, which then makes them by itself (the machines
of the first two steps, and the line itself, need a terminal before it). The Machine Terminal is a part, in the
neutral steel; each machine has a terminal of its own, made at a crafting table of the Machine
Terminal and the first working block of that machine no other machine is built of (the Plasma Etcher Terminal of the
Machine Terminal and an Etch Chamber), placed at its machine's terminal place, and given back as itself when broken:

| Block | Recipe |
| --- | --- |
| Machine Terminal (a part) | 2 iron ingots, 2 copper ingots, 2 redstone and 1 glass |
| A machine's terminal | the Machine Terminal and one working block of that machine, at a crafting table |
| Peripheral Port (the Lithography Station and the Injection Moulder use it, from the Legacy) | 2 iron ingots, 4 copper wires, 1 Vintage etched board and 1 Vintage controller chip: wire, not a peripheral cable, whose jacket is moulded in a mould cut through this port |

**The Vintage machines come in three steps**, each made only of what the steps before it make:

| Step | Machines | Made of |
| --- | --- | --- |
| 1. From vanilla things | Coke Oven, Crusher, Grinder, Induction Furnace, Rolling Mill, Wire Drawer, Electrolytic Cell, Chemical Reactor | iron, copper, tin, lead, nickel, manganese, zinc, brick, glass, diamond, redstone; the motor made by hand (below) |
| 2. From the first metals | Coil Winder, Ceramic Kiln, Laminator, Board Etcher, Siemens Reactor, Crystal Puller, Wafer Saw | steel plates and rods, copper wire, PVC, alumina, coke: what step 1 makes |
| 3. The chip factory | Optical Polisher, Air Separation Unit, Display Line, Lithography Station, Plasma Etcher, Ion Implanter, Deposition Chamber, Packaging Line, Electronics Assembly Line, Prebuilder, Preinstaller | motors, transformers, coils, etched boards, screens: what step 2 makes |

The Lithography Stations and the Electronics Assembly Lines of the later eras are made at their own era's
bench, with the parts of the era before.

#### Each machine's working blocks

What makes each machine what it is, made of what the real one has. The casing named in a grid is the
machine's own (above). A bench recipe is made at that era's bench by hand and by its Electronics Assembly
Line.

**Crusher** (step 1, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Crusher Roll | Crafting Table | `Mn Fe Mn / Fe MC Fe / Mn Fe Mn` | rolls of manganese steel |
| Crusher Drive | Crafting Table | `. MC . / FeB M FeB` | the motor with a flywheel each side |

**Grinder** (step 1, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Grinder Drum | Crafting Table | `Fe n Fe / n MC n / Fe n Fe` | the drum and its balls |
| Grinder Drive | Crafting Table | `. MC . / . M . / Fe Fe Fe` | the motor and the ring gear |

**Induction Furnace** (step 1, Refractory Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Induction Coil | Crafting Table | `Cu Cu Cu / Cu RC Cu / Cu Cu Cu` | the casing ringed with copper |
| Capacitor Bank | Vintage bench | 1 Machine Casing, 4 copper ingots and 4 tin ingots | copper plates and tin foil, the first capacitors |

**Electrolytic Cell** (step 1, no casing of its own: its Cell Stacks are of Lined Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Cell Stack | Crafting Table | `Cu Pb Cu / Pb LC Pb / Cu Pb Cu` | copper cathodes, lead anodes |

**Rolling Mill** (step 1, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Mill Housing | Crafting Table | `Fe Fe Fe / Fe MC Fe / . M .` | the stand and its motor |
| Work Roll | Crafting Table | `Ni Fe Ni / Fe MC Fe / Ni Fe Ni` | chilled iron with nickel |
| Roller Table | Crafting Table | `Fe Fe Fe / . MC . / Fe Fe Fe` | rollers above and below |

**Wire Drawer** (step 1, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Capstan and Die | Crafting Table | `D / MC / M` | the diamond die |

**Coke Oven** (step 1, Refractory Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Oven Chamber | Crafting Table | `B B B / B RC B / B B B` | lined with brick |
| Oven Door | Crafting Table | `. Fe . / Fe RC Fe / . Fe .` | the iron door |
| Standpipe | Crafting Table | `Fe / Fe / RC` | the pipe that rises |

**Chemical Reactor** (step 1, Lined Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Reactor Vessel | Crafting Table | `Fe G Fe / G LC G / Fe G Fe` | steel and glass |
| Agitator | Crafting Table | `M / LC / Fe` | the motor above, the shaft going down |

**Coil Winder** (step 2, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Winding Head | Crafting Table | `M MC SR` | the motor and its spindle |
| Supply Spool | Crafting Table | `w SR w / w MC w / . SR .` | the spool of wire |

**Ceramic Kiln** (step 2, Refractory Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Kiln Chamber | Crafting Table | `Al w Al / w RC w / Al w Al` | alumina and the heating wires |
| Kiln Car | Crafting Table | `. RC . / Fe Fe Fe / Fe . Fe` | the car and its wheels |

**Laminator** (step 2, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Hot Platen | Crafting Table | `SP SP SP / w MC w / . SP .` | the plates and the heating wires |
| Press Crown | Crafting Table | `SP M SP / SP MC SP` | the cylinder and the pump |

**Board Etcher** (step 2, Lined Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Spray Tunnel | Crafting Table | `PVC PVC PVC / . LC . / . M .` | the PVC tunnel and the pump |
| Etchant Sump | Crafting Table | `. LC . / PVC . PVC / PVC PVC PVC` | the PVC basin |

**Siemens Reactor** (step 2, Refractory Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Reactor Bell | Crafting Table | `SP G SP / SP RC SP` | the bell and its window |
| Base Plate | Crafting Table | `w T w / w RC w` | the power of the rods |

**Crystal Puller** (step 2, Refractory Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Hot Zone | Crafting Table | `K G K / K RC K` | the graphite heater and the window |
| Pull Chamber | Crafting Table | `M / SR / RC` | the motor and the rod that pulls |

**Wafer Saw** (step 2, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Wire Spool | Crafting Table | `SR M SR / . MC .` | the motor between two spools |
| Wire Web | Crafting Table | `SR D SR / . MC .` | the diamond wire |

**Optical Polisher** (step 3, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Polishing Lap | Crafting Table | `Al . Al / . MC . / . M .` | the alumina that polishes |
| Draw Tower | Crafting Table | `Co / MC / M` | the furnace and the motor |

**Air Separation Unit** (step 3, Vacuum Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Compressor | Crafting Table | `SP M SP / SP VC SP / . M .` | two motors |
| Adsorber | Crafting Table | `SP Al SP / . VC . / . Al .` | the alumina sieve |
| Distillation Column | Crafting Table | `. AP . / AP VC AP / . AP .` | of aluminium |
| Vaporizer | Crafting Table | `AS . AS / AS VC AS` | the aluminium fins |

**Display Line** (step 3, Vacuum Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Fill Chamber | Crafting Table | `G G G / G VC . / . M .` | the glass and the vacuum pump |
| Gantry | Crafting Table | `M SR M / . VC .` | two motors and the rail |
| Test Stand | Vintage bench | 1 Vacuum Casing, 1 Vintage etched board, 2 copper coils and 2 glass | its own deflection coils and viewing glass, its test pattern from the board: never a finished tube screen, which only the Display Line it is a block of makes |

**Lithography Station** (step 3, Clean Room Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Wafer Stage, every era | Crafting Table | `. M . / Gr CC Gr / Gr . Gr` | the granite table |
| Projection Optics, Vintage and Legacy | Crafting Table | `. L . / L CC L / . L .` | glass lenses |
| Projection Optics, Transition and Standard | Crafting Table | `. CaF . / CaF CC CaF / . CaF .` | calcium fluoride lenses |
| Projection Optics, Advanced | Crafting Table | `Mo Si Mo / Mo CC Mo / . Si .` | molybdenum and silicon mirrors |
| Mercury Lamp, Vintage | Crafting Table | `G Hg G / . CC . / . T .` | the lamp and its transformer |
| KrF Laser, Legacy | Legacy bench | 1 Clean Room Casing, 2 transformers, 2 glass lenses and 1 Vintage etched board | the excimer laser |
| ArF Laser, Transition and Standard | Transition bench | 1 Clean Room Casing, 2 transformers, 2 calcium fluoride lenses and 1 Legacy etched board | the excimer laser |
| EUV Source, Advanced | Advanced bench | 1 Clean Room Casing, 2 transformers, 2 molybdenum plates, 1 tin ingot and 1 Standard etched board | the tin plasma source |

**Plasma Etcher** (step 3, Vacuum Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Etch Chamber | Crafting Table | `G Co G / . VC . / . T .` | the RF coil and the window |

**Ion Implanter** (step 3, Vacuum Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Analyzer Magnet | Crafting Table | `Fe Co Fe / Co VC Co / Fe Co Fe` | coils round an iron core |
| End Station | Crafting Table | `SS M SS / . VC .` | the disc and its motor |

**Deposition Chamber** (step 3, Vacuum Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Sputter Chamber | Crafting Table | `SS Co SS / . VC . / . T .` | the magnetron |

**Packaging Line** (step 3, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Wire Bonder | Vintage bench | 1 Machine Casing, 1 electric motor, 1 Vintage etched board and 1 gold bonding wire | the bonder |
| Mould Press | Crafting Table | `. M . / SP MC SP / SP SP SP` | the press and the mould |

**Electronics Assembly Line** (step 3, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Feeder Bank, every era | Crafting Table | `SP SP SP / M MC M` | the feeders |
| Placement Head, Vintage | Vintage bench | 1 Machine Casing, 2 electric motors, 1 Vintage etched board and 1 glass lens | the head and its lens |
| Placement Head, Legacy on | at each later era's bench, with the era before's etched board and controller chip | 1 Machine Casing and 2 electric motors, with the parts the rule names | the head and its camera |
| Wave Solder, Vintage and Legacy | Crafting Table | `Sn Sn Sn / . MC . / Sn M Sn` | the tin pot |
| Reflow Oven, Transition on | at each era's bench from the Transition, with the era before's etched board | 1 Machine Casing, 4 copper wires and 1 electric motor, with the parts the rule names | the oven |

**Prebuilder** (step 3, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Case Lift | Crafting Table | `SR . SR / . MC . / . M .` | the guides and the motor |
| Parts Tray | Crafting Table | `SP SP SP / . MC .` | the tray |
| Robot Arm | Vintage bench | 1 Machine Casing, 2 electric motors and 1 Vintage etched board | the arm |

**Preinstaller** (step 3, Machine Casing):

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Cradle | Crafting Table | `SP . SP / . MC .` | the cradle |
| Board Fixture | Crafting Table | `Au . Au / SP MC SP` | its gold pins |
| Console | Vintage bench | 1 Machine Casing, 1 tube screen and 1 Vintage etched board | the screen and its board |
| Disk Dock | Vintage bench | 1 Machine Casing, 1 Vintage etched board and 4 copper wires | the dock and its leads |

**Large Prebuilder** and **Large Preinstaller** (step 3, Machine Casing), out of the small ones' blocks. The terminal
of the first is made with a Chassis Dock, the second's with a Console Tower:

| Block | Where | Recipe | What it is |
| --- | --- | --- | --- |
| Gantry Beam | Crafting Table | `SP SP SP / . MC . / SR SR SR` | the beam over the front |
| Heavy Robot Arm | Vintage bench | 2 steel plates, 4 electric motors, 4 steel rods, 1 Vintage etched board and 2 arm covers | the small arm's joints, twice over |
| Kitting Table | Crafting Table | `Parts Tray ×3 / SP MC SP` | the drawers of parts |
| Assembly Rail | Crafting Table | `SR SR SR / SP MC SP / SR SR SR` | the rails the machine rolls on |
| Chassis Dock | Crafting Table | `Case Lift, M, Case Lift / . MC .` | what holds the machine; both use it |
| Scanner Bar | Vintage bench | 1 Machine Casing, 4 glass lenses, 2 steel rods and 1 Vintage etched board | what checks it at the end |
| Media Library | Crafting Table | `Disk Dock ×3 / SP MC SP` | the shelves of discs |
| Disc Lift | Crafting Table | `SR . SR / M MC M / SR . SR` | the lift and its guides |
| Plug Head | Vintage bench | 1 Machine Casing, 3 Mainframe module connectors, 1 electric motor and 1 Vintage etched board | its three plugs |
| Console Tower | Vintage bench | 2 steel plates, 2 tube screens, 1 console keyboard and 2 Vintage etched boards | the console |

### Components made at a bench

Most components come out of the chain's machines ([Survival](survival.md)); these are assembled at a bench:

| Component | Bench | Recipe | Gives |
| --- | --- | --- | --- |
| Electric motor, by hand | Vintage | 4 iron ingots, 4 copper ingots and 1 redstone | 1 |
| Antenna | Legacy | 1 copper rod and 1 PVC sheet | 2 |
| Memory Layout | Vintage | 1 PVC sheet and 1 ferrite (core memory, which the memory chip replaced) | 1 |
| Controller Layout | Vintage | 1 PVC sheet and 1 magnetic head (the drive the controller chip runs) | 1 |
| Processor Layout of the Motoroller 68000 | Vintage | 1 PVC sheet and 1 oscillator crystal (its clock) | 1 |
| Processor Layout of the 486 | Vintage | 2 PVC sheets and 1 oscillator crystal (its clock) | 1 |
| Processor Layout of the P5 | Vintage | 3 PVC sheets and 1 oscillator crystal (its clock) | 1 |
| Processor Layout of the K5 | Vintage | 4 PVC sheets and 1 oscillator crystal (its clock) | 1 |
| Processor Layout of the P6 | Vintage | 6 PVC sheets and 1 oscillator crystal (its clock) | 1 |
| Processor Layout of the K6 | Vintage | 9 PVC sheets and 1 oscillator crystal (its clock) | 1 |
| Graphics Layout of the VGA | Vintage | 1 PVC sheet and 1 copper coil (the tube's deflection coils) | 1 |
| Graphics Layout of the Rendition | Vintage | 2 PVC sheets and 1 copper coil (the tube's deflection coils) | 1 |
| Graphics Layout of the 3dfx | Vintage | 3 PVC sheets and 1 copper coil (the tube's deflection coils) | 1 |
| Graphics Layout of the NV3 | Vintage | 4 PVC sheets and 1 copper coil (the tube's deflection coils) | 1 |
| Graphics Layout of the Rage | Vintage | 5 PVC sheets and 1 copper coil (the tube's deflection coils) | 1 |
| Graphics Layout of the Fahrenheit | Vintage | 7 PVC sheets and 1 copper coil (the tube's deflection coils) | 1 |

A Layout is the chip's drawing cut in PVC film, as real layouts were cut in film and photographed down.
A processor or graphics die takes 1 sheet for every million transistors it has, rounded so that a bigger die
always takes more: the Motoroller 68000 (68,000 transistors) 1, the 486 (1.2 million) 2, up to the K6 (8.8
million) 9.

### The hardware parts

Every part of the catalogue is made at the bench of its era by a rule for its kind, with its counts taken from
the part's own figures ([Catalogue](catalogue.md)). A part's contacts are plated with a tin nugget in the
Vintage and a gold one from the Legacy, and a part with a fan takes the case fan of its era (below).

#### The board's components

A board is assembled from components: a socket for each processor family, a slot for each memory generation
and each expansion bus, the storage and power connectors. Each is a plastic body (PVC in the Vintage and the
Legacy, polycarbonate from the Transition; a socket of 1,000 pins or more takes two, of 2,500 or more three),
its contacts (copper foil, 1 for every 100 pins; a power connector carries its current on copper wire), their
plating (a power connector's always tin), and what its mechanism needs: a ZIF socket's lever (1 steel rod), an
LGA socket's load plate and lever (1 steel plate, 2 above 3,000 pins, and 1 steel rod), a slot processor's two
rails and Quince's processor card connector (2 steel rods), a DIP socket nothing. Among the components made
of the same things, each with more pins takes at least one contact more than the one before it, era after era,
so no two are alike at any bench. Each is made at the bench of the era that first needs it:

| Component | Bench | Pins | Recipe | Gives |
| --- | --- | ---: | --- | ---: |
| AT Power Connector | Vintage | 12 | 1 PVC sheet, 1 copper wire and 1 tin nugget | 2 |
| 30-pin SIMM Slot | Vintage | 30 | 1 PVC sheet, 1 copper foil and 1 tin nugget | 4 |
| IDE Header | Vintage | 40 | 1 PVC sheet, 2 copper foils and 1 tin nugget | 4 |
| Quince DIP-64 Socket | Vintage | 64 | 1 PVC sheet, 8 copper foils and 1 tin nugget | 1 |
| 72-pin SIMM Slot | Vintage | 72 | 1 PVC sheet, 3 copper foils and 1 tin nugget | 4 |
| ISA Slot | Vintage | 98 | 1 PVC sheet, 4 copper foils and 1 tin nugget | 2 |
| PCI Slot | Vintage | 120 | 1 PVC sheet, 5 copper foils and 1 tin nugget | 2 |
| AGP Slot | Vintage | 132 | 1 PVC sheet, 6 copper foils and 1 tin nugget | 2 |
| SDRAM DIMM Slot | Vintage | 168 | 1 PVC sheet, 7 copper foils and 1 tin nugget | 4 |
| Socket 3 | Vintage | 237 | 1 PVC sheet, 3 copper foils, 1 tin nugget and 1 steel rod | 1 |
| Slot 1 | Vintage | 242 | 1 PVC sheet, 3 copper foils, 1 tin nugget and 2 steel rods | 1 |
| Socket 7 | Vintage | 321 | 1 PVC sheet, 4 copper foils, 1 tin nugget and 1 steel rod | 1 |
| Socket 8 | Vintage | 387 | 1 PVC sheet, 5 copper foils, 1 tin nugget and 1 steel rod | 1 |
| EPS 8-pin Connector | Legacy | 8 | 1 PVC sheet, 2 copper wires and 1 tin nugget | 2 |
| ATX 20-pin Connector | Legacy | 20 | 1 PVC sheet, 3 copper wires and 1 tin nugget | 2 |
| PCIe x16 Slot | Legacy | 164 | 1 PVC sheet, 2 copper foils and 1 gold nugget | 2 |
| DDR DIMM Slot | Legacy | 184 | 1 PVC sheet, 3 copper foils and 1 gold nugget | 4 |
| DDR2 DIMM Slot | Legacy | 240 | 1 PVC sheet, 4 copper foils and 1 gold nugget | 4 |
| Quince Processor Card Connector | Legacy | 300 | 1 PVC sheet, 3 copper foils, 1 gold nugget and 2 steel rods | 1 |
| Socket 370 | Legacy | 370 | 1 PVC sheet, 4 copper foils, 1 gold nugget and 1 steel rod | 1 |
| Socket A | Legacy | 462 | 1 PVC sheet, 5 copper foils, 1 gold nugget and 1 steel rod | 1 |
| Socket 478 | Legacy | 478 | 1 PVC sheet, 6 copper foils, 1 gold nugget and 1 steel rod | 1 |
| Socket 604 | Legacy | 604 | 1 PVC sheet, 7 copper foils, 1 gold nugget and 1 steel rod | 1 |
| Socket 754 | Legacy | 754 | 1 PVC sheet, 8 copper foils, 1 gold nugget and 1 steel rod | 1 |
| LGA 775 | Legacy | 775 | 1 PVC sheet, 8 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| Socket 939 | Legacy | 939 | 1 PVC sheet, 10 copper foils, 1 gold nugget and 1 steel rod | 1 |
| Socket 940 | Legacy | 940 | 1 PVC sheet, 11 copper foils, 1 gold nugget and 1 steel rod | 1 |
| SATA Port | Transition | 7 | 1 polycarbonate sheet, 1 copper foil and 1 gold nugget | 4 |
| ATX 24-pin Connector | Transition | 24 | 1 polycarbonate sheet, 1 copper wire and 1 tin nugget | 2 |
| PCIe x1 Slot | Transition | 36 | 1 polycarbonate sheet, 2 copper foils and 1 gold nugget | 2 |
| DDR3 DIMM Slot | Transition | 240 | 1 polycarbonate sheet, 3 copper foils and 1 gold nugget | 4 |
| LGA 771 | Transition | 771 | 1 polycarbonate sheet, 8 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| AM2 | Transition | 940 | 1 polycarbonate sheet, 10 copper foils, 1 gold nugget and 1 steel rod | 1 |
| AM3 | Transition | 941 | 1 polycarbonate sheet, 11 copper foils, 1 gold nugget and 1 steel rod | 1 |
| LGA 1156 | Transition | 1156 | 2 polycarbonate sheets, 12 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| Socket F | Transition | 1207 | 2 polycarbonate sheets, 13 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| LGA 1366 | Transition | 1366 | 2 polycarbonate sheets, 14 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| FM2+ | Standard | 906 | 1 polycarbonate sheet, 12 copper foils, 1 gold nugget and 1 steel rod | 1 |
| AM3+ | Standard | 942 | 1 polycarbonate sheet, 13 copper foils, 1 gold nugget and 1 steel rod | 1 |
| LGA 1150 | Standard | 1150 | 2 polycarbonate sheets, 15 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| LGA 1155 | Standard | 1155 | 2 polycarbonate sheets, 16 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| G34 | Standard | 1944 | 2 polycarbonate sheets, 20 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| LGA 2011 | Standard | 2011 | 2 polycarbonate sheets, 21 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| M.2 Slot | Advanced | 75 | 1 polycarbonate sheet, 4 copper foils and 1 gold nugget | 4 |
| DDR4 DIMM Slot | Advanced | 288 | 1 polycarbonate sheet, 5 copper foils and 1 gold nugget | 4 |
| DDR5 DIMM Slot | Advanced | 288 | 1 polycarbonate sheet, 6 copper foils and 1 gold nugget | 4 |
| LGA 1151 | Advanced | 1151 | 2 polycarbonate sheets, 22 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| LGA 1200 | Advanced | 1200 | 2 polycarbonate sheets, 23 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| AM4 | Advanced | 1331 | 2 polycarbonate sheets, 14 copper foils, 1 gold nugget and 1 steel rod | 1 |
| LGA 1700 | Advanced | 1700 | 2 polycarbonate sheets, 24 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| AM5 | Advanced | 1718 | 2 polycarbonate sheets, 25 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| LGA 1851 | Advanced | 1851 | 2 polycarbonate sheets, 26 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| LGA 2066 | Advanced | 2066 | 2 polycarbonate sheets, 27 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod | 1 |
| Quince Q Socket | Advanced | 2600 | 3 polycarbonate sheets, 62 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod | 1 |
| LGA 3647 | Advanced | 3647 | 3 polycarbonate sheets, 37 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod | 1 |
| SP3 | Advanced | 4094 | 3 polycarbonate sheets, 42 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod | 1 |
| sTR4 | Advanced | 4094 | 3 polycarbonate sheets, 41 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod | 1 |
| LGA 4189 | Advanced | 4189 | 3 polycarbonate sheets, 43 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod | 1 |
| LGA 4677 | Advanced | 4677 | 3 polycarbonate sheets, 47 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod | 1 |
| sTR5 | Advanced | 4844 | 3 polycarbonate sheets, 49 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod | 1 |
| SP5 | Advanced | 6096 | 3 polycarbonate sheets, 61 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod | 1 |

#### The populated board

Every motherboard starts as its era's populated board: the etched board, the chipset (controller chips, as the
real chipset shrank), 1 oscillator crystal, 4 ceramic and 4 tantalum capacitors and 4 inductors.

| Era | Populated board |
| --- | --- |
| Vintage | 1 Vintage etched board, 4 Vintage controller chips, 1 oscillator crystal, 4 ceramic capacitors, 4 tantalum capacitors and 4 inductors |
| Legacy | 1 Legacy etched board, 2 Legacy controller chips, 1 oscillator crystal, 4 ceramic capacitors, 4 tantalum capacitors and 4 inductors |
| Transition | 1 Transition etched board, 2 Transition controller chips, 1 oscillator crystal, 4 ceramic capacitors, 4 tantalum capacitors and 4 inductors |
| Standard | 1 Standard etched board, 1 Standard controller chip, 1 oscillator crystal, 4 ceramic capacitors, 4 tantalum capacitors and 4 inductors |
| Advanced | 1 Advanced etched board, 1 Advanced controller chip, 1 oscillator crystal, 4 ceramic capacitors, 4 tantalum capacitors and 4 inductors |

#### Motherboards

A motherboard takes 1 populated board of its era (2 for EATX, EEB and MTX), its socket once for every
processor, its memory slots (a board of two generations has half of each, the newer one taking the odd
slot), its expansion slots (a board with an older bus as well has 2 of the older one), its storage
connectors (an IDE header for every two disks in the Vintage and the Legacy, a SATA port for each disk in the
Transition and the Standard, an M.2 slot for each in the Advanced) and its power connector (AT in the
Vintage, ATX 20-pin in the Legacy, ATX 24-pin after, and an EPS 8-pin for every processor on EEB and MTX
boards and on boards with more than one processor). It comes out without firmware. The three two-socket WS
boards ([Hardware](hardware.md)) follow the rule: 2 sockets, 16 DDR3 or DDR5 slots, 7 PCI Express slots, 6
disks.

The **mining boards** of the Mining Computer, the common desktop socket and memory of each era with its x1
slots, and the **risers** that carry a graphics card to an x1 slot (a small board with an x16 slot, the USB
cable and the adapter's gold edge):

| Part | Bench | Recipe |
| --- | --- | --- |
| MF Mining Board (Transition) | Transition | 1 Transition populated board, 1 LGA 775, 2 DDR2 DIMM Slots, 4 PCIe x1 Slots, 1 SATA Port and 1 ATX 24-pin Connector |
| MF Mining Board (Standard) | Standard | 1 Standard populated board, 1 LGA 1150, 2 DDR3 DIMM Slots, 6 PCIe x1 Slots, 1 SATA Port and 1 ATX 24-pin Connector |
| MF Mining Board (Advanced) | Advanced | 1 Advanced populated board, 1 LGA 1151, 2 DDR4 DIMM Slots, 8 PCIe x1 Slots, 1 M.2 Slot and 1 ATX 24-pin Connector |
| Mining Riser (Transition) | Transition | 1 Transition etched board, 1 PCIe x16 Slot, 2 copper wires, 1 PVC sheet and 1 gold nugget |
| Mining Riser (Standard) | Standard | 1 Standard etched board, 1 PCIe x16 Slot, 3 copper wires, 1 PVC sheet and 1 gold nugget |
| Mining Riser (Advanced) | Advanced | 1 Advanced etched board, 1 PCIe x16 Slot, 4 copper wires, 1 PVC sheet and 1 gold nugget |

#### Processors

A processor takes the processor chips of its era and microarchitecture, 1 for every 8 cores and at least 1
(a 64-core processor takes 8, as real chiplets do); among the processors of one era, socket and
microarchitecture, ranked by cores, then clock, then TDP, each takes at least one chip more than the one below
it, as a faster bin of the same die. Then a copper plate (its heat spreader), a nickel foil from the
Transition, its contacts' nugget and 1 socket of its family. Quince's processors follow the rule; a Q chip
also carries its memory in the package, an Advanced memory chip for every 4 GB:

| Processor | Era | Socket | Recipe |
| --- | --- | --- | --- |
| Motoroller 68000 | Vintage | Quince DIP-64 Socket | 1 Motoroller 68000 processor chip, 1 copper plate, 1 tin nugget and 1 Quince DIP-64 Socket |
| PowerQ G3 | Legacy | Quince Processor Card Connector | 1 PowerQ G3 processor chip, 1 copper plate, 1 gold nugget and 1 Quince Processor Card Connector |
| PowerQ G4 | Legacy | Quince Processor Card Connector | 1 PowerQ G4 processor chip, 1 copper plate, 1 gold nugget and 1 Quince Processor Card Connector |
| Quince Q1 | Advanced | Quince Q Socket | 1 Quince Q1 processor chip, 1 copper plate, 2 Advanced memory chips, 1 nickel foil, 1 gold nugget and 1 Quince Q Socket |
| Quince Q2 | Advanced | Quince Q Socket | 1 Quince Q2 processor chip, 1 copper plate, 4 Advanced memory chips, 1 nickel foil, 1 gold nugget and 1 Quince Q Socket |
| Quince Q3 | Advanced | Quince Q Socket | 1 Quince Q3 processor chip, 1 copper plate, 6 Advanced memory chips, 1 nickel foil, 1 gold nugget and 1 Quince Q Socket |

#### Graphics cards

A graphics card takes the graphics chips of its era and microarchitecture, 1 for the smallest and, ranked by
cores, then video memory, then TDP, at least one more for each bigger card of the same era and
microarchitecture; memory chips for its video memory, at least 1, each holding what the era's density
allowed (2 MB in the Vintage, 32 MB in the Legacy, 128 MB in the Transition, 1 GB in the Standard, 4 GB in
the Advanced); 2 tantalum and 4 ceramic capacitors, 2 inductors, 1 etched board, an aluminium plate as its
heatsink, a case fan of its era from the Legacy, and its contacts' nugget. The Phi coprocessors are
expansion cards, with the other cards.

#### Memory modules

8 memory chips of its era, and 4 more for each bigger module of the same era and generation (registered
modules ranked apart): the other side, then denser chips; the etched board; 1 solder, lead-free from the
Transition; its edge, as many copper foils as its slot has, and their plating; a registered module (RDIMM)
also its register, 1 controller chip.

#### Power supplies

1 transformer for every 300 W, and at least one more than the smaller supply of its era; 2 inductors, 4
tantalum capacitors, 1 controller chip of its era, 4 copper wires, 1 aluminium plate, 2 steel plates, a case
fan of its era and its era's power connector (AT, ATX 20-pin or ATX 24-pin).

#### Disks

- **A hard disk:** platters (1, 2, 3, 4 and 4 by era, and one more for each bigger disk of its era), a
  magnetic head for each platter, 1 electric motor, 1 controller chip of its era, 1 aluminium plate and its
  connector, an IDE header to the Legacy and a SATA port after. The Vintage's platters are the iron oxide
  ones ([Survival](survival.md)).
- **A solid-state disk:** 4 memory chips of its era (8 in the Advanced) and one more for each bigger one of its
  era and kind, 1 controller chip and 1 etched board; a SATA one in its aluminium case (1 aluminium plate) with
  its SATA port, an NVMe one a bare stick with its gold edge (1 gold nugget).

#### Sound cards

The expansion card of the spec: its chip (the era's controller chip, the sound processor), 4 ceramic
capacitors, 1 etched board, its edge (as many copper foils as its slot has) and their plating; a wavetable
card also its sample memory, 1 memory chip.

#### Drives inside the case

| Drive | Bench | Recipe |
| --- | --- | --- |
| Hot-Swap Drive Bay | Vintage | 2 steel plates, 1 Vintage etched board, 1 IDE Header and 1 PVC sheet |
| Internal CD Drive | Legacy | 1 electric motor, 1 glass lens, 1 gallium arsenide laser diode, 1 Legacy etched board and 1 IDE Header |
| Internal DVD Drive | Transition | 1 electric motor, 1 glass lens, 1 aluminium gallium indium phosphide laser diode, 1 Transition etched board and 1 SATA Port |
| Internal Blu-ray Drive | Advanced | 1 electric motor, 1 glass lens, 1 gallium nitride laser diode, 1 Advanced etched board and 1 SATA Port |

### Computers

#### The desk computers

A computer is made as its case, empty: its parts go in at its assembly window. A case is its metals and its
front: the era's etched board (the panel with the power switch and the lights), 2 copper wires and a bezel,
a PVC sheet in the Vintage and the Legacy, a polycarbonate sheet after. Each case gives the Personal Computer
of its look:

| Case | Era | Metals |
| --- | --- | --- |
| Beige AT minitower | Vintage | 6 steel plates |
| ATX tower | Legacy | 6 steel plates and 2 aluminium plates |
| Mid tower | Transition | 4 steel plates and 4 aluminium plates |
| Neutral | Standard | 4 steel plates and 4 aluminium plates |
| High Performance | Standard | 4 steel plates, 4 aluminium plates and 2 steel sheets |
| Aesthetic | Standard | 4 steel plates, 4 aluminium plates and 2 glass panes |
| Neutral | Advanced | 4 steel plates and 4 aluminium plates |
| High Performance | Advanced | 4 steel plates, 4 aluminium plates and 2 steel sheets |
| Aesthetic | Advanced | 4 steel plates, 4 aluminium plates and 2 glass panes |

The **Crafting Computer** is the Personal Computer of the same case with its era's Crafting Card in it for
good, and the **Cluster Management Computer** the same with its era's Cluster Interface Card (the
Transition's takes the Legacy's Management NIC, which its PCI Express slots take), the Advanced High
Performance case's among them. The **Mining Computer** is an open frame:

| Computer | Bench | Recipe |
| --- | --- | --- |
| Mining Computer (Transition) | Transition | 8 steel rods, 2 steel plates, 1 Transition etched board and 2 copper wires |
| Mining Computer (Standard) | Standard | 12 steel rods, 4 steel plates, 1 Standard etched board and 2 copper wires |
| Mining Computer (Advanced) | Advanced | 16 steel rods, 4 steel plates, 1 Advanced etched board and 2 copper wires |

#### Quince's machines

Quince's logic boards follow the motherboards' rule, with their own sockets and the numbers of the real
machines of each year; a Quince logic board takes only its era's processors ([Quince](quince.md)). Its
desk machines follow the cases' rule, with the real machine's materials and, in an all-in-one, the era's
screen:

| Logic board of | Bench | Recipe |
| --- | --- | --- |
| Russet 128K | Vintage | 1 Vintage populated board, 1 Quince DIP-64 Socket, 4 30-pin SIMM Slots, 1 IDE Header and 1 AT Power Connector |
| qRusset G3 | Legacy | 1 Legacy populated board, 1 Quince Processor Card Connector, 2 SDRAM DIMM Slots, 1 IDE Header and 1 ATX 20-pin Connector |
| Russet Power G4 | Legacy | 2 Legacy populated boards, 2 Quince Processor Card Connectors, 4 DDR DIMM Slots, 2 IDE Headers, 1 ATX 20-pin Connector, 2 EPS 8-pin Connectors, 1 AGP Slot and 4 PCI Slots |
| qServe (Legacy) | Legacy | 2 Legacy populated boards, 2 Quince Processor Card Connectors, 4 DDR DIMM Slots, 2 PCI Slots, 2 IDE Headers, 1 ATX 20-pin Connector and 2 EPS 8-pin Connectors |
| Russet Pro (Transition) | Transition | 2 Transition populated boards, 2 LGA 771s, 8 DDR2 DIMM Slots, 4 PCIe x16 Slots, 4 SATA Ports, 1 ATX 24-pin Connector and 2 EPS 8-pin Connectors |
| qRusset (white) | Transition | 1 Transition populated board, 1 LGA 775, 2 DDR2 DIMM Slots, 1 SATA Port and 1 ATX 24-pin Connector |
| qServe (Transition) | Transition | 2 Transition populated boards, 2 LGA 771s, 8 DDR2 DIMM Slots, 2 PCIe x16 Slots, 3 SATA Ports, 1 ATX 24-pin Connector and 2 EPS 8-pin Connectors |
| Quince Mainframe (Transition) | Transition | 2 Transition populated boards, 4 LGA 771s, 16 DDR2 DIMM Slots, 6 PCIe x16 Slots, 4 SATA Ports, 1 ATX 24-pin Connector and 4 EPS 8-pin Connectors |
| qRusset (thin) | Standard | 1 Standard populated board, 1 LGA 1155, 4 DDR3 DIMM Slots, 1 SATA Port and 1 ATX 24-pin Connector |
| Russet Pro (Standard) | Standard | 2 Standard populated boards, 1 LGA 2011, 4 DDR3 DIMM Slots, 2 PCIe x16 Slots, 1 SATA Port and 1 ATX 24-pin Connector |
| qServe (Standard) | Standard | 2 Standard populated boards, 2 LGA 2011s, 12 DDR3 DIMM Slots, 2 PCIe x16 Slots, 3 SATA Ports, 1 ATX 24-pin Connector and 2 EPS 8-pin Connectors |
| Quince Mainframe (Standard) | Standard | 2 Standard populated boards, 4 LGA 2011s, 32 DDR3 DIMM Slots, 6 PCIe x16 Slots, 4 SATA Ports, 1 ATX 24-pin Connector and 4 EPS 8-pin Connectors |
| Russet Studio | Advanced | 1 Advanced populated board, 1 Quince Q Socket, 2 DDR5 DIMM Slots, 1 M.2 Slot and 1 ATX 24-pin Connector |
| qRusset (coloured) | Advanced | 1 Advanced populated board, 1 Quince Q Socket, 1 M.2 Slot and 1 ATX 24-pin Connector |
| qServe (Advanced) | Advanced | 2 Advanced populated boards, 1 Quince Q Socket, 8 DDR5 DIMM Slots, 2 PCIe x16 Slots, 4 M.2 Slots and 1 ATX 24-pin Connector |
| Quince Mainframe (Advanced) | Advanced | 2 Advanced populated boards, 4 Quince Q Sockets, 32 DDR5 DIMM Slots, 6 PCIe x16 Slots, 4 M.2 Slots, 1 ATX 24-pin Connector and 4 EPS 8-pin Connectors |

| Machine | Bench | Recipe |
| --- | --- | --- |
| Russet 128K | Vintage | 5 PVC sheets, 1 tube screen, 1 Vintage etched board and 2 copper wires |
| qRusset G3 | Legacy | 4 polycarbonate sheets, 1 tube screen, 1 Legacy etched board, 2 copper wires and 1 PVC sheet |
| Russet Power G4 | Legacy | 4 steel plates, 2 polycarbonate sheets, 1 Legacy etched board, 2 copper wires and 1 PVC sheet |
| Russet Pro (Transition) | Transition | 6 aluminium plates, 2 aluminium sheets, 1 Transition etched board, 2 copper wires and 1 polycarbonate sheet |
| qRusset (white) | Transition | 5 polycarbonate sheets, 1 liquid crystal screen, 1 Transition etched board and 2 copper wires |
| qRusset (thin) | Standard | 4 aluminium plates, 1 LED screen, 1 glass pane, 1 Standard etched board, 2 copper wires and 1 polycarbonate sheet |
| Russet Pro (Standard) | Standard | 4 aluminium plates, 2 steel rods, 1 Standard etched board, 2 copper wires and 1 polycarbonate sheet |
| Russet Studio | Advanced | 6 aluminium plates, 1 Advanced etched board, 2 copper wires and 1 polycarbonate sheet |
| qRusset (coloured) | Advanced | 4 aluminium plates, 1 self-lit panel, 1 glass pane, 1 Advanced etched board, 2 copper wires and 1 polycarbonate sheet |

A machine sold in several colours is made in its first, and its other colours are its first dyed at a crafting
table, empty, so no dye eats a computer's parts: the qRusset G3's Bondi Blue with a blue dye makes the Blueberry,
red the Strawberry, lime the Lime, purple the Grape and orange the Tangerine; the coloured qRusset's blue with a
green, pink, light grey, yellow, orange or purple dye makes its green, pink, silver, yellow, orange or purple.

Quince's Crafting Computers are made as the others are: the empty Russet Pro (Transition), Russet Pro (Standard) or
Russet Studio with its era's Crafting Card in it for good, at the era's bench. Each takes a board of its own, the
machine's board with the PCIe x16 Slots it lacks to seat four cards, assembled on the machine's board's jig:

| Logic board of | Bench | Recipe |
| --- | --- | --- |
| Russet Pro Crafting Computer (Transition) | Transition | 1 Quince Logic Board (Russet Pro, Transition) and 1 PCIe x16 Slot |
| Russet Pro Crafting Computer (Standard) | Standard | 1 Quince Logic Board (Russet Pro, Standard) and 1 PCIe x16 Slot |
| Russet Studio Crafting Computer | Advanced | 1 Quince Logic Board (Russet Studio) and 4 PCIe x16 Slots |

#### The server room

A **server chassis** is 2 steel plates for every U, an aluminium front, the desk cases' front, and the
connectors of the drives it takes from the rack's bays (its backplane: an IDE header for every two drives to
the Legacy, a SATA port for each after). A **server** is its chassis with its fans (a case fan of its era for
every U, two) and its rails (2 steel rods). The drives each chassis takes:

| Chassis | U | Vintage | Legacy | Transition | Standard | Advanced |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Server | 1 | 1 | 2 | 4 | 3 | 4 |
| Storage Server | 2 | 4 | 4 | 6 | 8 | 10 |
| Compute Server | 2 | 1 | 1 | 1 | 1 | 1 |

The rest of the room, each at its era's bench:

| Block | Bench | Recipe | What it is |
| --- | --- | --- | --- |
| Supercomputer Node (Standard) | Standard | 4 steel plates, 1 aluminium plate, 1 Standard etched board, 2 copper wires, 1 polycarbonate sheet, 1 SATA Port, 4 case fans of its era and 2 steel rods | a 2U node, its box, front, bays, fans and rails at once |
| Supercomputer Node (Advanced) | Advanced | 8 steel plates, 1 aluminium plate, 1 Advanced etched board, 2 copper wires, 1 polycarbonate sheet, 2 SATA Ports, 4 case fans of its era and 2 steel rods | its four sleds take a steel plate each |
| Server Rack (Vintage) | Vintage | 12 steel plates, 4 steel rods, 2 case fans of its era, 1 Vintage etched board and 8 IDE Headers | the spec's 12 steel plates, its rails, its fans and the backplane of its 8U |
| Server Rack (Legacy) | Legacy | 12 steel plates, 4 steel rods, 2 case fans of its era, 1 Legacy etched board and 8 IDE Headers | the spec's 12 steel plates, its rails, its fans and the backplane of its 8U |
| Server Rack (Transition) | Transition | 12 steel plates, 4 steel rods, 2 case fans of its era, 1 Transition etched board and 8 SATA Ports | the spec's 12 steel plates, its rails, its fans and the backplane of its 8U |
| Server Rack (Standard) | Standard | 12 steel plates, 4 steel rods, 2 case fans of its era, 1 Standard etched board and 8 SATA Ports | the spec's 12 steel plates, its rails, its fans and the backplane of its 8U |
| Server Rack (Advanced) | Advanced | 12 steel plates, 4 steel rods, 2 case fans of its era, 1 Advanced etched board and 8 SATA Ports | the spec's 12 steel plates, its rails, its fans and the backplane of its 8U |
| Supercomputer Rack (Standard) | Standard | 12 steel plates, 4 steel rods, 4 case fans of its era, 1 Standard etched board, 8 SATA Ports, 4 LEDs and 2 copper pipes | the Server Rack with its light bar and its coolant inlet and outlet |
| Supercomputer Rack (Advanced) | Advanced | 12 steel plates, 4 steel rods, 4 case fans of its era, 1 Advanced etched board, 8 SATA Ports, 4 LEDs and 2 copper pipes | the Server Rack with its light bar and its coolant inlet and outlet |
| KVM Switch (Vintage) | Vintage | 2 steel plates, 1 Vintage etched board, 1 Vintage controller chip and 4 copper wires | its board, its controller and four ports |
| KVM Switch (Legacy) | Legacy | 2 steel plates, 1 Legacy etched board, 1 Legacy controller chip and 4 copper wires | its board, its controller and four ports |
| KVM Switch (Transition) | Transition | 2 steel plates, 1 Transition etched board, 1 Transition controller chip and 4 copper wires | its board, its controller and four ports |
| KVM Switch (Standard) | Standard | 2 steel plates, 1 Standard etched board, 1 Standard controller chip and 4 copper wires | its board, its controller and four ports |
| KVM Switch (Advanced) | Advanced | 2 steel plates, 1 Advanced etched board, 1 Advanced controller chip and 4 copper wires | its board, its controller and four ports |
| Tape Library (Vintage) | Vintage | 4 steel plates, 2 electric motors, 2 magnetic heads, 1 Vintage etched board and 2 Vintage controller chips | its robot and its drives (2U) |
| Tape Library (Legacy) | Legacy | 4 steel plates, 2 electric motors, 2 magnetic heads, 1 Legacy etched board and 2 Legacy controller chips | its robot and its drives (2U) |
| Tape Library (Transition) | Transition | 4 steel plates, 2 electric motors, 2 magnetic heads, 1 Transition etched board and 2 Transition controller chips | its robot and its drives (2U) |
| Tape Library (Standard) | Standard | 4 steel plates, 2 electric motors, 2 magnetic heads, 1 Standard etched board and 2 Standard controller chips | its robot and its drives (2U) |
| Tape Library (Advanced) | Advanced | 4 steel plates, 2 electric motors, 2 magnetic heads, 1 Advanced etched board and 2 Advanced controller chips | its robot and its drives (2U) |
| Fibre Optic Interface (Standard) | Standard | 2 steel plates, 1 Standard etched board, 1 Standard controller chip, 2 gallium arsenide laser diodes and 2 optical fibres | its transceivers |
| Fibre Optic Interface (Advanced) | Advanced | 2 steel plates, 1 Advanced etched board, 1 Advanced controller chip, 2 gallium arsenide laser diodes and 4 optical fibres | its transceivers |
| Drive Shelf (JBOD) | Standard | 4 steel plates, 1 Standard etched board, 10 SATA Ports and 2 case fans of its era | ten drive bays (2U) |
| Mainframe (Vintage) | Vintage | 12 steel plates, 4 aluminium plates, 4 case fans of its era, 2 Vintage etched boards and 8 copper wires | placed whole (3x2x2) |
| Mainframe (Legacy) | Legacy | 12 steel plates, 4 aluminium plates, 4 case fans of its era, 2 Legacy etched boards and 8 copper wires | placed whole (3x2x2) |
| Mainframe (Transition) | Transition | 12 steel plates, 4 aluminium plates, 4 case fans of its era, 2 Transition etched boards and 8 copper wires | placed whole (3x2x2) |
| Mainframe (Standard) | Standard | 12 steel plates, 4 aluminium plates, 4 case fans of its era, 2 Standard etched boards and 8 copper wires | placed whole (3x2x2) |
| Mainframe (Advanced) | Advanced | 12 steel plates, 4 aluminium plates, 4 case fans of its era, 2 Advanced etched boards and 8 copper wires | placed whole (3x2x2) |
| WAN Gateway Computer (Vintage) | Vintage | 16 steel plates, 4 aluminium plates, 4 case fans of its era, 2 Vintage etched boards, 8 copper wires and 4 Vintage controller chips | placed whole (4x2x2), its four line ports |
| WAN Gateway Computer (Legacy) | Legacy | 16 steel plates, 4 aluminium plates, 4 case fans of its era, 2 Legacy etched boards, 8 copper wires and 4 Legacy controller chips | placed whole (4x2x2), its four line ports |
| WAN Gateway Computer (Transition) | Transition | 16 steel plates, 4 aluminium plates, 4 case fans of its era, 2 Transition etched boards, 8 copper wires and 4 Transition controller chips | placed whole (4x2x2), its four line ports |
| WAN Gateway Computer (Standard) | Standard | 16 steel plates, 4 aluminium plates, 4 case fans of its era, 2 Standard etched boards, 8 copper wires and 4 Standard controller chips | placed whole (4x2x2), its four line ports |
| WAN Gateway Computer (Advanced) | Advanced | 16 steel plates, 4 aluminium plates, 4 case fans of its era, 2 Advanced etched boards, 8 copper wires and 4 Advanced controller chips | placed whole (4x2x2), its four line ports |
| Quince Mainframe (Transition) | Transition | 16 aluminium plates, 4 case fans of its era, 2 Transition etched boards, 8 copper wires and 2 glass panes | aluminium and glass |
| Quince Mainframe (Standard) | Standard | 16 aluminium plates, 4 case fans of its era, 2 Standard etched boards, 8 copper wires and 2 glass panes | aluminium and glass |
| Quince Mainframe (Advanced) | Advanced | 16 aluminium plates, 4 case fans of its era, 2 Advanced etched boards, 8 copper wires and 2 glass panes | aluminium and glass |
| qServe (Legacy) | Legacy | 3 aluminium plates, 1 Legacy etched board, 2 copper wires, 1 PVC sheet, 2 IDE Headers, 2 case fans of its era and 2 steel rods | a 1U of aluminium |
| qServe (Transition) | Transition | 3 aluminium plates, 1 Transition etched board, 2 copper wires, 1 polycarbonate sheet, 3 SATA Ports, 2 case fans of its era and 2 steel rods | a 1U of aluminium |
| qServe (Standard) | Standard | 3 aluminium plates, 1 Standard etched board, 2 copper wires, 1 polycarbonate sheet, 3 SATA Ports, 2 case fans of its era and 2 steel rods | a 1U of aluminium |
| qServe (Advanced) | Advanced | 3 aluminium plates, 1 Advanced etched board, 2 copper wires, 1 polycarbonate sheet, 4 SATA Ports, 2 case fans of its era and 2 steel rods | a 1U of aluminium |
| HBW Interface (Standard) | Standard | 2 steel plates, 1 Standard etched board, 2 Standard controller chips, 6 PCIe x16 Slots, 2 gallium arsenide laser diodes and 2 optical fibres | six coprocessor slots and the High compute line's transceivers |
| HBW Interface (Advanced) | Advanced | 2 steel plates, 1 Advanced etched board, 2 Advanced controller chips, 6 PCIe x16 Slots, 2 gallium arsenide laser diodes and 2 optical fibres | six coprocessor slots and the High compute line's transceivers |

The Rack UPS, the UPS Battery Expansion, the PDU, the Cooling Unit and the Vent Panel are with power and
cooling.

### Peripherals and media

Each at the bench of its era.

#### Monitors

The Display Line's screen of its era, an etched board and a case of 2 PVC sheets (Vintage) or 2
polycarbonate. The Vintage tubes differ by their phosphor, as the real ones did: white (the tube's own zinc
sulfide), green (doped with copper), amber (with manganese), and the CGA's colours (both, behind a steel
shadow mask), which the Legacy's colour tube also has. A touch monitor is the monitor with its touch layer
(an indium tin oxide foil), its cover glass and its touch controller.

| Item | Bench | Recipe |
| --- | --- | --- |
| Mono I Monitor | Vintage | 1 tube screen, 1 Vintage etched board and 2 PVC sheets |
| Mono II Monitor | Vintage | 1 tube screen, 1 Vintage etched board, 2 PVC sheets and 1 copper nugget |
| Amber Monitor | Vintage | 1 tube screen, 1 Vintage etched board, 2 PVC sheets and 1 manganese dust |
| CGA Monitor | Vintage | 1 tube screen, 1 Vintage etched board, 2 PVC sheets, 1 steel sheet, 1 copper nugget and 1 manganese dust |
| Legacy Monitor | Legacy | 1 tube screen, 1 Legacy etched board, 2 polycarbonate sheets, 1 steel sheet, 1 copper nugget and 1 manganese dust |
| Transition Monitor | Transition | 1 liquid crystal screen, 1 Transition etched board and 2 polycarbonate sheets |
| Monitor | Standard | 1 LED screen, 1 Standard etched board and 2 polycarbonate sheets |
| Touch Monitor | Standard | 1 Monitor, 1 indium tin oxide foil, 1 glass pane and 1 Standard controller chip |
| Color Monitor | Advanced | 1 self-lit panel, 1 Advanced etched board and 2 polycarbonate sheets |
| Advanced Touch Monitor | Advanced | 1 Color Monitor, 1 indium tin oxide foil, 1 glass pane and 1 Advanced controller chip |

#### Printers

Each the printer of its kind: the dot matrix's 9-pin head (solenoids, copper coils) on its carriage rails;
the inkjets' heads (a controller chip each) and the photo printer's little screen; the laser printer's
laser, its drum (an aluminium plate) and its fuser's heater (a copper coil); the ink tank printer's tanks.
The Large Scale Printer's mechanical blocks come from the Crafting Table, its Print Unit from the bench.

| Item | Bench | Recipe |
| --- | --- | --- |
| Epsilon FX-80 | Vintage | 2 PVC sheets, 2 electric motors, 2 copper coils, 2 steel rods and 1 Vintage etched board |
| Pakard DeskJot 940 | Legacy | 2 polycarbonate sheets, 2 electric motors, 1 Legacy controller chip, 1 steel rod and 1 Legacy etched board |
| Large Scale Printer: Print Unit | Legacy | 4 steel plates, 1 Legacy etched board, 4 Legacy controller chips and 1 electric motor |
| Pakard FotoSmart C4280 | Transition | 2 polycarbonate sheets, 2 electric motors, 2 Transition controller chips, 1 liquid crystal screen and 1 Transition etched board |
| Pakard LaserJot 1102 | Standard | 2 polycarbonate sheets, 2 electric motors, 1 gallium arsenide laser diode, 1 aluminium plate, 1 copper coil and 1 Standard etched board |
| Epsilon EcoTonk ET-2720 | Advanced | 3 polycarbonate sheets, 2 electric motors, 1 Advanced controller chip, 1 LED and 1 Advanced etched board |

| Block | Recipe | What it is |
| --- | --- | --- |
| Paper Feeder | `SP SP SP / SR M SR / SP SP SP` | the rollers and the motor that pulls the paper |
| Inking Unit | `PVC PVC PVC / SR M SR / SP SP SP` | the ink tanks (PVC), the pump and the rollers |
| Perfect Binder | `SP Co SP / SR M SR / SP SP SP` | the heated glue pot (a coil) and the press |

#### Drives, the Dock Station and the scanner

A drive is the spec's (optical: a motor, a lens, the laser diode of its era, an etched board; floppy: a
motor, a magnetic head, an etched board) in a case of its own; the DVD Drive is the Transition's. The Dock
Station's trays are a SATA port for each disk size and an M.2 slot, with its USB bridge. The scanner has its
glass, a lens, its sensor and controller (2 controller chips), the carriage's motor, its lamp (a cold
cathode lamp, an LED from the Standard), its board and its box; the Vinyl RW Drive its platter (a steel
plate) and motor and its cutting head (a magnetic head driven by a copper coil); the Extended CD Drive, as the
real duplicator towers, its eight drives (one reads, seven write) and its little screen.

| Item | Bench | Recipe |
| --- | --- | --- |
| Floppy Drive | Vintage | 1 electric motor, 1 magnetic head, 1 Vintage etched board and 1 PVC sheet |
| Scanner (Vintage) | Vintage | 1 glass pane, 1 glass lens, 2 Vintage controller chips, 1 electric motor, 1 cold cathode lamp, 1 Vintage etched board and 1 PVC sheet |
| Vinyl RW Drive (Vintage) | Vintage | 1 steel plate, 1 electric motor, 1 magnetic head, 1 copper coil, 1 Vintage etched board and 1 PVC sheet |
| CD Drive | Legacy | 1 electric motor, 1 glass lens, 1 gallium arsenide laser diode, 1 Legacy etched board and 1 polycarbonate sheet |
| Scanner (Legacy) | Legacy | 1 glass pane, 1 glass lens, 2 Legacy controller chips, 1 electric motor, 1 cold cathode lamp, 1 Legacy etched board and 1 polycarbonate sheet |
| Vinyl RW Drive (Legacy) | Legacy | 1 steel plate, 1 electric motor, 1 magnetic head, 1 copper coil, 1 Legacy etched board and 1 polycarbonate sheet |
| Extended CD Drive (Legacy) | Legacy | 8 Internal CD Drives, 4 steel plates, 1 Legacy etched board and 2 Legacy controller chips |
| DVD Drive | Transition | 1 electric motor, 1 glass lens, 1 aluminium gallium indium phosphide laser diode, 1 Transition etched board and 1 polycarbonate sheet |
| Scanner (Transition) | Transition | 1 glass pane, 1 glass lens, 2 Transition controller chips, 1 electric motor, 1 cold cathode lamp, 1 Transition etched board and 1 polycarbonate sheet |
| Vinyl RW Drive (Transition) | Transition | 1 steel plate, 1 electric motor, 1 magnetic head, 1 copper coil, 1 Transition etched board and 1 polycarbonate sheet |
| Extended CD Drive (Transition) | Transition | 8 Internal DVD Drives, 4 steel plates, 1 Transition etched board, 2 Transition controller chips and 1 liquid crystal screen |
| Dock Station | Standard | 2 polycarbonate sheets, 1 Standard etched board, 1 Standard controller chip, 2 SATA Ports and 1 M.2 Slot |
| Scanner (Standard) | Standard | 1 glass pane, 1 glass lens, 2 Standard controller chips, 1 electric motor, 1 LED, 1 Standard etched board and 1 polycarbonate sheet |
| Vinyl RW Drive (Standard) | Standard | 1 steel plate, 1 electric motor, 1 magnetic head, 1 copper coil, 1 Standard etched board and 1 polycarbonate sheet |
| Blu-ray Drive | Advanced | 1 electric motor, 1 glass lens, 1 gallium nitride laser diode, 1 Advanced etched board and 1 polycarbonate sheet |
| Scanner (Advanced) | Advanced | 1 glass pane, 1 glass lens, 2 Advanced controller chips, 1 electric motor, 1 LED, 1 Advanced etched board and 1 polycarbonate sheet |
| Vinyl RW Drive (Advanced) | Advanced | 1 steel plate, 1 electric motor, 1 magnetic head, 1 copper coil, 1 Advanced etched board and 1 polycarbonate sheet |
| Extended CD Drive (Advanced) | Advanced | 8 Internal Blu-ray Drives, 4 steel plates, 1 Advanced etched board, 2 Advanced controller chips and 1 LED screen |

#### Speakers, hubs and the devices of the network

A speaker: its voice coil (a copper coil), its magnet (ferrite, as real speaker magnets are), its paper
cone and its box; a powered one its amplifier (the era's etched board). The Redstone Interface: redstone,
the lens of the face it reads through, its board and box. A hub: the Vintage's switch box, then the hub
chip and a copper wire for each port it adds. A Pattern Encoder: its board and controller and the drive of
its era's writable medium (the floppy drive, the internal CD, DVD and Blu-ray drives; the USB port, a copper
foil and its controller, in the Standard).

| Item | Bench | Recipe |
| --- | --- | --- |
| Redstone Interface (Vintage) | Vintage | 1 redstone, 1 glass lens, 1 Vintage etched board and 1 PVC sheet |
| Vintage Hub (switch box) | Vintage | 1 steel plate, 1 steel rod, 2 copper wires and 1 Vintage etched board |
| Pattern Encoder (Vintage) | Vintage | 1 Vintage etched board, 1 Vintage controller chip, 2 PVC sheets and 1 Floppy Drive |
| Network Gateway | Vintage | 1 Vintage etched board, 1 Vintage controller chip, 2 PVC sheets and 2 copper wires |
| Artisan ToneWorks | Legacy | 1 copper coil, 1 ferrite, 1 paper and 1 polycarbonate sheet |
| Redstone Interface (Legacy) | Legacy | 1 redstone, 1 glass lens, 1 Legacy etched board and 1 polycarbonate sheet |
| Hub (Legacy) | Legacy | 1 polycarbonate sheet, 1 Legacy etched board, 1 Legacy controller chip and 4 copper wires |
| Pattern Encoder (Legacy) | Legacy | 1 Legacy etched board, 1 Legacy controller chip, 2 polycarbonate sheets and 1 Internal CD Drive |
| Artisan Inspira 2.1 | Transition | 1 copper coil, 1 ferrite, 1 paper, 1 polycarbonate sheet and 2 copper wires |
| Artisan Inspira 2.1 Subwoofer | Transition | 2 copper coils, 2 ferrites, 2 paper, 2 polycarbonate sheets and 1 Transition etched board |
| Redstone Interface (Transition) | Transition | 1 redstone, 1 glass lens, 1 Transition etched board and 1 polycarbonate sheet |
| Hub (Transition) | Transition | 1 polycarbonate sheet, 1 Transition etched board, 1 Transition controller chip and 4 copper wires |
| Pattern Encoder (Transition) | Transition | 1 Transition etched board, 1 Transition controller chip, 2 polycarbonate sheets and 1 Internal DVD Drive |
| Artisan WattWorks T20 | Standard | 1 copper coil, 1 ferrite, 1 paper, 1 aluminium plate and 1 Standard etched board |
| Redstone Interface (Standard) | Standard | 1 redstone, 1 glass lens, 1 Standard etched board and 1 polycarbonate sheet |
| Hub (Standard) | Standard | 1 polycarbonate sheet, 1 Standard etched board, 1 Standard controller chip and 7 copper wires |
| Pattern Encoder (Standard) | Standard | 1 Standard etched board, 2 Standard controller chips, 2 polycarbonate sheets and 1 copper foil |
| Artisan Cobble | Advanced | 1 copper coil, 1 ferrite, 1 paper, 1 polycarbonate sheet and 1 Advanced etched board |
| Redstone Interface (Advanced) | Advanced | 1 redstone, 1 glass lens, 1 Advanced etched board and 1 polycarbonate sheet |
| Hub (Advanced) | Advanced | 1 aluminium plate, 1 Advanced etched board, 1 Advanced controller chip and 7 copper wires |
| Pattern Encoder (Advanced) | Advanced | 1 Advanced etched board, 1 Advanced controller chip, 2 polycarbonate sheets and 1 Internal Blu-ray Drive |

#### Writable media

The floppy disk is its film in a PVC case. A rewritable disc is the blank disc and its reflector, with the
phase-change layer the real ones have (silver for the CD-RW's, silver and indium for the DVD-RW's, germanium
for the BD-RE's); a DVD is two discs bonded. A USB stick is memory chips by its size, its controller, board,
case and plug. A tape is its film (PVC) and its magnetic coat (iron oxide on the reel and the DLT, metal
particles on the LTO-3, barium ferrite after) in a cartridge with, from the LTO, its memory chip. The blank
vinyl is PVC, as vinyl is, with its paper label. **Media pressed with their content** (a CD-ROM, a DVD-ROM, a
BD-ROM, an installer disc) **are never crafted**: they are found, bought and copied onto the blank media
below ([Survival](survival.md)).

| Item | Bench | Recipe |
| --- | --- | --- |
| Floppy Disk | Vintage | 1 floppy film and 1 PVC sheet |
| Tape Reel | Vintage | 2 PVC sheets and 1 iron dust |
| Blank Vinyl Record | Vintage | 2 PVC sheets and 1 paper |
| CD-RW | Legacy | 1 blank disc, 1 aluminium foil and 1 silver dust |
| DLT Tape | Legacy | 2 PVC sheets, 1 iron dust and 1 polycarbonate sheet |
| DVD-RW | Transition | 2 blank discs, 1 aluminium foil, 1 silver dust and 1 indium dust |
| LTO-3 Tape | Transition | 2 PVC sheets, 2 iron dust, 1 polycarbonate sheet and 1 Transition memory chip |
| Vaultis Pocket 8G | Standard | 1 Standard memory chip, 1 Standard controller chip, 1 Standard etched board, 1 polycarbonate sheet and 1 copper foil |
| Vaultis Pocket 16G | Standard | 2 Standard memory chips, 1 Standard controller chip, 1 Standard etched board, 1 polycarbonate sheet and 1 copper foil |
| Vaultis Pocket 32G (the stick of today) | Standard | 4 Standard memory chips, 1 Standard controller chip, 1 Standard etched board, 1 polycarbonate sheet and 2 copper foils |
| LTO-6 Tape | Standard | 2 PVC sheets, 1 ferrite, 1 polycarbonate sheet and 1 Standard memory chip |
| BD-RE | Advanced | 1 blank disc, 1 silver foil and 1 germanium dust |
| Vaultis Pocket 64G | Advanced | 1 Advanced memory chip, 1 Advanced controller chip, 1 Advanced etched board, 1 aluminium plate and 2 copper foils |
| LTO-9 Tape | Advanced | 2 PVC sheets, 2 ferrites, 1 polycarbonate sheet and 1 Advanced memory chip |

### The network

#### Cables

Every cable recipe gives 8. Each is what the real one has: the coaxials' braid (copper foil), more copper
in the later twisted pairs (their twists are tighter, more copper to the metre), the shielded ones' foil,
the long lines' armour (a steel rod), the direct-attach copper of the OSFP and the gold of its plugs. The
crafting cable carries redstone, the line's signal; a peripheral cable takes its era's plugs, tin in the
Vintage and gold after.

| Item | Bench | Recipe |
| --- | --- | --- |
| Thin Coaxial Cable | Vintage | 2 copper wires, 2 copper foils and 1 PVC sheet |
| Thick Coaxial Cable | Vintage | 4 copper wires, 4 copper foils and 2 PVC sheets |
| Telephone | Vintage | 2 copper wires and 1 PVC sheet |
| Crafting Cable | Vintage | 3 copper wires, 1 PVC sheet and 1 redstone |
| Vintage Peripheral Cable (DE-9, DB-25) | Vintage | 4 copper wires, 1 PVC sheet and 1 tin nugget |
| Ethernet Cable | Legacy | 4 copper wires and 1 PVC sheet |
| HBW Cable | Legacy | 10 copper wires, 2 copper foils and 2 PVC sheets |
| Leased Line | Legacy | 4 copper wires, 1 PVC sheet and 1 copper foil |
| Legacy Peripheral Cable (VGA, USB) | Legacy | 4 copper wires, 1 PVC sheet and 1 gold nugget |
| Cat 5e Cable | Transition | 5 copper wires and 1 PVC sheet |
| 10GBASE-CX4 Cable | Transition | 8 copper wires, 2 copper foils and 1 PVC sheet |
| T3 Line | Transition | 1 copper wire, 2 copper foils and 1 PVC sheet |
| InfiniBand Cable | Transition | 8 copper wires, 4 copper foils and 1 PVC sheet |
| Transition Peripheral Cable (DVI, USB) | Transition | 5 copper wires, 1 PVC sheet and 1 gold nugget |
| Gigabit Ethernet Cable | Standard | 6 copper wires and 1 PVC sheet |
| Fibre Optic Cable | Standard | 4 optical fibres and 1 PVC sheet |
| VLDC Cable | Standard | 4 optical fibres, 1 PVC sheet and 1 steel rod |
| High Compute Cable | Standard | 8 optical fibres and 1 PVC sheet |
| Peripheral Cable (HDMI, USB 3) | Standard | 6 copper wires, 1 PVC sheet, 1 gold nugget and 1 copper foil |
| Cat 6a Cable | Advanced | 6 copper wires, 1 PVC sheet and 1 copper foil |
| OM5 Fibre Cable | Advanced | 6 optical fibres and 1 PVC sheet |
| Dark Fibre Cable | Advanced | 8 optical fibres, 1 PVC sheet and 1 steel rod |
| OSFP Cable | Advanced | 16 copper wires, 8 copper foils, 2 PVC sheets and 1 gold nugget |
| Advanced Peripheral Cable (DisplayPort, USB-C) | Advanced | 6 copper wires, 1 PVC sheet and 2 gold nuggets |

#### Routers, repeaters and the Server Router

A router is its box, its board, 2 controller chips, a memory chip (the routing table) and its ports (copper
wires); an optical router is of aluminium, with the fibre's lasers and the fibre; a repeater one controller and
two ports. A Server Router is a steel box with its board, the table's memory, its six faces' ports and one
controller for every 4 racks it serves (4 in the Legacy, 8 in the Transition, 16 in the Standard, 32 in the
Advanced).

| Item | Bench | Recipe |
| --- | --- | --- |
| Router (Vintage) | Vintage | 1 PVC sheet, 1 Vintage etched board, 2 Vintage controller chips, 1 Vintage memory chip and 4 copper wires |
| Repeater (Vintage) | Vintage | 1 PVC sheet, 1 Vintage etched board, 1 Vintage controller chip and 2 copper wires |
| Router (Legacy) | Legacy | 1 polycarbonate sheet, 1 Legacy etched board, 2 Legacy controller chips, 1 Legacy memory chip and 4 copper wires |
| Repeater (Legacy) | Legacy | 1 polycarbonate sheet, 1 Legacy etched board, 1 Legacy controller chip and 2 copper wires |
| Server Router (Legacy) | Legacy | 2 steel plates, 1 Legacy etched board, 1 Legacy controller chip, 1 Legacy memory chip and 6 copper wires |
| Router (Transition) | Transition | 1 polycarbonate sheet, 1 Transition etched board, 2 Transition controller chips, 1 Transition memory chip and 4 copper wires |
| Repeater (Transition) | Transition | 1 polycarbonate sheet, 1 Transition etched board, 1 Transition controller chip and 2 copper wires |
| Server Router (Transition) | Transition | 2 steel plates, 1 Transition etched board, 2 Transition controller chips, 1 Transition memory chip and 6 copper wires |
| Router (Standard) | Standard | 1 polycarbonate sheet, 1 Standard etched board, 2 Standard controller chips, 1 Standard memory chip and 4 copper wires |
| Repeater (Standard) | Standard | 1 polycarbonate sheet, 1 Standard etched board, 1 Standard controller chip and 2 copper wires |
| Optical Router (Standard) | Standard | 1 aluminium plate, 1 Standard etched board, 2 Standard controller chips, 1 Standard memory chip, 2 gallium arsenide laser diodes and 2 optical fibres |
| Server Router (Standard) | Standard | 2 steel plates, 1 Standard etched board, 4 Standard controller chips, 1 Standard memory chip and 6 copper wires |
| Router (Advanced) | Advanced | 1 polycarbonate sheet, 1 Advanced etched board, 2 Advanced controller chips, 1 Advanced memory chip and 4 copper wires |
| Repeater (Advanced) | Advanced | 1 polycarbonate sheet, 1 Advanced etched board, 1 Advanced controller chip and 2 copper wires |
| Optical Router (Advanced) | Advanced | 1 aluminium plate, 1 Advanced etched board, 2 Advanced controller chips, 1 Advanced memory chip, 2 gallium arsenide laser diodes and 2 optical fibres |
| Server Router (Advanced) | Advanced | 2 steel plates, 1 Advanced etched board, 8 Advanced controller chips, 1 Advanced memory chip and 6 copper wires |

#### Storage and the crafting network

Each with its box, its board and its controller: the Import Bus pulls with a motor; the Export Bus pushes with
a motor and its ejector (a steel rod); the External Storage Bus reads an inventory as a disk (the era's drive
connector); the Crafting Interface keeps its machine's patterns, a memory chip for every 3 patterns it holds.
The Crafting Input Router and the Receiving Bus serve every era and are made once, in the Vintage.

| Item | Bench | Recipe |
| --- | --- | --- |
| Import Bus (Vintage) | Vintage | 1 PVC sheet, 1 Vintage etched board, 1 Vintage controller chip and 1 electric motor |
| Export Bus (Vintage) | Vintage | 1 PVC sheet, 1 Vintage etched board, 1 Vintage controller chip, 1 electric motor and 1 steel rod |
| External Storage Bus (Vintage) | Vintage | 1 PVC sheet, 1 Vintage etched board, 1 Vintage controller chip and 1 IDE Header |
| Crafting Interface (Vintage) | Vintage | 1 PVC sheet, 1 Vintage etched board, 1 Vintage controller chip and 1 Vintage memory chip |
| Crafting Input Router | Vintage | 1 PVC sheet, 1 Vintage etched board, 1 Vintage controller chip, 1 steel rod and 1 redstone |
| Crafting Receiving Bus | Vintage | 1 PVC sheet, 1 Vintage etched board, 1 Vintage controller chip, 1 electric motor and 1 redstone |
| Import Bus (Legacy) | Legacy | 1 polycarbonate sheet, 1 Legacy etched board, 1 Legacy controller chip and 1 electric motor |
| Export Bus (Legacy) | Legacy | 1 polycarbonate sheet, 1 Legacy etched board, 1 Legacy controller chip, 1 electric motor and 1 steel rod |
| External Storage Bus (Legacy) | Legacy | 1 polycarbonate sheet, 1 Legacy etched board, 1 Legacy controller chip and 1 IDE Header |
| Crafting Interface (Legacy) | Legacy | 1 polycarbonate sheet, 1 Legacy etched board, 1 Legacy controller chip and 2 Legacy memory chips |
| Import Bus (Transition) | Transition | 1 polycarbonate sheet, 1 Transition etched board, 1 Transition controller chip and 1 electric motor |
| Export Bus (Transition) | Transition | 1 polycarbonate sheet, 1 Transition etched board, 1 Transition controller chip, 1 electric motor and 1 steel rod |
| External Storage Bus (Transition) | Transition | 1 polycarbonate sheet, 1 Transition etched board, 1 Transition controller chip and 1 SATA Port |
| Crafting Interface (Transition) | Transition | 1 polycarbonate sheet, 1 Transition etched board, 1 Transition controller chip and 3 Transition memory chips |
| Import Bus (Standard) | Standard | 1 polycarbonate sheet, 1 Standard etched board, 1 Standard controller chip and 1 electric motor |
| Export Bus (Standard) | Standard | 1 polycarbonate sheet, 1 Standard etched board, 1 Standard controller chip, 1 electric motor and 1 steel rod |
| External Storage Bus (Standard) | Standard | 1 polycarbonate sheet, 1 Standard etched board, 1 Standard controller chip and 1 SATA Port |
| Crafting Interface (Standard) | Standard | 1 polycarbonate sheet, 1 Standard etched board, 1 Standard controller chip and 3 Standard memory chips |
| Import Bus (Advanced) | Advanced | 1 polycarbonate sheet, 1 Advanced etched board, 1 Advanced controller chip and 1 electric motor |
| Export Bus (Advanced) | Advanced | 1 polycarbonate sheet, 1 Advanced etched board, 1 Advanced controller chip, 1 electric motor and 1 steel rod |
| External Storage Bus (Advanced) | Advanced | 1 polycarbonate sheet, 1 Advanced etched board, 1 Advanced controller chip and 1 SATA Port |
| Crafting Interface (Advanced) | Advanced | 1 polycarbonate sheet, 1 Advanced etched board, 1 Advanced controller chip and 4 Advanced memory chips |

#### Function cards

A card is the spec's expansion card: the etched board, 4 ceramic capacitors, its edge (as many copper foils
as its slot has) and its plating, with its chips on top. The Crafting Card takes a controller for every
thread and a memory chip for every 25 recipes it keeps; the personal-use cards (from the Legacy) what does
their station's work (the Crafting Table Card 2 memory chips, its recipes; the Furnace Card its heater, a
copper coil; the Enchanting Card lapis lazuli; the Anvil Card a steel plate); a Cluster Interface Card a
controller for every lane and the port its line plugs into; the Vaultis Array two controllers, the Vaultis
Cache one and its cache memory; the Optical Network Card the fibre's lasers and the fibre; a Phi, as a
processor is made, the chips of its own die (MIC, 1 for every 8 cores, each next model one more) and 8
memory chips; a WAN Interface Card what its line needs (the modem's line transformer, the T1's two, the
T3's controllers and braid, the lasers and fibre of the VLDC and the Optical Transport); the Network Anchor
Card a controller and 3 memory chips, the chunks it keeps.

| Item | Bench | Recipe |
| --- | --- | --- |
| Crafting Card ISA | Vintage | 1 Vintage etched board, 4 ceramic capacitors, 4 copper foils, 1 tin nugget, 1 Vintage controller chip and 1 Vintage memory chip |
| Serial Console Card | Vintage | 1 Vintage etched board, 4 ceramic capacitors, 5 copper foils, 1 tin nugget, 1 Vintage controller chip and 1 copper wire |
| Vaultis Array (Vintage) | Vintage | 1 Vintage etched board, 4 ceramic capacitors, 4 copper foils, 1 tin nugget and 2 Vintage controller chips |
| Vaultis Cache (Vintage) | Vintage | 1 Vintage etched board, 4 ceramic capacitors, 4 copper foils, 1 tin nugget, 1 Vintage controller chip and 2 Vintage memory chips |
| Modem Card (WAN) | Vintage | 1 Vintage etched board, 4 ceramic capacitors, 4 copper foils, 1 tin nugget, 1 Vintage controller chip and 1 transformer |
| Network Anchor Card (Vintage) | Vintage | 1 Vintage etched board, 4 ceramic capacitors, 4 copper foils, 1 tin nugget, 1 Vintage controller chip and 3 Vintage memory chips |
| Crafting Card PCI | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 5 copper foils, 1 gold nugget, 2 Legacy controller chips and 1 Legacy memory chip |
| Crafting Table Card | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Legacy controller chip and 2 Legacy memory chips |
| Furnace Card | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Legacy controller chip and 1 copper coil |
| Enchanting Card | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Legacy controller chip and 1 lapis lazuli |
| Anvil Card | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Legacy controller chip and 1 steel plate |
| Management NIC | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 2 Legacy controller chips and 1 copper wire |
| Vaultis Array (Legacy) | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 5 copper foils, 1 gold nugget and 2 Legacy controller chips |
| Vaultis Cache (Legacy) | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 5 copper foils, 1 gold nugget, 1 Legacy controller chip and 2 Legacy memory chips |
| T1 Card (WAN) | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 5 copper foils, 1 gold nugget, 1 Legacy controller chip and 2 transformers |
| Network Anchor Card (Legacy) | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 5 copper foils, 1 gold nugget, 1 Legacy controller chip and 3 Legacy memory chips |
| Crafting Card | Transition | 1 Transition etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 2 Transition controller chips and 3 Transition memory chips |
| Crafting Card T3 | Transition | 1 Transition etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 4 Transition controller chips and 4 Transition memory chips |
| Vaultis Array (Transition) | Transition | 1 Transition etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget and 2 Transition controller chips |
| Vaultis Cache (Transition) | Transition | 1 Transition etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Transition controller chip and 2 Transition memory chips |
| T3 Card (WAN) | Transition | 1 Transition etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 2 Transition controller chips, 1 transformer and 1 copper wire |
| Network Anchor Card (Transition) | Transition | 1 Transition etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Transition controller chip and 3 Transition memory chips |
| Crafting Card PCI-e 3.0 | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 6 Standard controller chips and 5 Standard memory chips |
| Fabric Host Adapter | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 4 Standard controller chips and 1 copper wire |
| Vaultis Array (Standard) | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget and 2 Standard controller chips |
| Vaultis Cache (Standard) | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Standard controller chip and 4 Standard memory chips |
| Optical Network Card | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Standard controller chip, 2 gallium arsenide laser diodes and 2 optical fibres |
| Integra Phi 5100 | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 8 Standard MIC processor chips and 8 Standard memory chips |
| Integra Phi 7120 | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 9 Standard MIC processor chips and 8 Standard memory chips |
| Integra Phi 7290 | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 10 Standard MIC processor chips and 8 Standard memory chips |
| Integra Phi 9000 | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 12 Standard MIC processor chips and 8 Standard memory chips |
| VLDC Card (WAN) | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 2 Standard controller chips, 2 gallium arsenide laser diodes and 2 optical fibres |
| Network Anchor Card (Standard) | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Standard controller chip and 3 Standard memory chips |
| Crafting Card T4 | Advanced | 1 Advanced etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 8 Advanced controller chips and 5 Advanced memory chips |
| Fabric DPU | Advanced | 1 Advanced etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 8 Advanced controller chips and 1 copper wire |
| Vaultis Array (Advanced) | Advanced | 1 Advanced etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget and 2 Advanced controller chips |
| Vaultis Cache (Advanced) | Advanced | 1 Advanced etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Advanced controller chip and 4 Advanced memory chips |
| Optical Transport Card (WAN) | Advanced | 1 Advanced etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 2 Advanced controller chips, 4 gallium arsenide laser diodes and 4 optical fibres |
| Network Anchor Card (Advanced) | Advanced | 1 Advanced etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Advanced controller chip and 3 Advanced memory chips |

### Power and cooling

#### Fans and coolers

The case fan of each era (80, 80, 92, 120 and 120 mm) is the fan every part with one takes. It is a motor and
its blades, PVC in the Vintage and polycarbonate after; the bigger fan takes more plastic, and the Advanced's
carries its light ring (an LED). The stock cooler is an aluminium plate in the Vintage, with a fan and thermal
paste from the Legacy and a copper rod from the Transition; the tower cooler 4 aluminium sheets, 2 copper rods
(the heat pipes), a fan and thermal paste; the all-in-one MF AquaLoop a copper plate, the pump (a motor), the
radiator (4 aluminium sheets on the 240, 6 on the 360), 2 or 3 fans, the hose (PVC), its water (a water bottle, the
game's potion of water, its glass going in with it, about the 250 mB it holds) and thermal paste. The Russet Pros'
heat sinks, Quince's own, are passive, the case's fans blowing through them: no fan of their own, and more aluminium
and heat pipes than the era's tower cooler for their size.

| Item | Bench | Recipe |
| --- | --- | --- |
| Quince Heat Sink (Russet Pro, Transition) | Transition | 4 aluminium sheets, 2 copper rods and 1 thermal paste |
| Quince Heat Sink (Russet Pro, Standard) | Standard | 6 aluminium sheets, 4 copper rods and 1 thermal paste |
| Vintage Case Fan, 80 mm | Vintage | 1 electric motor and 1 PVC sheet |
| Stock Cooler (Vintage) | Vintage | 1 aluminium plate |
| Legacy Case Fan, 80 mm | Legacy | 1 electric motor and 1 polycarbonate sheet |
| Stock Cooler (Legacy) | Legacy | 1 aluminium plate, 1 Legacy case fan and 1 thermal paste |
| Transition Case Fan, 92 mm | Transition | 1 electric motor and 2 polycarbonate sheets |
| Stock Cooler (Transition) | Transition | 1 aluminium plate, 1 Transition case fan, 1 thermal paste and 1 copper rod |
| Standard Case Fan, 120 mm | Standard | 1 electric motor and 3 polycarbonate sheets |
| Stock Cooler (Standard) | Standard | 1 aluminium plate, 1 Standard case fan, 1 thermal paste and 1 copper rod |
| Tower Cooler (Standard) | Standard | 4 aluminium sheets, 2 copper rods, 1 Standard case fan and 1 thermal paste |
| Nitrogen Pot | Transition | 6 copper plates, 2 polycarbonate sheets and 1 thermal paste |
| Nitrogen Dewar | Transition | 8 steel sheets, 1 polycarbonate sheet and 1 copper plate |
| MF AquaLoop 240 (Standard) | Standard | 1 copper plate, 1 electric motor, 4 aluminium sheets, 2 Standard case fans, 1 PVC sheet, 1 water bottle and 1 thermal paste |
| MF AquaLoop 360 (Standard) | Standard | 1 copper plate, 1 electric motor, 6 aluminium sheets, 3 Standard case fans, 1 PVC sheet, 1 water bottle and 1 thermal paste |
| Advanced Case Fan, 120 mm | Advanced | 1 electric motor, 3 polycarbonate sheets and 1 LED |
| Stock Cooler (Advanced) | Advanced | 1 aluminium plate, 1 Advanced case fan, 1 thermal paste and 1 copper rod |
| Tower Cooler (Advanced) | Advanced | 4 aluminium sheets, 2 copper rods, 1 Advanced case fan and 1 thermal paste |
| MF AquaLoop 240 (Advanced) | Advanced | 1 copper plate, 1 electric motor, 4 aluminium sheets, 2 Advanced case fans, 1 PVC sheet, 1 water bottle and 1 thermal paste |
| MF AquaLoop 360 (Advanced) | Advanced | 1 copper plate, 1 electric motor, 6 aluminium sheets, 3 Advanced case fans, 1 PVC sheet, 1 water bottle and 1 thermal paste |

#### UPSes and their batteries

A UPS is what a real one is: its steel box (3 plates for the 1500), its board and controller (the charger,
the screen and the button), its inverter, built as a power supply's (a transformer for every 300 W it
carries), its lead-acid batteries (one 12 V, 7 Ah block, about 300 kJ, for every 300 kJ it holds) and its
outlets and inlet (4 copper wires). The battery comes from the Electrolytic Cell ([Survival](survival.md)).

| Item | Bench | Recipe |
| --- | --- | --- |
| MF PowerGuard 300 (Vintage) | Vintage | 2 steel plates, 1 Vintage etched board, 1 Vintage controller chip, 1 transformer, 1 lead-acid battery and 4 copper wires |
| MF PowerGuard 300 (Legacy) | Legacy | 2 steel plates, 1 Legacy etched board, 1 Legacy controller chip, 1 transformer, 1 lead-acid battery and 4 copper wires |
| MF PowerGuard 500 (Transition) | Transition | 2 steel plates, 1 Transition etched board, 1 Transition controller chip, 2 transformers, 1 lead-acid battery and 4 copper wires |
| MF PowerGuard 800 (Standard) | Standard | 2 steel plates, 1 Standard etched board, 1 Standard controller chip, 3 transformers, 2 lead-acid batteries and 4 copper wires |
| MF PowerGuard 1500 (Advanced) | Advanced | 3 steel plates, 1 Advanced etched board, 1 Advanced controller chip, 5 transformers, 5 lead-acid batteries and 4 copper wires |

#### The power and cooling rack units

Each is 2 steel plates for its 1U and what it needs: the Rack UPS a UPS's parts for 3 kW and 2.7 MJ; a UPS
Battery Expansion its 9 batteries, the controller that watches them and its link to the UPS; the PDU its
metering board, a current transformer and 8 outlets; the Cooling Unit an air conditioner, its compressor (a
motor), its loop (2 copper pipes) and 2 fans. The **Vent Panel** has no electronics in it: it is one item for
every era, made at the Crafting Table, and takes the colour of the rack it is in: `SP St SP`, the 1U's ears (steel
plates) and the perforated face (a steel sheet).

| Item | Bench | Recipe |
| --- | --- | --- |
| Rack UPS (Vintage) | Vintage | 2 steel plates, 1 Vintage etched board, 1 Vintage controller chip, 10 transformers, 9 lead-acid batteries and 4 copper wires |
| UPS Battery Expansion (Vintage) | Vintage | 2 steel plates, 9 lead-acid batteries, 1 Vintage controller chip and 2 copper wires |
| PDU (Vintage) | Vintage | 2 steel plates, 1 Vintage etched board, 1 Vintage controller chip, 1 transformer and 8 copper wires |
| Cooling Unit (Vintage) | Vintage | 2 steel plates, 1 Vintage etched board, 1 Vintage controller chip, 2 Vintage case fans, 1 electric motor and 2 copper pipes |
| Rack UPS (Legacy) | Legacy | 2 steel plates, 1 Legacy etched board, 1 Legacy controller chip, 10 transformers, 9 lead-acid batteries and 4 copper wires |
| UPS Battery Expansion (Legacy) | Legacy | 2 steel plates, 9 lead-acid batteries, 1 Legacy controller chip and 2 copper wires |
| PDU (Legacy) | Legacy | 2 steel plates, 1 Legacy etched board, 1 Legacy controller chip, 1 transformer and 8 copper wires |
| Cooling Unit (Legacy) | Legacy | 2 steel plates, 1 Legacy etched board, 1 Legacy controller chip, 2 Legacy case fans, 1 electric motor and 2 copper pipes |
| Rack UPS (Transition) | Transition | 2 steel plates, 1 Transition etched board, 1 Transition controller chip, 10 transformers, 9 lead-acid batteries and 4 copper wires |
| UPS Battery Expansion (Transition) | Transition | 2 steel plates, 9 lead-acid batteries, 1 Transition controller chip and 2 copper wires |
| PDU (Transition) | Transition | 2 steel plates, 1 Transition etched board, 1 Transition controller chip, 1 transformer and 8 copper wires |
| Cooling Unit (Transition) | Transition | 2 steel plates, 1 Transition etched board, 1 Transition controller chip, 2 Transition case fans, 1 electric motor and 2 copper pipes |
| Rack UPS (Standard) | Standard | 2 steel plates, 1 Standard etched board, 1 Standard controller chip, 10 transformers, 9 lead-acid batteries and 4 copper wires |
| UPS Battery Expansion (Standard) | Standard | 2 steel plates, 9 lead-acid batteries, 1 Standard controller chip and 2 copper wires |
| PDU (Standard) | Standard | 2 steel plates, 1 Standard etched board, 1 Standard controller chip, 1 transformer and 8 copper wires |
| Cooling Unit (Standard) | Standard | 2 steel plates, 1 Standard etched board, 1 Standard controller chip, 2 Standard case fans, 1 electric motor and 2 copper pipes |
| Rack UPS (Advanced) | Advanced | 2 steel plates, 1 Advanced etched board, 1 Advanced controller chip, 10 transformers, 9 lead-acid batteries and 4 copper wires |
| UPS Battery Expansion (Advanced) | Advanced | 2 steel plates, 9 lead-acid batteries, 1 Advanced controller chip and 2 copper wires |
| PDU (Advanced) | Advanced | 2 steel plates, 1 Advanced etched board, 1 Advanced controller chip, 1 transformer and 8 copper wires |
| Cooling Unit (Advanced) | Advanced | 2 steel plates, 1 Advanced etched board, 1 Advanced controller chip, 2 Advanced case fans, 1 electric motor and 2 copper pipes |

### Teracoin's hardware

An ASIC is built as the real one: three hashboards (etched boards) of Blockwright's hashing chips of its era,
the control board's controller, its fans and its power supply inside (a transformer for every 300 W it draws,
1,400 and 3,200 W), in an aluminium case. A 3D printer is the real one's parts: the Prosa an aluminium frame,
smooth rods, five stepper motors, its heater (a copper coil), the spring steel sheet and its screen; the Rattan
a closed steel box with its glass door, four steppers, the belt that is its bed (PVC), its heater and its
light. Each is made at its era's bench ([Teracoin](teracoin.md)).

| Item | Bench | Recipe |
| --- | --- | --- |
| Blockwright Forge S1 | Standard | 2 aluminium plates, 3 Standard etched boards, 12 Standard Blockwright hashing chips, 1 Standard controller chip, 2 Standard case fans, 5 transformers and 4 copper wires |
| Prosa i3 MK3 | Standard | 2 aluminium plates, 4 steel rods, 5 electric motors, 1 Standard etched board, 1 Standard controller chip, 1 copper coil, 1 steel plate and 1 liquid crystal screen |
| Blockwright Forge A2 | Advanced | 2 aluminium plates, 3 Advanced etched boards, 16 Advanced Blockwright hashing chips, 1 Advanced controller chip, 4 Advanced case fans, 11 transformers and 4 copper wires |
| Rattan Lab X1 | Advanced | 4 steel plates, 2 glass panes, 4 electric motors, 1 PVC sheet, 1 Advanced etched board, 1 Advanced controller chip, 1 copper coil and 1 LED |

### Wireless and the portables

An access point is its board, its radio (a controller; two on the dual-band ones), its antennas (two and three
outside on the desk ones, four and eight inside the ceiling ones, as 802.11ac and Wi-Fi 6 had), its case, its
light, the ceiling ones' mounting plate, and its two lines, data and energy. A Wi-Fi card is the card base,
PCI in the Legacy and PCI Express x1 after, with its radio and antennas; the Advanced's carries Bluetooth, a
second controller. A dock is its board, its charger (a controller and a transformer), its lines and its body:
a PVC cradle, a polycarbonate base, an aluminium stand with its lamp, a wireless stand whose charging coil is a
copper coil. The Hightide Pocket Pro's memory card is made at the Transition bench.

| Item | Bench | Recipe |
| --- | --- | --- |
| Wireless Access Point, 802.11b/g | Legacy | 1 Legacy etched board, 1 Legacy controller chip, 2 antennas, 1 PVC sheet and 2 copper wires |
| Wi-Fi Card | Legacy | 1 Legacy etched board, 4 ceramic capacitors, 5 copper foils, 1 gold nugget, 1 Legacy controller chip and 1 antenna |
| Mobile Device Charging Dock | Legacy | 1 Legacy etched board, 1 Legacy controller chip, 1 transformer, 2 copper wires and 1 PVC sheet |
| Wireless Access Point, 802.11n | Transition | 1 Transition etched board, 1 Transition controller chip, 3 antennas, 1 polycarbonate sheet and 2 copper wires |
| Wi-Fi Card | Transition | 1 Transition etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Transition controller chip and 3 antennas |
| Mobile Device Charging Dock | Transition | 1 Transition etched board, 1 Transition controller chip, 1 transformer, 2 copper wires and 1 polycarbonate sheet |
| Memory Card, 2 GB (Hightide Pocket Pro) | Transition | 2 Transition memory chips, 1 Transition controller chip, 1 Transition etched board, 1 polycarbonate sheet and 1 copper foil |
| Wireless Access Point, 802.11ac | Standard | 1 Standard etched board, 2 Standard controller chips, 4 antennas, 1 polycarbonate sheet, 1 LED, 1 steel plate and 2 copper wires |
| Wi-Fi Card | Standard | 1 Standard etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Standard controller chip and 3 antennas |
| Mobile Device Charging Dock | Standard | 1 Standard etched board, 1 Standard controller chip, 1 transformer, 2 copper wires, 1 aluminium plate and 1 LED |
| Wireless Access Point, Wi-Fi 6 | Advanced | 1 Advanced etched board, 2 Advanced controller chips, 8 antennas, 1 polycarbonate sheet, 2 LEDs, 1 steel plate and 2 copper wires |
| Wi-Fi Card + Bluetooth | Advanced | 1 Advanced etched board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 2 Advanced controller chips and 2 antennas |
| Mobile Device Charging Dock | Advanced | 1 Advanced etched board, 1 Advanced controller chip, 1 transformer, 2 copper wires, 1 polycarbonate sheet, 1 LED and 1 copper coil |

A **portable** is the real device's parts, by the hardware of each one ([Wireless](wireless.md)): its chip,
its maker's die of its era (Hightide, Quince qA, Motoroller MX, Sunsung Exo; the qPad Pro the Quince Q1), a
faster model of the same die one chip more; its memory, the memory chips its era's density holds (32 MB in the
Legacy, 128 MB in the Transition, 1 GB in the Standard, 4 GB in the Advanced), and its flash, one memory chip
and one more for every bigger size of its era; the etched board; the screen of its era (two on a tablet) under
its touch layer, an indium tin oxide foil; its lithium-ion cells (two on a tablet); its antennas (the PDA's
Wi-Fi; the phone's network, Wi-Fi and GPS; the tablet's Wi-Fi and GPS); the camera's lens on the phones and
tablets; and its case, PVC, polycarbonate, aluminium, or the qPhone X's steel.

| Item | Bench | Recipe |
| --- | --- | --- |
| Hightide Pocket | Legacy | 1 Legacy Hightide chip, 3 Legacy memory chips, 1 Legacy etched board, 1 liquid crystal screen, 1 indium tin oxide foil, 1 lithium-ion cell, 1 antenna and 1 PVC sheet |
| Hightide Pocket Pro | Transition | 1 Transition Hightide chip, 2 Transition memory chips, 1 Transition etched board, 1 liquid crystal screen, 1 indium tin oxide foil, 1 lithium-ion cell, 1 antenna and 1 polycarbonate sheet |
| qPhone | Transition | 1 Transition Quince qA chip, 3 Transition memory chips, 1 Transition etched board, 1 liquid crystal screen, 1 indium tin oxide foil, 1 lithium-ion cell, 3 antennas, 1 glass lens and 1 aluminium plate |
| Motoroller Landmark | Transition | 1 Transition Motoroller MX chip, 5 Transition memory chips, 1 Transition etched board, 1 liquid crystal screen, 1 indium tin oxide foil, 1 lithium-ion cell, 3 antennas, 1 glass lens and 1 polycarbonate sheet |
| qPhone 5 | Standard | 1 Standard Quince qA chip, 3 Standard memory chips, 1 Standard etched board, 1 LED screen, 1 indium tin oxide foil, 1 lithium-ion cell, 3 antennas, 1 glass lens and 1 aluminium plate |
| Hightide Wave | Standard | 1 Standard Hightide chip, 4 Standard memory chips, 1 Standard etched board, 1 LED screen, 1 indium tin oxide foil, 1 lithium-ion cell, 3 antennas, 1 glass lens and 1 aluminium plate |
| qPad Air | Standard | 2 Standard Quince qA chips, 5 Standard memory chips, 1 Standard etched board, 2 LED screens, 1 indium tin oxide foil, 2 lithium-ion cells, 2 antennas, 1 glass lens and 2 aluminium plates |
| Sunsung Nebula Tab | Standard | 1 Standard Sunsung Exo chip, 2 Standard memory chips, 1 Standard etched board, 2 LED screens, 1 indium tin oxide foil, 2 lithium-ion cells, 2 antennas, 1 glass lens and 2 polycarbonate sheets |
| qPhone X | Advanced | 1 Advanced Quince qA chip, 2 Advanced memory chips, 1 Advanced etched board, 1 self-lit panel, 1 indium tin oxide foil, 1 lithium-ion cell, 3 antennas, 1 glass lens and 1 steel plate |
| Sunsung Nebula S10 | Advanced | 1 Advanced Sunsung Exo chip, 4 Advanced memory chips, 1 Advanced etched board, 1 self-lit panel, 1 indium tin oxide foil, 1 lithium-ion cell, 3 antennas, 1 glass lens and 1 aluminium plate |
| qPad Pro | Advanced | 1 Quince Q1 processor chip, 5 Advanced memory chips, 1 Advanced etched board, 2 self-lit panels, 1 indium tin oxide foil, 2 lithium-ion cells, 2 antennas, 1 glass lens and 2 aluminium plates |
| Sunsung Nebula Tab S7 | Advanced | 2 Advanced Sunsung Exo chips, 4 Advanced memory chips, 1 Advanced etched board, 2 self-lit panels, 1 indium tin oxide foil, 2 lithium-ion cells, 2 antennas, 1 glass lens and 2 aluminium plates |

### Books and the villagers' job sites

- **The Guide to Operations** is a binder, as the first computers' manuals were, made at the Crafting Table from
  the Vintage on: `PVC P / SR P / PVC P`, the PVC covers, the rings (a steel rod) and the pages.
- **The books of the systems and the languages** (the Frames Resource Kit, the Linux Desk Reference, Linux by
  Hand, the Daemon Handbook, Secure by Default, Learning IQL, the Book of Sigma, The Wireless Handbook, the
  BorderLink Administrator's Guide) are printed by the Large Scale Printer, as every
  book is, 3 paper each, from the help of a computer whose system has them ([Manuals](manuals.md)). They also
  turn up in libraries, offices and universities. The Technical Reference is J's Core's.
- **The job sites**, as vanilla's: two things of the trade on 4 planks of any wood. The Programmer's Desk is
  `FD P / Pl Pl / Pl Pl`, the floppy disk and the sheet of code on it;
  the Repair Bench is `So Fe / Pl Pl / Pl Pl`, the solder and the iron of its tools.

### The Mainframe modules and the makers' Mainframes

Each Mainframe style has its own modules, on a cabinet whose front is that Mainframe's own bezel. The memory and the cards go in by the player, as in a computer.

| Thing | Where | What it takes |
| --- | --- | --- |
| Mainframe Module Connector | Vintage bench | 1 steel plate, 6 copper wires and 2 ceramic capacitors |
| Console Keyboard | Vintage bench | 1 Vintage etched board, 3 polycarbonate sheets, 2 copper wires and 1 steel plate |
| Starflare Mainframe Bezel | Injection Moulder | 2 polycarbonate sheets, on its Mould: Starflare Mainframe Bezel |
| Starflare Mainframe | Vintage bench | 12 steel plates, 4 aluminium plates, 4 Vintage case fans, 2 Vintage etched boards, 8 copper wires and 1 Starflare Mainframe Bezel |
| Hyperdome Mainframe Bezel | Injection Moulder | 2 polycarbonate sheets, on its Mould: Hyperdome Mainframe Bezel |
| Hyperdome Mainframe | Legacy bench | 12 steel plates, 4 aluminium plates, 4 Legacy case fans, 2 Legacy etched boards, 8 copper wires and 1 Hyperdome Mainframe Bezel |
| Hyperdome 2 Mainframe Bezel | Injection Moulder | 2 polycarbonate sheets, on its Mould: Hyperdome 2 Mainframe Bezel |
| Hyperdome 2 Mainframe | Transition bench | 12 steel plates, 4 aluminium plates, 4 Transition case fans, 2 Transition etched boards, 8 copper wires and 1 Hyperdome 2 Mainframe Bezel |
| Vintage Module Cabinet | Vintage bench | 6 steel plates, 2 aluminium plates, 1 Vintage case fan, 1 Mainframe Module Connector and 1 bezel vintage mainframe |
| Vintage I/O Module | Vintage bench | 1 Vintage Module Cabinet, 1 floppy drive, 1 peripheral port and 1 Vintage etched board |
| Vintage Console Module | Vintage bench | 1 Vintage Module Cabinet, 1 Vintage monitor, 1 Console Keyboard and 1 Vintage controller chip |
| Vintage Storage Module | Vintage bench | 1 Vintage Module Cabinet, 1 Vintage etched board, 4 steel plates, 2 Vintage controller chips and 6 copper wires |
| Vintage Card Expansion Module | Vintage bench | 1 Vintage Module Cabinet, 2 Vintage etched boards, 2 Vintage controller chips and 2 Vintage case fans |
| Vintage Power Module | Vintage bench | 1 Vintage Module Cabinet, 4 lead acid batteries, 2 transformers, 1 Vintage controller chip and 4 copper wires |
| Vintage Tape Library Module | Vintage bench | 1 Vintage Module Cabinet, 2 electric motors, 2 magnetic heads, 1 Vintage etched board and 1 Vintage controller chip |
| Vintage Memory Expansion Module | Vintage bench | 1 Vintage Module Cabinet, 4 Vintage etched boards, 2 Vintage controller chips and 4 steel plates |
| Legacy Module Cabinet | Legacy bench | 6 steel plates, 2 aluminium plates, 1 Legacy case fan, 1 Mainframe Module Connector and 1 bezel legacy mainframe |
| Legacy I/O Module | Legacy bench | 1 Legacy Module Cabinet, 1 cd drive, 1 peripheral port and 1 Legacy etched board |
| Legacy Console Module | Legacy bench | 1 Legacy Module Cabinet, 1 Legacy monitor, 1 Console Keyboard and 1 Legacy controller chip |
| Legacy Storage Module | Legacy bench | 1 Legacy Module Cabinet, 1 Legacy etched board, 4 steel plates, 2 Legacy controller chips and 6 copper wires |
| Legacy Card Expansion Module | Legacy bench | 1 Legacy Module Cabinet, 2 Legacy etched boards, 2 Legacy controller chips and 2 Legacy case fans |
| Legacy Power Module | Legacy bench | 1 Legacy Module Cabinet, 4 lead acid batteries, 2 transformers, 1 Legacy controller chip and 4 copper wires |
| Legacy Tape Library Module | Legacy bench | 1 Legacy Module Cabinet, 2 electric motors, 2 magnetic heads, 1 Legacy etched board and 1 Legacy controller chip |
| Legacy Memory Expansion Module | Legacy bench | 1 Legacy Module Cabinet, 4 Legacy etched boards, 2 Legacy controller chips and 4 steel plates |
| Transition Module Cabinet | Transition bench | 6 steel plates, 2 aluminium plates, 1 Transition case fan, 1 Mainframe Module Connector and 1 bezel transition mainframe |
| Transition I/O Module | Transition bench | 1 Transition Module Cabinet, 1 dvd drive, 1 peripheral port and 1 Transition etched board |
| Transition Console Module | Transition bench | 1 Transition Module Cabinet, 1 Transition monitor, 1 Console Keyboard and 1 Transition controller chip |
| Transition Storage Module | Transition bench | 1 Transition Module Cabinet, 1 Transition etched board, 4 steel plates, 2 Transition controller chips and 6 copper wires |
| Transition Card Expansion Module | Transition bench | 1 Transition Module Cabinet, 2 Transition etched boards, 2 Transition controller chips and 2 Transition case fans |
| Transition Power Module | Transition bench | 1 Transition Module Cabinet, 4 lead acid batteries, 2 transformers, 1 Transition controller chip and 4 copper wires |
| Transition Tape Library Module | Transition bench | 1 Transition Module Cabinet, 2 electric motors, 2 magnetic heads, 1 Transition etched board and 1 Transition controller chip |
| Transition Memory Expansion Module | Transition bench | 1 Transition Module Cabinet, 4 Transition etched boards, 2 Transition controller chips and 4 steel plates |
| Standard Module Cabinet | Standard bench | 6 steel plates, 2 aluminium plates, 1 Standard case fan, 1 Mainframe Module Connector and 1 bezel mainframe |
| Standard I/O Module | Standard bench | 1 Standard Module Cabinet, 1 blu ray drive, 1 peripheral port and 1 Standard etched board |
| Standard Console Module | Standard bench | 1 Standard Module Cabinet, 1 monitor, 1 Console Keyboard and 1 Standard controller chip |
| Standard Storage Module | Standard bench | 1 Standard Module Cabinet, 1 Standard etched board, 4 steel plates, 2 Standard controller chips and 6 copper wires |
| Standard Card Expansion Module | Standard bench | 1 Standard Module Cabinet, 2 Standard etched boards, 2 Standard controller chips and 2 Standard case fans |
| Standard Power Module | Standard bench | 1 Standard Module Cabinet, 4 lead acid batteries, 2 transformers, 1 Standard controller chip and 4 copper wires |
| Standard Tape Library Module | Standard bench | 1 Standard Module Cabinet, 2 electric motors, 2 magnetic heads, 1 Standard etched board and 1 Standard controller chip |
| Standard Memory Expansion Module | Standard bench | 1 Standard Module Cabinet, 4 Standard etched boards, 2 Standard controller chips and 4 steel plates |
| Advanced Module Cabinet | Advanced bench | 6 steel plates, 2 aluminium plates, 1 Advanced case fan, 1 Mainframe Module Connector and 1 bezel advanced mainframe |
| Advanced I/O Module | Advanced bench | 1 Advanced Module Cabinet, 1 blu ray drive, 1 peripheral port and 1 Advanced etched board |
| Advanced Console Module | Advanced bench | 1 Advanced Module Cabinet, 1 Advanced touch monitor, 1 Console Keyboard and 1 Advanced controller chip |
| Advanced Storage Module | Advanced bench | 1 Advanced Module Cabinet, 1 Advanced etched board, 4 steel plates, 2 Advanced controller chips and 6 copper wires |
| Advanced Card Expansion Module | Advanced bench | 1 Advanced Module Cabinet, 2 Advanced etched boards, 2 Advanced controller chips and 2 Advanced case fans |
| Advanced Power Module | Advanced bench | 1 Advanced Module Cabinet, 8 lithium ion cells, 2 transformers, 1 Advanced controller chip and 4 copper wires |
| Advanced Tape Library Module | Advanced bench | 1 Advanced Module Cabinet, 2 electric motors, 2 magnetic heads, 1 Advanced etched board and 1 Advanced controller chip |
| Advanced Cooling Module | Advanced bench | 1 Advanced Module Cabinet, 1 Advanced pump cover aqualoop 360, 2 electric motors, 6 copper pipes and 1 Advanced etched board |
| Advanced Memory Expansion Module | Advanced bench | 1 Advanced Module Cabinet, 4 Advanced etched boards, 2 Advanced controller chips and 4 steel plates |
| Starflare Module Cabinet | Vintage bench | 6 steel plates, 2 aluminium plates, 1 Vintage case fan, 1 Mainframe Module Connector and 1 Starflare Mainframe Bezel |
| Starflare I/O Module | Vintage bench | 1 Starflare Module Cabinet, 1 floppy drive, 1 peripheral port and 1 Vintage etched board |
| Starflare Console Module | Vintage bench | 1 Starflare Module Cabinet, 1 Vintage monitor, 1 Console Keyboard and 1 Vintage controller chip |
| Starflare Storage Module | Vintage bench | 1 Starflare Module Cabinet, 1 Vintage etched board, 4 steel plates, 2 Vintage controller chips and 6 copper wires |
| Starflare Card Expansion Module | Vintage bench | 1 Starflare Module Cabinet, 2 Vintage etched boards, 2 Vintage controller chips and 2 Vintage case fans |
| Starflare Power Module | Vintage bench | 1 Starflare Module Cabinet, 4 lead acid batteries, 2 transformers, 1 Vintage controller chip and 4 copper wires |
| Starflare Tape Library Module | Vintage bench | 1 Starflare Module Cabinet, 2 electric motors, 2 magnetic heads, 1 Vintage etched board and 1 Vintage controller chip |
| Starflare Memory Expansion Module | Vintage bench | 1 Starflare Module Cabinet, 4 Vintage etched boards, 2 Vintage controller chips and 4 steel plates |
| Hyperdome Module Cabinet | Legacy bench | 6 steel plates, 2 aluminium plates, 1 Legacy case fan, 1 Mainframe Module Connector and 1 Hyperdome Mainframe Bezel |
| Hyperdome I/O Module | Legacy bench | 1 Hyperdome Module Cabinet, 1 cd drive, 1 peripheral port and 1 Legacy etched board |
| Hyperdome Console Module | Legacy bench | 1 Hyperdome Module Cabinet, 1 Legacy monitor, 1 Console Keyboard and 1 Legacy controller chip |
| Hyperdome Storage Module | Legacy bench | 1 Hyperdome Module Cabinet, 1 Legacy etched board, 4 steel plates, 2 Legacy controller chips and 6 copper wires |
| Hyperdome Card Expansion Module | Legacy bench | 1 Hyperdome Module Cabinet, 2 Legacy etched boards, 2 Legacy controller chips and 2 Legacy case fans |
| Hyperdome Power Module | Legacy bench | 1 Hyperdome Module Cabinet, 4 lead acid batteries, 2 transformers, 1 Legacy controller chip and 4 copper wires |
| Hyperdome Tape Library Module | Legacy bench | 1 Hyperdome Module Cabinet, 2 electric motors, 2 magnetic heads, 1 Legacy etched board and 1 Legacy controller chip |
| Hyperdome Memory Expansion Module | Legacy bench | 1 Hyperdome Module Cabinet, 4 Legacy etched boards, 2 Legacy controller chips and 4 steel plates |
| Hyperdome 2 Module Cabinet | Transition bench | 6 steel plates, 2 aluminium plates, 1 Transition case fan, 1 Mainframe Module Connector and 1 Hyperdome 2 Mainframe Bezel |
| Hyperdome 2 I/O Module | Transition bench | 1 Hyperdome 2 Module Cabinet, 1 dvd drive, 1 peripheral port and 1 Transition etched board |
| Hyperdome 2 Console Module | Transition bench | 1 Hyperdome 2 Module Cabinet, 1 Transition monitor, 1 Console Keyboard and 1 Transition controller chip |
| Hyperdome 2 Storage Module | Transition bench | 1 Hyperdome 2 Module Cabinet, 1 Transition etched board, 4 steel plates, 2 Transition controller chips and 6 copper wires |
| Hyperdome 2 Card Expansion Module | Transition bench | 1 Hyperdome 2 Module Cabinet, 2 Transition etched boards, 2 Transition controller chips and 2 Transition case fans |
| Hyperdome 2 Power Module | Transition bench | 1 Hyperdome 2 Module Cabinet, 4 lead acid batteries, 2 transformers, 1 Transition controller chip and 4 copper wires |
| Hyperdome 2 Tape Library Module | Transition bench | 1 Hyperdome 2 Module Cabinet, 2 electric motors, 2 magnetic heads, 1 Transition etched board and 1 Transition controller chip |
| Hyperdome 2 Memory Expansion Module | Transition bench | 1 Hyperdome 2 Module Cabinet, 4 Transition etched boards, 2 Transition controller chips and 4 steel plates |

## The Exa, the telephones, the AI Servers and the other newest things

Made with J's Computers and J's Core alone; the paths J's Industrial adds when installed come later. They follow every
rule above, and three more the new things needed: a bench or a machine holds at most its nine trays, its tool among
them; no tray takes more than a stack, so more of a thing than that is laid in two trays, 64 and the rest (the board
with 96 memory slots, one class of chip in both, and the three sockets of more than 64 copper foils); and a family of
chips takes its classes so that no recipe's lot holds another's, as the shipped ones do. A die's chain (its mask, the
era's Lithography Station, the Plasma Etcher, the Ion Implanter, the Deposition Chamber and the Packaging Line) is its
era's, as [Survival](survival.md) describes; only the families are listed.

### Modems, GPU bridges, the Crypto Shop Terminal, the cold wallet and the survey

| Thing | Where | What it takes |
| --- | --- | --- |
| Hayzes Smartmodem 2400B | Vintage bench | 1 Vintage etched board, 6 ceramic capacitors, 1 transformer, 2 Vintage controller chips (class B), 2 copper foils and 1 ferrite |
| Hayzes Accura 56K | Legacy bench | 1 Legacy etched board, 2 Legacy controller chips (class B), 1 transformer, 6 ceramic capacitors and 2 tantalum capacitors |
| Hayzes Accura V.92 | Legacy bench | 1 Legacy etched board, 1 Legacy controller chip (class A), 1 transformer, 4 ceramic capacitors, 1 tantalum capacitor and 2 copper foils |
| Tridex SLI Cable | Vintage bench | 4 copper wires, 2 copper foils and 1 PVC sheet |
| SLX Bridge, 2-way | Transition bench | 1 Transition etched board, 2 copper foils and 1 polycarbonate sheet |
| SLX Bridge, 3-way | Transition bench | 2 Transition etched boards, 3 copper foils and 1 aluminium plate |
| CrossWire Bridge | Transition bench | 1 Transition etched board, 2 copper wires, 1 polycarbonate sheet and 1 gold nugget |
| SLX Bridge, 4-way | Standard bench | 2 Standard etched boards, 4 copper foils, 1 polycarbonate sheet and 2 copper wires |
| SLX HB Bridge | Standard bench | 1 Standard etched board, 4 copper foils and 1 aluminium plate |
| EVLink Bridge | Advanced bench | 1 Advanced etched board, 6 copper foils, 1 aluminium plate and 1 gold nugget |
| Payment Terminal | Standard bench | 1 lcd screen, 1 Standard etched board, 1 Standard controller chip (class A), 1 copper coil and 1 polycarbonate sheet |
| Crypto Shop Terminal | Standard bench | 6 steel plates, 1 touch monitor, 1 Payment Terminal, 1 Standard etched board, 1 Standard controller chip (class A) and 2 gold nuggets |
| Vaultis Coldkey | Transition bench | 1 lcd screen, 1 Transition etched board, 1 Transition controller chip (class A), 1 polycarbonate sheet and 1 copper foil |
| Geophone | Standard bench | 1 copper coil, 1 ferrite, 1 steel rod and 1 polycarbonate sheet |
| Seismic Survey Station | Standard bench | 8 Geophones, 2 electric motors, 10 steel plates, 2 Standard etched boards, 2 Standard controller chips and 1 disk hdd 1t |

### Sun, Prophet and Pakard: sockets, processors and boards

The new dies:

- Vintage: Microspark (processor), Superspark (processor), Ultraspark (processor).
- Legacy: Itanic 2 (processor), Merced (processor), Ultraspark Iii (processor).
- Transition: Montecito (processor), Niagara (processor), Tukwila (processor).
- Standard: Poulson (processor), Sparc S3 (processor), Sparc S4 (processor).
- Advanced: Kittson (processor), Sparc S5 (processor).

| Thing | Where | What it takes |
| --- | --- | --- |
| Body: MBus Module Connector | Injection Moulder | 1 pvc sheet, on its Mould: MBus Module Connector |
| MBus Module Connector | Vintage bench | 1 Body: MBus Module Connector, 1 copper foil, 1 tin nugget and 2 steel rods |
| Body: UPA Module Connector | Injection Moulder | 1 pvc sheet, on its Mould: UPA Module Connector |
| UPA Module Connector | Vintage bench | 1 Body: UPA Module Connector, 3 copper foils, 1 tin nugget and 2 steel rods |
| Body: Fireplane Module Connector | Injection Moulder | 2 pvc sheets, on its Mould: Fireplane Module Connector |
| Fireplane Module Connector | Legacy bench | 1 Body: Fireplane Module Connector, 10 copper foils, 1 gold nugget and 2 steel rods |
| Body: mPGA 959 | Injection Moulder | 1 pvc sheet, on its Mould: mPGA 959 |
| mPGA 959 | Legacy bench | 1 Body: mPGA 959, 10 copper foils, 1 gold nugget and 1 steel rod |
| Body: PAC418 | Injection Moulder | 1 pvc sheet, on its Mould: PAC418 |
| PAC418 | Legacy bench | 1 Body: PAC418, 5 copper foils, 1 gold nugget and 1 steel rod |
| Body: PAC611 | Injection Moulder | 1 pvc sheet, on its Mould: PAC611 |
| PAC611 | Legacy bench | 1 Body: PAC611, 7 copper foils, 1 gold nugget and 1 steel rod |
| Body: LGA 1933 | Injection Moulder | 2 polycarbonate sheets, on its Mould: LGA 1933 |
| LGA 1933 | Transition bench | 1 Body: LGA 1933, 20 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: LGA 1831 | Injection Moulder | 2 polycarbonate sheets, on its Mould: LGA 1831 |
| LGA 1831 | Transition bench | 1 Body: LGA 1831, 19 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: LGA 1248 | Injection Moulder | 2 polycarbonate sheets, on its Mould: LGA 1248 |
| LGA 1248 | Transition bench | 1 Body: LGA 1248, 13 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: SPARC T Socket | Injection Moulder | 2 polycarbonate sheets, on its Mould: SPARC T Socket |
| SPARC T Socket | Standard bench | 1 Body: SPARC T Socket, 20 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: SPARC M Socket | Injection Moulder | 3 polycarbonate sheets, on its Mould: SPARC M Socket |
| SPARC M Socket | Standard bench | 1 Body: SPARC M Socket, 40 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| 2 Body: SBus Slots | Injection Moulder | 1 pvc sheet, on its Mould: SBus Slot |
| 2 SBus Slots | Vintage bench | 2 Body: SBus Slots, 1 copper foil and 1 tin nugget |
| Sun SuperSPARK 60 | Vintage bench | 1 SuperSPARK Processor Chip (class B), 1 copper plate, 2 Vintage memory chips, 1 tin nugget and 1 MBus Module Connector |
| Sun SuperSPARK-II 85 | Vintage bench | 2 SuperSPARK Processor Chips (class A), 1 copper plate, 2 Vintage memory chips, 1 tin nugget and 1 MBus Module Connector |
| Sun UltraSPARK I 167 | Vintage bench | 1 UltraSPARK Processor Chip (class D), 1 copper plate, 4 Vintage memory chips, 1 tin nugget and 1 UPA Module Connector |
| Sun UltraSPARK II 300 | Vintage bench | 2 UltraSPARK Processor Chips (class C), 1 copper plate, 4 Vintage memory chips, 1 tin nugget and 1 UPA Module Connector |
| Sun UltraSPARK II 400 | Vintage bench | 3 UltraSPARK Processor Chips (class B), 1 copper plate, 4 Vintage memory chips, 1 tin nugget and 1 UPA Module Connector |
| Sun UltraSPARK IIi 440 | Vintage bench | 4 UltraSPARK Processor Chips (class A), 1 copper plate, 4 Vintage memory chips, 1 tin nugget and 1 UPA Module Connector |
| Sun UltraSPARK III 750 | Legacy bench | 1 UltraSPARK III Processor Chip (class C), 1 copper plate, 4 Legacy memory chips, 1 gold nugget and 1 Fireplane Module Connector |
| Sun UltraSPARK III Cu 900 | Legacy bench | 2 UltraSPARK III Processor Chips (class B), 1 copper plate, 4 Legacy memory chips, 1 gold nugget and 1 Fireplane Module Connector |
| Sun UltraSPARK III Cu 1200 | Legacy bench | 3 UltraSPARK III Processor Chips (class A), 1 copper plate, 4 Legacy memory chips, 1 gold nugget and 1 Fireplane Module Connector |
| Sun UltraSPARK IIIi 1593 | Legacy bench | 1 UltraSPARK III Processor Chip (class A), 1 copper plate, 1 gold nugget and 1 mPGA 959 |
| Sun UltraSPARK T1 1000 | Transition bench | 1 Niagara Processor Chip (class B), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 LGA 1933 |
| Sun UltraSPARK T1 1400 | Transition bench | 2 Niagara Processor Chips (class A), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 LGA 1933 |
| Sun UltraSPARK T2 1400 | Transition bench | 1 Niagara Processor Chip (class A), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 LGA 1831 |
| Prophet SPARC T4 3000 | Standard bench | 1 SPARC S3 Processor Chip (class B), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 SPARC T Socket |
| Prophet SPARC T5 3600 | Standard bench | 2 SPARC S3 Processor Chips (class A), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 SPARC T Socket |
| Prophet SPARC M7 4130 | Standard bench | 4 SPARC S4 Processor Chips (class A), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 SPARC M Socket |
| Prophet SPARC M8 5060 | Advanced bench | 4 SPARC S5 Processor Chips (class A), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 SPARC M Socket |
| Integra Itanic 733 | Legacy bench | 1 Itanic (Merced) Processor Chip (class B), 1 copper plate, 1 gold nugget and 1 PAC418 |
| Integra Itanic 800 | Legacy bench | 2 Itanics (Merced) Processor Chip (class A), 1 copper plate, 1 gold nugget and 1 PAC418 |
| Integra Itanic 2 900 | Legacy bench | 1 Itanic 2 Processor Chip (class E), 1 copper plate, 1 gold nugget and 1 PAC611 |
| Integra Itanic 2 1000 | Legacy bench | 2 Itanic 2 Processor Chips (class D), 1 copper plate, 1 gold nugget and 1 PAC611 |
| Integra Itanic 2 1300 | Legacy bench | 3 Itanic 2 Processor Chips (class C), 1 copper plate, 1 gold nugget and 1 PAC611 |
| Integra Itanic 2 1500 | Legacy bench | 4 Itanic 2 Processor Chips (class B), 1 copper plate, 1 gold nugget and 1 PAC611 |
| Integra Itanic 2 1600 | Legacy bench | 5 Itanic 2 Processor Chips (class A), 1 copper plate, 1 gold nugget and 1 PAC611 |
| Integra Itanic 2 9050 | Transition bench | 1 Itanic 2 (Montecito) Processor Chip (class B), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 PAC611 |
| Integra Itanic 2 9150M | Transition bench | 2 Itanic 2s (Montecito) Processor Chip (class A), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 PAC611 |
| Integra Itanic 9350 | Transition bench | 1 Itanic (Tukwila) Processor Chip (class A), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 LGA 1248 |
| Integra Itanic 9540 | Standard bench | 1 Itanic (Poulson) Processor Chip (class B), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 LGA 1248 |
| Integra Itanic 9560 | Standard bench | 2 Itanics (Poulson) Processor Chip (class A), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 LGA 1248 |
| Integra Itanic 9740 | Advanced bench | 1 Itanic (Kittson) Processor Chip (class B), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 LGA 1248 |
| Integra Itanic 9760 | Advanced bench | 2 Itanics (Kittson) Processor Chip (class A), 1 copper plate, 1 nickel foil, 1 gold nugget and 1 LGA 1248 |
| Sun Sun-4c Board | Vintage bench | 1 Vintage populated board, 1 microSPARK Processor Chip, 8 memory slot simms, 3 SBus Slots, 1 storage ide and 1 power at, on its Board Jig: Sun Sun-4c |
| Sun MBus Board | Vintage bench | 1 Vintage populated board, 4 MBus Module Connectors, 8 memory slot simms, 4 SBus Slots, 1 storage ide and 1 power at, on its Board Jig: Sun MBus |
| Sun UPA Board | Vintage bench | 1 Vintage populated board, 2 UPA Module Connectors, 8 memory slot simms, 4 SBus Slots, 1 storage ide and 1 power at, on its Board Jig: Sun UPA |
| Sun PCI Board | Vintage bench | 1 Vintage populated board, 2 UPA Module Connectors, 16 memory slot sdrams, 4 expansion slot pcis, 1 storage ide and 1 power at, on its Board Jig: Sun PCI |
| Sun Gigaplane Board | Vintage bench | 2 Vintage populated boards, 4 UPA Module Connectors, 20 memory slot sdrams, 10 expansion slot pcis, 4 storage ides and 1 power at, on its Board Jig: Sun Gigaplane |
| Sun Starfire System Board | Vintage bench | 2 Vintage populated boards, 4 UPA Module Connectors, 16 memory slot sdrams, 2 SBus Slots and 1 power at, on its Board Jig: Sun Starfire System |
| Sun Fireplane Board | Legacy bench | 1 Legacy populated board, 2 Fireplane Module Connectors, 8 memory slot sdrams, 4 expansion slot pcis, 1 storage ide, 1 power atx20 and 2 power epses, on its Board Jig: Sun Fireplane |
| Sun Fireplane Board (8-way) | Legacy bench | 2 Legacy populated boards, 8 Fireplane Module Connectors, 32 memory slot sdrams, 9 expansion slot pcis, 3 storage ides, 1 power atx20 and 8 power epses, on its Board Jig: Sun Fireplane (8-way) |
| Sun IIIi Board | Legacy bench | 2 Legacy populated boards, 2 mPGA 959s, 8 memory slot ddrs, 3 expansion slot pcis, 2 storage ides, 1 power atx20 and 2 power epses, on its Board Jig: Sun IIIi |
| Sun Niagara Board | Transition bench | 2 Transition populated boards, 1 LGA 1933, 16 memory slot ddr2s, 3 expansion slot pcies, 2 expansion slot pcis, 4 storage satas, 1 power atx24 and 1 power eps, on its Board Jig: Sun Niagara |
| Sun Niagara 2 Board | Transition bench | 2 Transition populated boards, 1 LGA 1831, 16 memory slot ddr2s, 6 expansion slot pcies, 8 storage satas, 1 power atx24 and 1 power eps, on its Board Jig: Sun Niagara 2 |
| Prophet SPARC T Board | Standard bench | 2 Standard populated boards, 2 SPARC T Sockets, 16 memory slot ddr3s, 6 expansion slot pcies, 8 storage satas, 1 power atx24 and 2 power epses, on its Board Jig: Prophet SPARC T |
| Prophet SPARC M Board | Advanced bench | 2 Advanced populated boards, 8 SPARC M Sockets, 64 memory slot ddr4s, 8 expansion slot pcies, 8 storage m2s, 1 power atx24 and 8 power epses, on its Board Jig: Prophet SPARC M |
| Pakard i2000 Board | Legacy bench | 2 Legacy populated boards, 2 PAC418s, 16 memory slot sdrams, 6 expansion slot pcis, 1 storage ide, 1 power atx20 and 2 power epses, on its Board Jig: Pakard i2000 |
| Pakard zx1 Board | Legacy bench | 2 Legacy populated boards, 2 PAC611s, 12 memory slot ddrs, 4 expansion slot pcis, 2 storage ides, 1 power atx20 and 2 power epses, on its Board Jig: Pakard zx1 |
| Pakard sx1000 Cell Board | Legacy bench | 2 Legacy populated boards, 4 PAC611s, 32 memory slot ddrs, 4 expansion slot pcis, 1 power atx20 and 4 power epses, on its Board Jig: Pakard sx1000 Cell |
| Pakard zx2 Board | Transition bench | 2 Transition populated boards, 2 PAC611s, 8 memory slot ddr2s, 2 expansion slot pcies, 2 expansion slot pcis, 4 storage satas, 1 power atx24 and 2 power epses, on its Board Jig: Pakard zx2 |
| Pakard sx2000 Cell Board | Transition bench | 2 Transition populated boards, 4 PAC611s, 32 memory slot ddr2s, 4 expansion slot pcies, 2 expansion slot pcis, 1 power atx24 and 4 power epses, on its Board Jig: Pakard sx2000 Cell |
| Pakard Boxboro Board | Transition bench | 2 Transition populated boards, 2 LGA 1248s, 24 memory slot ddr3s, 6 expansion slot pcies, 8 storage satas, 1 power atx24 and 2 power epses, on its Board Jig: Pakard Boxboro |
| Pakard Hyperdome 2 Cell Board | Transition bench | 2 Transition populated boards, 4 LGA 1248s, 32 memory slot ddr3s, 4 expansion slot pcies, 1 power atx24 and 4 power epses, on its Board Jig: Pakard Hyperdome 2 Cell |
| Pakard i4 Board | Standard bench | 2 Standard populated boards, 2 LGA 1248s, 24 memory slot ddr3s, 6 expansion slot pcies, 8 storage satas, 1 power atx24 and 2 power epses, on its Board Jig: Pakard i4 |
| Pakard Hyperdome 2 i4 Cell Board | Standard bench | 2 Standard populated boards, 4 LGA 1248s, 32 memory slot ddr3s, 4 expansion slot pcies, 1 power atx24 and 4 power epses, on its Board Jig: Pakard Hyperdome 2 i4 Cell |
| Pakard i6 Board | Advanced bench | 2 Advanced populated boards, 2 LGA 1248s, 24 memory slot ddr3s, 6 expansion slot pcies, 8 storage m2s, 1 power atx24 and 2 power epses, on its Board Jig: Pakard i6 |
| Pakard Hyperdome 2 i6 Cell Board | Advanced bench | 2 Advanced populated boards, 4 LGA 1248s, 32 memory slot ddr3s, 4 expansion slot pcies, 1 power atx24 and 4 power epses, on its Board Jig: Pakard Hyperdome 2 i6 Cell |

### The Workstation Computers, the Floor Servers, and the houses' servers and gateways

| Thing | Where | What it takes |
| --- | --- | --- |
| Vintage Workstation Computer | Vintage bench | 6 steel plates, 4 aluminium plates, 1 Vintage etched board, 4 copper wires, 2 Vintage case fans and 1 Vintage Workstation Computer Bezel |
| Legacy Workstation Computer | Legacy bench | 6 steel plates, 4 aluminium plates, 1 Legacy etched board, 4 copper wires, 2 Legacy case fans and 1 Legacy Workstation Computer Bezel |
| Transition Workstation Computer | Transition bench | 6 steel plates, 4 aluminium plates, 1 Transition etched board, 4 copper wires, 2 Transition case fans and 1 Transition Workstation Computer Bezel |
| Workstation Computer | Standard bench | 6 steel plates, 4 aluminium plates, 1 Standard etched board, 4 copper wires, 2 Standard case fans and 1 Workstation Computer Bezel |
| Advanced Workstation Computer | Advanced bench | 6 steel plates, 4 aluminium plates, 1 Advanced etched board, 4 copper wires, 2 Advanced case fans and 1 Advanced Workstation Computer Bezel |
| Sun SPARKstation 1 | Vintage bench | 3 steel plates, 1 Vintage etched board, 2 copper wires, 1 Vintage case fan and 1 Sun SPARKstation 1 Bezel |
| Sun SPARKstation 5 | Vintage bench | 3 steel plates, 1 Vintage etched board, 2 copper wires, 1 Vintage case fan and 1 Sun SPARKstation 5 Bezel |
| Sun SPARKstation 20 | Vintage bench | 3 steel plates, 1 Vintage etched board, 2 copper wires, 1 Vintage case fan and 1 Sun SPARKstation 20 Bezel |
| Sun Ultra 1 | Vintage bench | 4 steel plates, 1 Vintage etched board, 2 copper wires, 1 Vintage case fan and 1 Sun Ultra 1 Bezel |
| Sun Ultra 60 | Vintage bench | 6 steel plates, 1 Vintage etched board, 2 copper wires, 2 Vintage case fans and 1 Sun Ultra 60 Bezel |
| Sun Blade 1000 | Legacy bench | 6 steel plates, 1 Legacy etched board, 2 copper wires, 2 Legacy case fans and 1 Sun Blade 1000 Bezel |
| Pakard zx6000 | Legacy bench | 6 steel plates, 1 Legacy etched board, 2 copper wires, 2 Legacy case fans and 1 Pakard zx6000 Bezel |
| Legacy Floor Server | Legacy bench | 10 steel plates, 4 aluminium plates, 5 Legacy case fans, 2 Legacy etched boards, 6 copper wires, 2 aluminium sheets and 1 Legacy Floor Server Bezel |
| Transition Floor Server | Transition bench | 10 steel plates, 4 aluminium plates, 5 Transition case fans, 2 Transition etched boards, 6 copper wires, 2 aluminium sheets and 1 Transition Floor Server Bezel |
| Floor Server | Standard bench | 10 steel plates, 4 aluminium plates, 5 Standard case fans, 2 Standard etched boards, 6 copper wires, 2 aluminium sheets and 1 Floor Server Bezel |
| Advanced Floor Server | Advanced bench | 10 steel plates, 4 aluminium plates, 5 Advanced case fans, 2 Advanced etched boards, 6 copper wires, 2 aluminium sheets and 1 Advanced Floor Server Bezel |
| Sun Enterprise 450 | Vintage bench | 10 steel plates, 4 aluminium plates, 5 Vintage case fans, 2 Vintage etched boards, 6 copper wires, 2 aluminium sheets and 1 Sun Enterprise 450 Bezel |
| Pakard Integrum rx4640 | Legacy bench | 10 steel plates, 4 aluminium plates, 5 Legacy case fans, 2 Legacy etched boards, 6 copper wires, 2 aluminium sheets and 1 Pakard Integrum rx4640 Bezel |
| Pakard Integrum rx3600 | Transition bench | 10 steel plates, 4 aluminium plates, 5 Transition case fans, 2 Transition etched boards, 6 copper wires, 2 aluminium sheets and 1 Pakard Integrum rx3600 Bezel |
| Sun Fire V240 Case | Legacy bench | 2 steel plates, 1 aluminium plate, 1 Legacy etched board, 2 copper wires, 1 Sun Fire V240 Case Bezel and 1 storage ide |
| Sun Fire V240 | Legacy bench | 1 Sun Fire V240 Case, 2 Legacy case fans and 2 steel rods |
| Sun Fire T2000 Case | Transition bench | 2 steel plates, 1 aluminium plate, 1 Transition etched board, 2 copper wires, 1 Sun Fire T2000 Case Bezel and 4 storage satas |
| Sun Fire T2000 | Transition bench | 1 Sun Fire T2000 Case, 2 Transition case fans and 2 steel rods |
| Prophet SPARC T4-1 Case | Standard bench | 2 steel plates, 1 aluminium plate, 1 Standard etched board, 2 copper wires, 1 Prophet SPARC T4-1 Case Bezel and 3 storage satas |
| Prophet SPARC T4-1 | Standard bench | 1 Prophet SPARC T4-1 Case, 2 Standard case fans and 2 steel rods |
| Prophet SPARC M8-8 Case | Advanced bench | 2 steel plates, 1 aluminium plate, 1 Advanced etched board, 2 copper wires, 1 Prophet SPARC M8-8 Case Bezel and 4 storage m2s |
| Prophet SPARC M8-8 | Advanced bench | 1 Prophet SPARC M8-8 Case, 2 Advanced case fans and 2 steel rods |
| Pakard Integrum rx2600 Case | Legacy bench | 2 steel plates, 1 aluminium plate, 1 Legacy etched board, 2 copper wires, 1 Pakard Integrum rx2600 Case Bezel and 1 storage ide |
| Pakard Integrum rx2600 | Legacy bench | 1 Pakard Integrum rx2600 Case, 2 Legacy case fans and 2 steel rods |
| Pakard Integrum rx2660 Case | Transition bench | 2 steel plates, 1 aluminium plate, 1 Transition etched board, 2 copper wires, 1 Pakard Integrum rx2660 Case Bezel and 4 storage satas |
| Pakard Integrum rx2660 | Transition bench | 1 Pakard Integrum rx2660 Case, 2 Transition case fans and 2 steel rods |
| Pakard Integrum rx2800 i2 Case | Transition bench | 2 steel plates, 1 aluminium plate, 1 Transition etched board, 2 copper wires, 1 Pakard Integrum rx2800 i2 Case Bezel and 4 storage satas |
| Pakard Integrum rx2800 i2 | Transition bench | 1 Pakard Integrum rx2800 i2 Case, 2 Transition case fans and 2 steel rods |
| Pakard Integrum rx2800 i4 Case | Standard bench | 2 steel plates, 1 aluminium plate, 1 Standard etched board, 2 copper wires, 1 Pakard Integrum rx2800 i4 Case Bezel and 3 storage satas |
| Pakard Integrum rx2800 i4 | Standard bench | 1 Pakard Integrum rx2800 i4 Case, 2 Standard case fans and 2 steel rods |
| Pakard Integrum rx2800 i6 Case | Advanced bench | 2 steel plates, 1 aluminium plate, 1 Advanced etched board, 2 copper wires, 1 Pakard Integrum rx2800 i6 Case Bezel and 4 storage m2s |
| Pakard Integrum rx2800 i6 | Advanced bench | 1 Pakard Integrum rx2800 i6 Case, 2 Advanced case fans and 2 steel rods |
| Sun Netra T1 | Vintage bench | 14 steel plates, 4 aluminium plates, 4 Vintage case fans, 2 Vintage etched boards, 8 copper wires, 4 Vintage controller chips (class A) and 1 Sun Netra T1 Bezel |
| Sun Netra 240 | Legacy bench | 14 steel plates, 4 aluminium plates, 4 Legacy case fans, 2 Legacy etched boards, 8 copper wires, 4 Legacy controller chips (class A) and 1 Sun Netra 240 Bezel |
| Sun Netra T2000 | Transition bench | 14 steel plates, 4 aluminium plates, 4 Transition case fans, 2 Transition etched boards, 8 copper wires, 4 Transition controller chips (class A) and 1 Sun Netra T2000 Bezel |
| Prophet Netra SPARC T4-1 | Standard bench | 14 steel plates, 4 aluminium plates, 4 Standard case fans, 2 Standard etched boards, 8 copper wires, 4 Standard controller chips (class A) and 1 Prophet Netra SPARC T4-1 Bezel |
| Prophet Netra SPARC S7-2 | Advanced bench | 14 steel plates, 4 aluminium plates, 4 Advanced case fans, 2 Advanced etched boards, 8 copper wires, 4 Advanced controller chips (class A) and 1 Prophet Netra SPARC S7-2 Bezel |
| Pakard Integrum cx2600 | Legacy bench | 14 steel plates, 4 aluminium plates, 4 Legacy case fans, 2 Legacy etched boards, 8 copper wires, 4 Legacy controller chips (class A) and 1 Pakard Integrum cx2600 Bezel |
| Pakard Integrum cx2620 | Transition bench | 14 steel plates, 4 aluminium plates, 4 Transition case fans, 2 Transition etched boards, 8 copper wires, 4 Transition controller chips (class A) and 1 Pakard Integrum cx2620 Bezel |
| Pakard Integrum cx2800 i2 | Standard bench | 14 steel plates, 4 aluminium plates, 4 Standard case fans, 2 Standard etched boards, 8 copper wires, 4 Standard controller chips (class A) and 1 Pakard Integrum cx2800 i2 Bezel |
| Pakard Integrum cx2800 i6 | Advanced bench | 14 steel plates, 4 aluminium plates, 4 Advanced case fans, 2 Advanced etched boards, 8 copper wires, 4 Advanced controller chips (class A) and 1 Pakard Integrum cx2800 i6 Bezel |

### The bezels of R25's machines

Each moulded in the Injection Moulder from its own mould: PVC to the Legacy, polycarbonate after.

Vintage Workstation Computer, Legacy Workstation Computer, Transition Workstation Computer, Workstation Computer, Advanced Workstation Computer, Sun SPARKstation 1, Sun SPARKstation 5, Sun SPARKstation 20, Sun Ultra 1, Sun Ultra 60, Sun Blade 1000, Pakard zx6000, Legacy Floor Server, Transition Floor Server, Floor Server, Advanced Floor Server, Sun Enterprise 450, Pakard Integrum rx4640, Pakard Integrum rx3600, Sun Fire V240 Case, Sun Fire T2000 Case, Prophet SPARC T4-1 Case, Prophet SPARC M8-8 Case, Pakard Integrum rx2600 Case, Pakard Integrum rx2660 Case, Pakard Integrum rx2800 i2 Case, Pakard Integrum rx2800 i4 Case, Pakard Integrum rx2800 i6 Case, Sun Netra T1, Sun Netra 240, Sun Netra T2000, Prophet Netra SPARC T4-1, Prophet Netra SPARC S7-2, Pakard Integrum cx2600, Pakard Integrum cx2620, Pakard Integrum cx2800 i2, Pakard Integrum cx2800 i6.

### The notebooks, Vintage to Advanced

A notebook takes its processor's dies (soldered), its discrete graphics chip, memory chips for what is soldered, its screen, its case and the keyboard; what swaps goes in by the player. The new dies:

- Vintage: I286 (processor), I8088 (processor), Ppc603 (processor).
- Legacy: Banias (processor), Dothan (processor).
- Transition: Bonnell (processor), Yonah (processor).
- Standard: Airmont (processor), Bobcat (processor), Broadwell (processor), Skylake (processor).
- Advanced: A76 (processor), Ice Lake (processor), Meteor Lake (processor), Oryon (processor), Panther Lake (processor), Q4 (processor), Q5 (processor), Tiger Lake (processor).

| Thing | Where | What it takes |
| --- | --- | --- |
| Kompakt Portable | Vintage bench | 1 Vintage populated board, 1 Integra 8088 Processor Chip (class B), 1 Vintage memory chip, 1 tube screen, 2 pvc sheets and 1 Notebook Keyboard |
| Tokiba T1100 | Vintage bench | 1 Vintage populated board, 1 Integra 8088 Processor Chip (class A), 1 Vintage memory chip, 1 lcd screen, 2 pvc sheets and 1 Notebook Keyboard |
| Kompakt LTE 286 | Vintage bench | 1 Vintage populated board, 1 Integra 286 Processor Chip (class A), 1 Vintage memory chip, 1 lcd screen, 2 pvc sheets and 1 Notebook Keyboard |
| PowerQ Book 100 | Vintage bench | 1 Vintage populated board, 1 Vintage M68K processor chip (class A), 1 Vintage memory chip, 1 lcd screen, 2 pvc sheets and 1 Notebook Keyboard |
| IMB ThinkPack 700C | Vintage bench | 1 Vintage populated board, 1 Vintage I486 processor chip (class A), 2 Vintage memory chips, 1 lcd screen, 2 pvc sheets and 1 Notebook Keyboard |
| PowerQ Book 5300 | Vintage bench | 1 Vintage populated board, 1 PowerQ 603 Processor Chip (class A), 1 lcd screen, 2 pvc sheets and 1 Notebook Keyboard |
| Tokiba Libretta 70CT | Vintage bench | 1 Vintage populated board, 1 Vintage P5 processor chip (class B), 1 Vintage Rage graphics chip, 20 Vintage memory chips, 1 lcd screen, 2 pvc sheets and 1 Notebook Keyboard |
| Dwell Latitudo CPi | Vintage bench | 1 Vintage populated board, 1 Vintage P5 processor chip (class A), 1 Vintage Rage graphics chip, 4 Vintage memory chips, 1 lcd screen, 2 pvc sheets and 1 Notebook Keyboard |
| IMB ThinkPack 600E | Vintage bench | 1 Vintage populated board, 1 Vintage P6 processor chip (class B), 1 Vintage Rage graphics chip, 4 Vintage memory chips, 1 lcd screen, 2 pvc sheets and 1 Notebook Keyboard |
| Kompakt Armado M700 | Vintage bench | 1 Vintage populated board, 1 Vintage P6 processor chip (class A), 1 Vintage Rage graphics chip, 4 Vintage memory chips, 1 lcd screen, 2 pvc sheets and 1 Notebook Keyboard |
| qBook G3 | Legacy bench | 1 Legacy populated board, 1 Legacy G3 processor chip (class B), 1 Vintage Rage graphics chip, 4 Legacy memory chips, 1 lcd screen, 2 pvc sheets and 1 Notebook Keyboard |
| PowerQ Book G3 Pismo | Legacy bench | 1 Legacy populated board, 1 Legacy G3 processor chip (class A), 1 Vintage Rage graphics chip, 4 Legacy memory chips, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Kompakt Evolo N600c | Legacy bench | 1 Legacy populated board, 1 Legacy P6 processor chip (class A), 1 Legacy R100 graphics chip, 1 Legacy memory chip, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Dwell Inspirion 8200 | Legacy bench | 1 Legacy populated board, 1 Legacy Netburst processor chip (class B), 1 Legacy Kelvin graphics chip, 2 Legacy memory chips, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Tokiba Satelight 2410 | Legacy bench | 1 Legacy populated board, 1 Legacy Netburst processor chip (class A), 1 Legacy Celsius graphics chip, 2 Legacy memory chips, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| IMB ThinkPack T40 | Legacy bench | 1 Legacy populated board, 1 Pentix M (Banias) Processor Chip (class B), 1 Legacy R100 graphics chip, 1 Legacy memory chip, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Dwell Latitudo D600 | Legacy bench | 1 Legacy populated board, 1 Pentix M (Banias) Processor Chip (class A), 1 Legacy R100 graphics chip, 1 Legacy memory chip, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Pakard Pavillon zt3000 | Legacy bench | 1 Legacy populated board, 1 Legacy K7 processor chip (class A), 1 Legacy R300 graphics chip, 4 Legacy memory chips, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| PowerQ Book G4 15 | Legacy bench | 1 Legacy populated board, 1 Legacy G4 processor chip (class A), 1 Legacy R300 graphics chip, 4 Legacy memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| qBook G4 | Legacy bench | 1 Legacy populated board, 1 Legacy G4 processor chip (class B), 1 Legacy R100 graphics chip, 1 Legacy memory chip, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| IMB ThinkPack T43 | Transition bench | 1 Transition populated board, 1 Pentix M (Dothan) Processor Chip (class A), 1 Legacy R300 graphics chip, 4 Transition memory chips, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Legendo ThinkPack T60 | Transition bench | 1 Transition populated board, 1 Centro Duo (Yonah) Processor Chip (class C), 1 Transition R500 graphics chip, 1 Transition memory chip, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Russet Book Pro 15 | Transition bench | 1 Transition populated board, 1 Centro Duo (Yonah) Processor Chip (class B), 1 Transition R500 graphics chip, 2 Transition memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Russet Book | Transition bench | 1 Transition populated board, 1 Centro Duo (Yonah) Processor Chip (class A), 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Pakard Pavillon dv9000 | Transition bench | 1 Transition populated board, 1 Transition K8 processor chip (class A), 1 Transition Curie graphics chip, 2 Transition memory chips, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| MF Eeh PC 701 | Transition bench | 1 Transition populated board, 1 Pentix M (Dothan) Processor Chip (class B), 2 Transition memory chips, 1 Transition controller chip, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| MF Eeh PC 901 | Transition bench | 1 Transition populated board, 1 Atomo (Bonnell) Processor Chip (class A), 6 Transition memory chips, 1 Transition controller chip, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Russet Air | Transition bench | 1 Transition populated board, 1 Transition Centro processor chip (class E), 16 Transition memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Dwell Latitudo E6400 | Transition bench | 1 Transition populated board, 1 Transition Centro processor chip (class B), 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Pakard EliteTome 2530p | Transition bench | 1 Transition populated board, 1 Transition Centro processor chip (class D), 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Tokiba Satelight A300 | Transition bench | 1 Transition populated board, 1 Transition Centro processor chip (class C), 1 Transition Terascale graphics chip, 2 Transition memory chips, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Alienwarp m17x | Transition bench | 1 Transition populated board, 1 Transition Centro processor chip (class A), 1 Transition Tesla graphics chip, 8 Transition memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Russet Air 13 | Standard bench | 1 Standard populated board, 1 Standard Sandy Bridge processor chip (class B), 8 Standard memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| MF Zenbuk UX31 | Standard bench | 1 Standard populated board, 1 Standard Sandy Bridge processor chip (class A), 8 Standard memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Pakard Pavillon dm1 | Standard bench | 1 Standard populated board, 1 Velocion Bobcat Processor Chip (class A), 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| MF Eeh PC 1015PX | Standard bench | 1 Standard populated board, 1 Atomo (Bonnell) Processor Chip (class A), 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Russet Book Pro Retina 15 | Standard bench | 1 Standard populated board, 1 Standard Ivy Bridge processor chip (class A), 1 Standard Kepler graphics chip, 33 Standard memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Legendo Yogi 13 | Standard bench | 1 Standard populated board, 1 Standard Ivy Bridge processor chip (class E), 8 Standard memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Legendo ThinkPack X1 Carbon | Standard bench | 1 Standard populated board, 1 Standard Ivy Bridge processor chip (class C), 8 Standard memory chips, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Midsoft Surfaze Pro | Standard bench | 1 Standard populated board, 1 Standard Ivy Bridge processor chip (class C), 9 Standard memory chips, 1 Standard controller chip, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Midsoft Surfaze Pro 3 | Standard bench | 1 Standard populated board, 1 Standard Haswell processor chip (class B), 8 Standard memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Alienwarp 17 | Standard bench | 1 Standard populated board, 1 Standard Haswell processor chip (class A), 1 Standard Maxwell graphics chip, 8 Standard memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Dwell XPZ 13 | Standard bench | 1 Standard populated board, 1 Broadwell Processor Chip (class A), 8 Standard memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Russet Book 12 | Standard bench | 1 Standard populated board, 1 Broadwell Processor Chip (class B), 16 Standard memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Midsoft Surfaze Book | Standard bench | 1 Standard populated board, 1 Skylake Processor Chip (class D), 1 Standard Maxwell graphics chip, 17 Standard memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Midsoft Surfaze 3 | Standard bench | 1 Standard populated board, 1 Atomo (Airmont) Processor Chip (class A), 5 Standard memory chips, 1 Standard controller chip, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Pakard Spectro 13 | Standard bench | 1 Standard populated board, 1 Skylake Processor Chip (class C), 16 Standard memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Russet Book Pro 15 2016 | Standard bench | 1 Standard populated board, 1 Skylake Processor Chip (class B), 1 Standard Gcn graphics chip, 36 Standard memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| MF Realm G752 | Standard bench | 1 Standard populated board, 1 Skylake Processor Chip (class A), 1 Standard Pascal graphics chip, 8 Standard memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Tokiba Portage Z930 | Standard bench | 1 Standard populated board, 1 Standard Ivy Bridge processor chip (class D), 8 Standard memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Doodle Chromobook Pixel | Standard bench | 1 Standard populated board, 1 Standard Ivy Bridge processor chip (class B), 9 Standard memory chips, 1 Standard controller chip, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Pakard Chromobook 11 | Standard bench | 1 Standard populated board, 1 Standard Sandy Bridge processor chip, 5 Standard memory chips, 1 Standard controller chip, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Tokiba Chromobook 2 | Standard bench | 1 Standard populated board, 1 Standard Haswell processor chip, 9 Standard memory chips, 1 Standard controller chip, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Tokiba Portage X30 | Advanced bench | 1 Advanced populated board, 1 Skylake Processor Chip (class A), 8 Advanced memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Midsoft Surfaze Pro X | Advanced bench | 1 Advanced populated board, 1 Snapdrake SQ (A76) Processor Chip (class A), 4 Advanced memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Midsoft Surfaze Laptop 3 | Advanced bench | 1 Advanced populated board, 1 Ice Lake Processor Chip (class A), 8 Advanced memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Russet Air Q1 | Advanced bench | 1 Advanced populated board, 1 Advanced Q1 processor chip (class B), 5 Advanced memory chips, 1 Advanced controller chip, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Dwell XPZ 13 9310 | Advanced bench | 1 Advanced populated board, 1 Tiger Lake Processor Chip (class B), 8 Advanced memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Formwork Notebook 13 | Advanced bench | 1 Advanced populated board, 1 Tiger Lake Processor Chip (class C), 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Midsoft Surfaze Pro 8 | Advanced bench | 1 Advanced populated board, 1 Tiger Lake Processor Chip (class A), 4 Advanced memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Russet Book Pro 14 | Advanced bench | 1 Advanced populated board, 1 Advanced Q1 processor chip (class A), 10 Advanced memory chips, 1 Advanced controller chip, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Legio 7 | Advanced bench | 1 Advanced populated board, 1 Advanced Way 3 processor chip (class A), 1 Advanced Ampere graphics chip, 4 Advanced memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Alienwarp m18 | Advanced bench | 1 Advanced populated board, 1 Advanced Raptor Lake processor chip (class A), 1 Advanced Ada graphics chip, 4 Advanced memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Russet Book Pro 16 | Advanced bench | 1 Advanced populated board, 2 Advanced Q3 processor chips (class A), 20 Advanced memory chips, 1 Advanced controller chip, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Formwork Notebook 16 | Advanced bench | 1 Advanced populated board, 1 Advanced Way 4 processor chip (class A), 1 Advanced Rdna 3 graphics chip, 2 Advanced memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| MF Zenbuk 14 OLED | Advanced bench | 1 Advanced populated board, 1 Meteor Lake Processor Chip (class B), 8 Advanced memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Pakard Spectro x360 14 | Advanced bench | 1 Advanced populated board, 1 Meteor Lake Processor Chip (class A), 8 Advanced memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Midsoft Surfaze Pro 11 | Advanced bench | 1 Advanced populated board, 2 Snapdrake Oryon Processor Chips (class B), 8 Advanced memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Midsoft Surfaze Laptop 7 | Advanced bench | 1 Advanced populated board, 2 Snapdrake Oryon Processor Chips (class A), 8 Advanced memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Dwell XPZ 13 ARM | Advanced bench | 1 Advanced populated board, 1 Snapdrake Oryon Processor Chip (class C), 8 Advanced memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| MF Zenbuk S 16 | Advanced bench | 1 Advanced populated board, 1 Advanced Way 5 processor chip (class D), 16 Advanced memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Pakard OmniTome Ultra 14 | Advanced bench | 1 Advanced populated board, 1 Advanced Way 5 processor chip (class C), 16 Advanced memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Legendo ThinkPack X1 Carbon Aura | Advanced bench | 1 Advanced populated board, 1 Advanced Arrow Lake processor chip (class B), 16 Advanced memory chips, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Russet Air 13 Q4 | Advanced bench | 1 Advanced populated board, 1 Quince Q4 Processor Chip (class A), 10 Advanced memory chips, 1 Advanced controller chip, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| MF Realm Flow Z13 | Advanced bench | 1 Advanced populated board, 2 Advanced Way 5 processor chips (class A), 16 Advanced memory chips, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| MF Realm Strix Scar 18 | Advanced bench | 1 Advanced populated board, 1 Advanced Arrow Lake processor chip (class A), 1 Advanced Blackwell graphics chip, 6 Advanced memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Formwork Notebook 13 AI | Advanced bench | 1 Advanced populated board, 1 Advanced Way 5 processor chip (class B), 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Russet Book Pro 14 Q5 | Advanced bench | 1 Advanced populated board, 1 Quince Q5 Processor Chip (class B), 10 Advanced memory chips, 1 Advanced controller chip, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Russet Book Pro 16 Q5 Max | Advanced bench | 1 Advanced populated board, 1 Quince Q5 Processor Chip (class A), 20 Advanced memory chips, 1 Advanced controller chip, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Dwell XPZ 14 | Advanced bench | 1 Advanced populated board, 1 Panther Lake Processor Chip (class A), 16 Advanced memory chips, 1 lcd screen, 2 aluminium plates and 1 Notebook Keyboard |
| Doodle Pixelbook | Advanced bench | 1 Advanced populated board, 1 Advanced Kaby Lake processor chip, 5 Advanced memory chips, 1 Advanced controller chip, 1 lcd screen, 1 indium tin oxide foil, 2 aluminium plates and 1 Notebook Keyboard |
| Dwell Chromobook 3100 | Advanced bench | 1 Advanced populated board, 1 Atomo (Airmont) Processor Chip, 3 Advanced memory chips, 1 Advanced controller chip, 1 lcd screen, 2 polycarbonate sheets and 1 Notebook Keyboard |
| Legendo Flex 5 Chromobook | Advanced bench | 1 Advanced populated board, 1 Advanced Comet Lake processor chip, 3 Advanced memory chips, 1 Advanced controller chip, 1 lcd screen, 1 indium tin oxide foil, 2 polycarbonate sheets and 1 Notebook Keyboard |

### The SO-DIMMs, the notebook keyboard, the batteries, the chargers and the docks

| Thing | Where | What it takes |
| --- | --- | --- |
| Notebook Keyboard | Vintage bench | 2 polycarbonate sheets, 2 copper foils and 1 Vintage etched board |
| EDO SO-DIMM 16 MB | Vintage bench | 4 Vintage memory chips (class F), 1 Vintage etched board, 1 solder wire, 1 copper foil and 1 tin nugget |
| SDRAM SO-DIMM 32 MB | Vintage bench | 4 Vintage memory chips (class E), 1 Vintage etched board, 1 solder wire, 2 copper foils and 1 tin nugget |
| SDRAM SO-DIMM 64 MB | Vintage bench | 6 Vintage memory chips (class D), 1 Vintage etched board, 1 solder wire, 2 copper foils and 1 tin nugget |
| SDRAM SO-DIMM 128 MB | Legacy bench | 4 Legacy memory chips (class F), 1 Legacy etched board, 1 solder wire, 2 copper foils and 1 gold nugget |
| SDRAM SO-DIMM 256 MB | Legacy bench | 6 Legacy memory chips (class E), 1 Legacy etched board, 1 solder wire, 2 copper foils and 1 gold nugget |
| DDR SO-DIMM 256 MB | Legacy bench | 10 Legacy memory chips (class D), 1 Legacy etched board, 1 solder wire, 2 copper foils and 1 gold nugget |
| DDR SO-DIMM 512 MB | Legacy bench | 12 Legacy memory chips (class C), 1 Legacy etched board, 1 solder wire, 2 copper foils and 1 gold nugget |
| DDR2 SO-DIMM 512 MB | Transition bench | 4 Transition memory chips (class F), 1 Transition etched board, 1 lead free solder wire, 2 copper foils and 1 gold nugget |
| DDR2 SO-DIMM 1 GB | Transition bench | 6 Transition memory chips (class E), 1 Transition etched board, 1 lead free solder wire, 2 copper foils and 1 gold nugget |
| DDR2 SO-DIMM 2 GB | Transition bench | 8 Transition memory chips (class D), 1 Transition etched board, 1 lead free solder wire, 2 copper foils and 1 gold nugget |
| DDR3 SO-DIMM 2 GB | Transition bench | 4 Transition memory chips (class E), 1 Transition etched board, 1 lead free solder wire, 3 copper foils and 1 gold nugget |
| DDR3 SO-DIMM 4 GB | Standard bench | 4 Standard memory chips (class F), 1 Standard etched board, 1 lead free solder wire, 3 copper foils and 1 gold nugget |
| DDR3L SO-DIMM 8 GB | Standard bench | 4 Standard memory chips (class E), 1 Standard etched board, 1 lead free solder wire, 3 copper foils and 1 gold nugget |
| DDR4 SO-DIMM 8 GB | Standard bench | 4 Standard memory chips (class D), 1 Standard etched board, 1 lead free solder wire, 3 copper foils and 1 gold nugget |
| DDR4 SO-DIMM 16 GB | Advanced bench | 4 Advanced memory chips (class F), 1 Advanced etched board, 1 lead free solder wire, 3 copper foils and 1 gold nugget |
| DDR5 SO-DIMM 16 GB | Advanced bench | 10 Advanced memory chips (class E), 1 Advanced etched board, 1 lead free solder wire, 3 copper foils and 1 gold nugget |
| DDR5 SO-DIMM 32 GB | Advanced bench | 12 Advanced memory chips (class D), 1 Advanced etched board, 1 lead free solder wire, 3 copper foils and 1 gold nugget |
| DDR5 SO-DIMM 48 GB | Advanced bench | 16 Advanced memory chips (class C), 1 Advanced etched board, 1 lead free solder wire, 3 copper foils and 1 gold nugget |
| Vintage Notebook Battery | Vintage bench | 4 lithium ion cells, 1 nickel foil, 1 pvc sheet and 1 Vintage etched board |
| Legacy Notebook Battery | Legacy bench | 6 lithium ion cells, 1 nickel foil, 1 pvc sheet and 1 Legacy controller chip |
| Transition Notebook Battery | Transition bench | 6 lithium ion cells, 1 nickel foil, 1 polycarbonate sheet and 1 Transition controller chip |
| Standard Notebook Battery | Standard bench | 3 lithium ion cells, 1 aluminium foil, 1 polycarbonate sheet and 1 Standard controller chip |
| Advanced Notebook Battery | Advanced bench | 4 lithium ion cells, 1 aluminium foil, 1 polycarbonate sheet and 1 Advanced controller chip |
| Vintage Notebook Charger (45 W) | Vintage bench | 1 transformer, 2 copper wires, 1 pvc sheet and 1 Vintage etched board |
| Legacy Notebook Charger (72 W) | Legacy bench | 1 transformer, 1 copper coil, 1 Legacy controller chip, 1 pvc sheet and 2 copper wires |
| Transition Notebook Charger (90 W) | Transition bench | 1 transformer, 1 copper coil, 1 Transition controller chip, 1 polycarbonate sheet and 2 copper wires |
| Notebook Charger (65 W) | Standard bench | 1 ferrite, 1 copper coil, 1 Standard controller chip, 1 polycarbonate sheet and 2 copper wires |
| Advanced Notebook Charger (100 W) | Advanced bench | 1 ferrite, 1 copper coil, 2 Advanced controller chips, 1 polycarbonate sheet and 2 copper wires |
| Expansion Base | Vintage bench | 3 steel plates, 2 pvc sheets, 1 Vintage etched board, 4 copper wires and 1 peripheral port |
| Port Replicator | Legacy bench | 2 pvc sheets, 1 Legacy etched board, 4 copper wires and 2 peripheral ports |
| USB Dock | Standard bench | 2 polycarbonate sheets, 1 Standard etched board, 1 Standard controller chip, 2 copper wires and 1 peripheral port |
| USB-C Dock | Advanced bench | 2 aluminium plates, 1 Advanced etched board, 2 Advanced controller chips, 2 copper wires and 1 steel rod |

### The Exa's base

| Thing | Where | What it takes |
| --- | --- | --- |
| 2 Crushed Ilmenite | Crusher | 1 Ilmenite Ore |
| 2 Crushed Ilmenite | Crusher | 1 Raw Ilmenite |
| 2 Crushed Magnesium | Crusher | 1 Magnesium Ore |
| 2 Crushed Magnesium | Crusher | 1 Raw Magnesium |
| Magnesium Ingot | Induction Furnace | 1 Crushed Magnesium |
| 1,000 mB of Titanium Tetrachloride (liquid) and 500 mB of ferric chloride | Chemical Reactor | 2 Crushed Ilmenite, 1 coke lump and 2,000 mB of chlorine |
| Titanium Sponge | Chemical Reactor | 1,000 mB of Titanium Tetrachloride (liquid), 2 Magnesium Ingots and 100 mB of argon |
| Titanium Ingot | Induction Furnace | 1 Titanium Sponge |
| Titanium Plate | Rolling Mill | 1 Titanium Ingot |
| 2 Titanium Sheets | Rolling Mill | 1 Titanium Plate |
| 2 Titanium Rods | Wire Drawer | 1 Titanium Ingot |
| 1 mB of Helium (gas) | Air Separation Unit | nothing |
| Exposed Wafer Controller (Exa) | Exa Lithography Station | 1 silicon wafer, 2 tin nuggets and 800 mB of photoresist, on its Mask: Exa Controller |
| Etched Wafer Controller (Exa) | Plasma Etcher | 1 Exposed Wafer Controller (Exa), 800 mB of chlorine and 80 mB of argon |
| Doped Wafer Controller (Exa) | Ion Implanter | 1 phosphorus dust and 1 Etched Wafer Controller (Exa) |
| Finished Wafer Controller (Exa) | Deposition Chamber | 4 cobalt nuggets, 1 Doped Wafer Controller (Exa) and 4 ruthenium nuggets |
| 8 Exa Controller Chips | Packaging Line | 1 Finished Wafer Controller (Exa), 8 lead free solder nuggets and 2 epoxy resin plates |
| Exposed Wafer Memory (Exa) | Exa Lithography Station | 1 silicon wafer, 2 tin nuggets and 800 mB of photoresist, on its Mask: Exa Memory |
| Etched Wafer Memory (Exa) | Plasma Etcher | 1 Exposed Wafer Memory (Exa), 800 mB of chlorine and 80 mB of argon |
| Doped Wafer Memory (Exa) | Ion Implanter | 1 phosphorus dust and 1 Etched Wafer Memory (Exa) |
| Finished Wafer Memory (Exa) | Deposition Chamber | 4 cobalt nuggets, 1 Doped Wafer Memory (Exa) and 4 ruthenium nuggets |
| 8 Exa Memory Chips | Packaging Line | 1 Finished Wafer Memory (Exa), 8 lead free solder nuggets and 2 epoxy resin plates |
| Exposed Wafer Hashing (Exa) | Exa Lithography Station | 1 silicon wafer, 2 tin nuggets and 800 mB of photoresist, on its Mask: Exa Hashing |
| Etched Wafer Hashing (Exa) | Plasma Etcher | 1 Exposed Wafer Hashing (Exa), 800 mB of chlorine and 80 mB of argon |
| Doped Wafer Hashing (Exa) | Ion Implanter | 1 phosphorus dust and 1 Etched Wafer Hashing (Exa) |
| Finished Wafer Hashing (Exa) | Deposition Chamber | 4 cobalt nuggets, 1 Doped Wafer Hashing (Exa) and 4 ruthenium nuggets |
| 4 Exa Hashing Chips | Packaging Line | 1 Finished Wafer Hashing (Exa), 4 lead free solder nuggets and 1 epoxy resin plate |
| Exa Etched Board | Board Etcher | 4 fr4 laminates and 250 mB of ferric chloride, on its Phototool: Exa |
| Exa Populated Board | Exa bench | 1 Exa Etched Board, 1 Exa Controller Chip, 1 oscillator, 4 ceramic capacitors, 4 tantalum capacitors and 4 inductors |
| Exa Fan Frame | Injection Moulder | 3 polycarbonate sheets, on its Mould: Exa Fan Frame |
| Exa Case Fan | Exa bench | 1 electric motor, 1 Exa Fan Frame and 1 led |
| HBM4 Stack | Hybrid Bonder | 12 Exa Memory Chips, 1 Exa Controller Chip and 2 copper foils |
| 16 Silica Capillaries | Fibre Draw Tower | 4 glass |
| Hollow-Core Preform | Fibre Draw Tower | 16 Silica Capillaries and 2 glass |
| 32 Hollow-Core Fibre | Fibre Draw Tower | 1 Hollow-Core Preform, 1 epoxy resin plate and 100 mB of Helium (gas) |
| 1,000 mB of Immersion Oil (single-phase) | Chemical Reactor | 1,000 mB of acetylene and 2,000 mB of hydrogen |
| 1,000 mB of Two-Phase Immersion Fluid | Chemical Reactor | 2,000 mB of hydrofluoric acid and 500 mB of methanol |
| Immersion Heat Exchanger | Exa bench | 6 copper pipes, 4 aluminium sheets, 2 stainless steel plates and 1 electric motor |
| Exa Electronics Workbench | Advanced bench | 1 Advanced electronics workbench, 4 Titanium Plates, 1 Exa Etched Board, 1 Exa Controller Chip, 8 leds, 1 self lit panel and 2 glass lenses |
| Exa Placement Head | Exa bench | 1 machine casing, 2 electric motors, 1 Advanced etched board and 1 Advanced controller chip |
| Exa Reflow Oven | Exa bench | 1 machine casing, 4 copper wires, 1 electric motor, 1 Advanced etched board and 1 Titanium Plate |
| Robot Cell | Exa bench | 1 machine casing, 3 electric motors, 2 steel rods, 1 Advanced controller chip and 1 glass lens |
| Exa Electronics Assembly Line | Crafting Table | `machine terminal / Exa Reflow Oven` |
| High-NA Optics | Crafting Table | `molybdenum plate, silicon wafer, molybdenum plate / ruthenium nugget, clean room casing, ruthenium nugget / molybdenum plate, silicon wafer, molybdenum plate` |
| Exa Lithography Station | Crafting Table | `machine terminal / High-NA Optics` |
| Bond Head | Advanced bench | 1 clean room casing, 2 electric motors, 2 glass lenses, 2 polished granites and 1 Advanced etched board |
| Plasma Chamber | Crafting Table | `aluminium plate, copper coil, aluminium plate / ., vacuum casing, . / ., transformer, .` |
| Anneal Oven | Crafting Table | `copper wire, glass, copper wire / copper wire, refractory casing, copper wire` |
| Hybrid Bonder | Crafting Table | `machine terminal / Bond Head` |
| Draw Furnace | Crafting Table | `copper coil, coke lump, copper coil / copper coil, refractory casing, copper coil` |
| Coater | Crafting Table | `led, glass, led / ., machine casing, .` |
| Capstan | Crafting Table | `steel plate, electric motor, steel plate / ., machine casing, .` |
| Take-Up Winder | Crafting Table | `steel rod, electric motor, steel rod / ., machine casing, . / steel rod, ., steel rod` |
| Diameter Gauge | Advanced bench | 1 machine casing, 2 glass lenses, 1 Advanced etched board, 1 Advanced controller chip and 1 led |
| Fibre Draw Tower | Crafting Table | `machine terminal / Draw Furnace` |

### The Exa's hardware

The new dies:

- Exa: Born (graphics), Cedar Forest (processor), Coral Rapids (processor), Darkmont (processor), Diamond Rapids (processor), Dirac (graphics), Feynman (graphics), Hammer Lake (processor), Juniper Lake (processor), Larch Lake (processor), Noether (graphics), Nova Lake (processor), Opal Rapids (processor), Planck (graphics), Razor Lake (processor), Rdna 10 (graphics), Rdna 5 (graphics), Rdna 6 (graphics), Rdna 7 (graphics), Rdna 8 (graphics), Rdna 9 (graphics), Rubin (graphics), Ruby Rapids (processor), Spruce Lake (processor), Topaz Rapids (processor), Way 10 (processor), Way 11 (processor), Way 6 (processor), Way 7 (processor), Way 8 (processor), Way 9 (processor).

| Thing | Where | What it takes |
| --- | --- | --- |
| Body: AM6 | Injection Moulder | 2 polycarbonate sheets, on its Mould: AM6 |
| AM6 | Exa bench | 1 Body: AM6, 11 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: AM7 | Injection Moulder | 2 polycarbonate sheets, on its Mould: AM7 |
| AM7 | Exa bench | 1 Body: AM7, 12 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: AM8 | Injection Moulder | 3 polycarbonate sheets, on its Mould: AM8 |
| AM8 | Exa bench | 1 Body: AM8, 14 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: LGA 10200 | Injection Moulder | 3 polycarbonate sheets, on its Mould: LGA 10200 |
| LGA 10200 | Exa bench | 1 Body: LGA 10200, 51 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| Body: LGA 10500 | Injection Moulder | 3 polycarbonate sheets, on its Mould: LGA 10500 |
| LGA 10500 | Exa bench | 1 Body: LGA 10500, 53 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| Body: LGA 11000 | Injection Moulder | 3 polycarbonate sheets, on its Mould: LGA 11000 |
| LGA 11000 | Exa bench | 1 Body: LGA 11000, 55 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| Body: LGA 1954 | Injection Moulder | 2 polycarbonate sheets, on its Mould: LGA 1954 |
| LGA 1954 | Exa bench | 1 Body: LGA 1954, 10 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: LGA 2178 | Injection Moulder | 2 polycarbonate sheets, on its Mould: LGA 2178 |
| LGA 2178 | Exa bench | 1 Body: LGA 2178, 11 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: LGA 2400 | Injection Moulder | 2 polycarbonate sheets, on its Mould: LGA 2400 |
| LGA 2400 | Exa bench | 1 Body: LGA 2400, 12 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: LGA 2650 | Injection Moulder | 3 polycarbonate sheets, on its Mould: LGA 2650 |
| LGA 2650 | Exa bench | 1 Body: LGA 2650, 14 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: LGA 2900 | Injection Moulder | 3 polycarbonate sheets, on its Mould: LGA 2900 |
| LGA 2900 | Exa bench | 1 Body: LGA 2900, 15 copper foils, 1 gold nugget, 1 steel plate and 1 steel rod |
| Body: LGA 7529 | Injection Moulder | 3 polycarbonate sheets, on its Mould: LGA 7529 |
| LGA 7529 | Exa bench | 1 Body: LGA 7529, 38 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| Body: LGA 9324 | Injection Moulder | 3 polycarbonate sheets, on its Mould: LGA 9324 |
| LGA 9324 | Exa bench | 1 Body: LGA 9324, 47 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| Body: SP7 | Injection Moulder | 3 polycarbonate sheets, on its Mould: SP7 |
| SP7 | Exa bench | 1 Body: SP7, 38 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| Body: SP8 | Injection Moulder | 3 polycarbonate sheets, on its Mould: SP8 |
| SP8 | Exa bench | 1 Body: SP8, 45 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| Body: SP9 | Injection Moulder | 3 polycarbonate sheets, on its Mould: SP9 |
| SP9 | Exa bench | 1 Body: SP9, 53 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| Body: sTR6 | Injection Moulder | 3 polycarbonate sheets, on its Mould: sTR6 |
| sTR6 | Exa bench | 1 Body: sTR6, 27 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| Body: sTR7 | Injection Moulder | 3 polycarbonate sheets, on its Mould: sTR7 |
| sTR7 | Exa bench | 1 Body: sTR7, 30 copper foils, 1 gold nugget, 2 steel plates and 1 steel rod |
| 4 Body: DDR6 DIMM Slots | Injection Moulder | 1 polycarbonate sheet, on its Mould: DDR6 DIMM Slot |
| 4 DDR6 DIMM Slots | Exa bench | 4 Body: DDR6 DIMM Slots, 2 copper foils and 1 gold nugget |
| 4 Body: CAMM2 Connectors | Injection Moulder | 1 polycarbonate sheet, on its Mould: CAMM2 Connector |
| 4 CAMM2 Connectors | Exa bench | 4 Body: CAMM2 Connectors, 4 copper foils, 1 gold nugget and 1 steel rod |
| Integra Centro Ultra c5 4650K | Hybrid Bonder | 1 Nova Lake Processor Chip (class D), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 1954 |
| Integra Centro Ultra c7 4870K | Hybrid Bonder | 2 Nova Lake Processor Chips (class C), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 1954 |
| Integra Centro Ultra c9 4990KX bLLC | Hybrid Bonder | 3 Nova Lake Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 1954 |
| Integra Centro Ultra c9 4970K | Hybrid Bonder | 4 Nova Lake Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 1954 |
| Integra Centro Ultra c7 5870K | Hybrid Bonder | 1 Razor Lake Processor Chip (class C), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 1954 |
| Integra Centro Ultra c9 5990KX bLLC | Hybrid Bonder | 2 Razor Lake Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 1954 |
| Integra Centro Ultra c9 5970K | Hybrid Bonder | 3 Razor Lake Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 1954 |
| Integra Centro Ultra c7 6870K | Hybrid Bonder | 2 Hammer Lake Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 2178 |
| Integra Centro Ultra c9 6970K | Hybrid Bonder | 3 Hammer Lake Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 2178 |
| Integra Centro Ultra c5 7650K | Hybrid Bonder | 1 Juniper Lake Processor Chip (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 2400 |
| Integra Centro Ultra c9 7970K | Hybrid Bonder | 2 Juniper Lake Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 2400 |
| Integra Centro Ultra c5 8650K | Hybrid Bonder | 1 Spruce Lake Processor Chip (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 2650 |
| Integra Centro Ultra c9 8970K | Hybrid Bonder | 2 Spruce Lake Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 2650 |
| Integra Centro Ultra c9 9970K | Hybrid Bonder | 3 Larch Lake Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 2900 |
| Velocion Awayken 5 10600X | Hybrid Bonder | 1 Way 6 Processor Chip (class E), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 socket am5 |
| Velocion Awayken 7 10800X3D | Hybrid Bonder | 2 Way 6 Processor Chips (class D), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 socket am5 |
| Velocion Awayken 9 10900X | Hybrid Bonder | 3 Way 6 Processor Chips (class C), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 socket am5 |
| Velocion Awayken 9 10950X | Hybrid Bonder | 4 Way 6 Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 socket am5 |
| Velocion Awayken 9 10990X3D | Hybrid Bonder | 5 Way 6 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 socket am5 |
| Velocion Awayken 7 11700X | Hybrid Bonder | 1 Way 7 Processor Chip (class C), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 AM6 |
| Velocion Awayken 9 11900X | Hybrid Bonder | 2 Way 7 Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 AM6 |
| Velocion Awayken 9 11990X3D | Hybrid Bonder | 3 Way 7 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 AM6 |
| Velocion Awayken 7 12700X | Hybrid Bonder | 1 Way 8 Processor Chip (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 AM6 |
| Velocion Awayken 9 12990X3D | Hybrid Bonder | 3 Way 8 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 AM6 |
| Velocion Awayken 7 13700X | Hybrid Bonder | 2 Way 9 Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 AM7 |
| Velocion Awayken 9 13990X | Hybrid Bonder | 3 Way 9 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 AM7 |
| Velocion Awayken 9 14990X | Hybrid Bonder | 4 Way 10 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 AM7 |
| Velocion Awayken 9 15990X | Hybrid Bonder | 4 Way 11 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 AM8 |
| Velocion Threadkiller 10970X | Hybrid Bonder | 3 Way 6 Processor Chips (class C), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 socket str5 |
| Velocion Threadkiller 10990X | Hybrid Bonder | 6 Way 6 Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 socket str5 |
| Velocion Threadkiller 10995WX | Hybrid Bonder | 9 Way 6 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 socket str5 |
| Velocion Threadkiller 11990X | Hybrid Bonder | 8 Way 7 Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 sTR6 |
| Velocion Threadkiller 11995WX | Hybrid Bonder | 12 Way 7 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 sTR6 |
| Velocion Threadkiller 12995WX | Hybrid Bonder | 16 Way 8 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 sTR6 |
| Velocion Threadkiller 13995WX | Hybrid Bonder | 20 Way 9 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 sTR7 |
| Integra Servo Bronzo 7032F | Hybrid Bonder | 2 Diamond Rapids Processor Chips (class F), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 9324 |
| Integra Servo Plata 7064 | Hybrid Bonder | 4 Diamond Rapids Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 9324 |
| Integra Servo w9 5990X (Diamond Rapids-WS) | Hybrid Bonder | 6 Diamond Rapids Processor Chips (class E), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 9324 |
| Integra Servo w9 5995X (Diamond Rapids-WS) | Hybrid Bonder | 8 Diamond Rapids Processor Chips (class D), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 9324 |
| Integra Servo Oro 7128 | Hybrid Bonder | 9 Diamond Rapids Processor Chips (class C), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 9324 |
| Integra Servo Platina 7192 | Hybrid Bonder | 12 Diamond Rapids Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 9324 |
| Integra Servo Platina 7256 | Hybrid Bonder | 16 Diamond Rapids Processor Chips, 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 9324 |
| Integra Servo Oro 8128 | Hybrid Bonder | 8 Coral Rapids Processor Chips (class C), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 9324 |
| Integra Servo w9 6995X (Coral Rapids-WS) | Hybrid Bonder | 10 Coral Rapids Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 9324 |
| Integra Servo Platina 8320 | Hybrid Bonder | 20 Coral Rapids Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 9324 |
| Integra Servo w9 8995X (Topaz Rapids-WS) | Hybrid Bonder | 16 Topaz Rapids Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 10500 |
| Integra Servo Plata 6+ 144E | Hybrid Bonder | 9 Darkmont Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 7529 |
| Integra Servo Plata 6+ 288E | Hybrid Bonder | 18 Darkmont Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 7529 |
| Velocion Epic 9176F | Hybrid Bonder | 1 Way 6 Processor Chip (class F), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP7 |
| Velocion Epic 9476F | Hybrid Bonder | 3 Way 6 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP7 |
| Velocion Epic 9876X | Hybrid Bonder | 6 Way 6 Processor Chips (class E), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP7 |
| Velocion Epic 9656 | Hybrid Bonder | 7 Way 6 Processor Chips (class D), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP7 |
| Velocion Epic 9756 | Hybrid Bonder | 8 Way 6 Processor Chips (class C), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP7 |
| Velocion Epic 9846 | Hybrid Bonder | 11 Way 6 Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP7 |
| Velocion Epic 9996 | Hybrid Bonder | 16 Way 6 Processor Chips, 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP7 |
| Velocion Epic 9737F | Hybrid Bonder | 4 Way 7 Processor Chips (class C), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP7 |
| Velocion Epic 9957 | Hybrid Bonder | 12 Way 7 Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP7 |
| Velocion Epic 9997 | Hybrid Bonder | 24 Way 7 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP7 |
| Velocion Epic 9958 | Hybrid Bonder | 16 Way 8 Processor Chips (class B), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP8 |
| Velocion Epic 9998 | Hybrid Bonder | 32 Way 8 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP8 |
| Integra Servo Platina 9400 | Hybrid Bonder | 25 Ruby Rapids Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 10200 |
| Integra Servo Platina 9576E | Hybrid Bonder | 36 Cedar Forest Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 10200 |
| Velocion Epic 9999 | Hybrid Bonder | 40 Way 9 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP8 |
| Velocion Epic 10996 | Hybrid Bonder | 48 Way 10 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP9 |
| Integra Servo Platina 11640 | Hybrid Bonder | 40 Opal Rapids Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 LGA 11000 |
| Velocion Epic 11996 | Hybrid Bonder | 56 Way 11 Processor Chips (class A), 1 Exa Controller Chip, 1 Titanium Plate, 1 nickel foil, 1 gold nugget and 1 SP9 |
| Envya Vertex RTX 6060 | Exa bench | 1 Rubin Graphics Chip (class D), 2 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 6070 | Exa bench | 2 Rubin Graphics Chips (class C), 3 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 6080 | Exa bench | 3 Rubin Graphics Chips (class B), 3 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 6090 | Exa bench | 4 Rubin Graphics Chips (class A), 4 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 7060 | Exa bench | 1 Feynman Graphics Chip (class C), 2 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 7070 | Exa bench | 2 Feynman Graphics Chips (class B), 3 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 7090 | Exa bench | 3 Feynman Graphics Chips (class A), 6 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 8070 | Exa bench | 1 Dirac Graphics Chip (class B), 4 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 8090 | Exa bench | 2 Dirac Graphics Chips (class A), 8 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 9090 | Exa bench | 1 Noether Graphics Chip (class A), 12 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 10090 | Exa bench | 1 Planck Graphics Chip (class A), 12 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Envya Vertex RTX 11090 | Exa bench | 1 Born Graphics Chip (class A), 16 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Velocion Radiance RX 10600 XT | Exa bench | 1 Rdna 5 Graphics Chip (class C), 2 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Velocion Radiance RX 10700 XT | Exa bench | 2 Rdna 5 Graphics Chips (class B), 3 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Velocion Radiance RX 10900 XT | Exa bench | 3 Rdna 5 Graphics Chips (class A), 5 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Velocion Radiance RX 11700 XT | Exa bench | 1 Rdna 6 Graphics Chip (class B), 3 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Velocion Radiance RX 11900 XT | Exa bench | 2 Rdna 6 Graphics Chips (class A), 6 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Velocion Radiance RX 12900 XT | Exa bench | 1 Rdna 7 Graphics Chip (class A), 8 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Velocion Radiance RX 13900 XT | Exa bench | 1 Rdna 8 Graphics Chip (class A), 12 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Velocion Radiance RX 14900 XT | Exa bench | 1 Rdna 9 Graphics Chip (class A), 12 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| Velocion Radiance RX 15900 XT | Exa bench | 1 Rdna 10 Graphics Chip (class A), 16 Exa Memory Chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 aluminium plate, 1 Exa Case Fan and 1 gold nugget |
| PIM Stack | Hybrid Bonder | 4 Exa Memory Chips (class A), 1 Exa Hashing Chip and 1 copper foil |
| Stratix Layer DDR5-49152 | Exa bench | 8 Exa Memory Chips (class A), 1 Exa Etched Board, 1 lead free solder wire, 6 copper foils and 1 gold nugget |
| Stratix Layer DDR5-98304 | Exa bench | 12 Exa Memory Chips (class B), 1 Exa Etched Board, 1 lead free solder wire, 6 copper foils and 1 gold nugget |
| Stratix Layer DDR5-262144 RDIMM | Exa bench | 8 Exa Memory Chips (class B), 1 Exa Etched Board, 1 lead free solder wire, 6 copper foils, 1 gold nugget and 1 Exa Controller Chip |
| Stratix Layer DDR5-MR12800 MRDIMM | Exa bench | 8 Exa Memory Chips (class C), 1 Exa Etched Board, 1 lead free solder wire, 6 copper foils, 1 gold nugget and 2 Exa Controller Chips |
| Stratix Layer DDR5-524288 RDIMM | Exa bench | 12 Exa Memory Chips (class C), 1 Exa Etched Board, 1 lead free solder wire, 6 copper foils, 1 gold nugget and 1 Exa Controller Chip |
| Stratix Layer DDR6-65536 | Exa bench | 8 Exa Memory Chips (class D), 1 Exa Etched Board, 1 lead free solder wire, 4 copper foils and 1 gold nugget |
| Stratix Layer DDR6-131072 | Exa bench | 12 Exa Memory Chips (class A), 1 Exa Etched Board, 1 lead free solder wire, 4 copper foils and 1 gold nugget |
| Stratix Layer DDR6-262144 RDIMM | Exa bench | 8 Exa Memory Chips (class A), 1 Exa Etched Board, 1 lead free solder wire, 2 copper foils, 1 gold nugget and 1 Exa Controller Chip |
| Stratix Layer DDR6-524288 RDIMM | Exa bench | 12 Exa Memory Chips (class B), 1 Exa Etched Board, 1 lead free solder wire, 2 copper foils, 1 gold nugget and 1 Exa Controller Chip |
| Stratix Layer DDR6-1048576 RDIMM | Exa bench | 16 Exa Memory Chips (class C), 1 Exa Etched Board, 1 lead free solder wire, 2 copper foils, 1 gold nugget and 1 Exa Controller Chip |
| Stratix Layer DDR6-2097152 RDIMM | Exa bench | 20 Exa Memory Chips (class D), 1 Exa Etched Board, 1 lead free solder wire, 2 copper foils, 1 gold nugget and 1 Exa Controller Chip |
| Stratix Layer DDR6-PIM 131072 | Exa bench | 4 PIM Stacks (class A), 1 Exa Etched Board, 1 lead free solder wire, 2 copper foils, 1 gold nugget and 1 Exa Controller Chip |
| Stratix Layer DDR6-PIM 524288 | Exa bench | 6 PIM Stacks (class B), 1 Exa Etched Board, 1 lead free solder wire, 2 copper foils, 1 gold nugget and 1 Exa Controller Chip |
| Stratix Layer CXL DDR5-262144 (E3.S) | Exa bench | 8 Exa Memory Chips (class A), 1 Exa Etched Board, 2 Exa Controller Chips, 1 aluminium plate and 1 gold nugget |
| Stratix Layer CXL DDR6-1048576 (E3.S) | Exa bench | 8 Exa Memory Chips (class B), 1 Exa Etched Board, 2 Exa Controller Chips, 1 aluminium plate and 1 gold nugget |
| Vaultis Keep HDD 36T | Exa bench | 5 platters, 5 magnetic heads, 1 electric motor, 1 Exa Controller Chip (class A), 1 aluminium plate and 1 storage sata |
| Vaultis Keep HDD 44T | Exa bench | 6 platters, 6 magnetic heads, 1 electric motor, 1 Exa Controller Chip (class B), 1 aluminium plate and 1 storage sata |
| Vaultis Keep HDD 60T | Exa bench | 7 platters, 7 magnetic heads, 1 electric motor, 1 Exa Controller Chip (class C), 1 aluminium plate and 1 storage sata |
| Vaultis Keep HDD 100T | Exa bench | 8 platters, 8 magnetic heads, 1 electric motor, 1 Exa Controller Chip (class D), 1 aluminium plate and 1 storage sata |
| Vaultis Keep HDD 192T | Exa bench | 9 platters, 9 magnetic heads, 1 electric motor, 1 Exa Controller Chip (class E), 1 aluminium plate and 1 storage sata |
| Vaultis Keep HDD 320T | Exa bench | 10 platters, 10 magnetic heads, 1 electric motor, 1 Exa Controller Chip (class F), 1 aluminium plate and 1 storage sata |
| Vaultis Swift SSD 16T | Exa bench | 8 Exa Memory Chips (class A), 1 Exa Controller Chip, 1 Exa Etched Board, 1 aluminium plate and 1 storage sata |
| Vaultis Bolt NVMe 16T | Exa bench | 8 Exa Memory Chips (class A), 1 Exa Controller Chip (class A), 1 Exa Etched Board and 1 gold nugget |
| Vaultis Bolt NVMe 64T | Exa bench | 9 Exa Memory Chips (class A), 1 Exa Controller Chip, 1 Exa Etched Board and 1 gold nugget |
| Vaultis Bolt NVMe 256T | Exa bench | 10 Exa Memory Chips (class B), 1 Exa Controller Chip (class A), 1 Exa Etched Board and 1 gold nugget |
| Vaultis Bolt NVMe 512T | Exa bench | 11 Exa Memory Chips (class B), 1 Exa Controller Chip (class B), 1 Exa Etched Board and 1 gold nugget |
| Vaultis Bolt NVMe 1P | Exa bench | 12 Exa Memory Chips (class B), 1 Exa Controller Chip (class C), 1 Exa Etched Board and 1 gold nugget |
| Vaultis Bolt NVMe 2P | Exa bench | 13 Exa Memory Chips (class B), 1 Exa Controller Chip, 1 Exa Etched Board and 1 gold nugget |
| Vaultis Bolt NVMe 4P | Exa bench | 14 Exa Memory Chips (class C), 1 Exa Controller Chip (class A), 1 Exa Etched Board and 1 gold nugget |
| Vaultis Bolt NVMe 8P | Exa bench | 15 Exa Memory Chips (class C), 1 Exa Controller Chip (class B), 1 Exa Etched Board and 1 gold nugget |
| Vaultis Bolt NVMe CS 16T | Exa bench | 8 Exa Memory Chips (class A), 1 Exa Controller Chip, 1 Exa Etched Board, 1 gold nugget and 1 Exa Hashing Chip |
| Vaultis Bolt NVMe CS 64T | Exa bench | 9 Exa Memory Chips (class B), 1 Exa Controller Chip, 1 Exa Etched Board, 1 gold nugget and 1 Exa Hashing Chip |
| Vaultis Bolt NVMe CS 256T | Exa bench | 10 Exa Memory Chips (class C), 1 Exa Controller Chip, 1 Exa Etched Board, 1 gold nugget and 1 Exa Hashing Chip |
| MF PowerTitan 1600T | Exa bench | 2 transformers, 2 inductors, 4 tantalum capacitors, 1 Exa Controller Chip (class A), 4 copper wires, 1 aluminium plate, 2 steel plates, 1 Exa Case Fan and 1 power atx24 |
| MF PowerTitan 2200T | Exa bench | 3 transformers, 2 inductors, 4 tantalum capacitors, 1 Exa Controller Chip (class B), 4 copper wires, 1 aluminium plate, 2 steel plates, 1 Exa Case Fan and 1 power atx24 |
| MF ServerPSU 5500T (Redundant) | Exa bench | 6 transformers, 2 inductors, 4 tantalum capacitors, 1 Exa Controller Chip (class C), 4 copper wires, 1 aluminium plate, 2 steel plates, 1 Exa Case Fan and 1 power atx24 |
| MF ServerPSU 12000T (Redundant) | Exa bench | 12 transformers, 2 inductors, 4 tantalum capacitors, 1 Exa Controller Chip (class D), 4 copper wires, 1 aluminium plate, 2 steel plates, 1 Exa Case Fan and 1 power atx24 |
| MF ServerPSU 33000T (Redundant) | Exa bench | 33 transformers, 2 inductors, 4 tantalum capacitors, 1 Exa Controller Chip (class E), 4 copper wires, 1 aluminium plate, 2 steel plates, 1 Exa Case Fan and 1 power atx24 |
| MF ATX Exa Motherboard (LGA 1954) | Exa bench | 1 Exa Populated Board, 1 LGA 1954, 4 memory slot ddr5s, 4 expansion slot pcies, 4 storage m2s and 1 power atx24, on its board jig atx |
| MF ATX Exa Motherboard (AM5) | Exa bench | 1 Exa Populated Board, 1 socket am5, 4 memory slot ddr5s, 4 expansion slot pcies, 4 storage m2s and 1 power atx24, on its board jig atx |
| MF ATX Exa Motherboard (AM6) | Exa bench | 1 Exa Populated Board, 1 AM6, 4 CAMM2 Connectors, 4 expansion slot pcies, 4 storage m2s and 1 power atx24, on its board jig atx |
| MF ATX Exa Motherboard (LGA 2178) | Exa bench | 1 Exa Populated Board, 1 LGA 2178, 4 CAMM2 Connectors, 4 expansion slot pcies, 4 storage m2s and 1 power atx24, on its board jig atx |
| MF ATX Exa Motherboard (LGA 2400) | Exa bench | 1 Exa Populated Board, 1 LGA 2400, 4 CAMM2 Connectors, 4 expansion slot pcies, 4 storage m2s and 1 power atx24, on its board jig atx |
| MF ATX Exa Motherboard (AM7) | Exa bench | 1 Exa Populated Board, 1 AM7, 4 CAMM2 Connectors, 4 expansion slot pcies, 4 storage m2s and 1 power atx24, on its board jig atx |
| MF ATX Exa Motherboard (LGA 2650) | Exa bench | 1 Exa Populated Board, 1 LGA 2650, 4 CAMM2 Connectors, 4 expansion slot pcies, 4 storage m2s and 1 power atx24, on its board jig atx |
| MF ATX Exa Motherboard (LGA 2900) | Exa bench | 1 Exa Populated Board, 1 LGA 2900, 4 CAMM2 Connectors, 4 expansion slot pcies, 4 storage m2s and 1 power atx24, on its board jig atx |
| MF ATX Exa Motherboard (AM8) | Exa bench | 1 Exa Populated Board, 1 AM8, 4 CAMM2 Connectors, 4 expansion slot pcies, 4 storage m2s and 1 power atx24, on its board jig atx |
| MF EATX Exa WS Motherboard (sTR5) | Exa bench | 2 Exa Populated Boards, 1 socket str5, 8 memory slot ddr5s, 7 expansion slot pcies, 6 storage m2s and 1 power atx24, on its board jig eatx |
| MF EATX Exa WS Motherboard (LGA 9324) | Exa bench | 2 Exa Populated Boards, 1 LGA 9324, 8 memory slot ddr5s, 7 expansion slot pcies, 6 storage m2s and 1 power atx24, on its board jig eatx |
| MF EATX Exa WS Motherboard (sTR6) | Exa bench | 2 Exa Populated Boards, 1 sTR6, 8 DDR6 DIMM Slots, 7 expansion slot pcies, 6 storage m2s and 1 power atx24, on its board jig eatx |
| MF EATX Exa WS Motherboard (sTR7) | Exa bench | 2 Exa Populated Boards, 1 sTR7, 8 DDR6 DIMM Slots, 7 expansion slot pcies, 6 storage m2s and 1 power atx24, on its board jig eatx |
| MF EATX Exa WS Motherboard (LGA 10500) | Exa bench | 2 Exa Populated Boards, 1 LGA 10500, 8 DDR6 DIMM Slots, 7 expansion slot pcies, 6 storage m2s and 1 power atx24, on its board jig eatx |
| MF EATX Exa WS Motherboard (2x SP7) | Exa bench | 2 Exa Populated Boards, 2 SP7s, 16 memory slot ddr5s, 7 expansion slot pcies, 6 storage m2s, 1 power atx24 and 2 power epses, on its board jig dual eatx |
| MF EATX Exa WS Motherboard (2x LGA 9324) | Exa bench | 2 Exa Populated Boards, 2 LGA 9324s, 16 memory slot ddr5s, 7 expansion slot pcies, 6 storage m2s, 1 power atx24 and 2 power epses, on its board jig dual eatx |
| MF EEB-A Exa Server Board (2x SP7) | Exa bench | 2 Exa Populated Boards, 2 SP7s, 32 memory slot ddr5s, 6 expansion slot pcies, 8 storage m2s, 1 power atx24 and 2 power epses, on its board jig eeb |
| MF EEB-A Exa Server Board (2x LGA 9324) | Exa bench | 2 Exa Populated Boards, 2 LGA 9324s, 32 memory slot ddr5s, 6 expansion slot pcies, 8 storage m2s, 1 power atx24 and 2 power epses, on its board jig eeb |
| MF EEB-A Exa Server Board (2x LGA 7529) | Exa bench | 2 Exa Populated Boards, 2 LGA 7529s, 24 memory slot ddr5s, 6 expansion slot pcies, 8 storage m2s, 1 power atx24 and 2 power epses, on its board jig eeb |
| MF EEB-A Exa Server Board (2x SP8) | Exa bench | 2 Exa Populated Boards, 2 SP8s, 32 DDR6 DIMM Slots, 6 expansion slot pcies, 8 storage m2s, 1 power atx24 and 2 power epses, on its board jig eeb |
| MF EEB-A Exa Server Board (2x LGA 10200) | Exa bench | 2 Exa Populated Boards, 2 LGA 10200s, 32 DDR6 DIMM Slots, 6 expansion slot pcies, 8 storage m2s, 1 power atx24 and 2 power epses, on its board jig eeb |
| MF EEB-A Exa Server Board (2x SP9) | Exa bench | 2 Exa Populated Boards, 2 SP9s, 48 DDR6 DIMM Slots, 6 expansion slot pcies, 8 storage m2s, 1 power atx24 and 2 power epses, on its board jig eeb |
| MF EEB-A Exa Server Board (2x LGA 11000) | Exa bench | 2 Exa Populated Boards, 2 LGA 11000s, 48 DDR6 DIMM Slots, 6 expansion slot pcies, 8 storage m2s, 1 power atx24 and 2 power epses, on its board jig eeb |
| MF MTX-A Exa Motherboard (4x SP7) | Exa bench | 2 Exa Populated Boards, 4 SP7s, 64 memory slot ddr5s, 8 expansion slot pcies, 8 storage m2s, 1 power atx24 and 4 power epses, on its board jig mtx |
| MF MTX-A Exa Motherboard (4x LGA 9324) | Exa bench | 2 Exa Populated Boards, 4 LGA 9324s, 64 memory slot ddr5s, 8 expansion slot pcies, 8 storage m2s, 1 power atx24 and 4 power epses, on its board jig mtx |
| MF MTX-A Exa Motherboard (4x SP8) | Exa bench | 2 Exa Populated Boards, 4 SP8s, 64 DDR6 DIMM Slots, 32 DDR6 DIMM Slots, 8 expansion slot pcies, 8 storage m2s, 1 power atx24 and 4 power epses, on its board jig mtx |
| Stock Cooler (Exa) | Exa bench | 1 aluminium plate, 1 Exa Case Fan, 1 thermal paste and 1 copper rod |
| Tower Cooler (Exa) | Exa bench | 4 aluminium sheets, 2 copper rods, 1 Exa Case Fan and 1 thermal paste |
| Pump Cover Aqualoop 240 (Exa) | Injection Moulder | 1 pvc sheet, on its Mould: Pump Cover Aqualoop 240 Exa |
| Pump Cover Aqualoop 360 (Exa) | Injection Moulder | 1 pvc sheet, on its Mould: Pump Cover Aqualoop 360 Exa |
| Aqualoop 240 (Exa) | Exa bench | 1 copper plate, 1 electric motor, 4 aluminium sheets, 2 Exa Case Fans, 1 Pump Cover Aqualoop 240 (Exa), 1 potion and 1 thermal paste |
| Aqualoop 360 (Exa) | Exa bench | 1 copper plate, 1 electric motor, 6 aluminium sheets, 3 Exa Case Fans, 1 Pump Cover Aqualoop 360 (Exa), 1 potion and 1 thermal paste |
| Mining Riser (Exa) | Exa bench | 1 Exa Etched Board, 1 expansion slot pcie, 4 copper wires, 1 pvc sheet and 1 gold nugget |
| Network Anchor Card (Exa) | Exa bench | 1 Exa Etched Board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 1 Exa Controller Chip (class A) and 3 Exa Memory Chips |
| Wifi Card (Exa) | Exa bench | 1 Exa Etched Board, 4 ceramic capacitors, 2 copper foils, 1 gold nugget, 2 Exa Controller Chips (class A) and 2 antennas |
| Interdimensional Communication Interface | Exa bench | 1 Exa Etched Board, 2 Exa Controller Chips (class A), 2 Hollow-Core Fibre, 1 Titanium Plate, 4 ceramic capacitors and 1 gold nugget |

### The Exa's computers, racks, network, peripherals and cables

The new dies:

- Exa: Delta Lake (processor), Meitner (graphics), Oryon 3 (processor), Oryon 5 (processor), Q10 (processor), Q6 (processor).

| Thing | Where | What it takes |
| --- | --- | --- |
| Exa Personal Computer | Exa bench | 4 steel plates, 4 Titanium Plates, 1 Exa Etched Board, 2 copper wires and 1 Bezel Exa Personal Computer |
| Bezel Exa Personal Computer | Injection Moulder | 1 polycarbonate sheet, on its Mould Bezel Exa Personal Computer |
| Exa High Performance Personal Computer | Exa bench | 4 steel plates, 4 Titanium Plates, 2 steel sheets, 1 Exa Etched Board, 2 copper wires and 1 Bezel Exa High Performance Personal Computer |
| Bezel Exa High Performance Personal Computer | Injection Moulder | 1 polycarbonate sheet, on its Mould Bezel Exa High Performance Personal Computer |
| Exa Aesthetic Personal Computer | Exa bench | 4 steel plates, 4 Titanium Plates, 2 glass panes, 1 Exa Etched Board, 2 copper wires and 1 Bezel Exa Aesthetic Personal Computer |
| Bezel Exa Aesthetic Personal Computer | Injection Moulder | 1 polycarbonate sheet, on its Mould Bezel Exa Aesthetic Personal Computer |
| Exa Crafting Computer | Exa bench | 1 Exa Personal Computer and 1 crafting card t4 |
| Exa High Performance Crafting Computer | Exa bench | 1 Exa High Performance Personal Computer and 1 crafting card t4 |
| Exa Aesthetic Crafting Computer | Exa bench | 1 Exa Aesthetic Personal Computer and 1 crafting card t4 |
| Exa Cluster Management Computer | Exa bench | 1 Exa Personal Computer and 1 fabric dpu |
| Exa High Performance Cluster Management Computer | Exa bench | 1 Exa High Performance Personal Computer and 1 fabric dpu |
| Exa Aesthetic Cluster Management Computer | Exa bench | 1 Exa Aesthetic Personal Computer and 1 fabric dpu |
| Mining Computer Exa | Exa bench | 16 steel rods, 4 steel plates, 1 Exa Etched Board and 2 copper wires |
| Exa Mainframe | Exa bench | 12 steel plates, 4 Titanium Plates, 4 Exa Case Fans, 2 Exa Etched Boards, 8 copper wires and 1 Bezel Exa Mainframe |
| Bezel Exa Mainframe | Injection Moulder | 2 polycarbonate sheets, on its Mould Bezel Exa Mainframe |
| Exa Wan Gateway | Exa bench | 16 steel plates, 4 Titanium Plates, 4 Exa Case Fans, 2 Exa Etched Boards, 8 copper wires and 4 Exa Controller Chips (class A) |
| Exa Crafting Interface | Exa bench | 1 polycarbonate sheet, 1 Exa Etched Board, 1 Exa Controller Chip (class A) and 4 Exa Memory Chips |
| Exa Pattern Encoder | Exa bench | 1 Exa Etched Board, 1 Exa Controller Chip (class A), 2 polycarbonate sheets and 1 internal blu ray drive |
| Exa Server Case | Exa bench | 2 steel plates, 1 Titanium Plate, 1 Exa Etched Board, 2 copper wires, 1 Bezel Exa Server Case and 4 storage m2s |
| Bezel Exa Server Case | Injection Moulder | 1 polycarbonate sheet, on its Mould Bezel Exa Server Case |
| Exa Server | Exa bench | 1 Exa Server Case, 2 Exa Case Fans and 2 steel rods |
| Exa Server Rack | Exa bench | 12 steel plates, 4 steel rods, 2 Exa Case Fans, 1 Exa Etched Board, 8 storage m2s and 1 Bezel Exa Server Rack |
| Bezel Exa Server Rack | Injection Moulder | 1 polycarbonate sheet, on its Mould Bezel Exa Server Rack |
| Exa Server Router | Exa bench | 2 steel plates, 1 Exa Etched Board, 8 Exa Controller Chips (class A), 1 Exa Memory Chip and 6 copper wires |
| Exa Compute Server Case | Exa bench | 4 steel plates, 1 Titanium Plate, 1 Exa Etched Board, 2 copper wires, 1 Bezel Exa Compute Server Case and 1 storage m2 |
| Bezel Exa Compute Server Case | Injection Moulder | 1 polycarbonate sheet, on its Mould Bezel Exa Compute Server Case |
| Exa Compute Server | Exa bench | 1 Exa Compute Server Case, 4 Exa Case Fans and 2 steel rods |
| Exa Storage Server Case | Exa bench | 4 steel plates, 1 Titanium Plate, 1 Exa Etched Board, 2 copper wires, 1 Bezel Exa Storage Server Case and 10 storage m2s |
| Bezel Exa Storage Server Case | Injection Moulder | 1 polycarbonate sheet, on its Mould Bezel Exa Storage Server Case |
| Exa Storage Server | Exa bench | 1 Exa Storage Server Case, 4 Exa Case Fans and 2 steel rods |
| Exa Supercomputer Node | Exa bench | 8 steel plates, 1 Titanium Plate, 1 Exa Etched Board, 2 copper wires, 1 polycarbonate sheet, 2 storage m2s, 4 Exa Case Fans and 2 steel rods |
| Exa Supercomputer Rack | Exa bench | 12 steel plates, 4 steel rods, 4 Exa Case Fans, 1 Exa Etched Board, 8 storage m2s, 4 leds and 2 copper pipes |
| Exa Cooling Unit | Exa bench | 2 steel plates, 1 Exa Etched Board, 1 Exa Controller Chip (class A), 2 Exa Case Fans, 1 electric motor and 2 copper pipes |
| Exa KVM Switch | Exa bench | 2 steel plates, 1 Exa Etched Board, 1 Exa Controller Chip (class B) and 4 copper wires |
| Exa PDU | Exa bench | 2 steel plates, 1 Exa Etched Board, 1 Exa Controller Chip (class A), 1 transformer and 8 copper wires |
| Exa Rack UPS | Exa bench | 2 steel plates, 1 Exa Etched Board, 1 Exa Controller Chip (class A), 10 transformers, 9 lithium ion cells and 4 copper wires |
| Exa Tape Library | Exa bench | 4 steel plates, 2 electric motors, 2 magnetic heads, 1 Exa Etched Board and 2 Exa Controller Chips (class A) |
| Qserve Exa Case | Exa bench | 3 Titanium Plates, 1 Exa Etched Board, 2 copper wires, 1 polycarbonate sheet and 4 storage m2s |
| Qserve Exa | Exa bench | 1 Qserve Exa Case, 2 Exa Case Fans and 2 steel rods |
| Exa UPS | Exa bench | 3 steel plates, 1 Exa Etched Board, 1 Exa Controller Chip (class A), 5 transformers, 5 lithium ion cells and 4 copper wires |
| Exa UPS Battery Expansion | Exa bench | 2 steel plates, 9 lithium ion cells, 1 Exa Controller Chip (class B) and 2 copper wires |
| Exa Access Point | Exa bench | 1 Exa Etched Board, 2 Exa Controller Chips (class A), 8 antennas, 1 polycarbonate sheet, 2 leds, 1 steel plate and 2 copper wires |
| Exa Hub | Exa bench | 1 Titanium Plate, 1 Exa Etched Board, 1 Exa Controller Chip (class B) and 7 copper wires |
| Exa Repeater | Exa bench | 1 polycarbonate sheet, 1 Exa Etched Board, 1 Exa Controller Chip (class B) and 2 copper wires |
| Exa Router | Exa bench | 1 polycarbonate sheet, 1 Exa Etched Board, 2 Exa Controller Chips (class A), 1 Exa Memory Chip and 4 copper wires |
| Exa Optical Router | Exa bench | 1 Titanium Plate, 1 Exa Etched Board, 2 Exa Controller Chips (class A), 1 Exa Memory Chip, 2 laser diode gallium arsenides and 2 optical fibre |
| Exa HBW Interface | Exa bench | 2 steel plates, 1 Exa Etched Board, 2 Exa Controller Chips (class A), 6 expansion slot pcies, 2 laser diode gallium arsenides and 2 optical fibre |
| Exa Fibre Optic Interface | Exa bench | 2 steel plates, 1 Exa Etched Board, 1 Exa Controller Chip (class A), 2 laser diode gallium arsenides and 4 optical fibre |
| Exa Redstone Interface | Exa bench | 1 redstone, 1 glass lens, 1 Exa Etched Board and 1 polycarbonate sheet |
| Exa Import Bus | Exa bench | 1 polycarbonate sheet, 1 Exa Etched Board, 1 Exa Controller Chip (class B) and 1 electric motor |
| Exa Export Bus | Exa bench | 1 polycarbonate sheet, 1 Exa Etched Board, 1 Exa Controller Chip (class A), 1 electric motor and 1 steel rod |
| Exa External Storage Bus | Exa bench | 1 polycarbonate sheet, 1 Exa Etched Board, 1 Exa Controller Chip (class A) and 1 storage m2 |
| Exa Printer | Exa bench | 3 polycarbonate sheets, 2 electric motors, 1 Exa Controller Chip (class A), 1 led and 1 Exa Etched Board |
| Exa Scanner | Exa bench | 1 glass pane, 1 glass lens, 2 Exa Controller Chips (class A), 1 electric motor, 1 led, 1 Exa Etched Board and 1 polycarbonate sheet |
| Exa Speaker | Exa bench | 1 copper coil, 1 ferrite, 1 paper, 1 polycarbonate sheet and 1 Exa Etched Board |
| Exa Extended CD Drive | Exa bench | 8 internal blu ray drives, 4 steel plates, 1 Exa Etched Board, 2 Exa Controller Chips (class A) and 1 led screen |
| Exa Vinyl RW Drive | Exa bench | 1 steel plate, 1 electric motor, 1 magnetic head, 1 copper coil, 1 Exa Etched Board and 1 polycarbonate sheet |
| Exa Mobile Device Charging Dock | Exa bench | 1 Exa Etched Board, 1 Exa Controller Chip (class A), 1 transformer, 2 copper wires, 1 polycarbonate sheet, 1 led and 1 copper coil |
| MicroLED Screen | Display Line | 2 glass, 1 indium tin oxide foil, 1 finished wafer gallium nitride led and 1 Exa Controller Chip (class A) |
| Exa Monitor | Exa bench | 1 MicroLED Screen, 1 Exa Etched Board, 2 Titanium Plates and 1 Exa Controller Chip (class A) |
| Exa Touch Monitor | Exa bench | 1 Exa Monitor, 1 indium tin oxide foil, 1 glass pane and 1 Exa Controller Chip (class A) |
| Holographic Monitor | Exa bench | 2 laser diode gallium nitrides, 1 laser diode algainp, 4 glass lenses, 2 Exa Controller Chips (class A), 4 Exa Memory Chips, 1 Exa Etched Board and 2 Titanium Plates |
| AR Waveguide | Optical Polisher | 2 glass and 1 Titanium Sheet |
| MicroLED Projector | Display Line | 1 finished wafer gallium nitride led, 1 glass lens and 1 Exa Controller Chip (class A) |
| Metta AR Glasses | Exa bench | 2 AR Waveguides, 2 MicroLED Projectors, 1 Exa Controller Chip (class A), 2 Exa Memory Chips, 1 lithium ion cell, 2 Titanium Rods and 2 glass lenses |
| CXL Switch | Exa bench | 2 steel plates, 2 Exa Etched Boards, 4 Exa Controller Chips (class A), 8 expansion slot pcies, 2 Exa Case Fans and 4 copper wires |
| CXL Memory Pool | Exa bench | 4 steel plates, 1 Exa Etched Board, 2 Exa Controller Chips (class A), 16 DDR6 DIMM Slots and 2 Exa Case Fans |
| Accelerator Pool | Exa bench | 4 steel plates, 1 Exa Etched Board, 2 Exa Controller Chips (class A), 8 expansion slot pcies, 4 Exa Case Fans and 4 power epses |
| Immersion Tank | Exa bench | 12 stainless steel plates, 6 glass, 1 Immersion Heat Exchanger, 2 electric motors, 4 copper pipes, 1 Exa Etched Board, 1 Exa Controller Chip (class A) and 4 Titanium Plates |
| Exa Vent Panel | Crafting Table | `Titanium Plate, Titanium Sheet, Titanium Plate` |
| Exa Module Cabinet | Exa bench | 6 steel plates, 2 Titanium Plates, 1 Exa Case Fan, 1 Mainframe Module Connector and 1 Bezel Exa Mainframe |
| Exa I/O Module | Exa bench | 1 Exa Module Cabinet, 2 peripheral ports and 1 Exa Etched Board |
| Exa Console Module | Exa bench | 1 Exa Module Cabinet, 1 Exa Monitor, 1 Console Keyboard and 1 Exa Controller Chip (class A) |
| Exa Storage Module | Exa bench | 1 Exa Module Cabinet, 1 Exa Etched Board, 4 steel plates, 2 Exa Controller Chips (class A) and 6 copper wires |
| Exa Card Expansion Module | Exa bench | 1 Exa Module Cabinet, 2 Exa Etched Boards, 2 Exa Controller Chips (class A) and 2 Exa Case Fans |
| Exa Power Module | Exa bench | 1 Exa Module Cabinet, 8 lithium ion cells, 2 transformers, 1 Exa Controller Chip (class A) and 4 copper wires |
| Exa Tape Library Module | Exa bench | 1 Exa Module Cabinet, 2 electric motors, 2 magnetic heads, 1 Exa Etched Board and 1 Exa Controller Chip (class A) |
| Exa Cooling Module | Exa bench | 1 Exa Module Cabinet, 1 Pump Cover Aqualoop 360 (Exa), 2 electric motors, 6 copper pipes and 1 Exa Etched Board |
| Exa Memory Expansion Module | Exa bench | 1 Exa Module Cabinet, 4 Exa Etched Boards, 2 Exa Controller Chips (class A) and 4 steel plates |
| Exa Workstation Computer Bezel | Injection Moulder | 2 polycarbonate sheets, on its Mould: Exa Workstation Computer Bezel |
| Exa Workstation Computer | Exa bench | 6 steel plates, 4 Titanium Plates, 1 Exa Etched Board, 4 copper wires, 2 Exa Case Fans and 1 Exa Workstation Computer Bezel |
| Exa Floor Server Bezel | Injection Moulder | 2 polycarbonate sheets, on its Mould: Exa Floor Server Bezel |
| Exa Floor Server | Exa bench | 10 steel plates, 4 Titanium Plates, 5 Exa Case Fans, 2 Exa Etched Boards, 6 copper wires, 2 aluminium sheets and 1 Exa Floor Server Bezel |
| Russet Book Pro 14 Q6 | Exa bench | 1 Exa Populated Board, 1 Quince Q6 Processor Chip (class A), 10 Exa Memory Chips, 1 Exa Controller Chip, 1 MicroLED Screen, 1 indium tin oxide foil, 2 Titanium Plates and 1 Notebook Keyboard |
| Legendo ThinkPack X1 Nova | Exa bench | 1 Exa Populated Board, 1 Nova Lake Processor Chip (class B), 8 Exa Memory Chips, 1 MicroLED Screen, 2 Titanium Plates and 1 Notebook Keyboard |
| MF Realm Strix Scar 18 RTX 60 | Exa bench | 1 Exa Populated Board, 1 Nova Lake Processor Chip (class A), 1 Rubin Graphics Chip, 4 Exa Memory Chips, 1 lcd screen, 2 Titanium Plates and 1 Notebook Keyboard |
| Formwork Notebook 13 Medusa | Exa bench | 1 Exa Populated Board, 1 Way 6 Processor Chip (class A), 1 lcd screen, 2 Titanium Plates and 1 Notebook Keyboard |
| Midsoft Surfaze Pro 12 | Exa bench | 1 Exa Populated Board, 1 Oryon 3 Processor Chip (class A), 8 Exa Memory Chips, 1 MicroLED Screen, 1 indium tin oxide foil, 2 Titanium Plates and 1 Notebook Keyboard |
| Alienwarp m18 Exa | Exa bench | 1 Exa Populated Board, 1 Razor Lake Processor Chip (class A), 1 Noether Graphics Chip, 6 Exa Memory Chips, 1 lcd screen, 2 Titanium Plates and 1 Notebook Keyboard |
| Russet Air Q10 | Exa bench | 1 Exa Populated Board, 1 Quince Q10 Processor Chip (class A), 10 Exa Memory Chips, 1 Exa Controller Chip, 1 lcd screen, 2 Titanium Plates and 1 Notebook Keyboard |
| Midsoft Surfaze Laptop 8 | Exa bench | 1 Exa Populated Board, 1 Oryon 5 Processor Chip (class A), 8 Exa Memory Chips, 1 lcd screen, 1 indium tin oxide foil, 2 Titanium Plates and 1 Notebook Keyboard |
| Formwork Notebook 13 Exa | Exa bench | 1 Exa Populated Board, 1 Way 10 Processor Chip (class A), 1 lcd screen, 2 Titanium Plates and 1 Notebook Keyboard |
| Legio 9 | Exa bench | 1 Exa Populated Board, 1 Delta Lake Processor Chip (class A), 1 Meitner Graphics Chip, 24 Exa Memory Chips, 1 lcd screen, 2 Titanium Plates and 1 Notebook Keyboard |
| Doodle Pixelbook Exa | Exa bench | 1 Exa Populated Board, 1 Razor Lake Processor Chip, 5 Exa Memory Chips, 1 Exa Controller Chip, 1 MicroLED Screen, 1 indium tin oxide foil, 2 Titanium Plates and 1 Notebook Keyboard |
| Pakard Chromobook Exa 14 | Exa bench | 1 Exa Populated Board, 1 Juniper Lake Processor Chip, 5 Exa Memory Chips, 1 Exa Controller Chip, 1 lcd screen, 2 Titanium Plates and 1 Notebook Keyboard |
| Exa Dock | Exa bench | 2 Titanium Plates, 1 Exa Etched Board, 2 Exa Controller Chips (class A), 2 copper wires and 1 steel rod |
| Exa Notebook Charger (140 W) | Exa bench | 1 ferrite, 1 copper coil, 2 Exa Controller Chips (class A), 1 polycarbonate sheet and 2 copper wires |
| Exa Notebook Battery | Exa bench | 4 lithium ion cells, 1 aluminium foil, 1 polycarbonate sheet and 1 Exa Controller Chip (class A) |
| 8 Exa Peripheral Cables | Exa bench | 6 copper wires, 2 gold nuggets and 1 Jacket Exa Peripheral Cable |
| Jacket Exa Peripheral Cable | Injection Moulder | 1 pvc sheet, on its Extrusion Die Exa Peripheral Cable |
| Co-Packaged Optic | Hybrid Bonder | 2 laser diode gallium arsenides, 1 Exa Controller Chip (class A) and 2 optical fibre |
| Jacket: Cat 8 Cable | Injection Moulder | 1 pvc sheet, on its Extrusion Die: Cat 8 Cable |
| Cat 8 Cable | Exa bench | 8 copper wires, 2 copper foils and 1 Jacket: Cat 8 Cable |
| Jacket: CPO Fibre Cable | Injection Moulder | 1 pvc sheet, on its Extrusion Die: CPO Fibre Cable |
| CPO Fibre Cable | Exa bench | 8 optical fibre, 2 Co-Packaged Optics and 1 Jacket: CPO Fibre Cable |
| Jacket: Hollow-Core Fibre Cable | Injection Moulder | 1 pvc sheet, on its Extrusion Die: Hollow-Core Fibre Cable |
| Hollow-Core Fibre Cable | Exa bench | 8 Hollow-Core Fibre, 1 steel rod and 1 Jacket: Hollow-Core Fibre Cable |
| Jacket: Photonic Link Cable | Injection Moulder | 2 pvc sheets, on its Extrusion Die: Photonic Link Cable |
| Photonic Link Cable | Exa bench | 16 optical fibre, 4 Co-Packaged Optics and 1 Jacket: Photonic Link Cable |

### AI and the QPU

The new dies:

- Advanced: Cdna 4 (graphics), Maia (processor), Tpx (processor), Trainium (processor), Wse 3 (processor, packaged whole as the wafer-scale engine).
- Exa: Cdna 10 (graphics), Cdna 11 (graphics), Cdna 12 (graphics), Cdna 13 (graphics), Cdna 5 (graphics), Cdna 6 (graphics), Cdna 7 (graphics), Cdna 8 (graphics), Cdna 9 (graphics), Hx1 (processor), Tpx (processor), Trainium (processor).

| Thing | Where | What it takes |
| --- | --- | --- |
| AI Server | Standard bench | 4 steel plates, 2 Standard etched boards, 2 Standard controller chips (class A), 8 expansion slot pcies, 4 power epses and 4 Standard case fans |
| GPU Interconnect Switch | Standard bench | 2 steel plates, 1 Standard etched board, 8 Standard controller chips (class A), 8 copper wires and 2 Standard case fans |
| Coolant Distribution Unit | Standard bench | 2 steel plates, 4 copper pipes, 2 electric motors, 1 Standard etched board, 1 Standard controller chip (class A), 1 liquid inlet and 1 liquid outlet |
| Power Shelf | Standard bench | 2 steel plates, 6 transformers, 1 Standard controller chip (class C), 8 copper wires and 1 Standard etched board |
| High Compute Switch | Standard bench | 2 steel plates, 1 Standard etched board, 4 Standard controller chips (class A), 8 copper foils and 2 Standard case fans |
| AI Rack | Standard bench | 12 steel plates, 4 steel rods, 1 Standard etched board, 4 copper pipes, 1 liquid inlet, 1 liquid outlet and 4 leds |
| Advanced AI Server | Advanced bench | 4 steel plates, 2 Advanced etched boards, 2 Advanced controller chips (class A), 8 expansion slot pcies, 4 power epses and 2 copper pipes |
| Advanced GPU Interconnect Switch | Advanced bench | 2 steel plates, 1 Advanced etched board, 8 Advanced controller chips (class A), 8 copper wires and 2 Advanced case fans |
| Advanced Coolant Distribution Unit | Advanced bench | 2 steel plates, 4 copper pipes, 2 electric motors, 1 Advanced etched board, 1 Advanced controller chip (class A), 1 liquid inlet and 1 liquid outlet |
| Advanced Power Shelf | Advanced bench | 2 steel plates, 6 transformers, 1 Advanced controller chip (class C), 8 copper wires and 1 Advanced etched board |
| Advanced High Compute Switch | Advanced bench | 2 steel plates, 1 Advanced etched board, 4 Advanced controller chips (class A), 8 copper foils and 2 Advanced case fans |
| Advanced AI Rack | Advanced bench | 12 steel plates, 4 steel rods, 1 Advanced etched board, 4 copper pipes, 1 liquid inlet, 1 liquid outlet and 4 leds |
| Exa AI Server | Exa bench | 4 steel plates, 2 Exa Etched Boards, 2 Exa Controller Chips (class A), 8 expansion slot pcies, 4 power epses and 2 copper pipes |
| Exa GPU Interconnect Switch | Exa bench | 2 steel plates, 1 Exa Etched Board, 8 Exa Controller Chips (class A), 8 copper wires and 2 Exa Case Fans |
| Exa Coolant Distribution Unit | Exa bench | 2 steel plates, 4 copper pipes, 2 electric motors, 1 Exa Etched Board, 1 Exa Controller Chip (class A), 1 liquid inlet and 1 liquid outlet |
| Exa Power Shelf | Exa bench | 2 steel plates, 6 transformers, 1 Exa Controller Chip (class C), 8 copper wires and 1 Exa Etched Board |
| Exa High Compute Switch | Exa bench | 2 steel plates, 1 Exa Etched Board, 4 Exa Controller Chips (class A), 8 copper foils and 2 Exa Case Fans |
| Exa AI Rack | Exa bench | 12 steel plates, 4 steel rods, 1 Exa Etched Board, 4 copper pipes, 1 liquid inlet, 1 liquid outlet and 4 leds |
| Envya Tessera B200 | Advanced bench | 2 Advanced Blackwell graphics chips (class C), 48 Advanced memory chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Advanced etched board, 1 aluminium plate, 1 Advanced case fan and 1 gold nugget |
| Envya Tessera B300 | Advanced bench | 2 Advanced Blackwell graphics chips (class D), 64 Advanced memory chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Advanced etched board, 1 aluminium plate, 1 Advanced case fan and 1 gold nugget |
| Velocion Radiance MI355X | Advanced bench | 8 CDNA 4 Graphics Chips (class A), 64 Advanced memory chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Advanced etched board, 1 aluminium plate, 1 Advanced case fan and 1 gold nugget |
| Envya Tessera R200 | Exa bench | 2 Rubin Graphics Chips (class A), 8 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Envya Tessera R300 | Exa bench | 4 Rubin Graphics Chips (class B), 29 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Velocion Radiance MI455X | Exa bench | 8 CDNA 5 Graphics Chips (class A), 12 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Velocion Radiance MI500X | Exa bench | 8 CDNA 6 Graphics Chips (class A), 16 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Envya Tessera F200 | Exa bench | 4 Feynman Graphics Chips (class A), 24 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Velocion Radiance MI600X | Exa bench | 10 CDNA 7 Graphics Chips (class A), 12 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Velocion Radiance MI700X | Exa bench | 10 CDNA 8 Graphics Chips (class A), 16 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Envya Tessera D200 | Exa bench | 6 Dirac Graphics Chips (class A), 18 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Velocion Radiance MI800X | Exa bench | 12 CDNA 9 Graphics Chips (class A), 10 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Velocion Radiance MI900X | Exa bench | 12 CDNA 10 Graphics Chips (class A), 12 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Envya Tessera N200 | Exa bench | 6 Noether Graphics Chips (class A), 28 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Velocion Radiance MI1000X | Exa bench | 18 CDNA 11 Graphics Chips (class A), 8 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Envya Tessera P200 | Exa bench | 6 Planck Graphics Chips (class A), 24 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Velocion Radiance MI1100X | Exa bench | 18 CDNA 12 Graphics Chips (class A), 10 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Envya Tessera BN200 | Exa bench | 6 Born Graphics Chips (class A), 32 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Velocion Radiance MI1200X | Exa bench | 18 CDNA 13 Graphics Chips (class A), 12 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Amazone Trainium 3 | Advanced bench | 1 Amazone Trainium Processor Chip (class A), 36 Advanced memory chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Advanced etched board, 1 copper plate and 1 gold nugget |
| Doodle TPX 7 Ironwood | Advanced bench | 1 Doodle TPX Processor Chip (class A), 48 Advanced memory chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Advanced etched board, 1 copper plate and 1 gold nugget |
| Midsoft Maia 200 | Advanced bench | 1 Midsoft Maia Processor Chip (class A), 54 Advanced memory chips, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Advanced etched board, 1 copper plate and 1 gold nugget |
| Doodle TPX 8i Zebrafish | Exa bench | 1 Doodle TPX Processor Chip (class A), 8 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Amazone Trainium 4 | Exa bench | 1 Amazone Trainium Processor Chip (class A), 8 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Doodle TPX 8t Sunfish | Exa bench | 2 Doodle TPX Processor Chips (class B), 8 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Amazone Trainium 5 | Exa bench | 2 Amazone Trainium Processor Chips (class B), 9 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Doodle TPX 9 | Exa bench | 3 Doodle TPX Processor Chips (class C), 9 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Doodle TPX 10 | Exa bench | 4 Doodle TPX Processor Chips (class D), 9 HBM4 Stacks, 2 tantalum capacitors, 4 ceramic capacitors, 2 inductors, 1 Exa Etched Board, 1 copper plate and 1 gold nugget |
| Exposed Wafer: Cerebrum WSE-3 | Advanced Lithography Station | 1 silicon wafer, 2 tin nuggets and 800 mB of photoresist, on its Mask: Cerebrum WSE-3 |
| Finished Wafer: Cerebrum WSE-3 | Deposition Chamber | 4 cobalt nuggets, 1 Doped Wafer: Cerebrum WSE-3 and 4 ruthenium nuggets |
| Doped Wafer: Cerebrum WSE-3 | Ion Implanter | 1 phosphorus dust and 1 Etched Wafer: Cerebrum WSE-3 |
| Etched Wafer: Cerebrum WSE-3 | Plasma Etcher | 1 Exposed Wafer: Cerebrum WSE-3, 800 mB of chlorine and 80 mB of argon |
| Cerebrum WSE-3 | Packaging Line | 1 Finished Wafer: Cerebrum WSE-3, 2 copper plates, 16 lead free solder nuggets and 2 epoxy resin plates |
| Cerebrum Systems CS-3 | Advanced bench | 1 Cerebrum WSE-3, 8 steel plates, 4 copper pipes, 1 liquid inlet, 1 liquid outlet, 4 Advanced controller chips (class A), 2 Advanced etched boards, 4 transformers and 4 optical fibre |
| Exposed Wafer: Tallas HX1 | Exa Lithography Station | 1 silicon wafer, 2 tin nuggets and 800 mB of photoresist, on its Mask: Tallas HX1 |
| Finished Wafer: Tallas HX1 | Deposition Chamber | 4 cobalt nuggets, 1 Doped Wafer: Tallas HX1 and 4 ruthenium nuggets |
| Doped Wafer: Tallas HX1 | Ion Implanter | 1 phosphorus dust and 1 Etched Wafer: Tallas HX1 |
| 4 Tallas HX1 Processor Chips | Packaging Line | 1 Finished Wafer: Tallas HX1, 4 lead free solder nuggets and 1 epoxy resin plate |
| Etched Wafer: Tallas HX1 | Plasma Etcher | 1 Exposed Wafer: Tallas HX1, 800 mB of chlorine and 80 mB of argon |
| Tallas HX1 | Exa bench | 1 Tallas HX1 Processor Chip (class A), 1 Exa Etched Board, 4 ceramic capacitors, 2 copper foils, 1 aluminium plate and 1 gold nugget |
| Exposed Wafer: Qubit | Exa Lithography Station | 1 silicon wafer, 2 tin nuggets and 800 mB of photoresist, on its Mask: Qubit |
| Finished Wafer: Qubit | Deposition Chamber | 1 Exposed Wafer: Qubit, 2 aluminium nuggets and 100 mB of oxygen |
| 4 Qubit Chips | Packaging Line | 1 Finished Wafer: Qubit, 8 gold bonding wires and 1 copper plate |
| IMB Kookaburra QPU | Exa bench | 1 Qubit Chip (class A), 1 copper plate, 8 copper wires, 4 ceramic capacitors and 1 Exa Controller Chip |
| IMB Cockatoo QPU | Exa bench | 2 Qubit Chips (class B), 1 copper plate, 8 copper wires, 4 ceramic capacitors and 1 Exa Controller Chip |
| IMB Starling QPU | Exa bench | 3 Qubit Chips (class C), 1 copper plate, 8 copper wires, 4 ceramic capacitors and 1 Exa Controller Chip |
| IMB Kestrel QPU | Exa bench | 5 Qubit Chips (class D), 1 copper plate, 8 copper wires, 4 ceramic capacitors and 1 Exa Controller Chip |
| IMB Blue Jay QPU | Exa bench | 16 Qubit Chips (class E), 1 copper plate, 8 copper wires, 4 ceramic capacitors and 1 Exa Controller Chip |
| IMB Peregrine QPU | Exa bench | 32 Qubit Chips (class F), 1 copper plate, 8 copper wires, 4 ceramic capacitors and 1 Exa Controller Chip |
| IMB Albatross QPU | Exa bench | 63 Qubit Chips, 1 copper plate, 8 copper wires, 4 ceramic capacitors and 1 Exa Controller Chip |
| QPU Chandelier | Exa bench | 8 gold nuggets, 4 copper plates, 8 copper foils, 4 ceramic capacitors and 4 steel rods |
| Dilution Refrigerator | Exa bench | 4 stainless steel plates, 6 copper pipes, 2 electric motors, 2 transformers, 1 liquid inlet and 1 liquid outlet |
| Data Port | Exa bench | 2 iron ingots, 2 optical fibres, 1 gallium arsenide laser diode, 1 Exa Etched Board and 1 Exa Controller Chip |
| QPU Control Electronics | Exa bench | 4 steel plates, 2 Exa Etched Boards, 4 Exa Controller Chips (class C), 8 copper wires and 2 Exa Case Fans |
| Quantum Computer | Crafting Table | `machine terminal / QPU Control Electronics` |

AI Slop has no recipe: a failed INFER gives it.
