---
section: hardware
order: 29
icon: jsc:furnace_card
covers_family: jsc:expansion_cards
---
# Expansion cards

Besides graphics and sound, the expansion slots of a board take cards that give a computer a job it could not do before: craft, reach a fibre, run your racks, keep its chunks loaded. Each card goes in a slot of its own bus family ([the bus family](jsc:build_refusals)), and you make it at the Electronics Workbench of its era ([](jsc:electronics_workbench)).

Some cards go in one kind of computer only. {{table}} shows which.

Table: Where each card goes

| Card | Goes in | Read more |
| --- | --- | --- |
| Workshop card | A Personal Computer | [](jsc:workshop) |
| Modem | A Personal Computer | [](jsc:dial_up) |
| Wi-Fi card | A Personal, Crafting or Cluster Management Computer | [](jsc:wireless) |
| Crafting Card | A Crafting Computer, the only one that uses it | [](jsc:crafting_cards) |
| Cluster Interface Card | A Cluster Management Computer | [](jsc:cluster_management_computers) |
| WAN Interface Card | A WAN Gateway Computer | [](jsc:wan_gateways) |
| Optical Network Card | A Mainframe, a WAN Gateway Computer or a Cluster Management Computer | [](jsc:data_cables) |
| Storage card | A server | [](jsc:raid_arrays) |
| Integra Phi coprocessor | A supercomputer's node | [](jsc:supercomputers) |
| Neural processor card | An AI Server, or a computer with an x16 slot | [](jsc:ai_racks) |
| Network Anchor Card | Any computer but a server | This page |

## Slots and their widths

A PCI Express slot has a width, the length of its connector: x1, x4, x8 or x16. A card goes in a slot as wide as it is or wider, never in a narrower one: a graphics card is x16, a RAID card, a Cluster Interface Card or a WAN card x8, a read cache x4, a network card x4 from the Transition, most other cards x1. The assembly screen draws each slot at its width, with its width printed on the board beside it.

> [!DEFINE] PCI Express lane
> One of the paths a PCI Express slot carries data on. The more lanes a slot is wired with, the faster the card in it can run.

A slot is wired with as many lanes as its width or fewer: a long x16 slot wired with four lanes takes a graphics card, which then runs as a card in a slot two widths narrower. A card that cares for its speed loses half of what is left for each halving of its lanes, and as much for each generation its slot is older, but it never keeps less than an eighth. A card whose speed nothing reads (a sound card, a Workshop card) loses nothing.

On a board made for two graphics cards, the first two long slots share the first's sixteen lanes: one card alone in the first runs at x16, two cards run at x8 each. A mining board's x1 slots take a graphics card standing on a riser ([](jsc:mining)). Hover an empty PCI Express slot in the assembly screen and its tooltip says how wide it is, how many lanes it has and what it shares.

## Neural processor cards

Doodle's TPX, Amazone's Trainium and Midsoft's Maia are cards of a neural processor, made to multiply the matrices of AI work. Each goes in a long x16 slot or on an AI Server's baseboard, lights no monitor and draws its watts, up to 1,600 W. The first of them, the TPX 7, the Trainium 3 and the Maia 200, are the Advanced's; the rest are the Exa's. The Neural Manager shows how many trillions of operations a second a computer's neural processors do ([](jsc:neural_manager)).

The Tallas HX1, of the Exa, is another kind: one AI model cast into a card, which runs that model and no other ([](jsc:tallas_hx1)).

## Workshop cards

The Crafting Table Card, the Furnace Card, the Enchanting Card and the Anvil Card each give a Personal Computer one job in the Workshop program. Only a Personal Computer takes them, from the Legacy on, and each one draws 15 W.

A card alone does nothing: you need the Workshop program too, which comes with no system. Install it from its CD, or from the Mirror on a Linux desktop ([](jsc:workshop)). The furnace burns no fuel and the enchanting takes no lapis: the computer's energy pays for the work.

## Cluster Interface Cards

Four cards let a Cluster Management Computer reach the machines of your racks: the Serial Console Card, the Management NIC, the Fabric Host Adapter and the Fabric DPU. Each newer one reaches more. A Cluster Management Computer takes one of them ([Cluster Management Computers](jsc:cluster_management_computers)).

