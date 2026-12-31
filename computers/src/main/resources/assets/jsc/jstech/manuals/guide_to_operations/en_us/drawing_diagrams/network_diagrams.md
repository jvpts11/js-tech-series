---
section: drawing_diagrams
order: 703
---
# Diagrams of networks

Visual Paradox ([](jsc:visual_paradox)) draws your network as it stands, with its machines, its racks and its cables. Then you can ask what would happen if a cable broke, and draw what you want to build next.

> [!DEFINE] What if
> A question asked on the drawing alone. Nothing in the world changes.

```drawing jsc:desktop 97 With the rack's cable cut, three servers fall. The green line is the cable that would keep them on.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"network,cut"}]}
```

## Reading your network

1. On the first page, press Network.
2. Press Read network. The computer has to be on it.
3. Drag the boxes to where you like them.

Machines in the same rack are in one box. The others are gathered by what they do: crafting, desks, those on the air, and those that lead outside. Each line says its cable and how much of it is in use. Press Read network again at any time: what changed comes in, and your own arrangement stays.

## What if a cable breaks

1. Press What if. One cable is cut, the one that would hurt most.
2. Read the panel: who falls off the network, which services stop, how many items are out of reach.
3. Read What would help: the shortest cable that would keep them on.
4. Press Add it to draw that cable, or Try another for the next one. You can also press a line to cut it.

A second way round costs a few blocks of cable, and the network stays up when one of them breaks. [](jsc:data_cables) explains the kinds of cable and how far each reaches.

## Drawing what is not there

Computer, Rack and Cable draw new things, in green until they are built. For a cable, choose its kind, then press the two machines. With nothing picked, the panel lists what all of it takes, and Build it asks the network to craft it.

## The server room

To draw the racks from their front, press What is there on the first page, then The server room. Each rack shows its rows, and under them the heat it makes against the heat it takes away.

```drawing jsc:desktop 97 Two racks that stand and one that is only drawn, which would get too hot.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"hall"}]}
```

1. Press Rack to draw a new one.
2. With it picked, press Computer and choose what goes in it, or press Mount something for anything else.
3. Read what is under it. A rack that makes more heat than it takes away runs slower, and the number says how much.
4. Press Add a Cooling Unit until it is green ([](jsc:rack_cooling_and_heat)).
5. Press Build it to have the parts crafted, or For the projector to save where the racks go.

In the server room, What if stops everything that cools, so you see which racks could not stand a broken Cooling Unit.

What a server draws depends on its parts. For one that is only drawn, the program goes by the servers of the same kind you have, or by a guess. Pick its row to type the number yourself.

## If something goes wrong

> [!PROBLEM] There is no cable to cut.
> The drawing has no Mainframe, or no machine joined to it. Read the network first.

> [!PROBLEM] It says nobody knows where these machines stand.
> They were drawn, or they are switched off somewhere far away. Go there, and read the network again.

> [!PROBLEM] The network has no racks.
> The room is drawn from the racks of the computer's own network. Yours are on another one, or have no server mounted ([](jsc:server_racks)).

> [!SEE] jsc:visual_paradox, jsc:data_cables, jsc:server_racks, jsc:rack_cooling_and_heat
