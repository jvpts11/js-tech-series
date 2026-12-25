---
section: fab
order: 42
icon: jsc:mask_blank
covers: [jsc:mask_blank]
---
# Writing a mask

A mask is the drawing of one chip, in chromium on quartz, and a Lithography Station exposes its wafers through it. It is never used up: you write one mask and it serves every wafer of its chip. Every mask is written on a Mask Blank, a mask plate from the Optical Polisher with a chromium nugget laid on it in the Deposition Chamber.

## A Vintage mask, by the station itself

The Vintage station writes its masks by itself, with no computer, there being no era before the Vintage:

1. Put a Mask Blank in its mask slot.
2. Open its Masks tab, the sixth.
3. Choose the kind with the arrows and pick the chip in the list.
4. Press Write. The station writes the mask by photo-reduction from the drawings it keeps, in 20 seconds, and the mask stands where the blank was.

It also writes a mask from a blank and the chip's Layout put in it, the Layout used up. A Layout is the chip's drawing, printed on Blank Film by a computer's printer ([](jsc:film_printing)). That way is a recipe like any other, so the network's autocrafting can run it for you.

## A later era's mask, from a computer

From the Legacy on, you write the mask from the computer linked to the station, with Midsoft Lithography.

> [!DEFINE] Midsoft Lithography
> The program of a computer linked to a Lithography Station from the Legacy on: it shows the station and writes its masks. At a prompt, such as MC-DOS's or MC-NET's, it takes the whole screen; on a desktop it is a window.

It is a program of the Vintage, so it comes on a floppy disk. Look for it in the abandoned buildings of that era, the Midsoft offices above all, or buy it from a Programmer ([](jsc:abandoned_buildings), [](jsc:computer_villagers)). It runs on every system and takes 2 MB of disk.

It asks for two processor cores. A processor of the Vintage or of the Legacy has one, so in those eras the station's computer has to be a Workstation Computer with two processors ([](jsc:workstation_computers)).

1. Install Midsoft Lithography on the computer linked to the station ([](jsc:programs)).
2. Put a Mask Blank in the station's mask slot.
3. Open the program: type litho at the prompt, or open Lithography on the desktop.
4. Pick the kind of chip, then the mask: with the arrow keys and [[Tab]] on the text screen, with the tabs and the list in the window. With several machines linked, [[S]] on the text screen or the Station menu in the window shows the next one.
5. Press [[W]] on the text screen, or Write Mask in the window.

The station writes the mask in one exposure's time, 20 seconds, and in half of it on a computer two eras newer than the one the station asks for. The computer holds the station's memory while it writes, as while it exposes. The mask then stands where the blank was, and the station exposes through it.

A station writes no mask while it exposes a wafer: change its mask when the wafer leaves. It writes the masks of the eras it serves that its computer makes chips for, each era's chips being made by the computers of the era before. The ArF station writes the Transition's masks on a Legacy computer, and the Standard's too on a Transition or later one.

```table
{"caption": "The program's lists", "heads": ["List", "Its masks"], "rows": [[{"words": "Processors"}, {"words": "a processor mask for each microarchitecture of the era, and the quantum computer's qubit chip in the Exa"}], [{"words": "Graphics"}, {"words": "a graphics mask for each microarchitecture of the era"}], [{"words": "Memory"}, {"words": "the era's memory chip and controller chip"}], [{"words": "Portables"}, {"words": "the portables' families of the era, from the Legacy to the Advanced"}], [{"words": "Hashing"}, {"words": "Blockwright's hashing chip, from the Standard to the Exa"}], [{"words": "Light"}, {"words": "the laser diodes' mask, from the Legacy to the Standard, and the LEDs', in the Standard"}]]}
```

The window has one tab more, Models: there an Exa station writes a trained AI model into the masks of a Tallas chip ([](jsc:tallas_hx1)).

```command
id: jsc:command/mc_net/litho
```

A Mask Blank is made from a mask plate and a chromium nugget at the Deposition Chamber, and the mask plate at the Optical Polisher:

```recipes
type: jsc:deposition_chamber
making: jsc:mask_blank
```

```recipes
type: jsc:optical_polisher
making: jsc:mask_plate
```

## If something goes wrong

> [!PROBLEM] The program says no Lithography Station is linked to this computer.
> Lay a peripheral cable from a Legacy or later station's Peripheral Port to this computer. A Vintage station needs no computer: it writes its masks from its own Masks tab.

> [!PROBLEM] The Masks tab's LCD says Refused.
> The station holds no Mask Blank, is exposing a wafer, or is writing a mask already: hold the mouse over Write to read which.

> [!PROBLEM] It says to put a Mask Blank in the station.
> The station holds no blank to write on. Put a Mask Blank in it, then write the mask again.

> [!PROBLEM] It says the station is exposing.
> The station is exposing a wafer through the mask it holds. Wait for the wafer to leave, take the mask out, put a blank in, and write the new mask.

> [!PROBLEM] The mask I want is not in the list.
> The station writes only its own eras' masks that this computer makes chips for. On the ArF station, a Transition or later computer lists the Standard's masks too.

> [!SEE] jsc:lithography_stations, jsc:chip_factory_machines
