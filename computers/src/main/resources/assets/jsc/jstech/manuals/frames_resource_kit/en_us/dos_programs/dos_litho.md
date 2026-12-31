---
section: dos_programs
order: 207
---
# Midsoft Lithography and its keys

Midsoft Lithography shows the Lithography Station linked to the computer and writes the masks it exposes through ([](jsc:mask_writing)). A mask is the pattern of one kind of chip, so you need this program to make chips from the Legacy era on. Type litho at the prompt to open it. The program takes the whole screen on MC-DOS and on [MC-NET](jsc:mc_net). On a desktop it opens as a window.

It does not come with the system. It is a Midsoft program of the Vintage era, so it ships on a floppy disk: you find it in the abandoned buildings of that era ([](jsc:abandoned_buildings)), or buy it from a Programmer ([](jsc:computer_villagers)). Put the floppy in a linked Floppy Drive and type install litho ([](jsc:programs)). You also need a peripheral cable from the station to this computer.

1. Put a Mask Blank in the station.
2. Type litho at the prompt and press [[Enter]].
3. Press [[Tab]] until the kind of chip you want is lit, then pick its mask with the up and down arrows.
4. Press [[W]] to write the mask on the blank. The line over the keys shows how far the writing is.
5. When it is done, the station's mask slot names the new mask. Press [[F3]] to give the terminal back.

The left of the screen shows the station: what it is doing, the wafer it exposes, what the computer holds for it, its liquids and gases, and what stands in its mask slot. When several stations are linked to the computer, [[S]] shows the next.

The same screen serves two other machines on the cable. With an Injection Moulder, [[W]] cuts a mould on the Mould Blank in its slot; with a printer that has Blank Film in its tray, [[W]] prints a film.

```command
id: jsc:command/mc_dos/litho
```

## If something goes wrong

> [!PROBLEM] The prompt says "Bad command or file name" to litho.
> The program is not installed on this computer. Install it from its floppy disk ([](jsc:programs)).

> [!PROBLEM] The screen says "No Lithography Station is linked to this computer".
> Lay a peripheral cable from a Legacy or later station's Peripheral Port to this computer.

> [!PROBLEM] [[W]] says "The station is exposing: change its mask when the wafer leaves".
> The station writes no mask while it exposes a wafer. Wait for the wafer to leave, then change the mask.

> [!PROBLEM] [[W]] says "Put a Mask Blank in the station to write a mask on it".
> Its mask slot is empty, or holds a mask already written. Put a Mask Blank in it.

> [!SEE] jsc:mask_writing, jsc:lithography_stations
