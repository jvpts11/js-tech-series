---
section: artificial_intelligence
order: 10
icon: jsc:ai_rack
---
# The AI Rack and its servers

Artificial intelligence, here, makes items: a model learns an item from samples of it, and then makes that item out of energy, into your network's storage. Any computer can do it a little ([](jsc:ai_frameworks)). An AI Rack full of cards does it in bulk. If you have never made a model, start with the Neural Manager ([](jsc:neural_manager)).

The AI Rack is a cabinet of the Standard, the Advanced or the Exa that seats AI Servers and the units made for them, its Vent Panel, a PDU and, in the Exa, the CXL units. It takes water at its top, as the Supercomputer Rack does, and sheds 5,000 W by itself.

An AI Server is two bays tall. Its baseboard holds eight cards, a server's six expansion slots and two seats more, and pools them: no slot cuts a card's power. It takes graphics and compute cards and the neural processor cards made for AI Servers, Doodle's TPX, Amazone's Trainium and Midsoft's Maia; the rack's screen lights a sled for each card seated. At its front it has four drive bays, eight on the Advanced's, and a media slot, which takes a stick, a disc or a disk with a dataset or a model on it.

> [!DEFINE] GPU Interconnect Switch
> Joins the GPUs of every AI Server in the rack into one, their video memory added up, for models too big for one server.

> [!DEFINE] Power Shelf
> Feeds the AI Rack on a busbar from redundant supplies: its AI Servers run on it rather than on their own supplies, however many cards they carry, and their own supplies do not wear. The shelf wears instead, as a redundant supply does: its four units carry what its servers draw, and its tooltip shows each one.

> [!DEFINE] High Compute Switch
> Joins the AI Rack to the High compute line, to train with several racks as one.

> [!DEFINE] Rack CDU
> Takes water straight onto the chips: the rack's water carries twice the heat.

The bench of each of those eras makes the rack, the AI Server and the units ([](jsc:electronics_workbench)).

## Setting one up

1. Place the rack, and bring it energy and the network's cable as to any rack ([](jsc:server_racks)).
2. Build an AI Server as any server, with a board, processors, memory and a power supply, and seat its graphics, compute or neural processor cards on the baseboard. Then mount it in the rack, and give it a disk.
3. Mount a Power Shelf, so the cards have the power they ask for, and a Rack CDU.
4. Bring cold water to the port in the rack's roof ([](jsc:liquid_cooling)).
5. On the AI Server, install a system ([](jsc:installing)) and an AI framework of its era ([](jsc:ai_frameworks)).

It worked when the Servers page of the Neural Manager lists the machine with its cards.

An AI Server works its cards flat out while it trains or generates, so the rack heats. The water carries that heat away, and without it your AI Servers slow down as the rack gets hot.

## If something goes wrong

> [!PROBLEM] An AI Server full of cards will not start.
> Its own supply is too small for its cards. Seat a Power Shelf in its rack, and the shelf feeds it.

> [!PROBLEM] Every AI Server in the rack went down at once, and the event log says the Power Shelf failed.
> All four of its units wore out. Replace the shelf, then switch the servers on again. A shelf that has lost one unit still runs: replace it before the last one goes.

> [!PROBLEM] A card will not go on the baseboard.
> The baseboard takes graphics, compute and neural processor cards. A Tallas HX1 serves its model in a computer, not on a baseboard.

> [!PROBLEM] The Neural Manager says an AI Server runs hot and slows.
> Put a Rack CDU in its rack, and give the rack water at its top.

> [!SEE] jsc:neural_manager, jsc:ai_frameworks, jsc:cerebrum_cs3, jsc:liquid_cooling
