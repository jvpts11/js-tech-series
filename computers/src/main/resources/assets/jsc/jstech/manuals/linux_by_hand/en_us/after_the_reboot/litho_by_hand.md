---
section: after_the_reboot
order: 331
---
# Midsoft Lithography on a system built by hand

Midsoft Lithography is the program of a computer cabled to a Lithography Station from the Legacy on: it shows the station and writes the masks it exposes through ([](jsc:mask_writing)). Your system built by hand has a terminal before it has a desktop, and there you type litho and it takes the whole screen.

Install it first. It comes on a floppy disk, found in the abandoned buildings of the Vintage era or sold by a Programmer: put it in a drive and type install litho. If a Mirror of your network holds it, pacman -S litho on Arch Linux or emerge litho on Gentoo does the same with no disk ([](jsc:programs)).

1. Put a Mask Blank in the station.
2. Type litho and press [[Enter]].
3. Pick the kind of chip with [[Tab]], and the mask with the arrows. With several machines cabled, [[S]] shows the next one.
4. Press [[W]] to write the mask on the Mask Blank in the station.
5. Press [[F3]] to give the terminal back.

Once a desktop is installed, it opens as a window too.

```command
id: jsc:command/linux/litho
```

> [!SEE] jsc:mask_writing, jsc:lithography_stations
