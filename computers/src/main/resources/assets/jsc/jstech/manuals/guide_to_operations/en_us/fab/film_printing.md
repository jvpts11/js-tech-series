---
section: fab
order: 43
icon: jsc:blank_film
covers: [jsc:blank_film, jsc:phototool_vintage, jsc:phototool_legacy, jsc:phototool_transition, jsc:phototool_standard, jsc:phototool_advanced, jsc:phototool_exa]
---
# Printing a film

Two things in the chain are drawings on film:

- A phototool is the drawing of a board's traces, one for each era. The Board Etcher etches the board through it ([](jsc:board_machines)). It is never used up: a job lends it to the etcher and takes it back, and one serves every board of its era.
- A Layout is the drawing of a Vintage chip, which the Vintage Lithography Station can write the chip's mask from ([](jsc:mask_writing)). It is used up writing its mask.

A computer's printer prints either on Blank Film. You get two sheets of it from a PVC sheet and a silver dust, its emulsion, at the Vintage Electronics Workbench.

## Your first phototool, with no computer

The Vintage's phototool needs no printer: lay a Blank Film in a tray of the Vintage bench and it comes out with the traces taped on by hand. So your first board, and the first computer you build on it, need no computer before them. The later eras' phototools, and every Layout, come out of a printer.

```recipes
type: jsc:vintage_electronics
making: jsc:phototool_vintage
```

## From a printer

You print the film from the computer the printer is linked to ([](jsc:printers)), with Midsoft Lithography, the program that writes a Lithography Station's masks. The page on masks says where to get it ([](jsc:mask_writing)).

1. Install Midsoft Lithography on the computer the printer is linked to ([](jsc:programs)).
2. Put Blank Film in the printer's tray.
3. Open the program: type litho at the prompt, or open Lithography on the desktop.
4. If a station or a moulder is linked to the computer too, show the printer: with [[S]] on the text screen, from the Station menu in the window.
5. Pick the kind, then the film: with the arrow keys and [[Tab]] on the text screen, with the tabs and the list in the window.
6. Press [[W]] on the text screen, or Print Film in the window.

The printer prints the film in a page's time and puts it in its output, a Blank Film from its tray used for it. Any running computer prints any film on any printer.

```table
{"caption": "The program's lists", "heads": ["List", "Its films"], "rows": [[{"words": "Layouts"}, {"words": "the Vintage's: the memory chip's, the controller chip's, each graphics chip's, and those of the 68000, 486, P5, K5, P6 and K6 processors"}], [{"words": "Phototools"}, {"words": "each era's phototool, the layers of its etched board"}]]}
```

The masks of the other Vintage processors have no Layout: write them from the station's own Masks tab.

```command
id: jsc:command/mc_net/litho
```

Blank Film is made at the Vintage Electronics Workbench:

```recipes
type: jsc:vintage_electronics
making: jsc:blank_film
```

## If something goes wrong

> [!PROBLEM] The program says no Lithography Station is linked to this computer.
> Link a printer to this computer with its cable: the program shows a printer as it shows a station.

> [!PROBLEM] It says to put Blank Film in the printer's tray.
> The tray holds paper, a map or nothing. Put Blank Film in it, then print the film again.

> [!PROBLEM] It says the printer's queue is full.
> The printer has as many documents waiting as it holds. Print the film when one of them is out.

> [!SEE] jsc:mask_writing, jsc:board_machines
