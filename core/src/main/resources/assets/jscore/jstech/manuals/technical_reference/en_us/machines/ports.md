---
section: machines
order: 0
icon: jscore:copper_pipe
---
# Ports: what goes in where

## What it is

> [!DEFINE] Port
> The place in a machine's wall where one kind of thing goes in or comes out.

A machine of several blocks has a port for each thing it takes and each thing it gives, and nothing passes anywhere else.

Every mod of the series draws them alike. The opening says what goes through. The lamps round it say which way: green goes in, red comes out, and amber is a cable's, or goes both ways.

![In on the left, out on the right](jscore:gui/guide/port/way "72x32")

<!-- page -->

![1 items, 2 liquids, 3 gases, 4 energy, 5 one voltage, 6 network, 7 computer, 8 heat, 9 research](jscore:gui/guide/port/plate "142x104")

<!-- page -->

## What it is for

Look at the port and you know which pipe or cable to bring, and whether something goes in or comes out there.

Table: The ports by their numbers

| Port | What reaches it |
| --- | --- |
| 1. Items | A hopper, an item pipe, a bus |
| 2. Liquids | A Copper Pipe, a bucket |
| 3. Gases and chemicals | An Iron Gas Pipe, a Gas Cylinder |
| 4. Energy | An Insulated Copper Cable, any FE cable |
| 5. Energy of one voltage | A line of that voltage |
| 6. The network | A data cable |
| 7. A computer | A peripheral cable |
| 8. Heat | A heat line |
| 9. A research group | A Research Link Cable |

To tell them apart from a few steps away, look for the shape: slats for items, a mouth half full of blue for liquids, a cap full of holes for gases, a square gold ring for energy.

A liquid far below zero, as liquid nitrogen, needs the Vacuum-Jacketed Pipe in place of the copper one ([](jscore:basic_pipes)). The stud of a port of one voltage has the colour of its line: yellow is low, orange medium, red high, purple extra high and blue ultra high ([](jscore:fe_converters)).

## How to get it

Most ports are blocks of the machine, as the Liquid Inlet and the Gas Outlet are. You craft them like its other blocks and put them where the machine's drawing has them. The Structure Projector shows each in its place ([](jscore:structure_projector)).

## How to use it

To take a liquid or a gas from one machine to another:

1. Find the way out of the machine that makes it: the liquid or the gas opening with red lamps.
2. Lay a pipe from that face: a Copper Pipe for a liquid, an Iron Gas Pipe for a gas or a chemical.
3. Bring the pipe to the opening of the same kind with green lamps, on the machine that uses it.
4. That is all. The machine pushes what it makes into the pipe by itself, and you see it flow through the glass.

For a little, no pipe is needed. A bucket used on a liquid port fills it or empties it. A Gas Cylinder does the same for gases: use it on a red port to fill it, and sneak and use it on a green one to empty it ([](jscore:gas_cylinder)).

To know what a machine gives and what it takes, look it up in the recipe viewer, where its gases are listed by name beside the items. J's Computers' machines are all in one table, with how many ports of each kind they have ([](jsc:building_chain_machines)).

## The letters on a port

A machine that takes two different gases has two gas ports, and each keeps to its own. Such a port wears a small band with the chemist's letters for what it takes and an arrow for the way it goes: HCl is hydrogen chloride, H2 hydrogen, N2 nitrogen, O2 oxygen. The band has the colour of that gas's cylinder.

Where what goes through depends on the recipe, as on the Chemical Reactor, two ports of one kind split between them what the recipe asks for. While the machine is idle, either takes what you bring. While it works, each keeps to one of the two.

## Blocks with no port drawn

A machine of a single block takes things by its faces, and you choose what each one does with the Basic Wrench ([](jscore:basic_wrench)). With the wrench in your hand, the faces show in colour: blue lets in, amber lets out, green does both.

Computers, racks and monitors take their cables at the back.

## What can go wrong

> [!PROBLEM] The machine says "Power at the BACK: no port there. Use the TOP port."
> The cable meets a face with no port on it. Take it to the face the message names. It says the same of items and liquids.

> [!PROBLEM] The pipe touches the machine and does not join it.
> It is a pipe of another kind, or the face has no port. A liquid's pipe joins only the blue mouth, and a gas's only the cap full of holes.

> [!PROBLEM] The gas reaches the port and does not go in.
> The port is another gas's: read the band on it, and take the pipe to the port beside it. Or the tank is full, because the machine lacks something else.

> [!PROBLEM] The wrong liquid went in.
> Use an empty bucket on the port to take it back out.

> [!SEE] jscore:basic_pipes, jscore:gas_cylinder, jscore:mekanism_and_gas_lines
