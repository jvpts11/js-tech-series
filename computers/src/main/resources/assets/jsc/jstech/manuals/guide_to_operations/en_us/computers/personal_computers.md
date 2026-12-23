---
section: computers
order: 49
icon: jsc:personal_computer
shows: [jsc:personal_computer]
covers_family: jsc:personal_computers
---
# Personal Computers

The Personal Computer (PC) is your own computer, the one you sit at. You install a system on it and run programs, and from it you reach the network: you store and take items, watch the machines work, and ask the network to craft.

Inside, it takes one motherboard, one processor (CPU), four memory modules (random-access memory, or RAM), four graphics cards (graphics processing units, or GPUs), two disks and one power supply.

```table
{"caption": "What a Personal Computer holds", "rows": [[{"words": "Motherboard"}, {"literal": "1"}], [{"words": "Processors"}, {"literal": "1"}], [{"words": "Memory"}, {"literal": "4"}], [{"words": "Graphics cards"}, {"literal": "4"}], [{"words": "Disks"}, {"literal": "2"}], [{"words": "Power supply"}, {"literal": "1"}], [{"words": "Storage slots"}, {"literal": "up to 18"}]]}
```

Its storage is the space of its own disks, counted in storage slots: up to 18 slots.

Every era has its own Personal Computer. From the Standard on, the Exa included, you can choose a plain case, a High Performance case or an Aesthetic case. The Vintage, Legacy and Transition eras have one case each.

```scene
{"blocks": [{"state": "jsc:vintage_personal_computer[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_personal_computer[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_personal_computer[facing=south]", "x": 2, "y": 0, "z": 0}, {"state": "jsc:personal_computer[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:advanced_personal_computer[facing=south]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:exa_personal_computer[facing=south]", "x": 5, "y": 0, "z": 0}], "caption": "The Personal Computers of the six eras, from the Vintage's on the left to the Exa's. Drag them to turn them.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.35}}
```

Some cards serve the Workshop program, which gives you a crafting table, a furnace, an enchanting table and an anvil in one window. Each card works on a Personal Computer from the Legacy on, and each draws 15 W of power.

Table: The Workshop cards

| Card | What it is |
| --- | --- |
| Crafting Table Card | A crafting table, on a card |
| Furnace Card | A furnace that needs no fuel, on a card |
| Enchanting Card | An enchanting table with every bookshelf, on a card |
| Anvil Card | An anvil that never wears, on a card |

The Workshop keeps what you put in its window in the computer: the crafting grid, the furnace's input and output, the item to enchant and the items on the anvil. It is lost when the computer breaks.

## Placing and joining it

Place the case, and its front turns to you. Its power button is on the front, and a click on it switches the computer on or off ([](jsc:turning_on)). The drive bays and the USB ports on the front work from there too ([](jsc:case_front)). A click anywhere else on the case opens its window, the inside of the case ([](jsc:assembly_screen)). Sneak and use the case with an empty hand to take its left side off and see the parts, and again to put the side back.

The case is only the hardware: you use the computer at a monitor. Join it up in this order:

1. Bring energy to any face of it, with any cable that carries energy. Its power supply takes it ([](jsc:power_supplies)).
2. Join a monitor to it with a peripheral cable on any face, or stand the monitor right against it, and use the monitor's glass to sit down at the computer ([](jsc:monitors)).
3. To reach the network, plug the access cable of its era, or of an older era, into its back, and run that cable to a router ([](jsc:first_network)). The back is the only face that takes the network, and a Personal Computer takes no backbone cable.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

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

> [!PROBLEM] The assembly screen says "Not a computer yet".
> A computer needs a motherboard, a processor, memory, a disk and a power supply.

> [!PROBLEM] The screen says the processor's socket does not fit the board's socket.
> Choose a processor with the socket the motherboard takes ([](jsc:motherboards)).

> [!PROBLEM] The screen says there are too many PCI Express cards for the board.
> Take a card out, or use a motherboard with more PCI Express slots.

> [!PROBLEM] The screen says the power supply is insufficient.
> Use a power supply that gives more watts than the parts draw ([](jsc:power_supplies)).

> [!PROBLEM] The screen says the board does not take that kind of memory.
> Use memory of a kind the board takes ([](jsc:memory)).

> [!PROBLEM] The computer stays dark when you press its power button.
> No energy reaches its power supply, or its build is not whole. Bring a cable that carries energy to any face of it ([](jsc:power_supplies)), and check its window for what it lacks.

> [!PROBLEM] The computer is not on the network, though a cable touches it.
> It takes the network only on its back, and only the access cable of its era or an older one. Move the cable to its back, and run it to a router ([](jsc:routers)).

> [!SEE] jsc:first_computer, jsc:firmware
