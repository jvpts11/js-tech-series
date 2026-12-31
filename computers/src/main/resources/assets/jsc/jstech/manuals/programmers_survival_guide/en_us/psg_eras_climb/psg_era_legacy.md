---
section: psg_eras_climb
order: 3
icon: jsc:legacy_personal_computer
---
# To the Legacy

This is the longest step, because everything in it is new: the first computer that works a machine, the first gas and the first printed film. The later steps repeat it with other materials.

## What to have before you start

- The whole chain of the Vintage standing, up to the Packaging Line ([](jsc:psg_silicon)).
- A Vintage Workstation Computer with two processors, a system and Midsoft Lithography on it ([](jsc:psg_litho)).
- A printer linked to it, such as the Epsilon FX-80 ([](jsc:printers)).
- An Air Separation Unit, for the krypton, and a Chemical Reactor, for the epoxy resin ([](jsc:chemistry_machines)).

## Step by step

1. At the Vintage bench, make the KrF Laser of a Clean Room Casing, two transformers, two glass lenses and an etched board.
2. With it and a Machine Terminal make the Legacy Lithography Station's terminal, and build the station. Give it 9,000 W, photoresist and krypton.
3. Lay a peripheral cable from its Peripheral Port to the Workstation Computer.
4. Put a Mask Blank in the station and write the Controller Mask (Legacy).
5. Put Blank Film in the printer and print the Phototool (Legacy).
6. Expose a wafer, then etch, dope and wire it as you did in the Vintage. The Packaging Line now asks for copper foil, gold bonding wire and epoxy resin.
7. Draw glass fibre in the Optical Polisher, press it with epoxy resin and copper foil into FR-4 Laminate, and etch the board through the phototool.
8. At the Vintage bench, make the Legacy Electronics Workbench.

```recipes
type: jsc:vintage_electronics
making: jsc:lithography_krf_laser
```

```multiblock
id: jsc:chain/lithography_legacy
caption: The Legacy Lithography Station, built
height: 160
```

```recipes
type: jsc:vintage_electronics
making: jsc:legacy_electronics_workbench
```

## Your first Legacy computer

Write the Memory Mask and the mask of the processor you chose, and cut the moulds of its socket, its slots and its case's bezel. Then make its parts at the new bench, as you made the Vintage's ([](jsc:psg_parts)).

Make it a Workstation Computer with two processors, and give it 64 MB of memory or more. The next station asks for a Legacy computer, its exposure holds 32 MB, and Midsoft Lithography still wants its two cores. With an ordinary Personal Computer you would have to build a second machine for the next step.

## If something goes wrong

> [!PROBLEM] The station holds a mask and a wafer and still waits.
> It is out of krypton or photoresist. A Legacy wafer takes 300 mB of photoresist and 30 mB of krypton, and the Air Separation Unit gives krypton slowly: start it early.

> [!PROBLEM] The Board Etcher takes the laminate and does nothing.
> It wants the Phototool (Legacy) in its second slot. The Vintage one etches only Vintage boards.

> [!SEE] jsc:psg_climb, jsc:psg_litho, jsc:lithography_stations
