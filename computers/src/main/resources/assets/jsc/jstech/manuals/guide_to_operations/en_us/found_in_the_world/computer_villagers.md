---
section: found_in_the_world
order: 48
icon: jsc:programmers_desk
covers: [jsc:programmers_desk, jsc:repair_bench]
---
# The Programmer and the IT Technician

A villager who takes a Programmer's Desk becomes a Programmer, who sells you systems and programs on the media of their era and buys your paper, books and blank media. One who takes a Repair Bench becomes an IT Technician, who sells you parts (boards with their firmware), network cables in packs of eight and monitors, and buys your copper, tin and the parts of older eras.

```scene
{"blocks": [{"state": "jsc:programmers_desk[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:repair_bench[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "A Programmer's Desk and a Repair Bench. Drag them to turn them.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.3}}
```

A villager's level is the era of what it sells: Novice the Vintage, Apprentice the Legacy, Journeyman the Transition, Expert the Standard, Master the Advanced. It keeps the trades of the levels below, and a system can be bought three times before it restocks.

Every kind of village may have a computer shop with both job sites and a Vintage demo computer running MC-DOS. Each job site is two things of the trade on four planks: the floppy disk and the paper for the desk, the solder and the iron ingot for the bench.

A villager with no job takes a Programmer's Desk or a Repair Bench as its work station.

## The Networked Village

About one village in ten was built round a network. A Networked Village stands where the game's villages do, on the plains, in the desert, the savanna, the snow and the taiga, in the materials of each, and is of one era, from the Vintage to the Advanced.

```structure
id: jsc:networked_village/plains
caption: A Networked Village of the plains. Hide its top layers to see inside.
height: 180
```

The Town Hall holds the network. In its server room stand the Mainframe, a rack beside it, the batteries that run it all and a printer on a hub; in its hall, a computer anyone may use. The line goes from there to the exchange, the hut at the foot of the mast, where a repeater renews it, and along the street on spruce poles, two of them with a repeater of their own. It drops into every building to a router of its own: the five houses, each with a computer, the library, the LAN house with four machines, and the computer shop.

The village works when you find it, its batteries charged. The servers of its rack still hold some of what it put away: wheat, bread, potatoes, carrots, coal, iron or emeralds. Open the network at the Town Hall's computer to see how much ([](jsc:network_interactor)). The Programmer's Desk and the Repair Bench are there for the villagers with no job yet.

A server can stop this in `jscomputers-server.toml`: `villagers.programmer` and `villagers.it_technician` decide whether villagers take each job site, and `villagers.computer_shop` whether the villages have the computer shop. All three are on by default. `villagers.networked_village_chance` is the share of the villages that are Networked Villages, 0.1 by default, and 0 for none. One is laid only where the ground is even enough for a whole village; elsewhere the game's own stands in its place.

The two job sites are made at a crafting table:

```recipes
type: minecraft:crafting
making: jsc:programmers_desk
```

```recipes
type: minecraft:crafting
making: jsc:repair_bench
```
