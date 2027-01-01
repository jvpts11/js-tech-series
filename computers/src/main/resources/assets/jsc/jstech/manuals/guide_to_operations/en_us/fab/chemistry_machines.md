---
section: fab
order: 39
icon: jsc:chemical_reactor_vessel
covers: [jsc:coke_oven_oven_chamber, jsc:coke_oven_oven_door, jsc:coke_oven_standpipe, jsc:chemical_reactor_vessel, jsc:chemical_reactor_agitator, jsc:air_separation_unit_compressor, jsc:air_separation_unit_vaporizer, jsc:air_separation_unit_adsorber, jsc:air_separation_unit_column, jsc:air_separation_unit_terminal, jsc:chemical_reactor_terminal, jsc:coke_oven_terminal]
---
# Chemistry and gases

The acids, plastics, resins and gases the chain asks for come from three machines: the Coke Oven, the Chemical Reactor and the Air Separation Unit. You feed them the liquids and gases they work with through their inlets, and pipes carry what they make to the next machine ([](jscore:basic_pipes)).

The Coke Oven bakes coal into coke and coal tar, and needs no energy. It takes coal only, not charcoal.

The Chemical Reactor is the chain's chemistry, and most of what it makes is needed by the machines after it. Its liquid inlets, its gas inlets and its liquid outlets come in twos, A and B, each painted with its letter. Each one fills or empties the tank of the same letter on the machine's screen, so you can see what every pipe brought. A step that makes two liquids gives the first by outlet A, the lower one, and the second by outlet B, above it. A step that makes one liquid uses only A.

The Air Separation Unit separates air into nitrogen, oxygen, argon, krypton and helium, each out of its own gas outlet, which wears the formula of its gas. It needs nothing but energy. A step gives 780 mB of nitrogen, 210 mB of oxygen, 9 mB of argon and 1 mB each of krypton and helium. It also fills the Nitrogen Dewar that cools an overclocked processor ([](jsc:overclocking)).

```table
{"caption": "Each machine's size, its step and its draw", "heads": ["Machine", "Size", "Step", "Draw"], "rows": [[{"words": "Coke Oven"}, {"words": "3 × 3 × 3"}, {"amount": 30, "unit": "s"}, {"amount": 0, "unit": "W"}], [{"words": "Chemical Reactor"}, {"words": "4 × 3 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 2000, "unit": "W"}], [{"words": "Air Separation Unit"}, {"words": "3 × 3 × 5"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/coke_oven
caption: The Coke Oven, built
height: 160
```

```recipes
type: jsc:coke_oven
```

```multiblock
id: jsc:chain/chemical_reactor
caption: The Chemical Reactor, built
height: 160
```

```recipes
type: jsc:chemical_reactor
making: jscore:alumina_dust
```

```multiblock
id: jsc:chain/air_separation_unit
caption: The Air Separation Unit, built
height: 180
```

## What the reactor makes

{{table}} lists what the Chemical Reactor makes, from what, and what takes it. Your recipe viewer gives the amounts.

Table: What the Chemical Reactor makes

| It makes | From | It goes into |
| --- | --- | --- |
| Salt, and boron 1 time in 16 | water, 4,000 mB, in 60 seconds | caustic soda; boron dopes silicon |
| Alumina | crushed aluminium, caustic soda | aluminium, ceramics |
| Hydrogen chloride | hydrogen, chlorine | polysilicon, PVC, ferric chloride |
| Ferric chloride | iron dust, hydrogen chloride | the Board Etcher |
| Sulfuric acid | sulfur dust, water, oxygen | hydrofluoric acid, ultrapure water |
| Hydrofluoric acid | fluorspar dust, sulfuric acid | the Plasma Etcher, up to the Legacy |
| Phenol | coal tar | the resins, polycarbonate, liquid crystal |
| Methanol | coke, water | phenolic resin, photoresist |
| Phenolic resin | phenol, methanol | the Vintage's boards, photoresist |
| Epoxy resin | phenol, caustic soda, chlorine | the later boards, the chips' packages |
| Polycarbonate | phenol, coke, chlorine | blank discs, moulded parts |
| Acetylene | calcium carbide, water | PVC |
| PVC | acetylene, hydrogen chloride | moulded parts, cable jackets, films |
| Photoresist | phenolic resin, methanol | the Lithography Stations |
| Ultrapure water | water, sulfuric acid | the ArF Lithography Station |
| Cultured quartz | sand, caustic soda, water, in 60 seconds | mask plates, oscillators |
| Phosphorus | bone meal, coke, sand | doping silicon |
| Zinc sulfide | zinc dust, sulfur dust | tube screens |
| Liquid crystal | phenol, fluorspar dust | flat screens |
| Thermal paste | silver dust, zinc dust | coolers |
| Lithium hydroxide, battery electrolyte | crushed lithium, acids, phosphorus | batteries |
| Titanium tetrachloride, titanium sponge | crushed ilmenite, coke, chlorine; magnesium, argon | titanium ([](jsc:ore_and_metal_machines)) |
| Immersion Oil, Two-Phase Immersion Fluid | acetylene and hydrogen; hydrofluoric acid and methanol | the immersion tank ([](jsc:immersion_tank)) |

Caustic soda and chlorine are not in the table: the Electrolytic Cell makes both at once, from salt and water ([](jsc:ore_and_metal_machines)).

## If something goes wrong

> [!PROBLEM] The Air Separation Unit stops after a while.
> Its nitrogen, its oxygen or its argon has filled its tank, and it waits for room in all three. Give each a pipe to something that uses it, or a Gas Vent, which lets it out into the air ([](jscore:gas_vent)). Krypton and helium never hold it up.

> [!PROBLEM] The Chemical Reactor does nothing with both its liquids in.
> One of them may not be what the step takes, or a gas is missing. A liquid put in by mistake comes out again with an empty bucket on the inlet.

> [!PROBLEM] The Chemical Reactor or the Air Separation Unit came apart after an update.
> Both grew by a row of blocks, for an outlet they lacked. Build the shape above round the same terminal: what was in its slots and its tanks is still there. Put the reactor's old Liquid Outlet where the drawing has it, with Lined Casing in the place it leaves.

> [!PROBLEM] The Coke Oven stops with coal in it.
> Its coal tar has filled its tank, 250 mB with each coke. Pipe it to a tank, or to the Chemical Reactor that makes phenol of it.

> [!SEE] jsc:building_chain_machines, jsc:silicon_machines
