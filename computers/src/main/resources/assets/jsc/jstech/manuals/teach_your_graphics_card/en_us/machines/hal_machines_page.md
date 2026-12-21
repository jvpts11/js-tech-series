---
section: hal_machines_parts
order: 600
---
# Where models run

Any computer with an AI framework trains and generates, but the work belongs to the AI Rack, a cabinet of the Standard, the Advanced or the Exa that takes AI Servers and their units only. An AI Server is two bays tall: its baseboard pools the graphics and compute cards it holds, eight in all, and takes the neural processor cards made for it, Doodle's TPX, Amazone's Trainium and Midsoft's Maia.

The rack's units do the rest. The GPU Interconnect Switch joins every AI Server's cards into one, their video memory added up, for models too big for one server. The Power Shelf feeds the rack on a busbar. The High Compute Switch joins racks for training with several at once. The Rack CDU takes water straight onto the chips, so the rack's water carries twice the heat; an AI Rack runs hot, and without its CDU its servers slow.

The Cerebrum Systems CS-3, three bays tall, is a whole wafer of cores with 44 GB of memory on it. It lends its wafer to the rack's running AI Servers, the fastest tokens of all while a model fits on the wafer; a bigger one has its weights streamed in and waits on them. It is water-cooled and runs only with a CDU in its rack.

Your machine needs a framework to train: Lantern, Theia, Espresso, TensorStream or PyLantern, with OpenCompute for its cards. TensorServe and vServe only load models and serve them.
