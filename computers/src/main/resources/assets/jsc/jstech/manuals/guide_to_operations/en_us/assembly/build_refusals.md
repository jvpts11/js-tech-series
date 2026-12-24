---
section: assembly
order: 17
---
# When the build is refused

A build is refused when its parts do not make a computer: one is missing, two do not suit each other, or they ask for more power than there is. The computer then stays off. This page lists every reason, and what to do about each.

You learn the reason in two ways. A part that cannot go into a slot stays in your hand, and the window says why ({{table:+2}}). For the build as a whole, a server's assembly screen has a label, CHECKS, where the other computers have their power button. Hover it and every problem of the build shows as one line ({{table}}).

Towers and the Mainframe do not list the problems. Their POWER tooltip gives only the three generic lines of [The assembly screen](jsc:assembly_screen), so look for the cause in the tables of this page.

When nothing is wrong, the list says "All checks passed" in green. With no board or power supply in place, it says "Insert a motherboard and PSU to begin".

> [!DEFINE] Power draw
> The watts the parts ask for in total. The processors, the memory, the disks and the expansion cards add up to it. The motherboard's own power is not counted.

> [!DEFINE] Expansion slot
> A slot on the board for an expansion card. The bus standards are ISA, PCI, AGP (Accelerated Graphics Port) and PCI-e (PCI Express), from the oldest to the newest, and SBus on Sun's oldest boards.

> [!DEFINE] Bus family
> The family a bus belongs to: ISA, PCI, AGP, PCI-e or SBus. A card goes only in a slot of its own family. The Workshop cards and the PCI Crafting Card are the exception: they go in a PCI, an AGP or a PCI-e slot. ISA is also the name of the oldest bus.

{{table}} shows the lines of the CHECKS list.

Table: The lines of the CHECKS list

| The line | What it means | The fix |
| --- | --- | --- |
| `no CPU installed` | The build has no processor. | Put a processor in the socket the board names. |
| `no RAM installed` | The build has no memory module. | Put in a module of a generation the board takes, of its era. |
| `too many CPUs: <installed> installed, <sockets> sockets` | More processors than the board has sockets for. | Take processors out, or use a board with more CPU slots. |
| `CPU socket <a> does not fit board socket <b>` | A processor's socket is not the board's socket. | Use a processor with the board's socket. |
| `CPU instruction set <a> does not match the <b> of the other processors` | Two processors understand different instruction sets. | Use processors of one instruction set. |
| `too many PCI-e cards: <installed> installed, <slots> PCI-e slots` | More expansion cards than the board has expansion slots. | Take cards out, or use a board with more PCI-e slots. |
| `expansion card bus family <a> is not compatible with board bus <b>` | A card's bus family is not the board's bus family. | Use a card of the board's bus family. |
| `an <a> card does not go in an <b> slot` | A card is wider than its slot, as an x16 card in an x1 slot. | Put it in a slot as wide as it is, or use a board that has one. |
| `a sound card of the <a> era does not sit on a board of the <b> era` | The sound card is of another era than the board. | Use a sound card of the board's era. |
| `one sound card per machine: <installed> installed` | The computer has two sound cards. | Take one of them out. |
| `too many RAM modules: <installed> installed, <slots> slots` | More memory modules than the board has slots. | Take modules out, or use a board with more RAM slots. |
| `RAM generation <a> not accepted by board` | A module's generation is not on the board's list. | Use a module of a generation the board takes. |
| `too many disks: <installed> installed, <slots> disk slots` | More disks in the board's disk slots than it has. | Move disks to the Hot-Swap Drive Bay, or use a board with more disk slots. |
| `PSU insufficient: draw <a>W exceeds <b>W` | The power draw is more than the power supply gives. | Use a power supply with more watts. The DRAW readout shows both numbers. |
| `<card> does nothing: no free slot of the board takes it` | The build stands, but the card is idle: no slot suits its bus or its width. | Use a board with a slot for it, or take the card out. |

The numbers in each line change to match your build.

Most of these problems are rare, because the slot keeps the part out first. You meet them after you change the motherboard and leave in the parts that suited the old one.

## Parts that stay out of their slot

Hold a part over a slot that does not take it, and the window says which rule keeps it out. {{table}} lists what it says.

Table: What the window says of a part that stays out

| The window says | What to do |
| --- | --- |
| `That part does not go in this slot` | The slot is for another kind of part. A bay, for one, takes only a drive. |
| `Seat a board first: its sockets take the parts` | Put the motherboard in before the other parts. |
| `The board has no socket here: a board with more slots opens it` | This motherboard has fewer slots of the kind than the case has room for. Use one with more. |
| `This case takes only a board of its own size and era` | Use a motherboard of a form factor the case takes, of the case's era ([](jsc:motherboards)). |
| `This processor needs a board of its socket and its era` | Match the processor to the motherboard's socket and era ([](jsc:processors)). |
| `The board takes no memory of this generation and era` | Use a module of a generation the motherboard lists, of its era ([](jsc:memory)). |
| `This card's bus does not fit the board's slots` | Use a card of a bus the motherboard has ([](jsc:expansion_cards)). |
| `An x16 card needs a slot at least x16 long` | Move the card to a wider slot. An x4 and an x8 card say the same of their own width. |
| `A sound card goes only on a board of its own era` | Use a sound card of the motherboard's era ([](jsc:sound_cards)). |
| `The machine already has a sound card` | A computer takes one sound card. |
| `Only a Personal Computer runs the personal-use cards` | Put the Workshop card in a Personal Computer. |
| `Only a Cluster Management Computer seats a cluster card` | Put the Cluster Interface Card in a Cluster Management Computer. |
| `The machine already has a cluster interface card` | A Cluster Management Computer takes one of them. |
| `A WAN Interface Card only goes in a WAN Gateway Computer` | Put it in a gateway, which takes four, one for each port. |
| `A Wi-Fi card only goes in a Personal, Crafting or Cluster Management Computer` | Join the other computers to the network by cable. |
| `A modem only goes in a Personal Computer` | Put it in one ([](jsc:dial_up)). |
| `A server's slots take a graphics card or a storage card` | A server takes no other card ([](jsc:server_racks)). |
| `Only a supercomputer node seats a Phi co-processor` | Put the Integra Phi in a supercomputer's node, one for each node. |
| `Too new for this computer:` | The disk is of a later era than the computer. Use a disk of the computer's era or of an older one ([](jsc:disks)). |
| `This cooler is of a later era than the case: its mount has nothing to hold it` | Use a cooler of the case's era or of an older one ([](jsc:cooling)). |
| `Its radiator needs two free fan seats, on the top or at the front` | Take two fans out, or use a cooler with no radiator. |
| `The processor here carries its own heat sink: no cooler goes over it` | Leave the seat empty: that processor needs none. |
| `This fan is of a later era than the case` | Use a fan of the case's era or of an older one. |

## If something goes wrong

> [!PROBLEM] A part does not go into its slot.
> Hold it over the slot to read the rule it breaks, and find that rule in {{table:-1}}.

> [!PROBLEM] A tower stays off, and nothing says why.
> Check its parts one by one against {{table:-2}}: a processor, memory, a power supply that gives enough watts, and a motherboard of the case's era.

> [!PROBLEM] The server says "Insert a motherboard and PSU to begin".
> Put in a board the case takes, and a power supply.

> [!SEE] jsc:assembly_screen, jsc:motherboards, jsc:power_supplies
