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

Build it as you would a Personal Computer ([](jsc:personal_computers)), with one part more: the Crafting Card. Without it no crafting works. Like the Personal Computer, every era has its own, and from the Standard to the Exa it comes in a plain, a High Performance and an Aesthetic case.

```scene
{"blocks": [{"state": "jsc:crafting_computer[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "A Crafting Computer. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

It takes the same kinds of part as a Personal Computer. {{table}} shows what a Crafting Computer holds.

```table
{"caption": "What a Crafting Computer holds", "rows": [[{"words": "Motherboard"}, {"literal": "1"}], [{"words": "Processors"}, {"literal": "1"}], [{"words": "Memory"}, {"literal": "4"}], [{"words": "Expansion cards, the Crafting Card among them"}, {"literal": "4"}], [{"words": "Disks"}, {"literal": "2"}], [{"words": "Power supply"}, {"literal": "1"}], [{"words": "Drive bays"}, {"words": "up to 2, by the era"}]]}
```

The Crafting Card is the heart of it: it keeps the crafting table recipes in a small read-only memory (ROM) of its own, and it drives the Crafting Interfaces on the computer's crafting cable. Its era decides both how many Crafting Interfaces it drives and how many patterns it keeps:

Table: Crafting Cards by era

| Era | Crafting Interfaces | Patterns on the card |
| --- | --- | --- |
| Vintage | 2 | 2 |
| Legacy | 4 | 4 |
| Transition | 5 | 5 |
| Standard | 6 | 6 |
| Advanced | 8 | 8 |

Several cards in one computer add up, so two Standard cards drive 12 interfaces and keep 12 patterns. They add up in speed too, and speed matters: the parts of a new era are a lot of work for the computer that makes them, or that drives the machines that do ([](jsc:crafting_cards)). One Crafting Computer is enough to start. A network that makes many things of its own era wants several.

Quince makes its own, in the cases of the Russet Pros and the Russet Studio. Each takes only its own Quince Logic Board, and has no drive bays ([](jsc:quince_computers)).

## The programs it needs

The card is only half of it. A Crafting Computer also needs a system with windows and two programs, both by Autodeck. The Pattern Studio writes the recipes, and the Crafting Manager loads them into the cards and the interfaces and watches the jobs ([](jsc:pattern_studio), [](jsc:crafting_manager)).

No system comes with them. They come on CDs: look in the chests of abandoned buildings of the Legacy era ([](jsc:abandoned_buildings)), or buy them from a Programmer, a villager who sells programs ([](jsc:computer_villagers)).

The system can be Frames XP or newer, or a Linux, FreeBSD or UNIX desktop ([](jsc:the_systems)). The Crafting Manager installs only on a Crafting Computer. The Pattern Studio runs on any computer, so you can write your patterns at your own PC and carry them over.

## Placing and joining it

You place it, open it and switch it on as you do a Personal Computer: its front faces you, its power button is on the front, and a click anywhere else on the case opens its window ([](jsc:personal_computers)). Then set it to work:

1. Bring energy to any face of it, with any cable that carries energy ([](jsc:power_supplies)).
2. Join a monitor to it with a peripheral cable, or stand the monitor right against it ([](jsc:monitors)).
3. Plug the access cable of its era, or of an older era, into its back, and run it to a router, so that it is on the network of a Mainframe ([](jsc:first_network)). Or put a Wi-Fi card in it, and join it to the network's Wi-Fi with no cable at all ([](jsc:wireless)).
4. Put a Crafting Card in one of its expansion slots ([](jsc:crafting_cards)).
5. Run the crafting cable from any face of it to the Crafting Interfaces of your machines ([](jsc:crafting_interfaces)).
6. Install a system with windows and the two programs ([](jsc:installing), [](jsc:programs)).
7. At the monitor, open the Crafting Manager and load its patterns ([](jsc:crafting_manager)).

It works when the Interfaces tab of the Crafting Manager lists your machines, and a craft you ask the network for sets off ([](jsc:asking_for_a_craft)).

Quince's Crafting Computer in the Russet Studio's case takes its peripheral cables only from behind, and its power button is behind it too; the ones in the Russet Pros' cases take cables as this one does ([](jsc:quince_computers)).

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). It takes a Personal Computer of the same era, empty, and a Crafting Card. The recipe uses that card up, so make one more to put inside. Here is the recipe of each era, oldest first.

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
> It has no Crafting Card, or it is off. Put a card in it, switch it on, and check that it has the programs it needs.

> [!PROBLEM] A crafting table pattern is gone.
> It lives on the card. It went with the card to another computer, so put the card back.

> [!PROBLEM] It drives fewer of your machines than you joined to it.
> Each card drives only so many Crafting Interfaces, by its era ({{table:-1}}). Put in another card, or a card of a newer era: the cards in one computer add up ([](jsc:crafting_cards)).

> [!PROBLEM] It is not on the network, though its cable touches it.
> It takes the network only on its back, through the access cable of its era or an older one. Run that cable to a router ([](jsc:routers)).

> [!PROBLEM] The Crafting Manager does not install.
> It installs only on a Crafting Computer, and on a system with windows from Frames XP on. MC-DOS and Frames 95 will not do ([](jsc:the_systems)).

> [!SEE] jsc:autocrafting
