---
section: peripherals
order: 73
icon: jsc:printer
shows: [jsc:printer]
covers_family: jsc:printers
---
# Printers

A printer puts a document on paper. Each era has its own printer, and each one draws the picture on paper its own way, as the real printers of that time did. Join a printer to a computer, put plain paper in its tray, and print from a program.

A picture can come out on paper too. A sheet with a picture can hang in an item frame, where it fills the face of the frame. Right-click a Printed Paper sheet to read it.

```scene
{"blocks": [{"state": "jsc:printer[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "A printer. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

{{table}} shows the printers.

Table: The printers

| Printer | Era | Ink | Colour |
| --- | --- | --- | --- |
| Epsilon FX-80 | Vintage | Dot matrix | Black and white |
| Pakard DeskJot 940 | Legacy | Inkjet, in coarse dots | Colour |
| Pakard FotoSmart C4280 | Transition | Inkjet, in fine dots | Colour |
| Pakard LaserJot 1102 | Standard | Laser, with toner | Black and white |
| Epsilon EcoTonk ET-2720 | Advanced | Ink tank, the picture as it is | Colour |
| Epsilon EcoTonk ET-5880 | Exa | Ink tank, the picture as it is | Colour |

The printer's tooltip, and the print dialog, say which printers print in black and white: "Prints in black and white", or "Prints in color". The dialog also shows the word Mono or Color beside the printer's name.

The FX-80 draws in black dots, one pass for every eight rows. The DeskJot leaves bands of colour, and the FotoSmart prints the same inks in finer dots. The LaserJot uses toner, and the two EcoTonks print the picture as it is.

A printer turns its front to you as you place it, and its cable plugs into the middle of its back; or you stand it against the computer. It takes no energy cable of its own. Click the printer with an empty hand, or with anything its tray does not take, to open its window.

## Printing from a program

Editor, Paint and Exceed each have a Print button, and [[Ctrl]]+[[P]] does the same. Other programs print too: QuartzPress ([](jsc:hyperdeck_and_quartzpress)) and StellarOffice Writer print their documents, and the Craft Planner, the Network Manager's log and others print what they show. The Print window opens over the program:

1. Pick a printer from the list of the printers joined to the computer. The window shows its status, where it stands, and the paper in its tray.
2. Under Page Range, keep All, or pick Pages and give the first and the last page.
3. Set the Copies, and the Orientation: Portrait or Landscape.
4. Press Print. Before anything is sent, the window says how many sheets the document takes from the tray.

With several printers, the Print window offers the default one first. On Frames 95, the Printers folder shows every printer of the computer: right-click one to make it the default, pause it or empty its queue.

## How long a page takes

Table: Ticks for one page

| Printer | Ticks per page |
| --- | --- |
| Epsilon FX-80 | 144 ticks |
| Pakard DeskJot 940 | 120 ticks |
| Pakard FotoSmart C4280 | 100 ticks |
| Pakard LaserJot 1102 | 70 ticks |
| Epsilon EcoTonk ET-2720 | 110 ticks |
| Epsilon EcoTonk ET-5880 | 110 ticks |

A tick is a twentieth of a second, so 20 ticks make a second. The fewer ticks a page takes, the faster the printer.

## Paper and the output

Right-click the printer with paper to fill its tray. Each page takes one sheet from the tray. When the tray is empty, the job waits with the status "no paper".

The tray holds one kind of thing at a time, and some jobs ask for something other than paper:

Table: What goes in the tray

| In the tray | What it prints |
| --- | --- |
| Paper | Documents and pictures, and Seismic Maps ([](jsc:seismic_maps)) |
| Empty maps | Copies of a scanned map |
| Blank Film | The films that chips and boards are made with ([](jsc:film_printing)) |
| Empty Schematics, with Create installed | Create Schematics from AutodeckCAD |

With Create installed, AutodeckCAD can print a drawing as a Create Schematic ([](jsc:autodeckcad)). The printer prints it on an Empty Schematic from its tray, as Create's Schematic Table writes one, and the Schematic comes out ready for a Schematicannon. With no Empty Schematic in the tray, the job waits with the status "no Empty Schematic".

The printer has three output places, and puts each finished copy of a document, whatever its pages, in one of them as one Printed Paper. When they are full, the status says "take the sheets". Take the sheets from the printer's window: shift-click a sheet to move it into your inventory.

## The queue

The queue is the list of jobs waiting to print, and the first job is the one printing. The printer keeps 16 jobs, and a job can ask for 1 to 99 copies. A job sent to a full queue is refused. In the printer's window, PAUSE stops the printing, RESUME starts it again, and CANCEL JOB cancels the job that is printing: the sheets it already used are spent.

The print dialog names the printer's state: "Ready", "Printing", "Paused", "Out of paper" or "Output tray full", or what its tray lacks, such as "Needs an empty map".

## The printer's window

Table: Part of the window

| Part | What it shows |
| --- | --- |
| QUEUE | The jobs waiting to print. |
| NOW | The job that is printing. |
| SHEET | The progress of the job, sheet by sheet. |
| OUT | The output places, and the sheets in them. |
| PAPER | The sheets left in the tray, with the note "sheets from the tray, one a page". |
| PAUSE, RESUME, CANCEL JOB | Buttons: stop the printing, start it again, or cancel the job. |

## Printing from the command line

On the command line, a file goes to a printer with a command. The MC-DOS prompt uses PRINT, and the shells of Linux, FreeBSD and UNIX System V use lp. The commands are explained in full in the MC-DOS book ([](jsc:dos_printing)) and in the Linux books ([](jsc:printing)).

{{table}} shows the print commands.

Table: The print commands

| Command | System | What it does |
| --- | --- | --- |
| `PRINT` | MC-DOS | Prints text files in the background. |
| `lp` | Linux, FreeBSD and UNIX System V | Sends files to a printer. Its -d option names the printer, and -n the copies. |
| `lpstat` | Linux, FreeBSD and UNIX System V | Lists the print queue, and whether each printer is idle. |

For lp, each printer has a name. Give it with -d. The name is also the start of the request id that lp answers with: the name, a dash and a number.

Table: Printer and its name for lp

| Printer | Name for lp |
| --- | --- |
| Epsilon FX-80 | `epsilon` |
| Pakard DeskJot 940 | `deskjot` |
| Pakard FotoSmart C4280 | `fotosmart` |
| Pakard LaserJot 1102 | `laserjot` |
| Epsilon EcoTonk ET-2720 | `ecotonk` |
| Epsilon EcoTonk ET-5880 | `ecotonk5880` |

## Copying a map, and books

A .map file, which a scanner reads from a map ([](jsc:scanners)), prints onto an empty map in the tray: print it from the computer, or send it with PRINT or lp, and the printer gives the same map back, drawn. With no empty map in the tray, the job waits with the status "no empty map". A .map prints only in the world whose scanner read it.

Books are printed by the Large Scale Printer alone, a machine of its own ([](jsc:large_scale_printer)).

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_printer
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_printer
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_printer
```

