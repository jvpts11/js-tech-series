---
section: psg_eras_climb
order: 2
icon: jsc:mask_blank
---
# Midsoft Lithography

From the Legacy on, no machine writes its own drawings any more. A computer does it, with one program: Midsoft Lithography. It works three machines, each linked to the computer by a peripheral cable.

Table: What the program makes, and on which machine

| Machine linked | Lay in it | The program makes |
| --- | --- | --- |
| A Lithography Station, Legacy or later | a Mask Blank | the mask of a chip |
| The Injection Moulder | a Mould Blank | a mould, a board jig or an extrusion die |
| A printer | Blank Film | a phototool, the drawing of a board |

> [!DEFINE] Mask, mould and phototool
> The three drawings of the chain: a mask for a chip, a mould for a body of plastic, a phototool for a board. None of them is ever used up, so you make each one once and keep it in a chest.

## Getting it ready

1. Find its floppy disk in the abandoned buildings of the Vintage, the Midsoft offices above all, or buy it from a Programmer ([](jsc:abandoned_buildings), [](jsc:computer_villagers)).
2. Choose the computer. The program asks for two processor cores, and a Vintage or a Legacy processor has one. In those two eras take a Workstation Computer with two processors, such as two Integra Pentix Pro on the MF EATX Vintage Motherboard ([](jsc:workstation_computers)). From the Transition on, one processor with two cores is enough.
3. Put the disk in a linked Floppy Drive and type install litho at the prompt.
4. Lay a Vintage Peripheral Cable from the machine's Peripheral Port to the computer. A printer links the same way.

## Writing your first mask

The first mask of every era is its Controller Mask, because the next bench asks for that chip.

1. Open the station's window and lay a Mask Blank in its mask slot.
2. At the computer, type litho and press [[Enter]]. On a desktop, open Lithography.
3. Press [[Tab]] until Memory is lit. The Memory list has the era's memory chip and its controller chip.
4. Go down to the Controller Mask with the arrows.
5. Press [[W]], or Write Mask in the window. The station writes it in 20 seconds.
6. The mask now stands where the blank was, and the station exposes through it. Bring the wafers.

To write another, wait until no wafer is in the station, take the mask out and lay a new blank in.

```command
id: jsc:command/mc_dos/litho
```

## Cutting a mould and printing a film

With more than one machine linked, [[S]] shows the next one, or the Station menu in the window. The keys stay the same: [[Tab]] for the kind, the arrows for the drawing and [[W]] to make it.

- On the moulder, look for the sockets, slots and bezels of the new era before you make its first motherboard. A board also asks for the jig of its form factor.
- On the printer, the phototool of each era is what the Board Etcher etches that era's boards through. Your Vintage one you made by hand; every later one is printed.

## Where each mask is

Table: The lists of the program

| List | What is in it |
| --- | --- |
| Processors | a mask for each family of processors |
| Graphics | a mask for each family of graphics cards |
| Memory | the memory chip and the controller chip |
| Light | the lasers of the disc drives, and the LEDs in the Standard |
| Portables, Hashing | the chips of telephones and tablets, and those of mining machines |

Which processor needs which mask? Hold the manual key over the processor you want: its recipe names the chip, and the chip's page names the mask.

## If something goes wrong

> [!PROBLEM] The program will not open, and speaks of processor cores.
> The computer has one core. Give it a second processor, which takes a Workstation Computer in the Vintage and in the Legacy.

> [!PROBLEM] It says no Lithography Station is linked to this computer.
> The cable does not reach the station's Peripheral Port, or the station is a Vintage one, which needs no computer and writes its masks from its own Masks tab.

> [!PROBLEM] The mask I want is not in the list.
> The list shows only what this station and this computer can make. On the ArF station, the Standard's masks come up only on a Transition or later computer.

> [!SEE] jsc:mask_writing, jsc:mould_cutting, jsc:film_printing
