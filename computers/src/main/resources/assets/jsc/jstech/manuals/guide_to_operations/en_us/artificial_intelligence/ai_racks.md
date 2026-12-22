---
section: artificial_intelligence
order: 10
icon: jsc:ai_rack
---
# The AI Rack and its servers

The AI Rack is a cabinet of the Standard, the Advanced or the Exa that seats AI Servers and the units made for them, its Vent Panel, a PDU and, in the Exa, the CXL units. It takes water at its top, as the Supercomputer Rack does, and sheds 5,000 W by itself.

An AI Server is two bays tall. Its baseboard holds eight cards, a server's six expansion slots and two seats more, and pools them: no slot cuts a card's power. It takes graphics and compute cards and the neural processor cards made for AI Servers, Doodle's TPX, Amazone's Trainium and Midsoft's Maia; the rack's screen lights a sled for each card seated.

> [!DEFINE] GPU Interconnect Switch
> Joins the GPUs of every AI Server in the rack into one, their video memory added up, for models too big for one server.

> [!DEFINE] Power Shelf
> Feeds the AI Rack on a busbar from redundant supplies: its AI Servers run on it rather than on their own supplies, however many cards they carry, and their own supplies do not wear. The shelf wears instead, as a redundant supply does: its four units carry what its servers draw, and its tooltip shows each one.

> [!DEFINE] High Compute Switch
> Joins the AI Rack to the High compute line, to train with several racks as one.

> [!DEFINE] Rack CDU
> Takes water straight onto the chips: the rack's water carries twice the heat.

An AI Server works its cards flat out while it trains or generates, so the rack heats; without its CDU your AI Rack's servers slow when it runs hot.

## If something goes wrong

> [!PROBLEM] An AI Server full of cards will not start.
> Its own supply is too small for its cards. Seat a Power Shelf in its rack, and the shelf feeds it.

> [!PROBLEM] Every AI Server in the rack went down at once, and the event log says the Power Shelf failed.
> All four of its units wore out. Replace the shelf, then switch the servers on again. A shelf that has lost one unit still runs: replace it before the last one goes.

> [!PROBLEM] A card will not go on the baseboard.
> The baseboard takes graphics, compute and neural processor cards. A Tallas HX1 serves its model in a computer, not on a baseboard.

> [!PROBLEM] The Neural Manager says an AI Server runs hot and slows.
> Put a Rack CDU in its rack, and give the rack water at its top.
