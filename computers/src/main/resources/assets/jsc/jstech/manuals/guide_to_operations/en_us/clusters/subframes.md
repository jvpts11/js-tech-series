---
section: clusters
order: 60
icon: jsc:subframe
shows: [jsc:subframe]
covers_family: jsc:subframes
---
# Subframes

A Subframe is a computer that helps the Mainframe of its network carry the work. When your Mainframe is alone, it does all the work itself, with its own capacity and queues. You add a Subframe when the queue keeps growing though every server answers ([](jsc:states_and_queues)).

A Subframe lends a share of its capacity. By default that share is 60%, set by the Subframe share in the mod's config. It lends its queues too, which are its graphics cards, so a Subframe without graphics cards lends capacity only.

A Subframe works only for a Mainframe that runs the same engine as it does ([](jsc:engines)). A Subframe without a Mainframe lends nothing.

> [!DEFINE] Orchestrator
> The Mainframe that runs its network: its index, its Operations and its engine.

There is one Subframe for each era, from the Vintage to the Exa.

## Adding a Subframe

A Subframe is one block wide, two tall and two deep. Place its block at the bottom of the front; if the space is clear, the cabinet stands up by itself.

1. Use the cabinet to open its assembly screen ([](jsc:assembly_screen)), and put its parts in: a server's motherboard of its own era, one processor at least with its cooler, memory, a disk and a power supply. {{table}} shows how much it holds.
2. Bring energy to it with any cable that carries energy ([](jsc:power_supplies)).
3. Dock an I/O Module and a Console Module on one of its sides, as on a Mainframe ([](jsc:mainframe_modules)), switch it on in its assembly screen, and install a system on one of its disks ([](jsc:installing)). It comes with Midsoft IQL Server; if your orchestrator runs another engine, install that one ([](jsc:engine_services)).
4. Join it to your network with backbone cable, as your Mainframe ([](jsc:data_cables)). There is nothing to set: it lends from the moment it is joined, and never causes a network conflict.
5. Keep it switched on, running the same engine as your orchestrator. A Subframe that is off, or whose engine is stopped, lends nothing.

You know it works by the Services tab of your orchestrator's Network Manager: it lists the Subframes with what each lends, as "lends 120 it/t and 2 queues". It marks one that runs another engine as a reserve, and says who takes the network over if the orchestrator falls.

Table: What a Subframe holds

```table
{"caption": "What a Subframe holds", "rows": [[{"words": "Motherboard"}, {"words": "1 EEB or EATX, a server's"}], [{"words": "Processors, each with its cooler"}, {"words": "up to 2"}], [{"words": "Memory"}, {"words": "up to 8"}], [{"words": "Expansion cards, graphics cards among them"}, {"words": "up to 6"}], [{"words": "Disks"}, {"words": "up to 4"}], [{"words": "Power supplies"}, {"words": "1, and a second one that stands by"}]]}
```

## Its door

Its parts are behind its door. Use the front with an empty hand to open the door, and use what is behind it to open the assembly screen. To shut the door, use the name plate over it, or sneak and use any side of the cabinet.

Used on any other side, the cabinet opens its assembly screen at once. The door then stands open for as long as somebody is there, and shuts after.

The switch FRONT GRILLE of the assembly screen opens and shuts the door too, and keeps it as you left it.

Three lamps on the door say how the machine is: green while it runs, amber when its parts do not make a computer, and blue while it is on a network.

## What it adds

Its assembly screen says ADDS TO and the name of the Mainframe it works for. Rest the pointer on it to read how many items per tick it lends. QUEUES and RAM BUFFER say what it adds to those of the Mainframe, as "+2" and "+8,192 it". The strip under the case counts the Operations of the network.

ADDS TO reads IN CHARGE while the Subframe runs the network itself.

## The second power supply

A Subframe has room for a second power supply, over the first one on its assembly screen. You can do without it. With it in, the machine survives the loss of the first: when the first fails, or you take it out while the machine runs, the second goes into its place at once and nothing stops. A supply that failed waits in the second place, its seat edged in red, for you to take it out ([](jsc:power_supplies)).

## Modules at its sides

The modules of a Mainframe dock at the sides of a Subframe too, up to four on each side, for more disks, cards or memory. Use those of its own era ([](jsc:mainframe_modules)).

## When the orchestrator falls

When the orchestrator falls and nobody runs the network for 60 ticks, which is 3 seconds, the network is taken over. A Mainframe in failover goes first if there is one ([](jsc:failover)); otherwise a Subframe that runs the same engine, then one that runs another. Between two alike, the one that stands farthest west takes over.

The network's engine becomes the engine of the one that took over, and the Operations the fallen orchestrator was carrying are lost. The network's event log says who stopped, who took over, which engine runs now and how many Operations were lost.

When your Mainframe is back, the Subframe gives it the network, with the same name and the same items, and lends again. You have nothing to do.

## A Mainframe as a Subframe

A Mainframe can lend too, with its four processors. Tick Subframe on the Services tab of its Network Manager, or type iqlengine role subframe at its prompt. Do it before you join it to your network, or the two Mainframes are a conflict.

It then lends as a Subframe does. The one difference is what happens after a fall: a Mainframe that took the network over keeps it, and the one that comes back goes on as its Subframe. Tick Orchestrator, or type iqlengine role orchestrator, to make it run a network again. Typed with no word after it, iqlengine role tells you which role an engine plays now.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_subframe
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_subframe
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_subframe
```

```recipes
type: jsc:standard_electronics
making: jsc:subframe
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_subframe
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_subframe
```

## If something goes wrong

> [!PROBLEM] The screen says "No Subframes on this network."
> The network has no Subframe, so the Mainframe does all the work by itself.

> [!PROBLEM] The screen says a Subframe will take no work until it runs the same engine too.
> Make it run the same engine as its Mainframe ([](jsc:engines)).

> [!PROBLEM] The motherboard does not go in.
> A Subframe takes the server motherboards of its own era, EEB or EATX. The MTX ones are the Mainframe's.

> [!PROBLEM] The prompt says "a Subframe changes its part by itself: it lends, and runs the network only while its Mainframe is gone".
> You typed iqlengine role on a Subframe. Its role is not yours to set; only a Mainframe's is.

> [!PROBLEM] The Services tab says a Subframe "takes no work".
> Its own engine is stopped, or no orchestrator runs the network for it to lend to. Start its engine ([](jsc:engines)), and check that your orchestrator is switched on.

> [!SEE] jsc:states_and_queues, jsc:engines, jsc:failover, jsc:mainframes, jsc:mainframe_modules
