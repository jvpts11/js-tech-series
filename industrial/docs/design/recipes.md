# Recipes

What every block and item of J's Industrial is made of, and where, from the T0 to the T2. The machines and
their numbers are in [Machines](machines.md), the chemistry behind them in [Chemistry](chemistry.md) and
the metals in [Metallurgy](metallurgy.md). Every number is a first estimate, and every recipe is data
that JEI, EMI and the manuals show and that a modpack can change.

## The rules every recipe obeys

1. **No loops.** Starting from the world's resources, every item and block becomes available; nothing needs itself,
   or something made from it, to be made.
2. **Tier order.** The first way to make a thing of a tier uses only stations and inputs of that tier or below, and
   every tier's first machines are made from the tiers below. Inside a tier, a machine needs another of its tier only
   if that one comes before it.
3. **No dead ends.** Everything has a way to be made and a use, unless it is an end product (a block, a tool, armour,
   a fuel that is burnt); every byproduct has a use.
4. **Every thing its own item.** No variant kept in an item's data: each form, die, mould and part is its own item,
   with its name, icon and recipes in JEI and EMI.
5. **One recipe, one result, per station.** In one station no two recipes take the same things: Crafting Table grids
   are compared with their mirror and with every vanilla grid, machine recipes by their inputs and amounts. A die, a
   mould or a sapling kept in its slot counts as an input, so one machine makes many parts.
6. **No lot fits inside another.** For each kind of machine recipe, no recipe's inputs hold another whole recipe of
   the same kind, so the result is the same however the machine is fed.
7. **No tedium gates.** No dye, no mob drop and no vanilla gadget as a component (a hopper is not a pump, a comparator
   not a chip, a bucket not a tank). Vanilla's mined and grown things are fine.
8. **Everything automates.** From the T1 on, everything can be made by stations that run on their own once its
   tier's machines exist. Making by hand is the T0's way, and an alternative later, never the only way.
9. **Nothing hidden.** Every recipe shows in JEI, EMI and the manuals; no recipe of the T0 to T2 needs research.
10. **The right station.** The Crafting Table makes what is mechanical and simply assembled, its grid reading as the
    object, with the parts that identify it (a gear, a motor, a valve); there are no shapeless table recipes. Processed
    materials and complex parts come from machines.
11. **Real processes.** Chemistry is the real reaction in its real proportions; by hand gives half of what a machine
    makes where the machine makes more than it takes, two of three where it makes one of one.
12. **Only J's Core, J's Industrial and the game.** The recipes take J's Industrial's own items, J's Core's shared
    materials and content and vanilla's mined and grown things, never another series mod's items. Materials are asked
    by their common tags (`c:plates/copper`), so other mods' materials work too.
13. **Shared blocks have one recipe**, whichever multiblock uses them; a large variant costs at least what its
    footprint of small ones would.
14. **Bigger costs more.** In a family (cables by class, tanks by size), each bigger or stronger member costs at least
    one more of something it counts.

J's Core's easy recipes for the things it shares carry the condition "J's Industrial is not loaded": with J's
Industrial installed, the recipes below replace them; the Core's upgrades of the T3 to T5 keep their easy recipes
until J's Industrial makes those tiers.

## How the recipes are written

- A Crafting Table recipe is its grid, rows from top to bottom separated by slashes, each cell a letter
  and a dot for an empty one, followed by what each letter stands for.
- A machine recipe is what goes in, then what comes out, then its byproducts, the tools it keeps (a die,
  a mould, a catalyst gauze, worn but not spent) and its time. Liquids and gases are counted in mB.
- An ingredient written as `#c:...` is a common tag: any mod's item carrying it serves.

## T0, the hand-worked age

### Crafting Table

- **Bellows**: `PCP / PCP / .S.` (P Oak Planks, C Canvas, S Stick).
- **Block of Bronze**: `III / III / III` (I Bronze Ingot).
- **Block of Tin**: `III / III / III` (I Tin Ingot).
- **Bloomery**: `C.C / CBC / CBC` (C Clay Ball, B Bricks).
- **Bronze Bearing**: `H / B` (H Forge Hammer, B Bronze Ingot); keeps Forge Hammer.
- **5 Bronze Dust**: `CCC / CCC / TMT` (M Mortar, C Copper Dust, T Tin Dust); keeps Mortar.
- **2 Bronze Dust**: `III / .M.` (M Mortar, I Bronze Ingot); keeps Mortar.
- **Bronze Ingot**: `NNN / NNN / NNN` (N Bronze Nugget).
- **9 Bronze Ingot**: `B` (B Block of Bronze).
- **9 Bronze Nugget**: `I` (I Bronze Ingot).
- **2 Bronze Plate**: `.H. / III` (H Forge Hammer, I Bronze Ingot); keeps Forge Hammer.
- **Cam**: `P / R` (P Wrought Iron Plate, R Wrought Iron Rod).
- **Canvas**: `FF / FF` (F Plant Fibre).
- **Charcoal Dust**: `C / M` (M Mortar, C Charcoal); keeps Mortar.
- **Clockwork Circuit**: `GCG / PPP` (P Bronze Plate, C Cam, G Wrought Iron Gear).
- **2 Copper Dust**: `III / .M.` (M Mortar, I Copper Ingot); keeps Mortar.
- **Copper Ingot**: `NNN / NNN / NNN` (N Copper Nugget).
- **9 Copper Nugget**: `I` (I Copper Ingot).
- **Copper Wire**: `ID` (D Draw Plate, I Copper Ingot); also 0.125 Copper Scrap; keeps Draw Plate.
- **Draw Plate**: `.F. / III` (I Iron Ingot, F Flint).
- **Drive Shaft**: `BRB` (B Bronze Bearing, R Wrought Iron Rod).
- **Fire Grate**: `R.R / R.R / R.R` (R Wrought Iron Rod).
- **2 Fireclay**: `CFC` (C Clay Ball, F Flint Dust).
- **Flint Dust**: `F / M` (M Mortar, F Flint); keeps Mortar.
- **Forge Hammer**: `II / II / .S` (I Iron Ingot, S Stick).
- **Gate Valve**: `.R. / IPI` (R Wrought Iron Rod, I Bronze Ingot, P Wrought Iron Plate).
- **Gear Train**: `GG. / .GG / PPP` (G Wrought Iron Gear, P Wrought Iron Plate).
- **Impeller**: `P.P / .R. / P.P` (P Wrought Iron Plate, R Wrought Iron Rod).
- **Mechanical Circuit**: `PPP / GCG` (P Oak Planks, C Cam, G Wrought Iron Gear).
- **Mortar**: `..F / S.S / .S.` (S Stone, F Flint).
- **Plant Fibre**: `GGG` (G Short Grass).
- **2 Plant Fibre**: `C / G` (C Sugar Cane, G Short Grass).
- **2 Tin Dust**: `III / .M.` (M Mortar, I Tin Ingot); keeps Mortar.
- **Tin Ingot**: `NNN / NNN / NNN` (N Tin Nugget).
- **9 Tin Ingot**: `B` (B Block of Tin).
- **9 Tin Nugget**: `I` (I Tin Ingot).
- **2 Unfired Silica Brick**: `SS / SC` (S Sand, C Clay Ball).
- **Wooden Cask**: `P.P / WPW / PPP` (P Oak Planks, W Wrought Iron Plate).
- **2 Wrought Iron Gear**: `.P. / PRP / .P.` (P Wrought Iron Plate, R Wrought Iron Rod).
- **Wrought Iron Ingot**: `H / B` (H Forge Hammer, B Wrought Iron Bloom); keeps Forge Hammer; the bloom beaten, its slag out.
- **Wrought Iron Ingot**: `NNN / NNN / NNN` (N Wrought Iron Nugget).
- **9 Wrought Iron Nugget**: `I` (I Wrought Iron Ingot).
- **2 Wrought Iron Plate**: `.H. / III` (H Forge Hammer, I Wrought Iron Ingot); keeps Forge Hammer.
- **8 Wrought Iron Rivet**: `H / R / R` (H Forge Hammer, R Wrought Iron Rod); keeps Forge Hammer.
- **Wrought Iron Rod**: `ID` (D Draw Plate, I Wrought Iron Ingot); also 0.125 Wrought Iron Scrap; keeps Draw Plate.

### Blast Furnace

- **Bronze Ingot**: Bronze Dust; 5 s.
- **Bronze Nugget**: Bronze Scrap; 5 s.
- **Copper Ingot**: 1 mB of `#c:raw_materials/cuprite`; 5 s; level 1.
- **Copper Ingot**: 1 mB of `#c:ores/cuprite`; 5 s; level 1.
- **Copper Ingot**: 1 mB of `#c:raw_materials/malachite`; 5 s; level 1.
- **Copper Ingot**: 1 mB of `#c:ores/malachite`; 5 s; level 1.
- **Copper Ingot**: Copper Dust; 5 s.
- **Copper Ingot**: Copper Cathode; 5 s.
- **Copper Nugget**: Copper Scrap; 5 s.
- **Gold Ingot**: 1 mB of `#c:raw_materials/electrum`; 5 s; level 1.
- **Gold Ingot**: 1 mB of `#c:ores/electrum`; 5 s; level 1.
- **Gold Ingot**: Gold Dust; 5 s.
- **Gold Nugget**: Gold Scrap; 5 s.
- **Iron Ingot**: 1 mB of `#c:raw_materials/hematite`; 5 s; level 1.
- **Iron Ingot**: 1 mB of `#c:ores/hematite`; 5 s; level 1.
- **Iron Ingot**: 1 mB of `#c:raw_materials/magnetite`; 5 s; level 1.
- **Iron Ingot**: 1 mB of `#c:ores/magnetite`; 5 s; level 1.
- **Iron Ingot**: 1 mB of `#c:raw_materials/siderite`; 5 s; level 1.
- **Iron Ingot**: 1 mB of `#c:ores/siderite`; 5 s; level 1.
- **Iron Ingot**: Iron Dust; 5 s.
- **Iron Nugget**: Iron Scrap; 5 s.
- **Tin Ingot**: 1 mB of `#c:raw_materials/cassiterite`; 5 s; level 1.
- **Tin Ingot**: 1 mB of `#c:ores/cassiterite`; 5 s; level 1.
- **Tin Ingot**: 1 mB of `#c:raw_materials/tin`; 5 s; level 1.
- **Tin Ingot**: 1 mB of `#c:ores/tin`; 5 s; level 1.
- **Tin Ingot**: Tin Dust; 5 s.
- **Tin Nugget**: Tin Scrap; 5 s.
- **Wrought Iron Nugget**: Wrought Iron Scrap; 5 s.

### Furnace

