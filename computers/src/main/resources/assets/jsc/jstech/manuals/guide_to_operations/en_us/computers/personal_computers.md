---
section: computers
order: 49
icon: jsc:personal_computer
shows: [jsc:personal_computer]
covers_family: jsc:personal_computers
---
# Personal Computers

The Personal Computer (PC) is your own computer, the one you sit at. You install a system on it and run programs, and from it you reach the network: you store and take items, watch the machines work, and ask the network to craft.

It comes as an empty case, and you put the parts in ([](jsc:first_computer)). {{table}} shows what fits in it.

```table
{"caption": "What a Personal Computer holds", "rows": [[{"words": "Motherboard"}, {"literal": "1"}], [{"words": "Processors"}, {"literal": "1"}], [{"words": "Memory"}, {"literal": "4"}], [{"words": "Expansion cards, graphics cards among them"}, {"literal": "4"}], [{"words": "Disks"}, {"literal": "2"}], [{"words": "Power supply"}, {"literal": "1"}], [{"words": "Processor cooler"}, {"literal": "1"}], [{"words": "Case fans"}, {"words": "1 to 6, by the case"}], [{"words": "Drive bays"}, {"words": "up to 2, by the era"}], [{"words": "Storage slots"}, {"words": "up to 18"}]]}
```

The four expansion slots are shared: a graphics card, a sound card, a Wi-Fi card and a Workshop card all sit in them ([](jsc:expansion_cards)). Its storage is the space of its own disks, and it works with no network at all; the screens count it in storage slots, up to 18 slots ([](jsc:local_storage)).

## The cases

Every era has its own Personal Computer. From the Standard on, the Exa included, you can choose a plain case, a High Performance case or an Aesthetic case. The High Performance one takes away the most heat and has the most fan seats, and the Aesthetic one is glass and light ([](jsc:cooling)). The Vintage, Legacy and Transition eras have one case each.

```scene
{"blocks": [{"state": "jsc:vintage_personal_computer[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_personal_computer[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_personal_computer[facing=south]", "x": 2, "y": 0, "z": 0}, {"state": "jsc:personal_computer[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:advanced_personal_computer[facing=south]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:exa_personal_computer[facing=south]", "x": 5, "y": 0, "z": 0}], "caption": "The Personal Computers of the six eras, from the Vintage's on the left to the Exa's. Drag them to turn them.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.35}}
```

## Placing and joining it

Place the case, and its front turns to you. Its power button is on the front, and a click on it switches the computer on or off ([](jsc:turning_on)). The drive bays and the USB ports on the front work from there too ([](jsc:case_front)). A click anywhere else on the case opens its window, the inside of the case ([](jsc:assembly_screen)). Sneak and use the case with an empty hand to take its left side off and see the parts, and again to put the side back.

The case is only the hardware: you use the computer at a monitor. Join it up in this order:

1. Bring energy to any face of it, with any cable that carries energy. Its power supply takes it ([](jsc:power_supplies)).
2. Join a monitor to it with a peripheral cable on any face, or stand the monitor right against it, and use the monitor's glass to sit down at the computer ([](jsc:monitors)).
3. Install a system on one of its disks ([](jsc:installing)).
4. To reach the network, plug the access cable of its era, or of an older era, into its back, and run that cable to a router ([](jsc:first_network)). The back is the only face that takes the network, and a Personal Computer takes no backbone cable. From the Legacy on, a Wi-Fi card does the same with no cable ([](jsc:wireless)).

You can move it whenever you like. Break it, and it comes back to you as one item with every part in its seat and its name; only what is in its front drives comes out on its own.

## The Workshop cards

Some cards serve the Workshop program, which gives you a crafting table, a furnace, an enchanting table and an anvil in one window ([](jsc:workshop)). Each card works on a Personal Computer from the Legacy on, and each draws 15 W of power.

Table: The Workshop cards

| Card | What it is |
| --- | --- |
| Crafting Table Card | A crafting table, on a card |
| Furnace Card | A furnace that needs no fuel, on a card |
| Enchanting Card | An enchanting table with every bookshelf, on a card |
| Anvil Card | An anvil that never wears, on a card |

They work on your own items. When you close the window you get back what you left on the crafting table, the enchanting table and the anvil, and the furnace goes on smelting while the computer is on. If the computer breaks, what the cards held falls out beside it.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). What you get is the case, empty: its parts are made apart. Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_personal_computer
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_personal_computer
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_personal_computer
```

```recipes
type: jsc:standard_electronics
making: jsc:personal_computer
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_personal_computer
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_personal_computer
```

## If something goes wrong

> [!PROBLEM] The POWER button's tooltip says "Not a computer yet".
> A computer needs a motherboard, a processor, memory, a disk and a power supply.

> [!PROBLEM] The window says "This case takes only a board of its own size and era".
> Use a motherboard of the case's era, in a form factor the case takes ([](jsc:motherboards)).

> [!PROBLEM] The window says "This processor needs a board of its socket and its era".
> Choose a processor with the socket the motherboard takes ([](jsc:motherboards)).

> [!PROBLEM] The window says "The board takes no memory of this generation and era".
> Use memory of a kind the board takes ([](jsc:memory)).

> [!PROBLEM] The window says "This card's bus does not fit the board's slots".
> Use a card of the board's bus, such as PCI or PCI Express ([](jsc:expansion_cards)).

> [!PROBLEM] The DRAW readout is red, and the computer does not run.
> The parts draw more than the power supply gives. Use one with more watts ([](jsc:power_supplies)).

> [!PROBLEM] The computer stays dark when you press its power button.
> No energy reaches its power supply, or its build is not whole. Bring a cable that carries energy to any face of it ([](jsc:power_supplies)), and check its window for what it lacks.

> [!PROBLEM] The computer is not on the network, though a cable touches it.
> It takes the network only on its back, and only the access cable of its era or an older one. Move the cable to its back, and run it to a router ([](jsc:routers)).

> [!SEE] jsc:first_computer, jsc:firmware
