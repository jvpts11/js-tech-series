---
section: machines
order: 1
icon: jscore:brushed_motor
covers: [jscore:brushed_motor, jscore:induction_motor, jscore:brushless_motor, jscore:variable_frequency_drive, jscore:parallel_line, jscore:advanced_parallel_line, jscore:gas_recovery_unit, jscore:solvent_recovery_unit, jscore:precision_tooling, jscore:muffler, jscore:expanded_buffers, jscore:byproduct_separator]
---
# Machine Upgrades

## What it is

Real parts put into a machine's upgrade slots: motors, a drive, extra lanes, recovery units, tooling, a muffler, buffers and a separator. They are never used up. Any machine of the series with upgrade slots takes them.

{{table}} shows what each upgrade does.

Table: What each does

| Property | Value |
| --- | --- |
| Brushed, Induction and Brushless Motor | +50% speed, +75% energy; up to 4 motors in a machine, of any kinds |
| Variable Frequency Drive | -20% energy; up to 4 |
| Parallel Line | One more recipe at once, its energy in proportion; up to 4 |
| Advanced Parallel Line | Two more recipes at once, their energy in proportion; up to 4 |
| Gas Recovery Unit | -15% of the gases a recipe spends; up to 4 |
| Solvent Recovery Unit | -15% of the liquids a recipe spends |
| Precision Tooling | +10% of what the machine makes; up to 2 |
| Muffler | The machine is silent |
| Expanded Buffers | Each input and output slot and tank holds twice as much |
| Byproduct Separator | +50% byproducts |

Gains add up and savings multiply: four motors make a machine three times as fast, and four drives leave it at 41% of its energy.

![Brushed Motor](item:jscore:brushed_motor)

![Parallel Line](item:jscore:parallel_line)

## What it is for

Making a machine faster, thriftier, quieter or more productive. Slots are few, so a machine is fast or thrifty, hardly both: whoever wants both builds more machines.

## How to get it

Craft each at the Crafting Table from iron, copper, gold and bronze ingots and the game's redstone, quartz, glass panes and diamond; the Advanced Parallel Line from two Parallel Lines.

```recipes
type: minecraft:crafting
making: jscore:brushed_motor
```

```recipes
type: minecraft:crafting
making: jscore:induction_motor
```

```recipes
type: minecraft:crafting
making: jscore:brushless_motor
```

```recipes
type: minecraft:crafting
making: jscore:variable_frequency_drive
```

```recipes
type: minecraft:crafting
making: jscore:parallel_line
```

```recipes
type: minecraft:crafting
making: jscore:advanced_parallel_line
```

```recipes
type: minecraft:crafting
making: jscore:gas_recovery_unit
```

```recipes
type: minecraft:crafting
making: jscore:solvent_recovery_unit
```

```recipes
type: minecraft:crafting
making: jscore:precision_tooling
```

```recipes
type: minecraft:crafting
making: jscore:muffler
```

```recipes
type: minecraft:crafting
making: jscore:expanded_buffers
```

```recipes
type: minecraft:crafting
making: jscore:byproduct_separator
```

## How to use it

1. Open the machine and its Upgrades tab.
2. Put the upgrades into its upgrade slots: the tooltip of each says what it does and how many fit in one machine.
3. The tab shows what the machine's upgrades do together.

## What can go wrong

> [!PROBLEM] An upgrade does not go into the slot.
> That many of it already sit in the machine, or the machine has no upgrade slots.

> [!PROBLEM] Nothing more goes into a slot or a tank after the Expanded Buffers came out.
> It holds more than it holds without them: the rest stays until the machine uses it, and then it takes in again.

> [!PROBLEM] The machine spends much more energy.
> Motors and lines cost energy for what they gain. A Variable Frequency Drive takes some of it back.

> [!PROBLEM] A machine with motors works slower than its Upgrades tab says.
> Less energy reaches it than it draws: four motors have it draw four times as much a tick. Bring it a line that carries that much.
