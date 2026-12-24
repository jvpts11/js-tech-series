---
section: racks
order: 58
icon: jsc:cxl_switch
shows: [jsc:cxl_switch, jsc:cxl_memory_pool, jsc:accelerator_pool]
---
# CXL: memory and cards shared in a rack

In the Exa's racks the servers can share memory and graphics cards over CXL. Instead of filling every server for its worst day, you put the spare parts in a pool, and the server that runs short borrows from it. Three units do it, each mounted in a rack like any other ([](jsc:rack_equipment)).

> [!DEFINE] CXL
> A link between servers and pools of memory and cards, so a server can use more than it has inside it.

Table: The CXL units

| Unit | Size | What it holds |
| --- | --- | --- |
| CXL Switch | 1U | Nothing: it joins the rack's servers to its pools. Without it, nothing is lent. |
| CXL Memory Pool | 2U | Ten trays, one DDR5 or DDR6 module each. |
| Accelerator Pool | 2U | Eight sleds, one graphics or compute card each. |

## Setting it up

1. Mount a CXL Switch in the rack, and a Memory Pool, an Accelerator Pool or both. The rack has to be of the Exa: a Server Rack, a Supercomputer Rack or an AI Rack.
2. Open the rack screen, and put memory modules in the Memory Pool's trays and cards in the Accelerator Pool's sleds. They are its front slots, as a server's drive bays are.
3. Pick a server there. Its card now has three lines more: MEMORY, its own and the pooled; POOLED GPUS, the cards lent to it; and RESERVE, what you pinned for it.

## How lending works

With a switch mounted, memory lends itself. A server whose memory is more than nine tenths full borrows modules from the rack's pools, and gives them back when it no longer needs them. Cards go by themselves only to a server that has an AI model loaded, which uses the idle ones to answer faster ([](jsc:neural_manager)). Any other server gets cards by a reserve. Lending stays within one rack.

Pooled memory counts in full as the server's capacity, but the work that lands in it runs at half speed, because CXL takes about twice as long to reach as the server's own memory. Pooled cards pass through the switch, which is slower than a slot of the board's own.

You can pin a reserve for a server, which it keeps whether it needs it or not, and which is lent before anything else. Click the RESERVE line of its card for 64 GB more, shift-click for less; right-click for one more GPU, shift-right-click for one less.

## How to make it

The Exa's bench assembles the three units ([](jsc:electronics_workbench)).

```recipes
type: jsc:exa_electronics
making: jsc:cxl_switch
```

```recipes
type: jsc:exa_electronics
making: jsc:cxl_memory_pool
```

```recipes
type: jsc:exa_electronics
making: jsc:accelerator_pool
```

## If something goes wrong

> [!PROBLEM] A pool went down and programs closed.
> Taking a pool out of the rack, or a module out of its tray, takes that memory away at once. The programs that no longer fit are closed, and the network's event log says how much memory was lost.

> [!PROBLEM] Nothing is lent.
> The rack needs a CXL Switch, and the pool needs modules or cards in it. Then a server borrows memory only once its own is nearly full: pin a reserve to give it some at once.

> [!PROBLEM] A server gets no pooled cards.
> Only one with an AI model loaded asks for them. For any other, right-click the RESERVE line of its card.

> [!SEE] jsc:server_racks, jsc:rack_equipment, jsc:ai_racks