Table: The Cluster Interface Cards

| Card | Era and bus | Reaches | Installs on |
| --- | --- | --- | --- |
| Serial Console Card | Vintage, PCI | Rack servers in datacenters | 1 node at a time |
| Management NIC | Legacy, PCI-e 1.0 | Datacenters and supercomputer fabrics | 2 nodes at a time |
| Fabric Host Adapter | Standard, PCI-e 3.0 | Everything, every kind of rack | 4 nodes at a time |
| Fabric DPU | Advanced, PCI-e 4.0 | Everything, every kind of rack | 8 nodes at a time |

> [!DEFINE] Reach
> The kinds of machine a card can reach, from the rack servers of a datacenter up to every kind of rack.

The last column is how many nodes an installation writes at once. In an older slot the number falls, but never below one.

## Optical Network Card

A network card with a fibre port. A Mainframe, a WAN Gateway Computer or a Cluster Management Computer with one shows its fibre port as connected, so it can join the fibre backbone of the network, which is the backbone from the Standard on ([Data cables](jsc:data_cables)). A server never takes it: a rack joins the fibre through a Fibre Optic Interface ([](jsc:rack_equipment)). It is a Standard card, on PCI-e 3.0, and it draws 15 W.

## Integra Phi coprocessors

Four Integra Phi coprocessors add computing power to the nodes of a supercomputer. Only a supercomputer node takes one, and only one per node. A rack server of another kind refuses it ([](jsc:supercomputers)).

{{table}} shows the Integra Phi coprocessors.

Table: The Integra Phi coprocessors

| Coprocessor | Cores and clock | Power | Supercomputer slots |
| --- | --- | --- | --- |
| Integra Phi 5100 Co-processor | 60 cores at 1.05 GHz | 225 W | 1 to 2 |
| Integra Phi 7120 Co-processor | 61 cores at 1.24 GHz | 250 W | 1 to 3 |
| Integra Phi 7290 Co-processor | 72 cores at 1.50 GHz | 270 W | 1 to 4 |
| Integra Phi 9000 Co-processor | 96 cores at 1.80 GHz | 300 W | 1 to 6 |

The last column is the range of supercomputer slots that the tooltip gives, as in "Supercomputer slots 1-2".

## Crafting Cards

The Crafting Cards give a Crafting Computer its crafting. There are six, from the Vintage to the Advanced, and autocrafting explains them ([Crafting Cards](jsc:crafting_cards)).

```table
{"caption": "The Crafting Cards", "heads": ["Era", "Bus", "Power"], "rows": [[{"words": "Vintage"}, {"words": "ISA"}, {"amount": 10, "unit": "W"}], [{"words": "Legacy"}, {"words": "PCI"}, {"amount": 25, "unit": "W"}], [{"words": "Transition"}, {"words": "PCI-e 1.0"}, {"amount": 75, "unit": "W"}], [{"words": "Transition"}, {"words": "PCI-e 2.0"}, {"amount": 100, "unit": "W"}], [{"words": "Standard"}, {"words": "PCI-e 3.0"}, {"amount": 110, "unit": "W"}], [{"words": "Advanced"}, {"words": "PCI-e 4.0"}, {"amount": 125, "unit": "W"}]]}
```

## Storage cards

Vaultis makes a RAID controller and a read cache for each era's slot. In a server they join its drives into one volume and answer their reads faster; in another computer they sit in their slot and do nothing ([RAID modes](jsc:raid_arrays)).

## Network Anchor Cards

The game stops a machine whose chunk is not loaded, so a computer you walk away from stops working. A Network Anchor Card keeps the chunks round its computer loaded while the computer runs, and the machines there go on when you are far away. Any computer but a server takes one.

{{table}} shows the Network Anchor Cards.

