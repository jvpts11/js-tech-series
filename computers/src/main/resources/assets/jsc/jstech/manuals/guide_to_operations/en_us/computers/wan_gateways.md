---
section: computers
order: 53
icon: jsc:wan_gateway
shows: [jsc:wan_gateway]
covers_family: jsc:wan_gateways
---
# WAN Gateway Computers

A WAN Gateway Computer joins two places too far apart for a common cable. One stands at each end of a long-distance line, and through them your network reaches another base, or works with the network of a friend.

It is a computer like any other: it takes a board, processors, memory, a power supply and disks, and it runs a system. What makes it a gateway is its WAN Interface Cards, and the program that runs on it, Nouvell BorderLink.

> [!DEFINE] WAN Gateway Computer
> The computer at either end of a long-distance line, with a port for the line for each of its WAN Interface Cards.

> [!DEFINE] WAN Interface Card
> The card that works one port of a WAN Gateway Computer, for the long-distance line of its era and the older ones.

> [!DEFINE] Nouvell BorderLink
> The WAN Gateway Computer's own service, which carries its long-distance lines and says what each far side may do here.

## Joining two places

You need all of this twice, once at each end:

1. Place a gateway in each place, give it its parts and its energy ([](jsc:power_supplies)), and join it to the backbone of the network it stands on.
2. Put a WAN Interface Card for the same line in each ({{table}}).
3. Dock an I/O Module and a Console Module on each, to see and use it ([](jsc:mainframe_modules)), and install a system and then Nouvell BorderLink ([](jsc:installing), [](jsc:programs)). It is a program of the Vintage era: its floppy lies in abandoned buildings of that era, and a Programmer may sell it ([](jsc:abandoned_buildings), [](jsc:computer_villagers)).
4. Lay the long-distance cable from a port of one gateway to a port of the other ([](jsc:data_cables)).
5. Open BorderLink on either one. The port says UP, and the lamp over the port is green.

Table: The long-distance lines

| Era | Line | Its card | Carries | Reaches |
| --- | --- | --- | --- | --- |
| Vintage | Telephone Line | Modem Card | 1 item a tick | 2,000 cables |
| Legacy | Leased Line | T1 Card | 8 items a tick | 5,000 cables |
| Transition | T3 Line | T3 Card | 24 items a tick | 7,500 cables |
| Standard | VLDC Cable | VLDC Card | 64 items a tick | 10,000 cables |
| Advanced | Dark Fibre Cable | Optical Transport Card | 256 items a tick | 20,000 cables |

A port and a card each take the line of their own era and every older one, so the older of your two gateways picks the line. The Exa has a line of its own, the Hollow-Core Fibre Cable, and its ports take it, but no card works it: an Exa gateway uses the cards and the lines of the eras before it. Its own card, the Interdimensional Communication Interface, reaches another dimension instead ([](jsc:interdimensional_links)).

## Placing it

A gateway is a block wider than a Mainframe: four blocks wide, two tall and two deep. Place it on the bottom front row, second from the left as you face it. If the whole 4 by 2 by 2 space is clear, the cabinet forms. If not, the item stays in your hand, and particles outline the blocked spaces.

There is one gateway for each era: the WAN Gateway Computer (Standard), and the Vintage, Legacy, Transition, Advanced and Exa ones. Each takes an MTX motherboard of its own era, as a Mainframe does, and the Exa's stands in the Exa Mainframe's cabinet. {{table}} shows what a gateway holds.

```table
{"caption": "What a gateway holds", "rows": [[{"words": "Motherboard"}, {"literal": "1 MTX"}], [{"words": "Processors"}, {"words": "up to 4"}], [{"words": "Memory"}, {"words": "up to 8"}], [{"words": "Expansion cards"}, {"words": "up to 6, of them up to 4 WAN Interface Cards"}], [{"words": "Disks"}, {"words": "up to 4"}], [{"words": "Power supply"}, {"literal": "1"}]]}
```

Do not starve it of processors: what crosses in a tick is the smaller of what the line carries and what the gateway's processors handle.

The gateway joins the network it stands on through the backbone, on any face, as a Mainframe does, and it takes fibre only with an Optical Network Card ([](jsc:expansion_cards)). It never joins a network through a long-distance line: that line goes to the far end. Every block of the cabinet takes energy, on any face, from any cable that carries energy. You run BorderLink at its Console Module, which docks on its side as on a Mainframe's, and the other modules add disks, cards, memory and energy to it in the same way ([](jsc:mainframe_modules)). Quince's gateway takes no modules: a monitor goes against it, or on a peripheral cable ([](jsc:monitors)).

Its four ports for the long-distance line are on its back, one in the middle of each lower block, numbered 1 to 4 from the left as you stand behind it. Each port's number is printed over it, with its link lamp beside it: green while its line is up, red while it is down and dark with no card. The first WAN Interface Card in its card slots works port 1, the second works port 2, and so on, so a port with no card does nothing.