```recipes
type: jsc:standard_electronics
making: jsc:printer
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_printer
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_printer
```

## If something goes wrong

> [!PROBLEM] Nothing comes out.
> Read the status. "no paper" means the tray has no paper, so add some. "no empty map", "no Blank Film" and "no Empty Schematic" name what the job needs in the tray instead. "take the sheets" means the output is full, so take the sheets out.

> [!PROBLEM] No printer is connected to this computer.
> Join the printer to the computer with a peripheral cable ([](jsc:peripheral_cables)).

> [!PROBLEM] The game says "The paper tray is full".
> The tray holds no more, or it holds another kind of thing, such as empty maps. Take it out in the printer's window: shift-click it into your inventory.

> [!PROBLEM] The printer says it cannot take more documents: its queue is full.
> Wait for the queue to empty, or cancel the job with CANCEL JOB.

> [!PROBLEM] A picture in colour came out in black and white.
> Print it on a printer that prints in colour: the Legacy, Transition, Advanced or Exa printer.

> [!PROBLEM] The lp command says the destination is "non-existent".
> Use the name of a printer joined to the computer. lpstat shows them.

> [!PROBLEM] The file is not a map a scanner of this world read.
> A .map prints only as it was scanned in this world; one that was changed, or comes from another world, does not.

> [!SEE] jsc:peripheral_cables, jsc:dos_printing, jsc:printing