- **Bronze Ingot**: Bronze Dust; 10 s.
- **Bronze Nugget**: Bronze Scrap; 10 s.
- **Copper Ingot**: 1 mB of `#c:raw_materials/cuprite`; 10 s; level 1.
- **Copper Ingot**: 1 mB of `#c:ores/cuprite`; 10 s; level 1.
- **Copper Ingot**: 1 mB of `#c:raw_materials/malachite`; 10 s; level 1.
- **Copper Ingot**: 1 mB of `#c:ores/malachite`; 10 s; level 1.
- **Copper Ingot**: Copper Dust; 10 s.
- **Copper Ingot**: Copper Cathode; 10 s.
- **Copper Nugget**: Copper Scrap; 10 s.
- **Firebrick**: Fireclay; 10 s.
- **Gold Ingot**: 1 mB of `#c:raw_materials/electrum`; 10 s; level 1.
- **Gold Ingot**: 1 mB of `#c:ores/electrum`; 10 s; level 1.
- **Gold Ingot**: Gold Dust; 10 s.
- **Gold Nugget**: Gold Scrap; 10 s.
- **Iron Ingot**: 1 mB of `#c:raw_materials/hematite`; 10 s; level 1.
- **Iron Ingot**: 1 mB of `#c:ores/hematite`; 10 s; level 1.
- **Iron Ingot**: 1 mB of `#c:raw_materials/magnetite`; 10 s; level 1.
- **Iron Ingot**: 1 mB of `#c:ores/magnetite`; 10 s; level 1.
- **Iron Ingot**: 1 mB of `#c:raw_materials/siderite`; 10 s; level 1.
- **Iron Ingot**: 1 mB of `#c:ores/siderite`; 10 s; level 1.
- **Iron Ingot**: Iron Dust; 10 s.
- **Iron Nugget**: Iron Scrap; 10 s.
- **Raw Rubber**: Rubber Tree Resin; 10 s.
- **Silica Brick**: Unfired Silica Brick; 10 s.
- **Tin Ingot**: 1 mB of `#c:raw_materials/cassiterite`; 10 s; an oxide, smelted as the game smelts iron (J's Core).
- **Tin Ingot**: 1 mB of `#c:ores/cassiterite`; 10 s; level 1.
- **Tin Ingot**: 1 mB of `#c:raw_materials/tin`; 10 s; level 1.
- **Tin Ingot**: 1 mB of `#c:ores/tin`; 10 s; level 1.
- **Tin Ingot**: Tin Dust; 10 s.
- **Tin Nugget**: Tin Scrap; 10 s.
- **Wrought Iron Nugget**: Wrought Iron Scrap; 10 s.

### Bloomery

- **2 Wrought Iron Bloom**: 3 Raw Iron + 3 Charcoal Dust; 30 s; worked by hand with the bellows.

## T1, electromechanical

### Crafting Table

- **Analog Multimeter**: `cmc / .k.` (c Copper Ingot, m Panel Meter, k Knife Switch).
- **Assembler**: `1E1 / THT / .M.` (1 Relay, E Electromechanical Circuit, H Basic Machine Hull, M Electric Motor, T Gear Train).
- **3 Bare Copper Cable**: `WWW` (W Copper Wire).
- **Basic Electrolyser**: `cEc / wHw / www` (E Electromechanical Circuit, H Basic Machine Hull, c Copper Ingot, w Glass).
- **Basic Machine Hull**: `PrP / P.P / PrP` (P Wrought Iron Plate, r Wrought Iron Rivet).
- **Basic Wrench**: `P.P / .P. / .R.` (P Wrought Iron Plate, R Wrought Iron Rod).
- **Birkeland-Eyde Arc**: `eEe / CHC / LiL` (C Copper Coil, E Electromechanical Circuit, H Basic Machine Hull, L Laminated Iron Core, e Carbon Electrode, i Porcelain Insulator).
- **Blower**: `PIP / PMP` (I Impeller, M Electric Motor, P Wrought Iron Plate).
- **Boric Acid Works**: `PEP / wHw / PVP` (E Electromechanical Circuit, H Basic Machine Hull, P Wrought Iron Plate, V Gate Valve, w Glass).
- **Brass Ingot**: `NNN / NNN / NNN` (N Brass Nugget).
- **Bronze Axe**: `II / IS / .S` (I Bronze Ingot, S Stick).
- **Bronze Boots**: `I.I / I.I` (I Bronze Ingot).
- **Bronze Chestplate**: `I.I / III / III` (I Bronze Ingot).
- **Bronze Helmet**: `III / I.I` (I Bronze Ingot).
- **Bronze Hoe**: `II / .S / .S` (I Bronze Ingot, S Stick).
- **Bronze Leggings**: `III / I.I / I.I` (I Bronze Ingot).
- **Bronze Pickaxe**: `III / .S. / .S.` (I Bronze Ingot, S Stick).
- **Bronze Shovel**: `I / S / S` (I Bronze Ingot, S Stick).
- **Bronze Sword**: `I / I / S` (I Bronze Ingot, S Stick).
- **Bronze Wire**: `ID` (D Draw Plate, I Bronze Ingot); also 0.125 Bronze Scrap; keeps Draw Plate.
- **Brushed Motor**: `.e. / CMC / PDP` (e Carbon Electrode, C Copper Coil, M Electric Motor, P Wrought Iron Plate, D Drive Shaft).
- **Bucket Elevator**: `PbP / PbP / PMP` (M Electric Motor, P Wrought Iron Plate, b Drive Belt).
- **Bunker**: `PrP / P.P / PPP` (P Wrought Iron Plate, r Wrought Iron Rivet).
- **Burner**: `.V. / fFf` (F Fire Grate, V Gate Valve, f Firebrick).
- **Cable Machine**: `DED / THT / bMb` (D Drive Shaft, E Electromechanical Circuit, H Basic Machine Hull, M Electric Motor, T Gear Train, b Drive Belt).
- **Calender**: `DED / DHD / bMb` (D Drive Shaft, E Electromechanical Circuit, H Basic Machine Hull, M Electric Motor, b Drive Belt).
- **4 Catwalk**: `RRR / RrR` (R Wrought Iron Rod, r Wrought Iron Rivet).
- **Charging Car**: `P.P / PMP / Z.Z` (M Electric Motor, P Wrought Iron Plate, Z Flanged Wheel).
- **Charging Holes**: `P.P / fPf` (P Wrought Iron Plate, f Firebrick).
- **Check Valve**: `pSp` (p Copper Pipe, S Iron Spring).
- **Coal Generator**: `CDC / fHf / fFf` (C Copper Coil, D Drive Shaft, F Fire Grate, H Basic Machine Hull, f Firebrick).
- **Coil Winder**: `CEC / .HT / .M.` (C Copper Coil, E Electromechanical Circuit, H Basic Machine Hull, M Electric Motor, T Gear Train).
- **Coke Oven Door**: `PfP / PfP / PRP` (P Wrought Iron Plate, R Wrought Iron Rod, f Firebrick).
- **2 Coke Wharf**: `f.. / ff. / PPP` (P Wrought Iron Plate, f Firebrick).
- **3 Column Cladding**: `PvP / PvP / PvP` (P Wrought Iron Plate, v Canvas).
- **Compressor**: `RER / RHR / PMP` (E Electromechanical Circuit, H Basic Machine Hull, M Electric Motor, P Wrought Iron Plate, R Wrought Iron Rod).
- **Control Panel**: `mkm / PEP / PPP` (E Electromechanical Circuit, P Wrought Iron Plate, k Knife Switch, m Panel Meter).
- **Copper Axe**: `II / IS / .S` (I Copper Ingot, S Stick).
- **Copper Boots**: `I.I / I.I` (I Copper Ingot).
- **Copper Chestplate**: `I.I / III / III` (I Copper Ingot).
- **Copper Coil**: `WWW / WRW / WWW` (W Copper Wire, R Wrought Iron Rod).
- **Copper Helmet**: `III / I.I` (I Copper Ingot).
- **Copper Hoe**: `II / .S / .S` (I Copper Ingot, S Stick).
- **Copper Leggings**: `III / I.I / I.I` (I Copper Ingot).
- **Copper Pickaxe**: `III / .S. / .S.` (I Copper Ingot, S Stick).
- **2 Copper Pipe**: `usu` (u Copper Tube, s Solder Wire); soldered plumbing.
- **2 Copper Plate**: `.H. / III` (H Forge Hammer, I Copper Ingot); keeps Forge Hammer.
- **Copper Shovel**: `I / S / S` (I Copper Ingot, S Stick).
- **Copper Sword**: `I / I / S` (I Copper Ingot, S Stick).
- **Crate**: `lPl / P.P / lPl` (l Oak Planks, P Wrought Iron Plate).
- **Cyanidation Tank**: `PEP / IHI / PVP` (E Electromechanical Circuit, H Basic Machine Hull, I Impeller, P Wrought Iron Plate, V Gate Valve).
- **Distribution Transformer**: `i.i / CLC / PPP` (i Porcelain Insulator, C Copper Coil, L Laminated Iron Core, P Wrought Iron Plate).
- **Door Lift Column**: `.T. / NRN / .M.` (M Electric Motor, N Riveted Girder, R Wrought Iron Rod, T Gear Train).
- **2 Drive Belt**: `xxx / vvv` (x Vulcanised Rubber, v Canvas).
- **Electric Furnace**: `eEe / fHf / fCf` (C Copper Coil, E Electromechanical Circuit, H Basic Machine Hull, e Carbon Electrode, f Firebrick).
- **Electric Motor**: `PCP / BRB / .C.` (P Wrought Iron Plate, C Copper Coil, R Wrought Iron Rod, B Bronze Bearing).
- **Electromechanical Circuit**: `WIW / RPR / .P.` (W Copper Wire, I Soldering Iron, R Relay, P Oak Planks); keeps Soldering Iron.
- **Electroplating Tank**: `cEc / PHP / PCP` (C Copper Coil, E Electromechanical Circuit, H Basic Machine Hull, P Wrought Iron Plate, c Copper Ingot).
- **Extractor**: `PEP / wHw / .M.` (E Electromechanical Circuit, H Basic Machine Hull, M Electric Motor, P Wrought Iron Plate, w Glass).
- **Fermenter**: `uEu / lHl / PVP` (E Electromechanical Circuit, H Basic Machine Hull, P Wrought Iron Plate, V Gate Valve, l Oak Planks, u Copper Tube).
- **Gas Cylinder**: `.V. / I.I / III` (V Gate Valve, I Iron Plate).
- **Gas Inlet**: `PSP / PuP / PPP` (P Wrought Iron Plate, S Iron Spring, u Copper Tube).
- **Gas Outlet**: `PPP / PuP / PSP` (P Wrought Iron Plate, S Iron Spring, u Copper Tube).
- **Gasholder Crown**: `rPr / PVP` (P Wrought Iron Plate, V Gate Valve, r Wrought Iron Rivet).
- **Gasholder Lift**: `ZPZ / PrP` (P Wrought Iron Plate, Z Flanged Wheel, r Wrought Iron Rivet).
- **2 Gasholder Tank Plate**: `PrP / PrP` (P Wrought Iron Plate, r Wrought Iron Rivet).
- **2 Gold Dust**: `III / .M.` (M Mortar, I Gold Ingot); keeps Mortar.
- **2 Gold Plate**: `.H. / III` (H Forge Hammer, I Gold Ingot); keeps Forge Hammer.
- **Gold Wire**: `ID` (D Draw Plate, I Gold Ingot); also 0.125 Gold Scrap; keeps Draw Plate.
- **4 Handrail**: `RRR / R.R` (R Wrought Iron Rod).
- **Ice Machine**: `uEu / pHp / UMU` (E Electromechanical Circuit, H Basic Machine Hull, M Electric Motor, U Tube Bundle, p Pressure Gauge, u Copper Tube).
- **Industrial Hopper**: `P.P / PrP / .P.` (P Wrought Iron Plate, r Wrought Iron Rivet).
- **6 Insulated Copper Cable**: `RRR / WWW / RRR` (R Vulcanised Rubber, W Copper Wire).
- **Iodine Works**: `uEu / fHf / PVP` (E Electromechanical Circuit, H Basic Machine Hull, P Wrought Iron Plate, V Gate Valve, f Firebrick, u Copper Tube).
- **2 Iron Dust**: `III / .M.` (M Mortar, I Iron Ingot); keeps Mortar.
- **4 Iron Frame**: `N.N / .r. / N.N` (N Riveted Girder, r Wrought Iron Rivet).
- **2 Iron Gas Pipe**: `IrI` (I Iron Plate, r Wrought Iron Rivet).
- **2 Iron Plate**: `.H. / III` (H Forge Hammer, I Iron Ingot); keeps Forge Hammer.
- **2 Iron Vessel Plating**: `PrP / rPr / PrP` (P Wrought Iron Plate, r Wrought Iron Rivet).
- **Iron Wire**: `ID` (D Draw Plate, I Iron Ingot); also 0.125 Iron Scrap; keeps Draw Plate.
- **Item Inlet**: `PTP / P.P / PPP` (P Wrought Iron Plate, T Gear Train).
- **Item Outlet**: `PPP / P.P / PTP` (P Wrought Iron Plate, T Gear Train).
- **2 Kiln Band**: `RrR / fff / RrR` (R Wrought Iron Rod, f Firebrick, r Wrought Iron Rivet).
- **Kiln Car**: `fff / PPP / Z.Z` (P Wrought Iron Plate, Z Flanged Wheel, f Firebrick).
- **2 Kiln Casing**: `PfP / fsf / PfP` (P Wrought Iron Plate, f Firebrick, s Silica Brick).
- **Kiln Door**: `PrP / fff / PrP` (P Wrought Iron Plate, f Firebrick, r Wrought Iron Rivet).
- **Kiln Draw**: `fPf / fFf` (F Fire Grate, P Wrought Iron Plate, f Firebrick).
- **Kiln Top**: `P.P / PTP / fff` (P Wrought Iron Plate, T Gear Train, f Firebrick).
- **2 Knife Switch**: `.R. / ccc / TTT` (R Wrought Iron Rod, c Copper Ingot, T Stone).
- **2 Laminated Iron Core**: `PPP / aaa / PPP` (P Wrought Iron Plate, a Paper).
- **Large Bunker**: `11 / 11 / 11` (1 Bunker).
- **Lathe**: `.E. / DHD / BMB` (B Bronze Bearing, D Drive Shaft, E Electromechanical Circuit, H Basic Machine Hull, M Electric Motor).
- **Lead Chamber**: `1E1 / 1H1 / 1V1` (1 Lead Ingot, E Electromechanical Circuit, H Basic Machine Hull, V Gate Valve).
- **2 Lead Dust**: `III / .M.` (M Mortar, I Lead Ingot); keeps Mortar.
- **Lead Ingot**: `NNN / NNN / NNN` (N Lead Nugget).
- **Lineman's Gloves**: `x.x / x.x` (x Vulcanised Rubber).
- **Liquid Inlet**: `PVP / PuP / PPP` (P Wrought Iron Plate, V Gate Valve, u Copper Tube).
- **Liquid Outlet**: `PPP / PuP / PVP` (P Wrought Iron Plate, V Gate Valve, u Copper Tube).
- **Macerator**: `GEG / GHG / .M.` (E Electromechanical Circuit, G Wrought Iron Gear, H Basic Machine Hull, M Electric Motor).
- **2 Manganese Dust**: `III / .M.` (M Mortar, I Manganese Ingot); keeps Mortar.
- **Manual Valve**: `pVp` (p Copper Pipe, V Gate Valve).
- **2 Manway**: `rrr / rPr / rrr` (P Wrought Iron Plate, r Wrought Iron Rivet).
- **Merger**: `c.c / .T. / .c.` (c Rubber Belt Conveyor, T Gear Train).
- **Mixer**: `.M. / EHP / PIP` (E Electromechanical Circuit, H Basic Machine Hull, I Impeller, M Electric Motor, P Wrought Iron Plate).
- **Muffler**: `vPv / P.P / vPv` (v Canvas, P Wrought Iron Plate).
- **Nickel Ingot**: `NNN / NNN / NNN` (N Nickel Nugget).
- **Panel Meter**: `.g. / PCP / .S.` (g Glass Pane, P Wrought Iron Plate, C Copper Coil, S Iron Spring).
- **Paper Machine**: `DED / vHv / bMb` (D Drive Shaft, E Electromechanical Circuit, H Basic Machine Hull, M Electric Motor, b Drive Belt, v Canvas).
- **Pipe Header**: `u.u / PPP` (P Wrought Iron Plate, u Copper Tube).
- **Pipe Wrench**: `PP. / .T. / .R.` (P Wrought Iron Plate, T Gear Train, R Wrought Iron Rod).
- **Power Inlet (Low Voltage)**: `PwP / PcP / PPP` (P Wrought Iron Plate, w Glass, c Copper Ingot).
- **Pressure Gauge**: `.g. / IuI / .S.` (g Glass Pane, I Brass Ingot, u Copper Tube, S Iron Spring).
- **2 Process Pipe**: `PrP` (P Wrought Iron Plate, r Wrought Iron Rivet).
- **Process Tank**: `P.P / PgP / PVP` (P Wrought Iron Plate, V Gate Valve, g Glass Pane).
- **Prospecting Pick**: `BBm / .R. / .R.` (B Bronze Ingot, m Panel Meter, R Wrought Iron Rod).
- **Puller**: `.c. / PSP` (P Wrought Iron Plate, S Iron Spring, c Rubber Belt Conveyor).
- **Pusher**: `PSP / .c.` (P Wrought Iron Plate, S Iron Spring, c Rubber Belt Conveyor).
- **Relay**: `PW / Cl` (P Wrought Iron Plate, W Copper Wire, C Copper Coil, l Oak Planks).
- **Relay Control Terminal**: `mkm / gEg / PPP` (m Panel Meter, k Knife Switch, g Glass Pane, E Electromechanical Circuit, P Wrought Iron Plate).
- **Repair Kit**: `rGr / PBP / rSr` (r Wrought Iron Rivet, G Wrought Iron Gear, P Wrought Iron Plate, B Bronze Bearing, S Iron Spring).
- **2 Rewirable Fuse**: `.i. / csc` (i Porcelain Insulator, c Copper Ingot, s Solder Wire).
- **2 Riveted Girder**: `PPP / .r. / PPP` (P Wrought Iron Plate, r Wrought Iron Rivet).
- **3 Riveted Tank Plate**: `PrP / PrP / PrP` (P Wrought Iron Plate, r Wrought Iron Rivet).
- **Roof Hatch**: `PRP / rPr` (P Wrought Iron Plate, R Wrought Iron Rod, r Wrought Iron Rivet).
- **4 Rubber Belt Conveyor**: `bbb / RDR` (b Drive Belt, R Wrought Iron Rod, D Drive Shaft).
- **Salt Evaporation Pond**: `SSS / CCC` (S Cobblestone, C Clay Ball).
- **Sawmill**: `GEG / bHb / .M.` (E Electromechanical Circuit, G Wrought Iron Gear, H Basic Machine Hull, M Electric Motor, b Drive Belt).
- **Silica Bricks**: `ss / ss` (s Silica Brick).
- **2 Silo Wall**: `PPP / r.r / PPP` (P Wrought Iron Plate, r Wrought Iron Rivet).
- **2 Silver Dust**: `III / .M.` (M Mortar, I Silver Ingot); keeps Mortar.
- **Small Rotary Drum**: `PPP / TDB / PPP` (B Bronze Bearing, D Drive Shaft, P Wrought Iron Plate, T Gear Train).
- **Solder Ingot**: `NNN / NNN / NNN` (N Solder Nugget).
- **Soldering Iron**: `..c / .R. / l..` (c Copper Ingot, R Wrought Iron Rod, l Oak Planks).
- **Splitter**: `.c. / cTc` (c Rubber Belt Conveyor, T Gear Train).
- **2 Stack**: `PfP / PfP` (P Wrought Iron Plate, f Firebrick).
- **2 Structural Column**: `.N. / rNr / .N.` (N Riveted Girder, r Wrought Iron Rivet).
- **Superphosphate Works**: `GEG / PHP / PMP` (E Electromechanical Circuit, G Wrought Iron Gear, H Basic Machine Hull, M Electric Motor, P Wrought Iron Plate).
- **Tank Vent**: `.P. / PVP` (P Wrought Iron Plate, V Gate Valve).
- **2 Tank Window**: `PrP / rgr / PrP` (P Wrought Iron Plate, g Glass Pane, r Wrought Iron Rivet).
- **Tar Still**: `uEu / PHP / fFf` (E Electromechanical Circuit, F Fire Grate, H Basic Machine Hull, P Wrought Iron Plate, f Firebrick, u Copper Tube).
- **Thermoelectric Generator**: `1R1 / iHi / 1R1` (1 Constantan Ingot, H Basic Machine Hull, R Wrought Iron Rod, i Porcelain Insulator).
- **2 Tin Plate**: `.H. / III` (H Forge Hammer, I Tin Ingot); keeps Forge Hammer.
- **Tin Wire**: `ID` (D Draw Plate, I Tin Ingot); also 0.125 Tin Scrap; keeps Draw Plate.
- **Tube Bundle**: `uuu / PuP / uuu` (u Copper Tube, P Wrought Iron Plate).
- **Voltage Tester**: `c.c / .m.` (c Copper Ingot, m Panel Meter).
- **Water Pump**: `.E. / VHV / IMI` (E Electromechanical Circuit, H Basic Machine Hull, I Impeller, M Electric Motor, V Gate Valve).
- **Water Wheel Generator**: `lll / lDl / C1C` (l Oak Planks, D Drive Shaft, C Copper Coil, 1 `#jsindustrial:circuits/mechanical`).
- **Winch**: `PWP / PTP / .M.` (P Wrought Iron Plate, W Wire Rope, T Gear Train, M Electric Motor).
- **Wind Generator**: `vRv / CDC / .T.` (v Canvas, R Wrought Iron Rod, C Copper Coil, D Drive Shaft, T Gear Train).
- **Wire Cutters**: `P.P / .P. / R.R` (P Wrought Iron Plate, R Wrought Iron Rod).
- **Wire Drawer**: `.E. / 1HT / .M.` (1 Draw Plate, E Electromechanical Circuit, H Basic Machine Hull, M Electric Motor, T Gear Train).
- **Wood Distillation Retort**: `fuf / PHP / fFf` (F Fire Grate, H Basic Machine Hull, P Wrought Iron Plate, f Firebrick, u Copper Tube).
- **Wood Treatment Tank**: `PEP / PHP / PVP` (E Electromechanical Circuit, H Basic Machine Hull, P Wrought Iron Plate, V Gate Valve).
- **2 Wooden Pole**: `T / T / T` (T Treated Wood).
- **2 Zinc Dust**: `III / .M.` (M Mortar, I Zinc Ingot); keeps Mortar.
- **Zinc Ingot**: `NNN / NNN / NNN` (N Zinc Nugget).

### Blast Furnace

- **Arsenical Bronze Ingot**: Arsenical Bronze Dust; 5 s.
- **Brass Ingot**: Brass Dust; 5 s.
- **Constantan Ingot**: Constantan Dust; 5 s.
- **Lead Ingot**: 1 mB of `#c:raw_materials/lead`; 5 s; level 1.
- **Lead Ingot**: 1 mB of `#c:ores/lead`; 5 s; level 1.
- **Lead Ingot**: Lead Dust; 5 s.
- **Manganese Ingot**: Manganese Dust; 5 s.
- **Nickel Ingot**: 1 mB of `#c:raw_materials/nickel`; 5 s; level 1.
- **Nickel Ingot**: 1 mB of `#c:ores/nickel`; 5 s; level 1.
- **Nickel Ingot**: Nickel Dust; 5 s.
- **Nickel Ingot**: Nickel Cathode; 5 s.
- **Silver Ingot**: Silver Dust; 5 s.
- **Solder Ingot**: Solder Dust; 5 s.
- **Solder Nugget**: Solder Scrap; 5 s.
- **Zinc Ingot**: 1 mB of `#c:raw_materials/zinc`; 5 s; level 1.
- **Zinc Ingot**: 1 mB of `#c:ores/zinc`; 5 s; level 1.
- **Zinc Ingot**: Zinc Dust; 5 s.
- **Zinc Ingot**: Zinc Cathode; 5 s.

### Furnace

- **Arsenical Bronze Ingot**: Arsenical Bronze Dust; 10 s.
- **Brass Ingot**: Brass Dust; 10 s.
- **Constantan Ingot**: Constantan Dust; 10 s.
- **Lead Ingot**: 1 mB of `#c:raw_materials/lead`; 10 s; level 1.
- **Lead Ingot**: 1 mB of `#c:ores/lead`; 10 s; level 1.
- **Lead Ingot**: Lead Dust; 10 s.
- **Manganese Ingot**: Manganese Dust; 10 s.
- **Nickel Ingot**: 1 mB of `#c:raw_materials/nickel`; 10 s; level 1.
- **Nickel Ingot**: 1 mB of `#c:ores/nickel`; 10 s; level 1.
- **Nickel Ingot**: Nickel Dust; 10 s.
- **Nickel Ingot**: Nickel Cathode; 10 s.
- **Silver Ingot**: Silver Dust; 10 s.
- **Solder Ingot**: Solder Dust; 10 s.
- **Solder Nugget**: Solder Scrap; 10 s.
- **Zinc Ingot**: 1 mB of `#c:raw_materials/zinc`; 10 s; level 1.
- **Zinc Ingot**: 1 mB of `#c:ores/zinc`; 10 s; level 1.
- **Zinc Ingot**: Zinc Dust; 10 s.
- **Zinc Ingot**: Zinc Cathode; 10 s.

### Wood Distillation Retort

- **Methanol**: 2 Oak Log; also Charcoal; 30 s.

### Assembler

- **2 Clockwork Circuit**: 2 Wrought Iron Gear + Cam + 3 Bronze Plate; 8 s.
- **Electromechanical Circuit**: 2 Relay + 2 Oak Planks; 8 s.
- **2 Mechanical Circuit**: 2 Wrought Iron Gear + Cam + 3 Oak Planks; 8 s.
- **Relay**: Copper Coil + Wrought Iron Plate + Oak Planks; 5 s.

### Basic Electrolyser

- **200 mB of hydrogen**: 100 mB of water; also 100 mB of oxygen; 10 s.

### Cable Machine

- **Copper Overhead Line**: 8 Copper Wire; 10 s; a coil for one span of up to 32 blocks.
- **6 Insulated Copper Cable**: 6 Bare Copper Cable + 2 Vulcanised Rubber; 10 s.
- **2 Wire Rope**: 6 Iron Wire; 10 s.

### Coil Winder

- **Copper Coil**: 4 Copper Wire + Wrought Iron Rod; 5 s.
- **2 Iron Spring**: 2 Iron Wire; 5 s.

### Compressor

- **Bronze Plate**: Bronze Ingot; 10 s.
- **Copper Plate**: Copper Ingot; 10 s.
- **Gold Plate**: Gold Ingot; 10 s.
- **Iron Plate**: Iron Ingot; 10 s.
- **Tin Plate**: Tin Ingot; 10 s.
- **Wrought Iron Plate**: Wrought Iron Ingot; 10 s.
- **6 Wrought Iron Rivet**: Wrought Iron Rod; 5 s.

### Cyanidation Tank

- **5 Gold Dust**: 2 Raw Gold + Activated Carbon + Sodium Cyanide + 500 mB of water; 30 s; gold's third level: dissolved in cyanide, taken up on carbon.

### Electric Furnace

- **2 Iron Ingot**: Pyrite Cinder + Coke Dust; also 0.0048 Gold Dust; 10 s; reduced with coke.
- **3 Iron Ingot**: 2 Calcined Siderite + Coke Dust; also 0.6918 Manganese Dust; 10 s; reduced with coke.
- **3 Iron Ingot**: 2 Crushed Hematite + Coke Dust; 10 s; reduced with coke.
- **3 Iron Ingot**: 2 Crushed Magnetite + Coke Dust; 10 s; reduced with coke.
- **2 Lead Ingot**: Lead Sinter + Coke Dust; also 0.2566 Silver Dust; 10 s; reduced with coke.
- **3 Tin Ingot**: 2 Crushed Cassiterite + Coke Dust; 10 s; reduced with coke.
- **2 Vulcanised Rubber**: 2 Raw Rubber + Sulfur Dust; 10 s.
- **Wrought Iron Ingot**: Iron Ingot; 10 s.

### Extractor

- **2 Raw Rubber**: Rubber Tree Resin; 10 s.

### Ice Machine

- **Ice**: 1,000 mB of water; 10 s.

### Lathe

- **2 Bronze Bearing**: Bronze Ingot; 10 s.
- **2 Bronze Bearing**: Arsenical Bronze Ingot; 10 s.
- **Flanged Wheel**: 2 Wrought Iron Plate; 10 s.
- **2 Iron Rod**: Iron Ingot; 10 s.
- **Wrought Iron Gear**: Wrought Iron Plate + Wrought Iron Rod; 10 s.
- **2 Wrought Iron Rod**: Wrought Iron Ingot; 10 s.

### Macerator

- **2 Black Dye**: Coal; 10 s; mineral black.
- **Bronze Dust**: Bronze Ingot; 10 s.
- **2 Charcoal Dust**: Charcoal; 10 s.
- **Coke Dust**: Coke; 10 s.
- **Copper Dust**: Copper Ingot; 10 s.
- **2 Copper Dust**: 1 mB of `#c:raw_materials/chalcopyrite`; also 0.0174 Gold Dust, 0.087 Selenium Dust, 0.174 Silver Dust, 0.5045 Sulfur Dust, 0.0174 Tellurium Dust; 5 s; level 2; 5 s an ore.
- **2 Copper Dust**: 1 mB of `#c:ores/chalcopyrite`; also 0.0174 Gold Dust, 0.087 Selenium Dust, 0.174 Silver Dust, 0.5045 Sulfur Dust, 0.0174 Tellurium Dust; 5 s; level 2; 5 s an ore.
- **2 Copper Dust**: 1 mB of `#c:raw_materials/cuprite`; 5 s; level 2; 5 s an ore.
- **2 Copper Dust**: 1 mB of `#c:ores/cuprite`; 5 s; level 2; 5 s an ore.
- **2 Copper Dust**: 1 mB of `#c:raw_materials/malachite`; 5 s; level 2; 5 s an ore.
- **2 Copper Dust**: 1 mB of `#c:ores/malachite`; 5 s; level 2; 5 s an ore.
- **2 Copper Dust**: 1 mB of `#c:raw_materials/copper`; 5 s; level 2; 5 s an ore.
- **2 Copper Dust**: 1 mB of `#c:ores/copper`; 5 s; level 2; 5 s an ore.
- **2 Flint Dust**: Flint; 10 s.
- **2 Gold Dust**: 1 mB of `#c:raw_materials/electrum`; also 0.1667 Silver Dust; 5 s; level 2; 5 s an ore.
- **2 Gold Dust**: 1 mB of `#c:ores/electrum`; also 0.1667 Silver Dust; 5 s; level 2; 5 s an ore.
- **2 Gold Dust**: 1 mB of `#c:raw_materials/gold`; 5 s; level 2; 5 s an ore.
- **2 Gold Dust**: 1 mB of `#c:ores/gold`; 5 s; level 2; 5 s an ore.
- **Gold Dust**: Gold Ingot; 10 s.
- **Iron Dust**: Iron Ingot; 10 s.
- **Iron Dust**: Wrought Iron Ingot; 10 s.
- **2 Iron Dust**: 1 mB of `#c:raw_materials/hematite`; 5 s; level 2; 5 s an ore.
- **2 Iron Dust**: 1 mB of `#c:ores/hematite`; 5 s; level 2; 5 s an ore.
- **2 Iron Dust**: 1 mB of `#c:raw_materials/magnetite`; 5 s; level 2; 5 s an ore.
- **2 Iron Dust**: 1 mB of `#c:ores/magnetite`; 5 s; level 2; 5 s an ore.
- **2 Iron Dust**: 1 mB of `#c:raw_materials/siderite`; also 0.1153 Manganese Dust; 5 s; level 2; 5 s an ore.
- **2 Iron Dust**: 1 mB of `#c:ores/siderite`; also 0.1153 Manganese Dust; 5 s; level 2; 5 s an ore.
- **2 Iron Dust**: 1 mB of `#c:raw_materials/pyrite`; also 0.1195 Arsenic Dust, 0.0012 Gold Dust, 0.5741 Sulfur Dust; 5 s; level 2; 5 s an ore.
- **2 Iron Dust**: 1 mB of `#c:ores/pyrite`; also 0.1195 Arsenic Dust, 0.0012 Gold Dust, 0.5741 Sulfur Dust; 5 s; level 2; 5 s an ore.
- **2 Iron Dust**: 1 mB of `#c:raw_materials/iron`; 5 s; level 2; 5 s an ore.
- **2 Iron Dust**: 1 mB of `#c:ores/iron`; 5 s; level 2; 5 s an ore.
- **2 Lead Dust**: 1 mB of `#c:raw_materials/galena`; also 0.0642 Silver Dust, 0.0774 Sulfur Dust; 5 s; level 2; 5 s an ore.
- **2 Lead Dust**: 1 mB of `#c:ores/galena`; also 0.0642 Silver Dust, 0.0774 Sulfur Dust; 5 s; level 2; 5 s an ore.
- **2 Lead Dust**: 1 mB of `#c:raw_materials/lead`; 5 s; level 2; 5 s an ore.
- **2 Lead Dust**: 1 mB of `#c:ores/lead`; 5 s; level 2; 5 s an ore.
- **Lead Dust**: Lead Ingot; 10 s.
- **Manganese Dust**: Manganese Ingot; 10 s.
- **Silver Dust**: Silver Ingot; 10 s.
- **Tin Dust**: Tin Ingot; 10 s.
- **2 Tin Dust**: 1 mB of `#c:raw_materials/cassiterite`; 5 s; level 2; 5 s an ore.
- **2 Tin Dust**: 1 mB of `#c:ores/cassiterite`; 5 s; level 2; 5 s an ore.
- **2 Tin Dust**: 1 mB of `#c:raw_materials/tin`; 5 s; level 2; 5 s an ore.
- **2 Tin Dust**: 1 mB of `#c:ores/tin`; 5 s; level 2; 5 s an ore.
- **2 White Dye**: Calcite; 10 s; whiting.
- **2 Zinc Dust**: 1 mB of `#c:raw_materials/sphalerite`; also 0.0994 Cadmium Dust, 0.0497 Gallium Dust, 0.0497 Germanium Dust, 0.0497 Indium Dust, 0.2452 Sulfur Dust; 5 s; level 2; 5 s an ore.
- **2 Zinc Dust**: 1 mB of `#c:ores/sphalerite`; also 0.0994 Cadmium Dust, 0.0497 Gallium Dust, 0.0497 Germanium Dust, 0.0497 Indium Dust, 0.2452 Sulfur Dust; 5 s; level 2; 5 s an ore.
- **2 Zinc Dust**: 1 mB of `#c:raw_materials/zinc`; 5 s; level 2; 5 s an ore.
- **2 Zinc Dust**: 1 mB of `#c:ores/zinc`; 5 s; level 2; 5 s an ore.
- **Zinc Dust**: Zinc Ingot; 10 s.

### Mixer

- **9 Arsenical Bronze Dust**: 8 Copper Dust + Arsenic Dust; 10 s.
- **4 Brass Dust**: 3 Copper Dust + Zinc Dust; 10 s.
- **1000 Brine**: Salt + 1,000 mB of water; 10 s.
- **4 Bronze Dust**: 3 Copper Dust + Tin Dust; 10 s.
- **5 Constantan Dust**: 3 Copper Dust + 2 Nickel Dust; 10 s.
- **5 Solder Dust**: 3 Tin Dust + 2 Lead Dust; 10 s.
- **2 Yellow Dye**: Iron Dust + Clay Ball + 100 mB of water; 10 s; yellow ochre: iron hydroxide on clay.

### Paper Machine

- **2 Paper**: 2 Plant Fibre; 10 s.
- **2 Paper**: 3 Sawdust; 10 s.
- **3 Paper**: 2 Pulp; 10 s.

### Sawmill

- **8 Acacia Planks**: Acacia Log; also 2 Sawdust; 10 s.
- **8 Birch Planks**: Birch Log; also 2 Sawdust; 10 s.
- **8 Cherry Planks**: Cherry Log; also 2 Sawdust; 10 s.
- **8 Dark Oak Planks**: Dark Oak Log; also 2 Sawdust; 10 s.
- **8 Jungle Planks**: Jungle Log; also 2 Sawdust; 10 s.
- **8 Mangrove Planks**: Mangrove Log; also 2 Sawdust; 10 s.
- **8 Oak Planks**: Oak Log; also 2 Sawdust; 10 s.
- **8 Spruce Planks**: Spruce Log; also 2 Sawdust; 10 s.

### Tar Still

- **Creosote**: 2 Wood Tar; also Pitch; 10 s.
- **Pitch**: 2 Coal Tar; also Creosote, Phenol; 10 s.

### Water Pump

- **1,000 mB of water**: nothing; 1 s; from a source beside it.

### Wire Drawer

- **2 Bronze Wire**: Bronze Ingot; also 0.125 Bronze Scrap; 10 s.
- **2 Copper Tube**: Copper Plate; 10 s; cupped and drawn.
- **2 Copper Wire**: Copper Ingot; also 0.125 Copper Scrap; 10 s.
- **2 Gold Wire**: Gold Ingot; also 0.125 Gold Scrap; 10 s.
- **2 Iron Wire**: Iron Ingot; also 0.125 Iron Scrap; 10 s.
- **2 Solder Wire**: Solder Ingot; also 0.125 Solder Scrap; 10 s.
- **2 Tin Wire**: Tin Ingot; also 0.125 Tin Scrap; 10 s.

### Wood Treatment Tank

- **Treated Wood**: Oak Log + Creosote; 10 s.

### Coke Oven

- **2 Charcoal**: 2 mB of `#minecraft:logs`; also Wood Tar; 60 s.
- **Coke**: 2 Coal; also Coal Tar, 250 mB of coke oven gas, 100 mB of ammonia liquor; 60 s.

### Kiln

- **4 Blue Dye**: Clay Ball + Soda Ash + Sulfur Dust + Charcoal Dust; 30 s; synthetic ultramarine (Guimet, 1828).
- **2 Brown Dye**: Iron Dust + Clay Ball; 15 s; burnt sienna.
- **Carbon Electrode**: 2 Coke Dust + Pitch; 30 s.
- **2 Firebrick**: 2 Fireclay; 10 s.
- **2 Porcelain Insulator**: 2 Clay Ball + Flint Dust; 20 s.
- **Quicklime**: Calcite; 15 s.
- **2 Red Dye**: 2 Iron Dust; 15 s; Venetian red: iron oxide calcined.
- **2 Silica Brick**: 2 Unfired Silica Brick; 10 s.

### Solvay Process Works

- **Soda Ash**: 1000 Brine + Calcite; 20 s.

## T2, vacuum tube

### Crafting Table

- **Absorber Column**: `PfP / PuP / PfP` (P Iron Plate, f Firebrick, u Copper Tube).
- **Accumulator Head**: `.p. / PVP / rPr` (P Iron Plate, V Gate Valve, p Pressure Gauge, r Wrought Iron Rivet).
- **2 Accumulator Shell**: `PrP / PPP / PrP` (P Iron Plate, r Wrought Iron Rivet).
- **Acetylene Generator**: `pEp / PHP / PVP` (E Vacuum Tube Circuit, H Enamelled Machine Hull, P Iron Plate, V Gate Valve, p Pressure Gauge).
- **Acheson Transformer**: `ccc / CLC / PVP` (C Copper Coil, L Laminated Iron Core, P Iron Plate, V Gate Valve, c Copper Ingot).
- **Activation Furnace**: `fEf / uHu / fFf` (E Vacuum Tube Circuit, F Fire Grate, H Enamelled Machine Hull, f Firebrick, u Copper Tube).
- **2 Agitated Tank Panel**: `PPP / PrP` (P Iron Plate, r Wrought Iron Rivet).
- **2 Agitated Tank Rim**: `rRr / P.P` (P Iron Plate, R Iron Rod, r Wrought Iron Rivet).
- **Agitator**: `PMP / .T. / .I.` (I Impeller, M Electric Motor, P Iron Plate, T Gear Train).
- **Agitator Shaft**: `D / D / I` (D Drive Shaft, I Impeller).
- **Air Cooler**: `uuu / PIP / .M.` (I Impeller, M Electric Motor, P Iron Plate, u Copper Tube).
- **Air Dryer**: `PVP / PUP / PgP` (P Iron Plate, U Tube Bundle, V Gate Valve, g Glass Pane).
- **Air Filter**: `vvv / PvP` (P Iron Plate, v Canvas).
- **Air Ring Blower**: `PIP / I.I / PMP` (I Impeller, M Electric Motor, P Iron Plate).
- **Air Station**: `PpP / u.u / PPP` (P Iron Plate, p Pressure Gauge, u Copper Tube).
- **Alternator**: `PLP / CDC / PPP` (C Copper Coil, D Drive Shaft, L Laminated Iron Core, P Iron Plate).
- **Aluminium Ingot**: `NNN / NNN / NNN` (N Aluminium Nugget).
- **9 Aluminium Nugget**: `I` (I Aluminium Ingot).
- **Anode**: `cRc / eee` (R Iron Rod, c Copper Ingot, e Carbon Electrode).
- **Argon Column**: `PvP / PRP / PvP` (P Iron Plate, R Iron Rod, v Canvas).
- **2 Bag House Casing**: `PPP / vvv / PPP` (P Iron Plate, v Canvas).
- **Barometric Condenser**: `PuP / PUP / .u.` (P Iron Plate, U Tube Bundle, u Copper Tube).
- **Batch Charger**: `PbP / PDP / .M.` (D Drive Shaft, M Electric Motor, P Iron Plate, b Drive Belt).
- **Bayer Digester**: `PEP / pHp / PVP` (E Vacuum Tube Circuit, H Enamelled Machine Hull, P Iron Plate, V Gate Valve, p Pressure Gauge).
- **Bitumen Blowing Unit**: `PEP / PHP / IMI` (E Vacuum Tube Circuit, H Enamelled Machine Hull, I Impeller, M Electric Motor, P Iron Plate).
- **Blow Stack**: `PVP / PfP / PfP` (P Iron Plate, V Gate Valve, f Firebrick).
- **Blowing-Out Tower**: `PuP / PfP / PIP` (I Impeller, P Iron Plate, f Firebrick, u Copper Tube).
- **Blown Film Die**: `.u. / PCP / PVP` (C Copper Coil, P Iron Plate, V Gate Valve, u Copper Tube).
- **2 Boiler Shell**: `PrP / PUP / PrP` (P Iron Plate, U Tube Bundle, r Wrought Iron Rivet).
- **9 Brass Nugget**: `I` (I Brass Ingot).
- **Bromine Receiver**: `PgP / w.w / PVP` (P Iron Plate, V Gate Valve, g Glass Pane, w Glass).
- **Bulb Machine**: `wEw / THT / pMp` (E Electromechanical Circuit, H Enamelled Machine Hull, M Electric Motor, T Gear Train, p Pressure Gauge, w Glass).
- **Burner Chamber**: `sVs / s.s / sss` (V Gate Valve, s Silica Brick).
- **Burner Port**: `sVs / sFs` (F Fire Grate, V Gate Valve, s Silica Brick).
- **3 Busbar**: `ccc / iPi` (P Iron Plate, c Copper Ingot, i Porcelain Insulator).
- **Calciner**: `XEX / sHs / fqf` (E Vacuum Tube Circuit, H Enamelled Machine Hull, X Heating Element, f Firebrick, q Thermocouple, s Silica Brick).
- **4 Capsule Tube**: `bgb` (b Brass Plate, g Glass Pane).
- **Case Packer**: `PTP / bbb / PMP` (M Electric Motor, P Iron Plate, T Gear Train, b Drive Belt).
- **2 Cast Iron Pipe**: `CbC` (C Cast Iron Ingot, b Iron Bolt).
- **Cell Header**: `uuu / PVP` (P Iron Plate, V Gate Valve, u Copper Tube).
- **Cell Tank**: `ePe / PxP / PPP` (P Iron Plate, e Carbon Electrode, x Vulcanised Rubber).
- **Cell Trough**: `PxP / PPP` (P Iron Plate, x Vulcanised Rubber).
- **Centrifuge**: `BEB / PHP / DMD` (B Bronze Bearing, D Drive Shaft, E Vacuum Tube Circuit, H Enamelled Machine Hull, M Electric Motor, P Iron Plate).
- **Charger Module**: `m1m / CLC / PEP` (1 Glass Bulb, C Copper Coil, E Vacuum Tube Circuit, L Laminated Iron Core, P Iron Plate, m Panel Meter).
- **Charging Bench**: `mkm / lll / P.P` (P Iron Plate, k Knife Switch, l Oak Planks, m Panel Meter).
- **2 Chemical Reactor Shell**: `P1P / 1P1 / P1P` (1 Glass Enamel, P Iron Plate).
- **Chill Pot Car**: `P.P / PPP / Z.Z` (P Iron Plate, Z Flanged Wheel).
- **Chlorine Header**: `u.u / PxP` (P Iron Plate, u Copper Tube, x Vulcanised Rubber).
- **Chlorine Vaporiser**: `PpP / PUP / PFP` (F Fire Grate, P Iron Plate, U Tube Bundle, p Pressure Gauge).
- **Circuit Breaker**: `PbP / cSc / PcP` (P Iron Plate, b Glass Bulb, c Copper Ingot, S Iron Spring).
- **Coal Elevator**: `PbP / PbP / TMT` (M Electric Motor, P Iron Plate, T Gear Train, b Drive Belt).
- **2 Coke Drum Shell**: `PrP / PfP / PrP` (P Iron Plate, f Firebrick, r Wrought Iron Rivet).
- **2 Cold Box Panel**: `PvP / vPv / PvP` (P Iron Plate, v Canvas).
- **Column Skirt**: `PrP / P.P / P.P` (P Iron Plate, r Wrought Iron Rivet).
- **4 Compressed Air Line**: `PuP` (P Iron Plate, u Copper Tube).
- **Concrete Pole**: `.C. / RCR / .C.` (C Gray Concrete, R Iron Rod).
- **Condenser Shell**: `PuP / PVP / PuP` (P Iron Plate, V Gate Valve, u Copper Tube).
- **Converter Closure**: `rPr / PpP / rPr` (P Iron Plate, p Pressure Gauge, r Wrought Iron Rivet).
- **4 Conveyor**: `bbb / RDR` (D Drive Shaft, R Iron Rod, b Drive Belt).
- **Corker**: `.R. / SOS / .M.` (M Electric Motor, O Piston, R Iron Rod, S Iron Spring).
- **2 Cracker Shell**: `PfP / PrP / PfP` (P Iron Plate, f Firebrick, r Wrought Iron Rivet).
- **Crank Guard**: `PKP / PPP` (K Crankshaft, P Iron Plate).
- **Crankcase**: `PKP / BOB / PPP` (B Bronze Bearing, K Crankshaft, O Piston, P Iron Plate).
- **Crystallising Rack**: `RPR / RPR / RPR` (P Iron Plate, R Iron Rod).
- **Cyclone**: `PuP / P.P / .P.` (P Iron Plate, u Copper Tube).
- **Cylinder Bank**: `PpP / P.P / PVP` (P Iron Plate, V Gate Valve, p Pressure Gauge).
- **Day Tank**: `PVP / PgP / PPP` (P Iron Plate, V Gate Valve, g Glass Pane).
- **Decomposer**: `PuP / PeP / PVP` (P Iron Plate, V Gate Valve, e Carbon Electrode, u Copper Tube).
- **Desalter**: `PEP / eHe / PVP` (E Vacuum Tube Circuit, H Enamelled Machine Hull, P Iron Plate, V Gate Valve, e Carbon Electrode).
- **Dewar Vessel**: `PgP / g.g / PgP` (P Iron Plate, g Glass Pane).
- **Diaphragm Cell**: `PeP / vvv / PPP` (P Iron Plate, e Carbon Electrode, v Canvas).
- **Die Head**: `PCP / PuP` (C Copper Coil, P Iron Plate, u Copper Tube).
- **Digester Boiler**: `PpP / PUP / fFf` (F Fire Grate, P Iron Plate, U Tube Bundle, f Firebrick, p Pressure Gauge).
- **Digester Mixer**: `.M. / PDP / .I.` (D Drive Shaft, I Impeller, M Electric Motor, P Iron Plate).
- **2 Digester Shell**: `PxP / PrP / PxP` (P Iron Plate, r Wrought Iron Rivet, x Vulcanised Rubber).
- **Doghouse**: `PgP / P.P / PrP` (P Iron Plate, g Glass Pane, r Wrought Iron Rivet).
- **Drainage Pump**: `.E. / IHI / VMV` (E Vacuum Tube Circuit, H Enamelled Machine Hull, I Impeller, M Electric Motor, V Gate Valve).
- **Drawworks**: `.W. / TJT / PPP` (J Small Diesel Engine, P Iron Plate, T Gear Train, W Wire Rope).
- **Drive Motor**: `PMP / DLD / PPP` (D Drive Shaft, L Laminated Iron Core, M Electric Motor, P Iron Plate).
- **Drum**: `PPP / p.V / PPP` (P Iron Plate, V Gate Valve, p Pressure Gauge).
- **Drum Drive**: `GTG / .M.` (G Wrought Iron Gear, M Electric Motor, T Gear Train).
- **2 Drum Shell**: `PrP / P.P / PrP` (P Iron Plate, r Wrought Iron Rivet).
- **2 Ejector Deck**: `RRR / NNN` (N Riveted Girder, R Iron Rod).
- **Ejector Set**: `VuV / .u.` (V Gate Valve, u Copper Tube).
- **Electrode Column**: `cec / PeP / .e.` (P Iron Plate, c Copper Ingot, e Carbon Electrode).
- **Electrode Gantry**: `NhN / .e. / .e.` (N Riveted Girder, e Carbon Electrode, h Winch).
- **Electrolyte Tank**: `PxP / PxP / PVP` (P Iron Plate, V Gate Valve, x Vulcanised Rubber).
- **Electrostatic Precipitator**: `iEi / LHL / PCP` (C Copper Coil, E Vacuum Tube Circuit, H Enamelled Machine Hull, L Laminated Iron Core, P Iron Plate, i Porcelain Insulator).
- **Electrowinning Cell**: `cEc / cHc / PLP` (E Vacuum Tube Circuit, H Enamelled Machine Hull, L Laminated Iron Core, P Iron Plate, c Copper Ingot).
- **Enamelled Machine Hull**: `PPP / PEP / PPP` (P Iron Plate, E Glass Enamel).
- **Engine Block**: `OPO / PKP / PPP` (K Crankshaft, O Piston, P Iron Plate).
- **Engine Front**: `PIP / PJP / PPP` (I Impeller, J Small Diesel Engine, P Iron Plate).
- **Etching Tank**: `wEw / PHP / PVP` (E Electromechanical Circuit, H Enamelled Machine Hull, P Iron Plate, V Gate Valve, w Glass).
- **2 Evaporation Pan**: `P.P / PPP` (P Iron Plate).
- **Evaporator Body**: `PgP / PUP / PVP` (P Iron Plate, U Tube Bundle, V Gate Valve, g Glass Pane).
- **Extraction Fan**: `PIP / .M. / PPP` (P Iron Plate, I Impeller, M Electric Motor).
- **Extruder**: `.E. / PHP / DMT` (D Drive Shaft, E Vacuum Tube Circuit, H Enamelled Machine Hull, M Electric Motor, P Iron Plate, T Gear Train).
- **Extruder Barrel**: `PPP / DTM / PPP` (D Drive Shaft, M Electric Motor, P Iron Plate, T Gear Train).
- **Feed Tank**: `P.P / PpP / PVP` (P Iron Plate, V Gate Valve, p Pressure Gauge).
- **Filling Head**: `VVV / PuP / .M.` (M Electric Motor, P Iron Plate, V Gate Valve, u Copper Tube).
- **Filling Station**: `VpV / .u. / PPP` (P Iron Plate, V Gate Valve, p Pressure Gauge, u Copper Tube).
- **Film Winder**: `DbD / TMT` (D Drive Shaft, M Electric Motor, T Gear Train, b Drive Belt).
- **2 Filter Press Plate**: `PvP` (P Iron Plate, v Canvas).
- **Filter Valve**: `pVp / .v.` (p Copper Pipe, V Gate Valve, v Canvas).
- **Finish Applicator**: `DVD / PbP` (D Drive Shaft, P Iron Plate, V Gate Valve, b Drive Belt).
- **2 Firebox Casing**: `fPf / PfP / fPf` (P Iron Plate, f Firebrick).
- **4 Firebrick Casing**: `fff / fPf / fff` (P Iron Plate, f Firebrick).
- **2 Flare Riser**: `RuR / RuR` (R Iron Rod, u Copper Tube).
- **Flare Tip**: `fFf / .u.` (F Fire Grate, f Firebrick, u Copper Tube).
- **Flotation Cell**: `IEI / PHP / PMP` (E Vacuum Tube Circuit, H Enamelled Machine Hull, I Impeller, M Electric Motor, P Iron Plate).
- **Flow Meter**: `pIp / .m.` (p Copper Pipe, I Impeller, m Panel Meter).
- **Flywheel**: `PPP / PDP / PPP` (D Drive Shaft, P Iron Plate).
- **4 Flywheel Rim**: `rPr / P.P / rPr` (P Iron Plate, r Wrought Iron Rivet).
- **Foil Reel Stand**: `R.R / RDR / PPP` (D Drive Shaft, P Iron Plate, R Iron Rod).
- **Fractionator Section**: `PRP / PrP / PRP` (P Iron Plate, R Iron Rod, r Wrought Iron Rivet).
- **2 Furnace Casing**: `PfP / fNf / PfP` (N Riveted Girder, P Iron Plate, f Firebrick).
- **Furnace Door**: `PRP / fFf / PPP` (F Fire Grate, P Iron Plate, R Iron Rod, f Firebrick).
- **2 Furnace Roof**: `fff / RPR` (P Iron Plate, R Iron Rod, f Firebrick).
- **4 Fused-Cast Refractory**: `fsf / sQs / fsf` (Q Quicklime, f Firebrick, s Silica Brick).
- **Gas Compressor**: `pEp / KHK / OMO` (E Vacuum Tube Circuit, H Enamelled Machine Hull, K Crankshaft, M Electric Motor, O Piston, p Pressure Gauge).
- **Gas Cooler**: `PpP / PUP / PVP` (P Iron Plate, U Tube Bundle, V Gate Valve, p Pressure Gauge).
- **Gas Detector**: `PmP / PnP / PPP` (P Iron Plate, m Panel Meter, n Indicator Lamp).
- **2 Gas Duct**: `PRP / P.P / PRP` (P Iron Plate, R Iron Rod).
- **2 Gas Holder Membrane**: `vxv / xvx / vxv` (v Canvas, x Vulcanised Rubber).
- **Gauze Burner**: `PVP / fRf / PPP` (P Iron Plate, R Iron Rod, V Gate Valve, f Firebrick).
- **Gearbox**: `PTP / DTD / PPP` (D Drive Shaft, P Iron Plate, T Gear Train).
- **Godet Unit**: `DDD / PMP` (D Drive Shaft, M Electric Motor, P Iron Plate).
- **Governor**: `1.1 / .R. / .T.` (1 Bronze Ingot, R Iron Rod, T Gear Train).
- **Graphite Cooler**: `eue / eue` (e Carbon Electrode, u Copper Tube).
- **Grid Control Panel**: `mnm / kEk / PPP` (m Panel Meter, n Indicator Lamp, k Knife Switch, E Vacuum Tube Circuit, P Iron Plate).
- **Hazard Placard**: `a / P` (P Iron Plate, a Paper).
- **Heat Exchanger**: `PVP / PUP / PVP` (P Iron Plate, U Tube Bundle, V Gate Valve).
- **2 Heated Platen**: `PCP / PPP` (C Copper Coil, P Iron Plate).
- **2 Hood**: `PPP / P.P` (P Iron Plate).
- **Hot Stick**: `..b / .t. / t..` (b Brass Bolt, t Treated Wood).
- **Hydraulic Press**: `RER / OHO / VMV` (E Vacuum Tube Circuit, H Enamelled Machine Hull, M Electric Motor, O Piston, R Iron Rod, V Gate Valve).
- **Ignition Unit**: `CSC / PLP` (C Copper Coil, L Laminated Iron Core, P Iron Plate, S Iron Spring).
- **Induction Furnace**: `CEC / CHC / LfL` (C Copper Coil, E Electromechanical Circuit, H Enamelled Machine Hull, L Laminated Iron Core, f Firebrick).
- **Industrial Greenhouse**: `www / wHw / VEV` (E Vacuum Tube Circuit, H Enamelled Machine Hull, V Gate Valve, w Glass).
- **Injection Molder**: `RER / OHP / VMP` (E Vacuum Tube Circuit, H Enamelled Machine Hull, M Electric Motor, O Piston, P Iron Plate, R Iron Rod, V Gate Valve).
- **4 Insulated Line**: `vvv / uuu / vvv` (u Copper Tube, v Canvas).
- **Intake Manifold**: `u.u / uVu / PPP` (P Iron Plate, V Gate Valve, u Copper Tube).
- **Jerrycan**: `.R. / P.P / PPP` (P Iron Plate, R Iron Rod).
- **2 Kiln Brick**: `fs / sf` (f Firebrick, s Silica Brick).
- **2 Kiln Chimney**: `fPf / fPf` (P Iron Plate, f Firebrick).
- **Kiln Hood**: `PPP / fPf` (P Iron Plate, f Firebrick).
- **Large Lattice Mast (2 wide)**: `11 / 11` (1 Lattice Mast).
- **Large Lattice Mast (3 wide)**: `111 / 111 / 111` (1 Lattice Mast).
- **2 Lattice Mast**: `RrR / .R. / RrR` (R Iron Rod, r Wrought Iron Rivet).
- **Leach Tank**: `P.P / PxP / PPP` (P Iron Plate, x Vulcanised Rubber).
- **Leaching Tank**: `PEP / PHP / IVI` (E Vacuum Tube Circuit, H Enamelled Machine Hull, I Impeller, P Iron Plate, V Gate Valve).
- **Lead Apron**: `S.S / SxS / SSS` (S Lead Sheet, x Vulcanised Rubber).
- **Lead Bricks**: `LL / LL` (L Lead Ingot).
- **9 Lead Nugget**: `I` (I Lead Ingot).
- **2 Lined Tank Plating**: `PxP / xPx / PxP` (P Iron Plate, x Vulcanised Rubber).
- **Lined Tank Roof**: `.P. / PxP` (P Iron Plate, x Vulcanised Rubber).
- **2 Machine Bed**: `PBP / NNN` (B Bronze Bearing, N Riveted Girder, P Iron Plate).
- **Magazine**: `PRP / PRP / PRP` (P Iron Plate, R Iron Rod).
- **Magnetizer**: `CEC / LHL / CmC` (C Copper Coil, E Vacuum Tube Circuit, H Enamelled Machine Hull, L Laminated Iron Core, m Panel Meter).
- **Mercury Arc Rectifier**: `111 / CLC / PmP` (1 Glass Bulb, C Copper Coil, L Laminated Iron Core, P Iron Plate, m Panel Meter).
- **Mud Pump**: `VOV / PKP / PMP` (K Crankshaft, M Electric Motor, O Piston, P Iron Plate, V Gate Valve).
- **Mud Tank**: `P.P / PIP / PVP` (I Impeller, P Iron Plate, V Gate Valve).
- **2 Nickel Dust**: `III / .M.` (M Mortar, I Nickel Ingot); keeps Mortar.
- **9 Nickel Nugget**: `I` (I Nickel Ingot).
- **Nutsche Filter**: `PvP / vvv / PVP` (P Iron Plate, V Gate Valve, v Canvas).
- **Overhead Crane**: `ZNZ / .h.` (N Riveted Girder, Z Flanged Wheel, h Winch).
- **2 Pachuca Shell**: `PuP / PPP / PuP` (P Iron Plate, u Copper Tube).
- **Pelletizer**: `GDG / PMP` (D Drive Shaft, G Wrought Iron Gear, M Electric Motor, P Iron Plate).
- **2 Phosphorus Hearth**: `fff / fef / fff` (e Carbon Electrode, f Firebrick).
- **Phosphorus Pool**: `V.V / PfP / PPP` (P Iron Plate, V Gate Valve, f Firebrick).
- **Plant Flare**: `.F. / .u. / RVR` (F Fire Grate, R Iron Rod, V Gate Valve, u Copper Tube).
- **Pneumatic Station**: `PcP / pTp / PcP` (P Iron Plate, c Capsule Tube, p Pressure Gauge, T Gear Train).
- **Potash Works**: `PEP / IHI / uVu` (E Vacuum Tube Circuit, H Enamelled Machine Hull, I Impeller, P Iron Plate, V Gate Valve, u Copper Tube).
- **Power Inlet (Medium Voltage)**: `PiP / PcP / PPP` (P Iron Plate, i Porcelain Insulator, c Copper Ingot).
- **Power Outlet (Low Voltage)**: `PPP / PcP / PwP` (P Iron Plate, c Copper Ingot, w Glass).
- **Power Outlet (Medium Voltage)**: `PPP / PcP / PiP` (P Iron Plate, c Copper Ingot, i Porcelain Insulator).
- **Pre-Reactor**: `PTP / PIP / fFf` (F Fire Grate, I Impeller, P Iron Plate, T Gear Train, f Firebrick).
- **Press Head**: `PRP / POP` (O Piston, P Iron Plate, R Iron Rod).
- **Press Ram**: `.O. / .R. / PVP` (O Piston, P Iron Plate, R Iron Rod, V Gate Valve).
- **Pressure Relief Valve**: `pVp / .S.` (p Copper Pipe, V Gate Valve, S Iron Spring).
- **Prime Mover**: `PJP / .T.` (J Small Diesel Engine, P Iron Plate, T Gear Train).
- **Protection Relay**: `PEP / rmr / PPP` (P Iron Plate, E Vacuum Tube Circuit, r Relay, m Panel Meter).
- **Pulp Roller Table**: `DDD / bbb / PMP` (D Drive Shaft, M Electric Motor, P Iron Plate, b Drive Belt).
- **Pump**: `VIV / PMP` (I Impeller, M Electric Motor, P Iron Plate, V Gate Valve).
- **Quench Tower**: `VuV / PfP / PPP` (P Iron Plate, V Gate Valve, f Firebrick, u Copper Tube).
- **Reciprocating Cylinder**: `PVP / POP / PRP` (O Piston, P Iron Plate, R Iron Rod, V Gate Valve).
- **Rectifier Cabinet**: `1m1 / CLC / PPP` (1 Glass Bulb, C Copper Coil, L Laminated Iron Core, P Iron Plate, m Panel Meter).
- **Redstone Valve**: `pVp / .r.` (p Copper Pipe, V Gate Valve, r Relay).
- **Regenerator**: `PsP / PUP / PsP` (P Iron Plate, U Tube Bundle, s Silica Brick).
- **Resin Trough**: `P.P / PVP` (P Iron Plate, V Gate Valve).
- **2 Retort Shell**: `PfP / fPf / PfP` (P Iron Plate, f Firebrick).
- **Riser Section**: `PuP / PrP / PuP` (P Iron Plate, r Wrought Iron Rivet, u Copper Tube).
- **Roasting Furnace**: `fEf / fHf / XqX` (E Vacuum Tube Circuit, H Enamelled Machine Hull, X Heating Element, f Firebrick, q Thermocouple).
- **Rolling Mill**: `DED / DHD / TMT` (D Drive Shaft, E Electromechanical Circuit, H Enamelled Machine Hull, M Electric Motor, T Gear Train).
- **2 Rubber-Lined Pipe**: `pxp` (p Iron Gas Pipe, x Vulcanised Rubber).
- **Salt Harvester**: `P1P / PJP / YDY` (1 Conveyor, D Drive Shaft, J Small Diesel Engine, P Iron Plate, Y Rubber Tyre).
- **Salt Stacker**: `..1 / .1N / NMN` (1 Conveyor, M Electric Motor, N Riveted Girder).
- **Salt Wagon**: `P.P / PJP / YDY` (D Drive Shaft, J Small Diesel Engine, P Iron Plate, Y Rubber Tyre).
- **Samson Post**: `.N. / N.N` (N Riveted Girder).
- **Scrubber**: `PuP / PvP / PIP` (I Impeller, P Iron Plate, u Copper Tube, v Canvas).
- **Separator**: `PpP / PgP / PVP` (P Iron Plate, V Gate Valve, g Glass Pane, p Pressure Gauge).
- **2 Sheet Iron Casing**: `PRP / PRP` (P Iron Plate, R Iron Rod).
- **Sight Door**: `fRf / fgf` (R Iron Rod, f Firebrick, g Glass Pane).
- **Sintering Furnace**: `fEf / CHC / fff` (C Copper Coil, E Electromechanical Circuit, H Enamelled Machine Hull, f Firebrick).
- **Skip Incline**: `.h. / NWN / Z.Z` (N Riveted Girder, W Wire Rope, Z Flanged Wheel, h Winch).
- **Slag Pot**: `P.P / PfP / Z.Z` (P Iron Plate, Z Flanged Wheel, f Firebrick).
- **Smelt Spout**: `f.f / .P.` (P Iron Plate, f Firebrick).
- **Solvent Dewaxing Unit**: `PEP / UHU / PMP` (E Vacuum Tube Circuit, H Enamelled Machine Hull, M Electric Motor, P Iron Plate, U Tube Bundle).
- **Spin Bath**: `PuP / P.P / PVP` (P Iron Plate, V Gate Valve, u Copper Tube).
- **Steam Chest**: `VpV / PAP / PPP` (A Turbine Rotor, P Iron Plate, V Gate Valve, p Pressure Gauge).
- **Steam Drum**: `PrP / pVp / PrP` (P Iron Plate, V Gate Valve, p Pressure Gauge, r Wrought Iron Rivet).
- **Strand Bath**: `V.V / PPP` (P Iron Plate, V Gate Valve).
- **Sulfur Gun**: `PVP / .u. / .f.` (P Iron Plate, V Gate Valve, f Firebrick, u Copper Tube).
- **Sulfur Pit**: `f.f / fUf / fff` (U Tube Bundle, f Firebrick).
- **2 Synthol Shell**: `PPP / rrr / PPP` (P Iron Plate, r Wrought Iron Rivet).
- **Tap Spout**: `f.f / fPf` (P Iron Plate, f Firebrick).
- **Tapping Crucible**: `P.P / PfP / PRP` (P Iron Plate, R Iron Rod, f Firebrick).
- **Transformer**: `iii / CLC / PPP` (C Copper Coil, L Laminated Iron Core, P Iron Plate, i Porcelain Insulator).
- **2 Tray Section**: `PPP / RrR / PPP` (P Iron Plate, R Iron Rod, r Wrought Iron Rivet).
- **Turbo Alternator**: `PLP / CAC / PPP` (A Turbine Rotor, C Copper Coil, L Laminated Iron Core, P Iron Plate).
- **Vacuum Head**: `.P. / PpP / PPP` (P Iron Plate, p Pressure Gauge).
- **Vacuum Pump**: `pEp / OHO / VMV` (E Electromechanical Circuit, H Enamelled Machine Hull, M Electric Motor, O Piston, V Gate Valve, p Pressure Gauge).
- **2 Vacuum Shell**: `PNP / PpP / PNP` (N Riveted Girder, P Iron Plate, p Pressure Gauge).
- **Vacuum Tube Circuit**: `TST / .BI` (T Vacuum Tube, S Solder Wire, B Printed Board, I Soldering Iron); keeps Soldering Iron.
- **Vacuum Tube Control Terminal**: `nkn / gCg / PPP` (n Indicator Lamp, k Knife Switch, g Glass Pane, C Vacuum Tube Circuit, P Iron Plate).
- **Valve Station**: `VpV / PuP` (P Iron Plate, V Gate Valve, p Pressure Gauge, u Copper Tube).
- **Vessel Head**: `.P. / PrP` (P Iron Plate, r Wrought Iron Rivet).
- **Vibrating Screen**: `SES / PHP / SMS` (E Vacuum Tube Circuit, H Enamelled Machine Hull, M Electric Motor, P Iron Plate, S Iron Spring).
- **Visbreaker**: `fEf / uHu / fVf` (E Vacuum Tube Circuit, H Enamelled Machine Hull, V Gate Valve, f Firebrick, u Copper Tube).
- **Walking Beam**: `NNN / .B.` (B Bronze Bearing, N Riveted Girder).
- **Warning Beacon**: `gng / PMP` (M Electric Motor, P Iron Plate, g Glass Pane, n Indicator Lamp).
- **Waste Feeder**: `P.P / PDP / TM.` (D Drive Shaft, M Electric Motor, P Iron Plate, T Gear Train).
- **Wave Soldering Machine**: `1E1 / bHb / IM.` (1 Solder Wire, E Vacuum Tube Circuit, H Enamelled Machine Hull, I Impeller, M Electric Motor, b Drive Belt).
- **Winder**: `D.D / TMT` (D Drive Shaft, M Electric Motor, T Gear Train).
- **9 Zinc Nugget**: `I` (I Zinc Ingot).

### Blast Furnace

- **Aluminium Nugget**: Aluminium Scrap; 5 s.
- **Brass Nugget**: Brass Scrap; 5 s.
- **Lead Nugget**: Lead Scrap; 5 s.
- **Nickel Nugget**: Nickel Scrap; 5 s.
- **Zinc Nugget**: Zinc Scrap; 5 s.

### Furnace

- **Aluminium Nugget**: Aluminium Scrap; 10 s.
- **Brass Nugget**: Brass Scrap; 10 s.
- **Lead Nugget**: Lead Scrap; 10 s.
- **Nickel Nugget**: Nickel Scrap; 10 s.
- **Zinc Nugget**: Zinc Scrap; 10 s.

### Assembler

- **2 ABEK Filter**: 2 Activated Carbon + Iron Plate + Canvas; 5 s.
- **Bolt Die**: Tungsten Carbide + 2 Iron Plate + Wrought Iron Rivet; 10 s.
- **Chainsaw**: Brushed Motor + Iron Gear + 2 Iron Plate + Tungsten Carbide; 10 s.
- **Cooling Fan**: Electric Motor + 2 Aluminium Sheet; 5 s.
- **Crankshaft Die**: 2 Tungsten Carbide + 2 Iron Plate + Drive Shaft; 10 s.
- **Electric Drill**: Brushed Motor + 2 Iron Gear + Tungsten Carbide; 10 s.
- **2 Electrical Tape**: PVC Film + Raw Rubber; 10 s; PVC film with a rubber adhesive.
- **Expanded Buffers**: 4 Iron Plate + Gate Valve + Gear Train; 10 s.
- **Gas Mask**: 2 Vulcanised Rubber + 2 Glass Pane + ABEK Filter; 5 s.
- **Gear Die**: Tungsten Carbide + 2 Iron Plate + Wrought Iron Gear; 10 s.
- **Heating Element**: 2 Nichrome Wire + Porcelain Insulator; 5 s; a nichrome coil on its porcelain.
- **Impact Wrench**: Piston + Gear Train + Iron Plate; 10 s.
- **2 Indicator Lamp**: Glass Bulb + Tungsten Filament + Copper Wire; 5 s.
- **Insulator Mould**: 4 Iron Plate + Porcelain Insulator; 10 s.
- **Jackhammer**: Piston + 2 Iron Spring + 2 Iron Plate + Iron Rod; 10 s.
- **Kovar Seal**: 2 Kovar Wire + Glass; 10 s.
- **Lead-Acid Battery**: 3 Lead Plate + 2 Vulcanised Rubber + Copper Wire; 10 s; lead plates in an ebonite case; filled with acid at its first charge.
- **Milled-Tooth Roller Cone Bit**: 3 Iron Gear + 3 Bronze Bearing + 2 Iron Plate; 10 s; three toothed cones on their bearings.
- **Overclocked Motor**: Brushed Motor + 2 Copper Coil; 10 s.
- **Oxy-Acetylene Torch**: 2 Brass Ingot + 2 Copper Tube + 2 Gate Valve; 10 s.
- **Portable Gas Detector**: Panel Meter + Indicator Lamp + Iron Plate; 5 s.
- **Profile Die**: Tungsten Carbide + 2 Iron Plate + Riveted Girder; 10 s.
- **Rock Drill**: Piston + Tungsten Carbide + 2 Iron Rod; 10 s.
- **Small Diesel Engine**: Crankshaft + 2 Piston + 2 Fuel Injector + 4 Iron Plate; 20 s.
- **Spark Arrestor**: Brass Sheet + 2 Copper Wire; 5 s.
- **Surge Arrester**: Porcelain Insulator + Silicon Carbide + Copper Wire; 5 s; silicon carbide discs in porcelain (Thyrite, 1930).
- **Thermal Insulation**: 2 Aluminium Foil + 2 Canvas; 5 s; reflective foil and cloth lagging.
- **2 Thermocouple**: Chromel Wire + Alumel Wire + Porcelain Insulator; 5 s; type K: chromel against alumel.
- **Tube Assembly**: Glass Bulb + Tungsten Filament + Kovar Seal; 10 s.
- **Tungsten Carbide Insert Bit**: 3 Tungsten Carbide + 3 Iron Gear + 3 Bronze Bearing; 10 s; hard metal inserts in its cones.
- **Turbine Rotor**: Iron Rod + 6 Iron Plate + 2 Bronze Bearing; 15 s; bladed and balanced.

### Birkeland-Eyde Arc

- **100 mB of nitric acid**: 2000 Air + 500 mB of water; 60 s; 2.4 MJ for 100 mB: it eats energy like little else.

### Boric Acid Works

- **2 Boric Acid**: 2 mB of `#c:raw_materials/borax` + 250 mB of sulfuric acid; 10 s.

### Cable Machine

- **Aluminium Overhead Line**: 8 Aluminium Wire; 10 s.
- **6 PVC Copper Cable**: 6 Bare Copper Cable + PVC Pellets; 10 s.
- **4 Paper-Insulated Lead Cable**: 4 Bare Copper Cable + 4 Paper + 2 Lead Sheet; 10 s; paper wound on, oil soaked, a lead sheath pressed over.

### Calender

- **2 PVC Sheet**: 2 PVC Pellets; 5 s.
- **2 Rubber Sheet**: 2 Raw Rubber; 5 s.

### Electric Furnace

- **Nickel Dust**: Nickel Oxide + Coke Dust; 10 s.

### Extractor

- **250 mB of vegetable oil**: 4 Wheat Seeds; 10 s; as chemistry.md has the Extractor: oil from seeds.

### Fermenter

- **250 mB of ethanol**: 4 Sugar Cane; also 125 mB of carbon dioxide; 30 s.
- **250 mB of ethanol**: 4 Potato; also 125 mB of carbon dioxide; 30 s.
- **250 mB of ethanol**: 4 Wheat; also 125 mB of carbon dioxide; 30 s.

### Iodine Works

- **Iodine**: 8 Dried Kelp + 100 mB of sulfuric acid; 20 s; kelp burnt to ash, leached, the iodine sublimed.

### Lathe

- **2 Fuel Injector**: Iron Rod + Bronze Ingot; 10 s.
- **Piston**: 2 Iron Plate + Iron Rod; 10 s.

### Lead Chamber

- **250 mB of sulfuric acid**: 1,000 mB of sulfur dioxide + 1000 Air + 500 mB of water; 60 s; slowly, and a little (1746).

### Macerator

- **2 Chromite Dust**: 1 mB of `#c:raw_materials/chromite`; 10 s.
- **2 Chromite Dust**: 1 mB of `#c:ores/chromite`; 5 s; level 2: the concentrate, for the T2 chemistry.
- **2 Crushed Cassiterite**: 1 mB of `#c:raw_materials/cassiterite`; 5 s; level 3: the crushing setting.
- **2 Crushed Chalcopyrite**: 1 mB of `#c:raw_materials/chalcopyrite`; 5 s; level 3: the crushing setting.
- **2 Crushed Cuprite**: 1 mB of `#c:raw_materials/cuprite`; 5 s; level 3: the crushing setting.
- **2 Crushed Galena**: 1 mB of `#c:raw_materials/galena`; 5 s; level 3: the crushing setting.
- **2 Crushed Gibbsite**: 1 mB of `#c:raw_materials/gibbsite`; 5 s; level 3: the crushing setting.
- **2 Crushed Hematite**: 1 mB of `#c:raw_materials/hematite`; 5 s; level 3: the crushing setting.
- **2 Crushed Magnetite**: 1 mB of `#c:raw_materials/magnetite`; 5 s; level 3: the crushing setting.
- **2 Crushed Malachite**: 1 mB of `#c:raw_materials/malachite`; 5 s; level 3: the crushing setting.
- **2 Crushed Pentlandite**: 1 mB of `#c:raw_materials/pentlandite`; 5 s; level 3: the crushing setting.
- **2 Crushed Pyrite**: 1 mB of `#c:raw_materials/pyrite`; 5 s; level 3: the crushing setting.
- **2 Crushed Siderite**: 1 mB of `#c:raw_materials/siderite`; 5 s; level 3: the crushing setting.
- **2 Crushed Sperrylite**: 1 mB of `#c:raw_materials/sperrylite`; 5 s; level 3: the crushing setting.
- **2 Crushed Sphalerite**: 1 mB of `#c:raw_materials/sphalerite`; 5 s; level 3: the crushing setting.
- **2 Fluorite Dust**: 1 mB of `#c:raw_materials/fluorspar`; 5 s.
- **Glass Enamel**: Glass; 10 s.
- **2 Nickel Dust**: 1 mB of `#c:raw_materials/pentlandite`; also 0.1829 Cobalt Dust, 0.1829 Copper Dust; 5 s; level 2; 5 s an ore.
- **2 Nickel Dust**: 1 mB of `#c:ores/pentlandite`; also 0.1829 Cobalt Dust, 0.1829 Copper Dust; 5 s; level 2; 5 s an ore.
- **2 Nickel Dust**: 1 mB of `#c:raw_materials/nickel`; 5 s; level 2; 5 s an ore.
- **2 Nickel Dust**: 1 mB of `#c:ores/nickel`; 5 s; level 2; 5 s an ore.
- **Nickel Dust**: Nickel Ingot; 10 s.
- **2 Salt**: 1 mB of `#c:raw_materials/halite`; 5 s.
- **2 Wolframite Dust**: 1 mB of `#c:raw_materials/wolframite`; 10 s.
- **2 Wolframite Dust**: 1 mB of `#c:ores/wolframite`; 5 s; level 2: the concentrate, for the T2 chemistry.
- **2 Wolframite Dust**: 1 mB of `#c:raw_materials/tungsten`; 5 s; level 2: the concentrate, for the T2 chemistry.
- **2 Wolframite Dust**: 1 mB of `#c:ores/tungsten`; 5 s; level 2: the concentrate, for the T2 chemistry.
- **4 Wood Chips**: 1 mB of `#minecraft:logs`; 10 s.

### Mixer

- **1,000 mB of drilling mud**: 4 Clay Ball + 1,000 mB of water; 10 s; bentonite clay in water.
- **8 Gray Concrete**: Cement + 2 Sand + 2 Gravel; 10 s.

### Salt Evaporation Pond

- **Salt**: 1000 Brine; 120 s; in the sun.
- **Salt**: 1,000 mB of spent brine; 120 s.

### Superphosphate Works

- **2 Superphosphate**: 2 mB of `#c:raw_materials/apatite` + 500 mB of sulfuric acid; 20 s.

### Wire Drawer

- **2 Alumel Wire**: Alumel Ingot; 10 s.
- **2 Aluminium Wire**: Aluminium Ingot; also 0.125 Aluminium Scrap; 10 s.
- **2 Chromel Wire**: Chromel Ingot; 10 s.
- **2 Kovar Wire**: Kovar Ingot; 10 s.
- **2 Nichrome Wire**: Nichrome Ingot; 10 s.
- **2 Platinum Wire**: Platinum Ingot; 10 s.

### Acetylene Generator

- **1,000 mB of acetylene**: Calcium Carbide + 500 mB of water; also Slaked Lime; 10 s.

### Activation Furnace

- **Activated Carbon**: 2 Charcoal + 500 mB of steam; also 250 mB of synthesis gas; 10 s; C + H2O -> CO + H2.

### Bayer Digester

- **3 Alumina**: 2 Crushed Gibbsite + 250 mB of caustic soda solution; also Red Mud; 10 s.

### Bitumen Blowing Unit

- **950 mB of blown bitumen**: 1,000 mB of bitumen; also 50 mB of bitumen fume; 15 s; its own air; the fume to the flare.

### Bulb Machine

- **2 Glass Bulb**: 100 mB of molten glass; 2 s.

### Calciner

- **Calcined Petroleum Coke**: Petroleum Coke; 10 s.
- **Calcined Siderite**: Crushed Siderite; also 250 mB of carbon dioxide; 10 s.
- **Quicklime**: Slaked Lime; 10 s.
- **Tenorite**: Crushed Malachite; also 125 mB of carbon dioxide; 10 s.

### Desalter

- **1,000 mB of desalted crude**: 1,000 mB of crude oil + 50 mB of water; also 50 Brine; 10 s; a twentieth of wash water.

### Electrostatic Precipitator

- **2 Arsenic Dust**: 250 mB of arsenic fume; 5 s; the arsenic of the sperrylite, caught as its dust.
- **Fly Ash**: 250 mB of coal flue gas; also 0.05 Germanium Dust; 5 s.
- **250 mB of sulfur dioxide**: 250 mB of copper roaster gas; also 0.435 Selenium Dust, 0.087 Tellurium Dust; 5 s.
- **250 mB of sulfur dioxide**: 250 mB of pyrite roaster gas; also 0.478 Arsenic Dust; 5 s.
- **250 mB of sulfur dioxide**: 250 mB of lead roaster gas; also 0.125 Thallium Dust, 0.125 Cadmium Dust; 5 s.
- **250 mB of sulfur dioxide**: 250 mB of zinc roaster gas; also 0.25 Zinc Residue; 5 s.

### Electrowinning Cell

- **Copper Cathode**: 250 mB of copper sulfate solution; also 225 mB of sulfuric acid; 10 s.
- **Nickel Cathode**: 250 mB of nickel sulfate solution; also 225 mB of sulfuric acid; 10 s.
- **Zinc Cathode**: 250 mB of zinc sulfate solution; also 225 mB of sulfuric acid; 10 s.

### Etching Tank

- **Printed Board**: Phenolic Laminate + Copper Foil + Ferric Chloride; 15 s.

### Extruder

- **2 Aluminium Profile**: Aluminium Ingot; keeps Profile Die; 10 s.
- **2 Aluminium Rod**: Aluminium Ingot; 10 s.
- **2 Brass Profile**: Brass Ingot; keeps Profile Die; 10 s.
- **2 Brass Rod**: Brass Ingot; 10 s.
- **2 Bronze Rod**: Bronze Ingot; 10 s.
- **2 Copper Rod**: Copper Ingot; 10 s.
- **2 Iron Rod**: Iron Ingot; 10 s.
- **2 PVC Pipe**: PVC Pellets; 10 s.

### Flotation Cell

- **Chalcopyrite Concentrate**: Chalcopyrite Fines + 250 mB of water; also 0.5 Tailings; 10 s.
- **Galena Concentrate**: Galena Fines + 250 mB of water; also 0.5 Tailings; 10 s.
- **Pentlandite Concentrate**: Pentlandite Fines + 250 mB of water; also 0.5 Tailings; 10 s.
- **Pyrite Concentrate**: Pyrite Fines + 250 mB of water; also 0.5 Tailings; 10 s.
- **Sperrylite Concentrate**: Sperrylite Fines + 250 mB of water; also 0.5 Tailings; 10 s.
- **Sphalerite Concentrate**: Sphalerite Fines + 250 mB of water; also 0.5 Tailings; 10 s.

### Hydraulic Press

- **4 Aluminium Bolt**: Aluminium Rod; keeps Bolt Die; 3 s.
- **Aluminium Gear**: Aluminium Plate; keeps Gear Die; 4 s.
- **Aluminium Plate**: Aluminium Ingot; 5 s; no die: the flat platens.
- **4 Brass Bolt**: Brass Rod; keeps Bolt Die; 3 s.
- **Brass Gear**: Brass Plate; keeps Gear Die; 4 s.
- **Brass Plate**: Brass Ingot; 5 s; no die: the flat platens.
- **4 Bronze Bolt**: Bronze Rod; keeps Bolt Die; 3 s.
- **Bronze Gear**: Bronze Plate; keeps Gear Die; 4 s.
- **Bronze Plate**: Bronze Ingot; 5 s; no die: the flat platens.
- **Copper Plate**: Copper Ingot; 5 s; no die: the flat platens.
- **Crankshaft**: 3 Iron Ingot; keeps Crankshaft Die; 10 s; drop-forged in its die.
- **Gold Plate**: Gold Ingot; 5 s; no die: the flat platens.
- **4 Iron Bolt**: Iron Rod; keeps Bolt Die; 3 s.
- **Iron Gear**: Iron Plate; keeps Gear Die; 4 s.
- **Iron Plate**: Iron Ingot; 5 s; no die: the flat platens.
- **Lead Plate**: Lead Ingot; 5 s; no die: the flat platens.
- **Nickel Plate**: Nickel Ingot; 5 s; no die: the flat platens.
- **Rubber Tyre**: 3 Raw Rubber + Sulfur Dust + 2 Canvas; 15 s; cured in the mould.
- **Tin Plate**: Tin Ingot; 5 s; no die: the flat platens.
- **Zinc Plate**: Zinc Ingot; 5 s; no die: the flat platens.

### Induction Furnace

- **4 Alnico Ingot**: 2 Iron Ingot + Nickel Ingot + Cobalt Dust + Aluminium Ingot; 5 s.
- **5 Alumel Ingot**: 4 Nickel Ingot + Aluminium Ingot; 5 s.
- **3 Cast Iron Ingot**: 3 Iron Ingot + Coke Dust; 5 s; iron remelted with carbon, as a cupola does.
- **2 Chromel Ingot**: Nichrome Ingot + Nickel Ingot; 5 s.
- **2 Kovar Ingot**: 2 Iron Dust + Nickel Dust + Cobalt Dust; 5 s.
- **4 Nichrome Ingot**: 3 Nickel Ingot + Ferrochrome; 5 s.
- **4 Phosphor Bronze Ingot**: 4 Bronze Ingot + White Phosphorus; 5 s.
- **Platinum Ingot**: Platinum Sponge; 5 s.
- **Tungsten Carbide Powder**: Tungsten Powder + Coke Dust; 10 s.

### Industrial Greenhouse

- **6 Acacia Log**: 1,000 mB of water; keeps Acacia Sapling; 60 s; the sapling stays in its slot.
- **6 Birch Log**: 1,000 mB of water; keeps Birch Sapling; 60 s; the sapling stays in its slot.
- **6 Cherry Log**: 1,000 mB of water; keeps Cherry Sapling; 60 s; the sapling stays in its slot.
- **6 Dark Oak Log**: 1,000 mB of water; keeps Dark Oak Sapling; 60 s; the sapling stays in its slot.
- **6 Jungle Log**: 1,000 mB of water; keeps Jungle Sapling; 60 s; the sapling stays in its slot.
- **6 Mangrove Log**: 1,000 mB of water; keeps Mangrove Propagule; 60 s; the sapling stays in its slot.
- **6 Oak Log**: 1,000 mB of water; keeps Oak Sapling; 60 s; the sapling stays in its slot.
- **6 Rubber Log**: 1,000 mB of water; keeps Rubber Sapling; 60 s; the rubber tree: its logs tapped for resin, or sawn as any wood.
- **6 Spruce Log**: 1,000 mB of water; keeps Spruce Sapling; 60 s; the sapling stays in its slot.

### Injection Molder

- **2 Glass Insulator**: 100 mB of molten glass; keeps Insulator Mould; 3 s; molten glass pressed in its mould.

### Leaching Tank

- **500 mB of copper sulfate solution**: Copper Calcine + 500 mB of sulfuric acid; also 0.0696 Gold Dust, 0.696 Silver Dust; 10 s.
- **500 mB of copper sulfate solution**: Tenorite + 500 mB of sulfuric acid; 10 s.
- **500 mB of copper sulfate solution**: Crushed Cuprite + 500 mB of sulfuric acid; 10 s.
- **500 mB of nickel sulfate solution**: Nickel Oxide + 500 mB of sulfuric acid; also 0.7316 Cobalt Dust, 0.7316 Copper Dust, 0.0073 Platinum Concentrate; 10 s.
- **500 mB of zinc sulfate solution**: Zinc Calcine + 500 mB of sulfuric acid; also 0.25 Zinc Residue; 10 s.

### Magnetizer

- **Alnico Magnet**: Alnico Ingot; 3 s.

### Potash Works

- **3 Potash**: 4 mB of `#c:raw_materials/sylvite`; also Salt; 10 s.

### Roasting Furnace

- **Copper Calcine**: Chalcopyrite Concentrate; also 200 mB of copper roaster gas; 15 s.
- **2 Green Dye**: 2 Chromite Dust + Soda Ash; 15 s; chromium oxide green.
- **Lead Sinter**: Galena Concentrate; also 25 mB of lead roaster gas; 15 s.
- **100 mB of mercury**: 1 mB of `#c:raw_materials/cinnabar`; also 100 mB of sulfur dioxide; 15 s; cinnabar roasted, its mercury condensed.
- **Nickel Oxide**: 2 mB of `#c:raw_materials/pentlandite`; 15 s.
- **Nickel Oxide**: Pentlandite Concentrate; also 200 mB of sulfur dioxide; 15 s.
- **Platinum Concentrate**: Sperrylite Concentrate; also 200 mB of arsenic fume; 15 s.
- **Pyrite Cinder**: Pyrite Concentrate; also 250 mB of pyrite roaster gas; 15 s.
- **Zinc Calcine**: Sphalerite Concentrate; also 100 mB of zinc roaster gas; 15 s.

### Rolling Mill

- **4 Aluminium Foil**: Aluminium Sheet; also 0.125 Aluminium Scrap; 10 s; a second pass.
- **2 Aluminium Sheet**: Aluminium Plate; also 0.125 Aluminium Scrap; 10 s.
- **4 Brass Foil**: Brass Sheet; also 0.125 Brass Scrap; 10 s; a second pass.
- **2 Brass Sheet**: Brass Plate; also 0.125 Brass Scrap; 10 s.
- **4 Bronze Foil**: Bronze Sheet; also 0.125 Bronze Scrap; 10 s; a second pass.
- **2 Bronze Sheet**: Bronze Plate; also 0.125 Bronze Scrap; 10 s.
- **4 Copper Foil**: Copper Sheet; also 0.125 Copper Scrap; 10 s; a second pass.
- **2 Copper Sheet**: Copper Plate; also 0.125 Copper Scrap; 10 s.
- **4 Gold Foil**: Gold Sheet; also 0.125 Gold Scrap; 10 s; a second pass.
- **2 Gold Sheet**: Gold Plate; also 0.125 Gold Scrap; 10 s.
- **4 Iron Foil**: Iron Sheet; also 0.125 Iron Scrap; 10 s; a second pass.
- **2 Iron Sheet**: Iron Plate; also 0.125 Iron Scrap; 10 s.
- **4 Lead Foil**: Lead Sheet; also 0.125 Lead Scrap; 10 s; a second pass.
- **2 Lead Sheet**: Lead Plate; also 0.125 Lead Scrap; 10 s.
- **4 Nickel Foil**: Nickel Sheet; also 0.125 Nickel Scrap; 10 s; a second pass.
- **2 Nickel Sheet**: Nickel Plate; also 0.125 Nickel Scrap; 10 s.
- **4 Tin Foil**: Tin Sheet; also 0.125 Tin Scrap; 10 s; a second pass.
- **2 Tin Sheet**: Tin Plate; also 0.125 Tin Scrap; 10 s.
- **4 Zinc Foil**: Zinc Sheet; also 0.125 Zinc Scrap; 10 s; a second pass.
- **2 Zinc Sheet**: Zinc Plate; also 0.125 Zinc Scrap; 10 s.

### Sintering Furnace

- **2 Tungsten Carbide**: 2 Tungsten Carbide Powder + Cobalt Dust + 100 mB of hydrogen; 20 s.
- **4 Tungsten Filament**: Tungsten Powder + 100 mB of hydrogen; 20 s.

### Solvent Dewaxing Unit

- **850 mB of dewaxed oil**: 1,000 mB of lubricating oil; also Paraffin Wax; 15 s; the solvent kept inside.

### Vacuum Pump

- **Dewar Flask**: 2 Glass Bulb + Silver Dust; 8 s; silvered double glass, the vacuum between (Dewar, 1892).
- **Vacuum Tube**: Tube Assembly; 8 s.

### Vibrating Screen

- **3 Chalcopyrite Fines**: 4 Crushed Chalcopyrite; also 0.5 Raw Chalcopyrite; 5 s; the oversize, lumps too big to pass, goes back to the Macerator.
- **3 Galena Fines**: 4 Crushed Galena; also 0.5 Raw Galena; 5 s; the oversize, lumps too big to pass, goes back to the Macerator.
- **3 Pentlandite Fines**: 4 Crushed Pentlandite; also 0.5 Raw Pentlandite; 5 s; the oversize, lumps too big to pass, goes back to the Macerator.
- **3 Pyrite Fines**: 4 Crushed Pyrite; also 0.5 Raw Pyrite; 5 s; the oversize, lumps too big to pass, goes back to the Macerator.
- **3 Sperrylite Fines**: 4 Crushed Sperrylite; also 0.5 Raw Sperrylite; 5 s; the oversize, lumps too big to pass, goes back to the Macerator.
- **3 Sphalerite Fines**: 4 Crushed Sphalerite; also 0.5 Raw Sphalerite; 5 s; the oversize, lumps too big to pass, goes back to the Macerator.

### Visbreaker

- **900 mB of fuel oil**: 1,000 mB of atmospheric residue; also 100 mB of refinery gas; 15 s.

### Wave Soldering Machine

- **2 Vacuum Tube Circuit**: Printed Board + 2 Vacuum Tube + Solder Wire; 10 s.

### Kiln

- **Carbon Anode**: 2 Coke + Pitch; 30 s; coke bound with pitch and baked.
- **Carbon Anode**: 2 Calcined Petroleum Coke + Pitch; 30 s; the anodes of Hall-Heroult cells (chemistry.md).
- **2 Cement**: Quicklime + Clay Ball; 20 s.

### Acheson Furnace

- **Graphite Electrode**: 2 Coke + Pitch; 60 s; at 3,000 C.
- **Silicon Carbide**: 2 Sand + 3 Coke; 60 s.

### Air Liquefier

- **10 mB of liquid air**: 7000 Air; 4 s.

### Air Separation Unit

- **7,800 mB of nitrogen, 2,100 mB of oxygen**: 10,000 mB of compressed air; 8 s.

### Anaerobic Digester

- **100 mB of biogas**: Sugar Cane; also 0.25 Digestate; 30 s.
- **100 mB of biogas**: Wheat; also 0.25 Digestate; 30 s.

### Atmospheric Distillation Tower

- **20 mB of refinery gas, 250 mB of naphtha, 150 mB of kerosene, 250 mB of diesel, 330 mB of atmospheric residue**: 1,000 mB of desalted crude; 10 s; 8 to 16 high: a taller tower gives more.

### Brine Evaporation Pond

- **Lithium Carbonate**: 4,000 mB of lithium brine + Soda Ash; also 2 Salt; 120 s.

### Bromine Tower

- **250 mB of bromine**: 2000 Brine + 250 mB of chlorine; also 2,000 mB of spent brine; 10 s.

### Calcium Carbide Furnace

- **Calcium Carbide**: Quicklime + Coke; also 250 mB of carbon monoxide; 10 s; CaO + 3 C -> CaC2 + CO.

### Carbon Black Plant

- **4 Carbon Black**: 1,000 mB of fuel oil + 250 mB of water; also 500 mB of carbon black tail gas; 10 s; oil half burnt; its tail gas a weak fuel.

### Castner-Kellner Cell

- **250 mB of chlorine, 250 mB of hydrogen, 500 mB of caustic soda solution**: 1000 Brine + 500 mB of water + 1 mB of mercury; 10 s; a mB of its mercury lost a batch: heavy-metal pollution.

### Catalyst Works

- **2 Cracking Catalyst**: Alumina + Microsilica; 10 s; silica-alumina (1942); zeolites from T3.
- **4 Nickel Catalyst**: 4 Alumina + Nickel Dust + 250 mB of hydrogen; 10 s.
- **Platinum Gauze**: 10 Platinum Wire; 10 s; plain platinum, knitted, as Ostwald's own (1902); platinum-rhodium at T3.

### Chemical Reactor

- **2 Adipic Acid**: 2 Phenol + 500 mB of nitric acid; 10 s.
- **500 mB of ammonia**: 2,000 mB of ammonia liquor + Slaked Lime; 10 s; ammonia liquor stilled over lime.
- **1,000 mB of biodiesel**: 1,000 mB of vegetable oil + Methanol + Potash; also 100 mB of glycerine; 10 s; the potash its catalyst, used up.
- **500 mB of chloroform**: 500 mB of natural gas + 1,500 mB of chlorine; also 500 mB of hydrochloric acid; 10 s.
- **Cryolite**: Alumina + 500 mB of hydrogen fluoride + 250 mB of caustic soda solution; 10 s; synthetic cryolite: Al(OH)3 + 6 HF + 3 NaOH.
- **500 mB of ethylene**: 1,000 mB of ethanol; 10 s; ethanol over alumina.
- **Ferric Chloride**: Iron Dust + 300 mB of chlorine; 10 s.
- **Formaldehyde**: Methanol + 500 Air; 10 s.
- **3 Gold Dust**: 1 mB of `#c:raw_materials/electrum` + 250 mB of nitric acid; also Silver Dust; 10 s; electrum's third level: the silver dissolved, the gold left.
- **500 mB of methyl chloride**: Methanol + 500 mB of hydrochloric acid; 10 s.
- **Neoprene**: 2,000 mB of acetylene + 500 mB of hydrochloric acid; 10 s; 1930.
- **2 Nylon Powder**: 2 Adipic Acid + 500 mB of ammonia liquor; 10 s; through hexamethylenediamine (Carothers, 1935).
- **PTFE Powder**: 500 mB of chloroform + 1,000 mB of hydrogen fluoride; 10 s; Plunkett, 1938.
- **2 PVC Powder**: 1,000 mB of acetylene + 1,000 mB of hydrochloric acid; 10 s; vinyl chloride, polymerised: the carbide route of the 1930s.
- **Phenolic Resin**: Phenol + Formaldehyde; 10 s.
- **Platinum Sponge**: 2 Platinum Concentrate + 250 mB of nitric acid + 750 mB of hydrochloric acid; also 0.1 Rhodium Dust; 10 s; in aqua regia.
- **6 Potassium Iodide**: Potash + Iodine; 10 s.
- **Silicone Rubber**: Metallurgical Silicon + 1,000 mB of methyl chloride; 10 s; Rochow, the 1940s.
- **Sodium Cyanide**: 250 mB of caustic soda solution + 500 mB of ammonia liquor + Coke Dust; 10 s; the Castner process (1894).
- **Tungsten Oxide**: 2 Wolframite Dust + 250 mB of caustic soda solution; 10 s.
- **Tungsten Oxide**: 2 mB of `#c:raw_materials/scheelite` + 500 mB of hydrochloric acid; 10 s; scheelite's tungsten as tungstic acid, roasted.
- **Tungsten Powder**: Tungsten Oxide + 300 mB of hydrogen; 10 s.

### Coal Gasifier

- **1,000 mB of synthesis gas**: Coal + 500 mB of steam; also 0.25 Fly Ash; 10 s.
- **1,000 mB of synthesis gas**: Coke + 500 mB of steam; also 0.25 Fly Ash; 10 s.

### Compounding Plant

- **4 Nylon Pellets**: 4 Nylon Powder + 250 mB of water; 4 s.
- **4 PVC Pellets**: 4 PVC Powder + 250 mB of water; 4 s.

### Compressed Air Plant

- **100 mB of compressed air**: nothing; 1 s; 100 mB a second at 7 bar.

### Contact Plant

- **1,000 mB of sulfuric acid**: 1,000 mB of sulfur dioxide + 2,500 mB of compressed air + 1,000 mB of water; also 250 mB of steam; 5 s.
- **1,000 mB of sulfuric acid**: 10 Sulfur Dust + 7,500 mB of compressed air + 1,000 mB of water; also 1,000 mB of steam; 5 s.

### Delayed Coker

- **550 mB of coker gas oil, 3 Petroleum Coke**: 1,000 mB of atmospheric residue + 100 mB of water; also 120 mB of refinery gas; 30 s.

### Diaphragm Cell

- **250 mB of chlorine, 250 mB of hydrogen, 500 mB of caustic soda solution, Salt**: 1000 Brine + 250 mB of steam; 10 s; a little slower, no pollution.

### Electrolytic Cell

- **500 mB of chlorine**: 1000 Brine; also 500 mB of caustic soda solution, 500 mB of hydrogen; 20 s.
- **1,000 mB of hydrogen**: 1,000 mB of water; also 500 mB of oxygen; 10 s; 2 H2O -> 2 H2 + O2.

### Fibre Plant

- **2 Nylon Fibre**: 2 Nylon Pellets; 4 s.
- **2 Rayon Fibre**: 2 Pulp + 250 mB of caustic soda solution + 250 mB of sulfuric acid; also 500 mB of spent spin bath; 6 s.

### Film Plant

- **PVC Film**: 2 PVC Pellets; 4 s.

### Fischer-Tropsch Plant

- **200 mB of gasoline, 100 mB of diesel, Paraffin Wax**: 4,000 mB of synthesis gas + 500 mB of water; also 500 mB of steam; 10 s.

### Fluid Catalytic Cracker

- **2,200 mB of gasoline, 800 mB of liquefied petroleum gas**: 4,000 mB of `#jsindustrial:gas_oils` + Cracking Catalyst; 20 s; a catalyst for every 4,000 mB.

### Fractional Crystallizer

- **2 Cerium Oxide, 2 Lanthanum Oxide, 2 Didymium Oxide**: 8 Mixed Rare Earths; 120 s; slowly, as before 1950.

### Glass Furnace

- **400 mB of molten glass**: 4 Sand + Soda Ash + Quicklime; 20 s.

### Hall-Heroult Potline

- **8 Aluminium Ingot**: 8 Alumina + 2 Carbon Anode + Cryolite; 20 s.

### Hydrofluoric Acid Plant

- **800 mB of hydrogen fluoride**: 4 Fluorite Dust + 400 mB of sulfuric acid; also 4 Anhydrite Dust; 8 s.

### Hydrogen Chloride Burner

- **1,000 mB of hydrochloric acid**: 250 mB of hydrogen + 250 mB of chlorine + 500 mB of water; 10 s; H2 + Cl2 -> 2 HCl, absorbed in water, 33 %.

### Kraft Pulp Mill

- **2 Pulp, 50 mB of turpentine, 50 mB of tall oil**: 4 Wood Chips + 100 mB of caustic soda solution + 500 mB of water; also 1,000 mB of steam; 10 s.

### Laminating Press

- **2 Phenolic Laminate**: 4 Paper + Phenolic Resin; 15 s.

### Methanol Synthesis

- **Methanol**: 2,000 mB of synthesis gas + 250 mB of water; 10 s; 250 mB of methanol: CO + 2 H2 -> CH3OH.

### Oil Derrick

- **120 mB of crude oil**: nothing; 1 s; a flowing well: 10 mB a tick lifted, 4 lost in the jet, no energy.

### Oil Shale Retort

- **100 mB of shale oil**: Oil Shale; also 30 mB of refinery gas, Spent Shale; 10 s; it burns its own gas for its heat.

### Ostwald Plant

- **1,000 mB of nitric acid**: 1,000 mB of ammonia + 10,000 mB of compressed air; also 1,000 mB of water; keeps Platinum Gauze; 4 s.
- **1,000 mB of nitric acid**: 4,000 mB of ammonia liquor + 10,000 mB of compressed air; also 4,000 mB of water; keeps Platinum Gauze; 4 s; its still drives the ammonia off first.

### Phosphorus Furnace

- **White Phosphorus**: 4 mB of `#c:raw_materials/apatite` + 2 Sand + 2 Coke; also 3 Slag; 60 s.

### Rare Earth Digester

- **3 Mixed Rare Earths**: 4 mB of `#c:raw_materials/monazite` + 1,000 mB of sulfuric acid + 1,000 mB of water; also Thorium Residue; 30 s.

### Steam Boiler

- **128 mB of steam**: Coal + 128 mB of water; also 100 mB of coal flue gas; 1.6 s; 320 kJ of heat, at 80 % of the fuel.
- **128 mB of steam**: Charcoal + 128 mB of water; 1.6 s; 320 kJ of heat, at 80 % of the fuel.
- **192 mB of steam**: Coke + 192 mB of water; also 100 mB of coal flue gas; 2.4 s; 480 kJ of heat, at 80 % of the fuel.
- **24 mB of steam**: 1 mB of `#minecraft:logs` + 24 mB of water; 0.3 s; 60 kJ of heat, at 80 % of the fuel.
- **1,152 mB of steam**: 100 mB of fuel oil + 1,152 mB of water; 14.4 s; 2880 kJ of heat, at 80 % of the fuel.
- **1,088 mB of steam**: 100 mB of shale oil + 1,088 mB of water; 13.6 s; 2720 kJ of heat, at 80 % of the fuel.

### Steam Reformer

- **2,000 mB of synthesis gas**: 750 mB of natural gas + 500 mB of steam; keeps Nickel Catalyst; 10 s; CH4 + H2O -> CO + 3 H2; a catalyst worn each 32 batches.

### Submerged Arc Furnace

- **2 Ferrochrome**: 2 Chromite Dust + 2 Coke; 5 s.
- **Metallurgical Silicon**: 2 Nether Quartz + 2 Charcoal + Wood Chips; also 0.5 Microsilica; 5 s.

### Vacuum Distillation Unit

- **200 mB of vacuum gas oil, 30 mB of lubricating oil, 100 mB of bitumen**: 330 mB of atmospheric residue; 10 s.

### Well Pump

- **100 mB of crude oil**: nothing; 1 s; over an oil reservoir, once drilled.
- **100 mB of lithium brine**: nothing; 1 s; under deserts and badlands.
- **100 mB of natural gas**: nothing; 1 s; over a gas reservoir.

### Zinc Residue Leach

- **Cadmium Sponge**: 4 Zinc Residue + 500 mB of sulfuric acid + Zinc Dust; also 0.5 Indium Sponge, 0.5 Germanium Concentrate, 0.125 Thallium Dust; 10 s.
