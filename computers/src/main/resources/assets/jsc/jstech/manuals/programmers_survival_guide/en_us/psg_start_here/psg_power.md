---
section: psg_start_here
order: 2
icon: jscore:insulated_copper_cable
---
# Energy first

Your bench and every machine of the chain run on energy, and J's Computers makes none of its own. It comes from the generators of another mod: Mekanism's, or those of any mod that makes FE, the energy most mods share.

## How to bring it

1. Build a generator of another mod near where you will work.
2. Lay a cable from it: any mod's cable that carries FE, or J's Core's Insulated Copper Cable.
3. Join the cable to the socket on the back of your bench, and to the Power Entry of each machine you build.

```recipes
type: minecraft:crafting
making: jscore:insulated_copper_cable
```

A Lead-Acid Battery Bank on the line keeps energy for when the generator stops.

```recipes
type: minecraft:crafting
making: jscore:lead_acid_battery_bank
```

> [!DEFINE] FE
> The energy most mods share. The series' blocks take it directly as a world comes; a server may turn on J's Energy, in watts and volts, and then J's Core's FE Converters stand between the two.

## How much you need

The series counts in watts, and 20 W are 1 FE a tick. {{table}} shows what to plan for.

Table: What a bench and some machines draw while they work

| Machine | Draw | In FE |
| --- | --- | --- |
| Vintage Electronics Workbench | 40 W | 2 FE a tick |
| Crusher | 2,000 W | 100 FE a tick |
| Induction Furnace | 4,000 W | 200 FE a tick |
| Ion Implanter | 8,000 W | 400 FE a tick |

A machine draws only while it works. No machine of the Vintage draws more than the Ion Implanter, so 400 FE a tick take you all the way if you run them one at a time, and 100 FE a tick are enough to begin.

## If something goes wrong

> [!PROBLEM] No mod of my pack makes energy.
> Then nothing of the chain can run. A server can let the computers, the benches and the machines run with no energy at all: `power.draw_energy` in `jscomputers-server.toml`, set to false.

> [!PROBLEM] The bench's power strip stays dark.
> The cable reaches the bench's side, not its back. Join it to the socket on the back.

> [!SEE] jscore:insulated_copper_cable, jscore:lead_acid_battery_bank
