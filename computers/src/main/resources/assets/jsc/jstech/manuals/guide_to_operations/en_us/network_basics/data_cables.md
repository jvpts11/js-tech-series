---
section: network_basics
order: 97
icon: jsc:ethernet_cable
shows: [jsc:ethernet_cable, jsc:gigabit_cable, jsc:fibre_cable]
covers_family: jsc:data_cables
---
# Data cables

The data cables are the network itself: whatever they join to a Mainframe is on its network. They come in lines by the job they do, and each line has one cable for every era it exists in:

```table
{"caption": "The lines", "rows": [[{"words": "Access"}, {"words": "Small computers to a router"}], [{"words": "Backbone"}, {"words": "Routers, the Mainframe and the racks"}], [{"words": "Long distance"}, {"words": "Two networks, gateway to gateway"}], [{"words": "High compute"}, {"words": "A supercomputer's nodes to its HBW Interface"}], [{"words": "Crafting"}, {"words": "A Crafting Computer to the parts that feed its machines"}]]}
```

Each line has a cable of its own in every era:

Table: The cable of each line, by era

| Era | Access | Backbone | Long distance | High compute |
| --- | --- | --- | --- | --- |
| Vintage | Thin Coaxial Cable | Thick Coaxial Cable | Telephone Line | none |
| Legacy | Ethernet Cable | HBW Cable | Leased Line | none |
| Transition | Cat 5e Cable | 10GBASE-CX4 Cable | T3 Line | InfiniBand Cable |
| Standard | Gigabit Ethernet Cable | Fibre Optic Cable | VLDC Cable | High Compute Cable |
| Advanced | Cat 6a Cable | OM5 Fibre Cable | Dark Fibre Cable | OSFP Cable |
| Exa | Cat 8 Cable | CPO Fibre Cable | Hollow-Core Fibre Cable | Photonic Link Cable |

The crafting line has one cable for all eras, the Crafting Cable. It is the only line that is not split by era.

For a first network you need two of them: the access line and the backbone of one era ([](jsc:first_network)). The others wait until you have two networks to join ([](jsc:wan_gateways)), a supercomputer ([](jsc:supercomputers)) or a Crafting Computer ([](jsc:crafting_interfaces)).

{{table}} shows how far each line reaches:

```table
source: jsc:line_reach
caption: How far a run of each line reaches, in cables
heads: Line | Vintage | Legacy | Transition | Standard | Advanced | Exa
```

The Exa's Cat 8 reaches less than the Advanced's Cat 6a, as the real Cat 8 reaches 30 metres against Cat 6a's 100 metres: it is the only line where a newer cable reaches less.

Each line is this fast:

```table
source: jsc:line_speed
caption: How many items a tick each line moves
heads: Line | Vintage | Legacy | Transition | Standard | Advanced | Exa
```

Every cable has a speed and a range, and both count. A run longer than its range carries nothing, so whatever lies only beyond it is off the network. A cable's tooltip says how far one run of it reaches, and what starts a new run.

When you lay a run, count it against the range of its cable, and count the repeaters and routers you put in it. Those are the places where the range starts again.

Two rules govern two of the lines. From the Standard on, the backbone's fibre runs only straight, so it turns at an optical router ([](jsc:routers)). And the long distance line runs between exactly two ends and holds its block alone.

Fibre also goes into a Mainframe, a Cluster Management Computer or a WAN Gateway only while that machine holds an Optical Network Card ([](jsc:expansion_cards)), and into a Server Rack only through a Fibre Optic Interface mounted in it ([](jsc:rack_equipment)). An Exa board carries its optical port itself: a machine on an Exa board takes the fibre with no card.

## Laying a cable

You lay a cable as you place a block: use it against a face, and it fills the block beside that face. Used on a cable block that has room for it, it adds its wire to that block instead; sneak while you use it to start a new block anyway. Breaking a cable block takes out only the wire you look at and gives it back to you, and the block goes with its last wire ([](jscore:cable_block)). The Basic Wrench sets how a wire meets the block beside it ([](jscore:basic_wrench)).

For a long run, keep the use button held after the first cable and look along to where it should end. The run shows as an outline, white where it can go and red where something is in the way; let go, and the cables in your hand are laid along it. The line over your hotbar says how many were laid, and where and why it stopped if it did.

A data cable joins a machine only on the faces that take its line:

Table: Where each machine takes its data cable

| Machine | Faces | Lines |
| --- | --- | --- |
| Router | All six | Access and backbone |
| Optical Router | All six | The backbone's fibre |
| Repeater | All six | Every line but the long distance |
| Wireless Access Point | The one it is fixed by, or its back on a desk | Access |
| Mainframe | Any face of its blocks | Backbone |
| Server Rack | Its back | Backbone |
| Personal Computer | Its back | Access |
| Crafting Computer | Its back | Access and crafting |
| Cluster Management Computer | Its back | Access and backbone |
| WAN Gateway Computer | Any face of its blocks | Backbone and long distance |

Two of them mind which face a line comes to: a Crafting Computer takes its crafting line on any face, and a WAN Gateway Computer takes the long distance line only at the four ports behind it.

So a small computer never plugs into the Mainframe itself: it joins a router, and the router joins the backbone. A machine takes the cables of its own era and of the older ones, never a newer one.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era's access cable, oldest first; the cables of its other lines are made at the same bench. An IT Technician sells network cables too, eight at a time ([](jsc:computer_villagers)).

```recipes
type: jsc:vintage_electronics
making: jsc:thin_coax_cable
```

```recipes
type: jsc:legacy_electronics
making: jsc:ethernet_cable
```

```recipes
type: jsc:transition_electronics
making: jsc:cat5e_cable
```

```recipes
type: jsc:standard_electronics
making: jsc:gigabit_cable
```

```recipes
type: jsc:advanced_electronics
making: jsc:cat6a_cable
```

```recipes
type: jsc:exa_electronics
making: jsc:cat8_cable
```

## If something goes wrong

> [!PROBLEM] Fibre will not turn a corner.
> From the Standard on, fibre runs only straight. Turn it at an optical router.

> [!PROBLEM] A run carries nothing beyond its range.
> The run is longer than its range. Add a repeater or a router inside it, so that the cable after it starts counting again ([](jsc:routers)).

> [!PROBLEM] A cable lies against a machine but does not join it.
> That face does not take its line. A computer takes the access line only at its back, a Server Rack takes the backbone only at its back, and the Mainframe takes the backbone alone. The line over your hotbar names the right side when the machine has one. Bring the cable to a face that takes it, or join the machine through a router.

> [!PROBLEM] Two cables of the same line touch, and the network does not go on.
> They are of different eras, or dyed in different colours. Two eras meet only at a router or a repeater of the newer one ([](jsc:routers)), and two colours stop at each other wherever they touch ([](jsc:data_cable_colours)).

> [!PROBLEM] You cannot tell where the network stops.
> On the Mainframe, the Devices tab of the Network Manager says why a machine has no link: its run is too long, or its fibre bends, and where ([](jsc:network_manager)).

> [!PROBLEM] Your cable goes into the cable block you clicked, not into the block beside it.
> Used on a cable block with room for it, a cable adds its wire there. Sneak while you lay it to start a new block.