```table
{"caption": "The Network Anchor Cards", "heads": ["Era", "Slot", "Keeps loaded", "Draws"], "rows": [[{"words": "Vintage"}, {"words": "ISA"}, {"words": "The computer's chunk"}, {"amount": 5, "unit": "W"}], [{"words": "Legacy"}, {"words": "PCI"}, {"words": "The computer's chunk"}, {"amount": 8, "unit": "W"}], [{"words": "Transition"}, {"words": "PCI-e 2.0"}, {"words": "3 by 3 chunks"}, {"amount": 10, "unit": "W"}], [{"words": "Standard"}, {"words": "PCI-e 3.0"}, {"words": "3 by 3 chunks"}, {"amount": 12, "unit": "W"}], [{"words": "Advanced"}, {"words": "PCI-e 4.0"}, {"words": "5 by 5 chunks"}, {"amount": 15, "unit": "W"}], [{"words": "Exa"}, {"words": "PCI-e 5.0"}, {"words": "5 by 5 chunks"}, {"amount": 18, "unit": "W"}]]}
```

The card keeps chunks in the name of whoever works the computer: the last player to place it or use it. A card in a computer nobody has touched keeps nothing.

A server may count the chunks machines keep against a quota, though none does unless it is told to: chunks_quota turns it on, under [world] in jstech-balance.toml. Each player may then keep 25 chunks, or what the server says, and the card's tooltip shows how much of yours you keep already. When the quota is full the card keeps what fits, nearest first, the computer's front panel reads "quota full", and the network's log says so.

## WAN Interface Cards

A WAN Interface Card works one port of a WAN Gateway Computer, and only a gateway takes one ([WAN Gateway Computers](jsc:wan_gateways)). Each of the first five takes the long-distance line of its own era and the older ones, and a gateway takes four cards, one for each of its ports. The Exa's Interdimensional Communication Interface takes no line: it links its port, by address, to a gateway in another dimension ([](jsc:interdimensional_links)).

```table
{"caption": "The WAN Interface Cards", "heads": ["Card", "Era and bus", "Line", "Speed"], "rows": [[{"words": "Modem Card"}, {"words": "Vintage, ISA"}, {"words": "Telephone Line"}, {"amount": 1, "unit": "it/t"}], [{"words": "T1 Card"}, {"words": "Legacy, PCI"}, {"words": "Leased Line"}, {"amount": 8, "unit": "it/t"}], [{"words": "T3 Card"}, {"words": "Transition, PCI-e 2.0"}, {"words": "T3 Line"}, {"amount": 24, "unit": "it/t"}], [{"words": "VLDC Card"}, {"words": "Standard, PCI-e 3.0"}, {"words": "VLDC Cable"}, {"amount": 64, "unit": "it/t"}], [{"words": "Optical Transport Card"}, {"words": "Advanced, PCI-e 4.0"}, {"words": "Dark Fibre Cable"}, {"amount": 256, "unit": "it/t"}], [{"words": "Interdimensional Communication Interface"}, {"words": "Exa, PCI-e 5.0"}, {"words": "None: another dimension"}, {"amount": 512, "unit": "it/t"}]]}
```

The Modem Card is a gateway's. The modem you put in a Personal Computer to dial another network is a Hayzes, another card ([](jsc:dial_up)).

## If something goes wrong

> [!PROBLEM] A card does not go into its slot.
> Hold it over the slot, and the window says why: the wrong bus, a slot too narrow, or a computer that does not take it ([](jsc:build_refusals)).

> [!PROBLEM] A Workshop card does not go into a computer.
> Only a Personal Computer takes Workshop cards. Put it in one.

> [!PROBLEM] A second Cluster Interface Card does not go in.
> A Cluster Management Computer takes only one. Take the other one out.

> [!PROBLEM] The build says there are too many PCI-e cards.
> Take cards out, or use a board with more PCI-e slots.

> [!PROBLEM] The machines round a computer with a Network Anchor Card stop when you go away.
> The card works only while the computer runs and someone works it. If the front panel says the quota is full, it keeps only what fits: let go of chunks you keep elsewhere.

> [!PROBLEM] A WAN Interface Card does not go into a computer.
> Only a WAN Gateway Computer takes one, four at most.

> [!SEE] jsc:graphics_cards, jsc:sound_cards, jsc:build_refusals
