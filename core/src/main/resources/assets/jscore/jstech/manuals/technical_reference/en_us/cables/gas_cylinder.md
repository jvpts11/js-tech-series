---
section: cables
order: 31
icon: jscore:gas_cylinder
covers: [jscore:gas_cylinder]
---
# Gas Cylinder

## What it is

A slim steel cylinder with a bronze valve that carries one gas by hand, as a bucket carries a fluid: 10,000 mB, 50 litres at 200 times the open air's pressure, one cylinder to a stack. Its shoulder is painted the colour the European code gives the gas inside, and an empty one shows its bare steel.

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

Carrying a gas by hand from where it is made to where it is used, and naming a gas wherever one is chosen, as a bucket names a fluid.

## How to get it

Craft it from seven steel plates round the sides and the bottom and a bronze ingot on top, its valve. In a world where no mod makes steel plates, seven iron ingots take their place. Bronze is three copper ingots and one tin ingot at the Crafting Table, which make four.

```recipes
type: minecraft:crafting
making: jscore:gas_cylinder
```

```recipes
type: minecraft:crafting
making: jscore:bronze_ingot
```

## How to use it

1. Use it on a block that gives gas, a machine's gas outlet or a tank: it fills with that block's gas.
2. Sneak and use it on a block that takes gas, a machine's gas inlet or a tank: it empties into it.
3. Its shoulder and its tooltip say which gas it holds, and its tooltip's bar how full it is.

## What can go wrong

> [!PROBLEM] It takes nothing from a block full of gas.
> It carries one gas at a time: with gas inside, it fills only from the same gas. Empty it first.

> [!PROBLEM] The shoulder shows a colour the table does not list.
> The gas inside is one the European code does not name: the shoulder takes the gas's own colour.
