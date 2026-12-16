---
section: racks
order: 58
icon: jsc:cxl_switch
shows: [jsc:cxl_switch, jsc:cxl_memory_pool, jsc:accelerator_pool]
---
# CXL: memory and cards shared in a rack

In the Exa's racks the servers can share memory and graphics cards over CXL. Three units do it, each mounted in a rack like any other ([](jsc:rack_equipment)).

> [!DEFINE] CXL
> A link between servers and pools of memory and cards, so a server can use more than it has inside it.

Table: The CXL units

| Unit | Size | What it holds |
| --- | --- | --- |
| CXL Switch | 1U | Nothing: it joins the rack's servers to its pools. Without it, nothing is lent. |
| CXL Memory Pool | 2U | Ten trays, one DDR5 or DDR6 module each. |
| Accelerator Pool | 2U | Eight sleds, one graphics or compute card each. |

With a switch mounted, lending is automatic. A server that runs short of memory borrows from the rack's pools by itself, and gives it back when it is done. Lending stays within one rack.

Pooled memory counts in full as the server's capacity, but the work that lands in it runs at half speed, because CXL takes about twice as long to reach as the server's own memory. Pooled cards pass through the switch.

You can also pin a reserve for a server, which it keeps whatever it needs. On the rack screen ([](jsc:server_racks)), pick the server: its card shows its MEMORY (its own + pooled), its POOLED GPUS and its RESERVE. Click the RESERVE line for 64 GB more, shift-click for less; right-click for one more GPU, shift-right-click for one less.

## If something goes wrong

> [!PROBLEM] A pool went down and programs closed.
> A pool that goes down, its power lost or the unit taken out, takes its memory away at once. The programs that no longer fit are closed, and the network's event log says how much memory was lost.

> [!PROBLEM] Nothing is lent.
> The rack needs a CXL Switch. Mount one, and the pools start lending.

> [!SEE] jsc:server_racks, jsc:rack_equipment