The front shows the lines too: its line bay has a line module for each card, with the port's number on a plate at the top and its lamps down the front, and a blank where no card is.

```scene
{"balloons": [{"detail": "One for each WAN Interface Card, its line's lamps down its front.", "number": 1, "part": {"box": [0, 6, 11, 13, 16, 13], "x": 18, "y": 0, "z": 16}, "text": "Line modules"}, {"detail": "Click it to switch the gateway on or off.", "number": 2, "part": {"box": [7, 3, 14, 9, 6, 16], "x": 16, "y": 0, "z": 16}, "text": "Power button"}, {"detail": "They show that it runs, that it is on a network, and when it has a fault.", "number": 3, "part": {"box": [0, 9, 14, 11, 11, 16], "x": 17, "y": 1, "z": 16}, "text": "Status lamps"}], "blocks": [{"data": "{VisualSystems:0,VisualFlags:15,Lines:37}", "state": "jsc:wan_gateway[facing=south,optical=false]", "x": 16, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=1]", "x": 18, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=2]", "x": 17, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=3]", "x": 16, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=4]", "x": 15, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 16, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 16, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 1, "z": 15}], "caption": "A Standard WAN Gateway Computer, running, with three WAN Interface Cards: two lines up and one down. Drag it to turn it.", "height": 130}
```

Its power button sits on the sill in the middle of the block you placed, and a click on it switches the gateway on or off. A click anywhere else on the cabinet opens its assembly screen, and a sneak-click opens or closes the service panel. {{table}} says what that screen shows.

Table: The assembly screen

| Part | What it shows |
| --- | --- |
| CAPACITY (it/t) | The items per tick its processors can handle, added up. |
| LINES | How many of its lines are up, of the ports with a card, as "2 / 3 UP". |
| NETWORK | LINKED while it is on a network. |
| AUTO START | Turns the gateway on by itself when its build stands. |
| LINES lamps 1 to 4 | Each port's line: green when up, red when down, dark with no card. |
| PWR, DISK and NET | Three lamps: power, disk and network. |

If you break a gateway, it drops the gateway of its own era, and the items in its inventory spill out.

## What a line does

What a line does depends on where the Mainframes are. With a Mainframe on one side only, the line extends that network over the other place: the computers, racks and cables there join it, as if one cable ran between them. With a Mainframe on each side, the two networks federate. They stay two networks, each with its own storage, and each works with the other as far as the other allows.

> [!DEFINE] Extension
> A long-distance line with a Mainframe on one side only: the network reaches over the line into the other place.

> [!DEFINE] Federation
> A long-distance line with a Mainframe on each side: two networks that stay two, and work with each other as far as each allows.

A line is up while the gateways at both of its ends run Nouvell BorderLink, both ports are on, and each card takes the line between them. A train that carries a gateway federates its network with the station's while it stands at the platform, and parts as it leaves.

## BorderLink

Nouvell BorderLink is the gateway's own service, with a version for each era. Without it the gateway's lines stay down. On a desktop it is a window. On MC-NET it fills the screen, with Ports, Log and Console on its rail. At the prompt, the borderlink command does the same things ([](jsc:fed_borderlink_command)).

BorderLink lists the four ports: the line in each, the gateway at the far end, what the line does, and whether it is up. Pick a port to see what the far side may do here, whether the port relays for other networks, and whether the port is on. Press Apply to send your changes to the gateway.

```drawing jsc:desktop 97 BorderLink's window on a Standard gateway.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:borderlink","x":6,"y":6,"w":330,"h":200,"example":"ports"}],"zoom":1.5}
```

Each port decides what the network at its far end may do here. A new port lets the far side see, and nothing more. Relay lets the networks behind the far side reach through this one, up to three lines away. The rest are rights, and you set each one at this gateway, for the port the far network comes in by. {{table}} shows them.

Table: What a port lets the far network do here

| Right | Its word at the prompt | What it allows |
| --- | --- | --- |
| See our items | `see` | Read what this network holds, without moving anything. |
| Take items | `take` | Take items out of this network's storage. |
| Send items | `send` (or `receive`) | Send items into this network's storage. |
| Craft here | `craft` | Have items crafted here, which then stay here. |
| Fill its orders | `fill` | Fill its orders from this network's stock, for what they lack. |
| Craft for its orders | `craftfor` | Have things crafted here for its orders, for what no network holds. |
| Store its overflow | `store` | Keep its overflow here, what it has no room for. |
| Call our servers | `call` | Reach this network's servers from its programs, such as their websites and their remote desktops. |

Rights go one way: to let two networks take from each other, turn take on at both gateways. At the prompt of the gateway, set one with `borderlink port 2 fill on`, or turn it off with `off` in place of `on`: the port's number, the word of the right, then on or off. `borderlink port 2` alone shows what that port allows.

## Using a federated network

A federated network shows in the Federated tab of the Network program, in a view of its own ([](jsc:network_interactor)). From there you can take its items into your computer, drop a stack on its grid to send it there, and have it craft something, which stays on that network. Each of these crosses the line as an Operation, at the speed of the slowest line on the way, and the Operations tab says where it has got to.

