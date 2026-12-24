---
section: hal_machines_parts
order: 600
---
# Where models run

Artificial intelligence, here, makes items. You show a model a few thousand diamonds, it learns what a diamond is, and from then on it makes them out of energy, straight into your network's storage. Any computer with an AI framework trains and generates, on a network, and {{table}} says how far each era gets you.

> [!DEFINE] Model
> A file of numbers that learned to make an item, or to foretell a stock, from examples. Trained, it is loaded into a machine's memory to work.

> [!DEFINE] Token
> The bite a model works in. Every item costs so many of them: the dearer the item, the more tokens.

Table: What a model of each era can make

| Era | Built as | Makes, besides what the eras before make |
| --- | --- | --- |
| Vintage | MLP, CNN | stone, cobblestone, dirt, sand, logs |
| Transition | DBN | iron, copper, coal, redstone |
| Standard | VAE, GAN | gold, lapis lazuli, quartz |
| Advanced | Transformer, MoE, SSM, Diffusion | diamonds and emeralds; the Transformer and the Diffusion, netherite, ancient debris and shulker shells too |

A server's settings hold the list of what can be made, and it may be another on yours. The Nether Star and the elytra are not on it: some things you still have to go and get.

## The software

Your machine needs a framework to train: NeuroSim in the Vintage, Lantern in the Legacy, Theia in the Transition, Espresso or TensorStream in the Standard, PyLantern in the Advanced. The first three work on the processor, until OpenCompute drives the graphics cards for them. TensorServe and vServe only load models and serve them. Each is a program like any other: a disc found or bought, or a package from the Mirror ([](jsc:programs), [](jsc:ai_frameworks)).

## The rack

The work belongs to the AI Rack, a cabinet of the Standard, the Advanced or the Exa that takes AI Servers and their units only. An AI Server is two bays tall: its baseboard pools the graphics and compute cards it holds, eight in all, and takes the neural processor cards made for it, Doodle's TPX, Amazone's Trainium and Midsoft's Maia, which generate and never train.

The rack's units do the rest. The GPU Interconnect Switch joins every AI Server's cards into one, their video memory added up, for models too big for one server. The Power Shelf feeds the rack on a busbar. The High Compute Switch joins racks for training with several at once. The Rack CDU takes water straight onto the chips, so the rack's water carries twice the heat; an AI Rack runs hot, and without its CDU its servers slow ([](jsc:ai_racks)).

The Cerebrum Systems CS-3, three bays tall, is a whole wafer of cores with 44 GB of memory on it. It lends its wafer to the rack's running AI Servers, the fastest tokens of all while a model fits on the wafer; a bigger one has its weights streamed in and waits on them. It is water-cooled and runs only with a CDU in its rack ([](jsc:cerebrum_cs3)).

> [!SEE] jsc:ai_racks, jsc:ai_frameworks, jsc:hal_manager_page
