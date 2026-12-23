---
section: computers
order: 51
icon: jsc:crafting_computer
shows: [jsc:crafting_computer]
covers_family: jsc:crafting_computers
---
# Crafting Computers

The Crafting Computer crafts for the network. It runs the crafting table recipes itself, and it drives the machines that make the rest through [Crafting Interfaces](jsc:crafting_interfaces).

It crafts only with a Crafting Card in it: without one, it does not craft at all. The card decides how many Crafting Interfaces it drives, and it keeps the crafting table [patterns](jsc:patterns) in its own memory, so they move with the card ([](jsc:crafting_cards)).

Build it as you would a Personal Computer ([](jsc:personal_computers)). Like the Personal Computer, every era has its own, and from the Standard to the Exa it comes in a plain, a High Performance and an Aesthetic case. It takes the same kinds of part, and it holds these:

```scene
{"blocks": [{"state": "jsc:crafting_computer[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "A Crafting Computer. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

{{table}} shows what a Crafting Computer holds.

```table
{"caption": "What a Crafting Computer holds", "rows": [[{"words": "Motherboard"}, {"literal": "1"}], [{"words": "Processors"}, {"literal": "1"}], [{"words": "Memory"}, {"literal": "4"}], [{"words": "PCI Express cards"}, {"literal": "4"}], [{"words": "Disks"}, {"literal": "2"}], [{"words": "Power supply"}, {"literal": "1"}], [{"words": "Drive bays"}, {"literal": "2"}]]}
```

The era of the Crafting Card sets how many Crafting Interfaces it drives, and how many patterns its memory keeps:

Table: Crafting Cards by era

| Era | Crafting Interfaces | Patterns on the card |
| --- | --- | --- |
| Vintage | 2 | 2 |
| Legacy | 4 | 4 |
| Transition | 5 | 5 |
| Standard | 6 | 6 |
| Advanced | 8 | 8 |

Quince makes its own, in the cases of the Russet Pros and the Russet Studio. Each takes only its own Quince Logic Board, and has no drive bays ([](jsc:quince_computers)).

Open the Crafting Manager on it to load its patterns and watch the jobs ([](jsc:crafting_manager)).

## Placing and joining it

You place it, open it and switch it on as you do a Personal Computer: its front faces you, its power button is on the front, and a click anywhere else on the case opens its window ([](jsc:personal_computers)). Then set it to work:

1. Bring energy to any face of it, with any cable that carries energy ([](jsc:power_supplies)).
2. Join a monitor to it with a peripheral cable, or stand the monitor right against it ([](jsc:monitors)).
3. Plug the access cable of its era, or of an older era, into its back, and run it to a router, so that it is on the network of a Mainframe ([](jsc:first_network)).
4. Put a Crafting Card in one of its expansion slots ([](jsc:crafting_cards)).
5. Run the crafting cable from any face of it to the Crafting Interfaces of your machines ([](jsc:crafting_interfaces)).
6. At the monitor, open the Crafting Manager and load its patterns ([](jsc:crafting_manager)).

Quince's Crafting Computer in the Russet Studio's case takes its peripheral cables only from behind, and its power button is behind it too; the ones in the Russet Pros' cases take cables as this one does ([](jsc:quince_computers)).

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_crafting_computer
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_crafting_computer
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_crafting_computer
```

```recipes
type: jsc:standard_electronics
making: jsc:crafting_computer
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_crafting_computer
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_crafting_computer
```

## If something goes wrong

> [!PROBLEM] It crafts nothing.
> It has no Crafting Card, or it is off. Put a card in it, and switch it on.

> [!PROBLEM] A crafting table pattern is gone.
> It lives on the card. It went with the card to another computer, so put the card back.

> [!PROBLEM] It drives fewer of your machines than you joined to it.
> Each card drives only so many Crafting Interfaces, by its era ({{table:-1}}). Put in another card, or a card of a newer era: the cards in one computer add up ([](jsc:crafting_cards)).

> [!PROBLEM] It is not on the network, though its cable touches it.
> It takes the network only on its back, through the access cable of its era or an older one. Run that cable to a router ([](jsc:routers)).

> [!SEE] jsc:autocrafting
