---
section: freebsd_software
order: 338
---
# Midsoft Lithography on the BSDs and UNIX

Midsoft Lithography is the program of a computer cabled to a Lithography Station from the Legacy on: it shows the station and writes the masks it exposes through ([](jsc:mask_writing)). You need it when you make chips of your own. It installs on FreeBSD, OpenBSD, UNIX System V and Quince as on any system: from its disc, or from the Mirror ([](jsc:programs)). At a terminal you type litho, and it takes the whole screen: the arrows and [[Tab]] pick the mask, [[W]] writes it on the Mask Blank in the station, and [[F3]] gives the terminal back. On a desktop it opens as a window.

```command
id: jsc:command/freebsd/litho
```

## If something goes wrong

> [!PROBLEM] litho shows no station.
> The computer has no Lithography Station on its cable. Lay a peripheral cable from the station's Peripheral Port to it ([](jsc:lithography_stations)).

> [!SEE] jsc:mask_writing, jsc:lithography_stations