A send that the far network has no room for takes out of storage only what fits, and says so. With no room at all, nothing leaves, and the Operation fails and tells you that the far network's storage is full.

IQL sends what your network keeps across too. `MOVE ALL TO NETWORK 'MainNetwork'` sends everything, `MOVE ALL iron_ingot TO NETWORK 'MainNetwork'` all of one item, and `MOVE 64 iron_ingot TO NETWORK 'MainNetwork'` that many. The network is named as the Federated tab names it. Each item crosses as an Operation of its own, which takes the items out of storage only as it starts across and puts back what the far network has no room for.

A line that goes down while items cross it loses them, when the server is set to lose items when a network splits. When it is not, the Operation waits for the line to come back. An Operation whose far side is not loaded waits for its chunks.

## Orders across the line

Three rights work on their own, with no one asking: Fill its orders, Craft for its orders and Store its overflow. They matter when an order, such as a craft, needs more than the network holds.

An order that its own network is short for fills the lack from the stock of the federated networks that let it fill its orders there, in the order of their ports: the first port is asked first. What none of them holds is made on the first federated network that crafts for its orders and makes it, and is then brought over. The order starts at once and waits for what comes in, and it fails with the reason when a network drops out. The same holds for a CRAFT you type at a prompt or write in IQL ([](jsc:iql_craft)) of something nothing on your network makes.

With a supercomputer, your network does not wait to be short. It gives a part of a big craft to the networks that craft for its orders, so all of them work on it at the same time ([](jsc:supercomputers)).

When your network has no room left for items, in any of its storage, the overflow goes to the first federated network that lets it keep its overflow there, and has room for it. What that network has no room for either comes back, and is not handed on to a third.

These cross the line as the Operations FETCH, for what is brought in, and STORE, for what is kept over there ([](jsc:operations_catalogue)). Each shows in the Operations tab of both networks, one line for each fetch and for each far craft. On your own network, the line of a part says which craft it belongs to, as "part of CRAFT a1b2c3".

## The makers' gateways

The makers have gateways of their own, each in its house's dress and on its house's server board of its era, so it runs its house's system. They work as any other. {{table}} lists them.

Table: The makers' gateways

| Gateway | Era | Its board |
| --- | --- | --- |
| Sun Netra T1 | Vintage | The Ultra 60's UPA board |
| Sun Netra 240 | Legacy | The UltraSPARK IIIi board |
| Sun Netra T2000 | Transition | The Niagara board |
| Prophet Netra SPARC T4-1 | Standard | Prophet's SPARC T board |
| Prophet Netra SPARC S7-2 | Advanced | Prophet's SPARC M board |
| Pakard Integrum cx2600 | Legacy | The zx1 board |
| Pakard Integrum cx2620 | Transition | The zx2 board |
| Pakard Integrum cx2800 i2 | Standard | The Boxboro or i4 board |
| Pakard Integrum cx2800 i6 | Advanced | The i6 board |
| Quince WAN Gateway Computer | Transition, Standard and Advanced, one each | Quince's Logic Board for the Mainframe of its era |

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_wan_gateway
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_wan_gateway
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_wan_gateway
```

```recipes
type: jsc:standard_electronics
making: jsc:wan_gateway
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_wan_gateway
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_wan_gateway
```

## If something goes wrong

> [!PROBLEM] The gateway does not form.
> Clear the whole 4 by 2 by 2 space, then place it again. The blocked spaces show particles.

> [!PROBLEM] A WAN Interface Card does not go into a Mainframe or a Personal Computer.
> Only a WAN Gateway Computer takes one.

> [!PROBLEM] A fifth WAN Interface Card does not go in.
> The gateway has four ports, so it takes four cards. Put another kind of card in the rest.

> [!PROBLEM] A line stays down.
> Check that the gateway runs, that the cable is in the port of that card, and that the card is as new as the line. Both gateways must run BorderLink, with the port on.

> [!PROBLEM] The line is up, but neither network sees the other's items.
> The two federate only with a Mainframe on each side. Then check, in the far gateway's BorderLink, what its port lets this network do.

> [!PROBLEM] A Mainframe across an extension does not make a network conflict.
> That is how it should be: it makes a federation. A network conflict comes only from two Mainframes in the same place.

> [!PROBLEM] An order short of items does not draw on the other network.
> The far gateway decides. Turn on `fill` for the port, in that gateway's BorderLink, to let it fill orders from its stock, and `craftfor` to let it craft for them.

> [!PROBLEM] Your overflow is not kept on the other network.
> Turn on `store` for the port, in that gateway's BorderLink. The far network also needs room for it.

The BorderLink Administrator's Guide goes through all of it in depth ([](jsc:fed_overview)).

> [!SEE] jsc:mainframes, jsc:expansion_cards, jsc:network_interactor, jsc:operations_catalogue
