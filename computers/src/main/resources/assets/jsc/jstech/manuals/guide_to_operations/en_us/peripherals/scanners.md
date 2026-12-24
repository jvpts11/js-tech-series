---
section: peripherals
order: 74
icon: jsc:scanner
shows: [jsc:scanner]
covers_family: jsc:scanners
---
# Scanners

A scanner reads what lies on its glass into a file, on the computer at the other end of its peripheral cable. With a scanner and a printer you copy books, maps and enchanted books, and a scanned book you can edit too. The item stays as it was: scanning only reads it. There is a flatbed scanner in each era.

```scene
{"blocks": [{"state": "jsc:scanner[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "A scanner. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

{{table}} shows the scanners:

```table
{"caption": "The scanners", "heads": ["Scanner", "Era", "A page takes"], "rows": [[{"words": "Pakard ScanJot"}, {"words": "Vintage"}, {"amount": 8, "unit": "s"}], [{"words": "Epsilon Perfecta 1240U"}, {"words": "Legacy"}, {"amount": 4, "unit": "s"}], [{"words": "Pakard ScanJot G4050"}, {"words": "Transition"}, {"amount": 2, "unit": "s"}], [{"words": "Epsilon Perfecta V600"}, {"words": "Standard"}, {"amount": 1, "unit": "s"}], [{"words": "Epsilon Perfecta V39"}, {"words": "Advanced"}, {"words": "0.5 s"}], [{"words": "Epsilon Perfecta V39 II"}, {"words": "Exa"}, {"words": "0.25 s"}]]}
```

What you lay on the glass decides the file you get and the program that opens it:

Table: What it reads

| On the glass | File | Opens in |
| --- | --- | --- |
| Written book | `.book` | Editor |
| Book and quill | .book, unsigned | Editor |
| Enchanted book | `.ench` | Editor |
| Map | `.map` | Paint |
| Printed Paper | .txt, or .pix for a picture | Editor, or Paint |

1. Right-click the scanner with the item to lay it on the glass.
2. Open the scanner and press SCAN. Its lid opens and it reads page by page.
3. The file is in the scans folder of the computer's system.

A scanner turns its front to you as you place it, and its cable plugs into the middle of its back; or you stand it against the computer. It takes no energy cable of its own. To open it, click it with an empty hand, or with anything it does not read. Its window shows the glass, the SCAN and STOP buttons, and under SAVES TO the folder the file goes to. To take the item back, shift-click it from the glass into your inventory.

> [!DEFINE] Scans folder
> Where a scanner puts its files: a folder named Scans among the documents of the computer's system, made the first time it is needed.

{{table}} shows where each system keeps it.

Table: The scans folder by system

| System | Folder |
| --- | --- |
| Frames 95 | `My Documents\Scans` |
| Frames XP | `Documents and Settings\player\My Documents\Scans` |
| Frames 7 to 12, and MC-DOS | `Users\Public\Documents\Scans` |
| Linux, FreeBSD and UNIX System V | `Documents/Scans`, in the home folder |

A .book starts with its title and its author, and each page under its heading. Edit it as you like, and the Large Scale Printer prints it ([](jsc:large_scale_printer)). Printed as it was scanned, a written book keeps its author; once changed, it comes out signed by whoever prints it. An unsigned one prints back as a book and quill. A map prints on any printer, onto an empty map ([](jsc:printers)). A .ench and a .map are sealed to the world that scanned them: changed, or carried to another world, they no longer print. Paint opens a .map to look at, and saves it as a .pix.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_scanner
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_scanner
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_scanner
```

```recipes
type: jsc:standard_electronics
making: jsc:scanner
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_scanner
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_scanner
```

## If something goes wrong

> [!PROBLEM] The scanner says GLASS EMPTY.
> Lay a book, a map or a printed sheet on the glass.

> [!PROBLEM] The game says "Something already lies on the glass".
> The glass holds one item at a time. Take the item that lies there out in the scanner's window first.

> [!PROBLEM] The scanner says NO COMPUTER.
> Join it to a computer with a peripheral cable ([](jsc:peripheral_cables)).

> [!PROBLEM] The scanner says NO SYSTEM.
> The computer has no system with folders to keep the file in: install one ([](jsc:installing)). MC-NET has no folders, so a scan cannot go to it.

> [!PROBLEM] The scanner says DISK FULL.
> Make room on the computer's disk.

> [!PROBLEM] The scanner says NOT SAVED.
> The system could not write the file: a system is being installed on that disk, or the scan is longer than a file holds. Wait for the install to end, then scan again.

> [!PROBLEM] The scanner says TURNED OFF.
> The computer has disabled it. Enable it again ([](jsc:disable_device)).

> [!SEE] jsc:printers, jsc:large_scale_printer
