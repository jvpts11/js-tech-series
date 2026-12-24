---
section: shell_software
order: 261
---
# Midsoft Lithography at the prompt

Midsoft Lithography is the program of a computer cabled to a Lithography Station from the Legacy on: it shows the station and writes the masks it exposes through, the drawings the chips are made from ([](jsc:mask_writing)). On the desktop it opens as a window. At a terminal, type litho and it takes the whole screen.

You install it first: it comes on a floppy, found in the abandoned buildings of the Vintage era or bought from a Programmer, or by its name, litho, from a Mirror that holds it ([](jsc:software_commands)).

1. Put a Mask Blank in the station.
2. Type litho and press [[Enter]].
3. Press [[Tab]] until the kind of chip you want is lit, and pick its mask with the up and down arrows. With several machines linked, [[S]] goes to the next one.
4. Press [[W]] to write the mask on the blank. It takes one exposure's time, 20 seconds.
5. Press [[F3]] to give the terminal back. The mask stands where the blank was.

With a printer linked, the same screen prints the films that boards are etched through ([](jsc:film_printing)).

```command
id: jsc:command/linux/litho
```

## If something goes wrong

> [!PROBLEM] The shell does not find litho.
> Midsoft Lithography is not installed on this computer. Install it, then type litho again.

> [!PROBLEM] W writes nothing.
> There is no Mask Blank in the station, or the station is exposing a wafer. Put a blank in, or wait for the wafer to leave.

> [!SEE] jsc:mask_writing, jsc:lithography_stations
