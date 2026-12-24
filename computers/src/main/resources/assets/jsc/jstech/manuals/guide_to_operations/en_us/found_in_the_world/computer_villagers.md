---
section: found_in_the_world
order: 48
icon: jsc:programmers_desk
covers: [jsc:programmers_desk, jsc:repair_bench]
---
# The Programmer and the IT Technician

Two kinds of villager deal in computers, for emeralds. A villager who takes a Programmer's Desk becomes a Programmer, who sells you systems and programs on the media of their era and buys your paper, books and blank media. One who takes a Repair Bench becomes an IT Technician, who sells you parts (boards with their firmware), network cables in packs of eight and monitors, and buys your copper, tin and the parts of older eras. They are the sure way to what you did not find in the abandoned buildings ([](jsc:abandoned_buildings)), and for some systems, such as MC-NET, the main one.

```scene
{"blocks": [{"state": "jsc:programmers_desk[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:repair_bench[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "A Programmer's Desk and a Repair Bench. Drag them to turn them.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.3}}
```

## Getting one

1. Look for a computer shop in the villages. Every kind of village may have one, with both job sites and a Vintage demo computer running MC-DOS.
2. If there is none, make a job site at a crafting table. The recipes are at the end of this page: two things of the trade on four planks, the floppy disk and the paper for the desk, the solder and the iron ingot for the bench.
3. Place it near a villager with no job. The villager walks to it and takes the trade.
4. Trade with the villager as with any other. It gains experience, and rises a level.

## What they sell, and for how much

A villager's level is the era of what it sells, and it keeps the trades of the levels below. {{table}} shows the prices, before what the village thinks of you changes them.

Table: Prices, in emeralds

| Level | Era | A program, a part or a monitor | A processor or a graphics card | A system | Eight cables |
| --- | --- | --- | --- | --- | --- |
| Novice | Vintage | 4 | 6 | 8 | 1 |
| Apprentice | Legacy | 8 | 12 | 16 | 2 |
| Journeyman | Transition | 12 | 18 | 24 | 3 |
| Expert | Standard | 20 | 30 | 40 | 5 |
| Master | Advanced | 32 | 48 | 64 | 8 |

Each level brings two trades, drawn by chance, so two Programmers seldom sell the same things. Every trade can be made twelve times before the villager restocks, and a system three times.

To earn the emeralds, sell them what they buy, 1 emerald a lot. A Programmer takes 24 sheets of paper, 4 books or 4 blank media of its era. An IT Technician takes 10 copper ingots or 8 tin ingots. From Apprentice on, the IT Technician may also buy a part of an older era, for 2 emeralds a Vintage part up to 10 a Standard one.

## The Networked Village

About one village in ten was built round a network. A Networked Village stands where the game's villages do, on the plains, in the desert, the savanna, the snow and the taiga, in the materials of each, and is of one era, from the Vintage to the Advanced.

```structure
id: jsc:networked_village/plains
caption: A Networked Village of the plains. Hide its top layers to see inside.
height: 180
```

The Town Hall holds the network. In its server room stand the Mainframe, a rack beside it, the batteries that run it all and a printer on a hub; in its hall, a computer anyone may use. The line goes from there to the exchange, the hut at the foot of the mast, where a repeater renews it, and along the street on spruce poles, two of them with a repeater of their own. It drops into every building to a router of its own: the five houses, each with a computer, the library, the LAN house with four machines, and the computer shop.

The village works when you find it, its batteries charged. The servers of its rack still hold some of what it put away: wheat, bread, potatoes, carrots, coal, iron or emeralds. Open the network at the Town Hall's computer to see how much ([](jsc:network_interactor)). The Programmer's Desk and the Repair Bench are there for the villagers with no job yet. It is also a whole network you can walk along and look at, before you build your own ([](jsc:first_network)).

## Settings

A server can stop this in `jscomputers-server.toml`: `villagers.programmer` and `villagers.it_technician` decide whether villagers take each job site, and `villagers.computer_shop` whether the villages have the computer shop. All three are on by default. `villagers.networked_village_chance` is the share of the villages that are Networked Villages, 0.1 by default, and 0 for none. One is laid only where the ground is even enough for a whole village; elsewhere the game's own stands in its place.

## How to make the job sites

The two job sites are made at a crafting table:

```recipes
type: minecraft:crafting
making: jsc:programmers_desk
```

```recipes
type: minecraft:crafting
making: jsc:repair_bench
```

## If something goes wrong

> [!PROBLEM] The villager does not take the desk or the bench.
> It has a job already and has traded, it is a child, or it is one of those in green, who never work. Bring another villager. On a server, the settings may have turned the trade off.

> [!PROBLEM] The Programmer does not sell the system you want.
> Its trades were drawn by chance. While you have not traded with it, break its desk and place it again, and it draws others. A higher level sells the systems of a later era.

> [!SEE] jsc:abandoned_buildings, jsc:installing, jsc:mirror
