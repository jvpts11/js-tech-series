---
section: artificial_intelligence
order: 20
icon: jsc:cerebrum_cs3
---
# The Cerebrum CS-3

The Cerebrum Systems CS-3 is a unit of the Advanced's AI Rack, three bays tall: a whole wafer of cores, never cut into dies, with 44 GB of memory on the wafer. It is the fastest thing there is for a model that fits on it. The Advanced's bench makes it ([](jsc:electronics_workbench)) from the Cerebrum WSE-3, a whole wafer the Packaging Line seals as one engine ([](jsc:chip_factory_machines)).

It does no work alone: it needs an AI Server running in the same rack, a Rack CDU, and the rack's water ([](jsc:ai_racks)). Mount it, and there is nothing to set.

The CS-3 lends its wafer to the AI Servers of its rack, split evenly between those running: while a model fits in the wafer's memory, those servers train and generate faster than with any card; a bigger model has its weights streamed in from memory beyond the wafer, and runs at the share the wafer holds of it, never under a tenth. Two CS-3s in a rack lend two wafers.

It is water-cooled through the rack's CDU: with no Rack CDU in its rack it sits idle, and the Neural Manager tells you so. While a server drives it, it draws 7,500 W from the line and sheds them into the rack.

## If something goes wrong

> [!PROBLEM] The Neural Manager says the CS-3 sits idle.
> Its rack has no Rack CDU. Mount one, and give the rack water at its top.

> [!PROBLEM] A big model runs slowly on the servers of a rack with a CS-3.
> The model is bigger than the wafer's 44 GB. Mount a second CS-3, or load a smaller model.

> [!SEE] jsc:ai_racks, jsc:neural_manager
