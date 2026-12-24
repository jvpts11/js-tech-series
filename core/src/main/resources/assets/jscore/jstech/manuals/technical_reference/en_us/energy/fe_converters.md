---
section: energy
order: 7
icon: jscore:configurable_energy_converter
covers: [jscore:fe_converter_lv, jscore:fe_converter_mv, jscore:fe_converter_hv, jscore:fe_converter_ehv, jscore:fe_converter_uhv, jscore:configurable_energy_converter]
---
# FE Converters

## What it is

Cabinets that turn the game's FE into J's Energy, or J's Energy into FE: one of each voltage class, and the Configurable Energy Converter, whose class you set.

> [!DEFINE] J's Energy
> The series' own energy (JE), counted in joules, with lines of five voltages as a real power grid has. It is off unless the world's owner turns it on: until then every machine of the series takes plain FE.

![FE Converter LV](item:jscore:fe_converter_lv)

![Configurable Energy Converter](item:jscore:configurable_energy_converter)

## What it is for

Joining the series' lines to the machines and cables of any other mod, either way, in a world where J's Energy is on.

> [!NOTE]
> While J's Energy is off, as it comes, you need no converter and one passes nothing: every machine and cable of the series takes FE straight from its source. The world's owner turns J's Energy on with "enabled" in jstech-energy.toml, in the config folder, or in the serverconfig folder of a world for that world alone.

Table: The most each carries

| Property | Value |
| --- | --- |
| FE Converter LV | 100 kW |
| FE Converter MV | 10 MW |
| FE Converter HV | 200 MW |
| FE Converter EHV | 1.5 GW |
| FE Converter UHV | 12 GW |
| Configurable Energy Converter | Its class's |

The letters are the voltage classes: low (400 V), medium (11 kV), high (138 kV), extra-high (500 kV) and ultra-high (1,100 kV). Take the class of the line you join. The Insulated Copper Cable is a low voltage line, so it takes the LV.

## How to get it

Craft the low voltage one of iron, copper, redstone and gold, and each class above of the one below and dearer things. The configurable one is made from the ultra-high voltage one.

```recipes
type: minecraft:crafting
making: jscore:fe_converter_lv
```

```recipes
type: minecraft:crafting
making: jscore:fe_converter_mv
```

```recipes
type: minecraft:crafting
making: jscore:fe_converter_hv
```

```recipes
type: minecraft:crafting
making: jscore:fe_converter_ehv
```

```recipes
type: minecraft:crafting
making: jscore:fe_converter_uhv
```

```recipes
type: minecraft:crafting
making: jscore:configurable_energy_converter
```

## How to use it

1. Place it between the two. Facing its front, FE goes in or out on its left side and J's Energy on its right. The other faces take nothing.
2. Click it to open its cabinet, and turn the knob to choose the way: FE to JE, or JE to FE.
3. Set the most it moves on the thumbwheels: click a drum's upper half to turn it up, its lower half to turn it down, and the last drum for kilowatts, megawatts or gigawatts. It never goes above the class's ceiling.
4. On the configurable one, press a class key to set its class.
5. The RUN lamp says that energy crosses. The switch turns the converter on and off.
6. A joule is worth one FE unless the server sets otherwise; a converter rounds down, so it never makes energy.

```scene
{"balloons": [{"number": 1, "part": {"x": 0, "y": 0, "z": 0}, "text": "A Lead-Acid Battery Bank"}, {"number": 2, "part": {"x": 1, "y": 0, "z": 0}, "text": "Insulated Copper Cable", "detail": "The line meets the converter on its J's Energy side."}, {"number": 3, "part": {"x": 2, "y": 0, "z": 0}, "text": "FE Converter LV", "detail": "Its FE side faces the other way: put a machine of another mod there."}], "blocks": [{"state": "jscore:lead_acid_battery_bank[charge=3,facing=north]", "x": 0, "y": 0, "z": 0}, {"state": "jscore:cable", "x": 1, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,12336,0]}"}, {"state": "jscore:fe_converter_lv[facing=north,voltage=1]", "x": 2, "y": 0, "z": 0}], "caption": "An FE Converter LV between a low voltage line and a machine of another mod. Drag it to see the back.", "height": 120}
```

## What can go wrong

> [!PROBLEM] Nothing crosses and no lamp is lit.
> J's Energy may be off in this world, and then no converter is needed. If it is on, see that the switch is ON, that the knob points the right way, and that each side meets the right line.

> [!PROBLEM] The FAULT lamp is lit and nothing crosses.
> A line of another class meets its J's Energy side: set the class to the line's, or lay a line of the converter's class. A line one class above burns the converter, and one two classes above destroys it and sets fire around it.

> [!PROBLEM] The LIMIT lamp blinks.
> More is offered than its limit lets through; turn the thumbwheels up, or use a converter of a higher class.
