---
section: cables
order: 31
icon: jscore:gas_cylinder
covers: [jscore:gas_cylinder]
---
# Gas Cylinder

## What it is

A slim steel cylinder with a bronze valve that carries one gas by hand, as a bucket carries a fluid. It holds 10,000 mB (50 litres at 200 times the open air's pressure), and one cylinder takes one slot. Its shoulder is painted the colour the European code gives the gas inside, and an empty one shows its bare steel.

{{table}} shows the shoulders by the European code.

Table: Shoulders by the European code

| Property | Value |
| --- | --- |
| Chlorine, fluorine | Yellow: toxic and corrosive |
| Argon | Dark green |
| Hydrogen | Red: flammable |
| Oxygen | White |
| Nitrogen | Black |
| Krypton, neon, xenon | Bright green: inert |
| Helium | Brown |
| Carbon dioxide | Grey |

A gas the code does not name shows its own colour.

![The Gas Cylinder](item:jscore:gas_cylinder)

## What it is for

Carrying a gas by hand from where it is made to where it is used, with no pipe between the two. It also names a gas wherever one is chosen, as a bucket names a fluid: in the [filter of a bus](jsc:bus_filters_and_tags) or in a [pattern](jsc:patterns) of J's Computers.

## How to get it

Craft it at the Crafting Table from seven steel plates round the sides and the bottom and a bronze ingot on top, its valve. In a world where no mod makes steel plates, seven iron ingots take their place. Bronze is made there too: three copper ingots and one tin ingot make four ([](jscore:shared_materials)).

```recipes
type: minecraft:crafting
making: jscore:gas_cylinder
```

```recipes
type: minecraft:crafting
making: jscore:bronze_ingot
```

## How to use it

1. To fill it, use it on a block that gives gas, a machine's gas outlet or a tank: it takes that block's gas.
2. To empty it, sneak and use it on a block that takes gas, a machine's gas inlet or a tank.
3. Its shoulder and its tooltip say which gas it holds, and the bar in its tooltip how full it is.
4. To name a gas you do not have yet, use an empty cylinder in the air: a list of every gas opens. Click one and press Mark. The cylinder is painted for that gas, stands for it in a pattern, and fills with it alone.
5. To take the mark off, sneak and use the cylinder in the air.

## What can go wrong

> [!PROBLEM] It takes nothing from a block full of gas.
> It carries one gas at a time: with gas inside, or marked for a gas, it fills only with that one. Empty it first, or take its mark off.

> [!PROBLEM] The shoulder shows a colour the table does not list.
> The gas inside is one the European code does not name: the shoulder takes the gas's own colour.

> [!SEE] jscore:basic_pipes, jscore:gas_vent
