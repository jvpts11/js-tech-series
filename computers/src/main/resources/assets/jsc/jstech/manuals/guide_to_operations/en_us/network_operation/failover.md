---
section: network_operation
order: 103
icon: jsc:mainframe
---
# Failover

When the Mainframe of a network goes dark, the network stops: nothing goes in or out, and nothing is crafted. Failover is the answer to that: a second Mainframe that waits, powered and ready, and takes the network over when its owner is gone. While the owner is there, it does not run the network.

```scene
{"balloons": [{"detail": "Its screen reads ONLINE.", "number": 1, "part": {"x": 1, "y": 0, "z": 1}, "text": "The Mainframe that runs the network"}, {"detail": "Wire both Mainframes to the same segment.", "number": 2, "part": {"x": 4, "y": 0, "z": 1}, "text": "The cable of the segment"}, {"detail": "Turn on its FAILOVER switch. Its screen reads STANDBY.", "number": 3, "part": {"x": 8, "y": 0, "z": 1}, "text": "The standby Mainframe"}], "blocks": [{"data": "{VisualFlags:7}", "state": "jsc:mainframe[facing=south,optical=true]", "x": 1, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 5, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 6, "y": 0, "z": 1}, {"data": "{VisualFlags:7}", "state": "jsc:mainframe[facing=south,optical=true]", "x": 8, "y": 0, "z": 1}], "caption": "Two Mainframes on one network: one runs it and the other stands by to take over. Drag it to see them from behind.", "height": 110}
```

## Making a failover member

The standby is a whole Mainframe: build it, give it energy and a system, as you did the first ([](jsc:mainframes)). It runs the network with what is on it, so install on it the engine and the Automation Engine you want, and keep there a copy of the jobs, views and procedures the network cannot do without ([](jsc:mainframe_services)). Then:

1. Click its cabinet anywhere but its power button to open its assembly screen, and turn on the FAILOVER switch. Do it before you wire it: two Mainframes with the switch off are a conflict, and a conflict costs you ([](jsc:network_identity)).
2. Wire it to the same segment as the owner.
3. Switch it on, and check that its screen reads STANDBY.

Turning failover on ends the network this Mainframe owned, as breaking it would. A machine that is about to back somebody else's network cannot keep one of its own, or the two would be in conflict the moment they were wired together.

{{table}} shows the roles of the Mainframes.

Table: The roles of the Mainframes

| Role | What it does |
| --- | --- |
| Owner, with failover off | Runs the network on its segment. |
| `STANDBY` | Powered and synced, but not running the network. |
| Active, after a takeover | Took over the network, and runs it now. |

## How a takeover goes

A standby takes over only when no owner is running on its segment. It then waits 60 ticks, which is 3 seconds of game time, before it decides that its owner is really gone. The wait gives the owner time to come back first.

The network goes on with its name, its storage and its addresses. The Operations the owner was carrying when it fell are discarded: ask for them again.

When several standbys wait, only one takes over: the one furthest to the west, with the lowest X in its position. The others stay on standby. A network with no standby can still be taken over by a Subframe, if it has one ([](jsc:subframes)).

When the owner is back, it runs the network again, and the standby goes back to waiting. That is no conflict: a standby never holds one, and only a second owner puts a network into conflict. The wait is kept when the world reloads, so a takeover in progress does not start its wait again.

To see it work, switch the owner off with its power button. After 3 seconds the standby's screen reads ONLINE, and your computers find the network again.

A Pakard Hyperdome has no FAILOVER switch: its cabinet holds the Mainframe and a standby in two partitions, and when its system goes down, the second one brings it back after 5 seconds. The second partition has to have a processor and memory of its own.

## If something goes wrong

> [!PROBLEM] The standby never takes over.
> Another standby further to the west comes first, or the standby is not on the owner's segment. A standby has nothing to back if it is not on that segment. Check too that it is switched on, with energy of its own.

> [!PROBLEM] The standby took over, and the jobs no longer run.
> The jobs belong to the Mainframe they were saved on. Install the Automation Engine on the standby too, and save there the jobs it has to run ([](jsc:automation_engine)).

> [!PROBLEM] The screen reads CONFLICT.
> Two running owners share a segment. A standby does not cause a conflict. Separate the owners ([](jsc:network_identity)).

> [!SEE] jsc:mainframes, jsc:subframes, jsc:network_identity
