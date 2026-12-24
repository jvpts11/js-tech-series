---
section: fab
order: 46
icon: jsc:large_scale_printer_print_unit
covers: [jsc:large_scale_printer_paper_feeder, jsc:large_scale_printer_perfect_binder, jsc:large_scale_printer_print_unit, jsc:large_scale_printer_inking_unit, jsc:large_scale_printer_terminal]
---
# The Large Scale Printer

The Large Scale Printer prints books in numbers, the one machine that prints them: copies of a written book, of a book and quill, of an enchanted book, and the books of the help. A computer sends it the book as a file, which a scanner reads from the book you have ([](jsc:scanners)).

It is a machine of the Legacy, 4 blocks wide, 3 tall and 3 deep, of the Machine Casing and four working blocks: the Paper Feeder, the Print Unit, the Inking Unit and the Perfect Binder. It draws its energy through the Power Entry at its back.

```table
{"caption": "Each machine's size, its step and its draw", "heads": ["Machine", "Size", "Step", "Draw"], "rows": [[{"words": "Large Scale Printer"}, {"words": "4 × 3 × 3"}, {"amount": 2, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/large_scale_printer
caption: The Large Scale Printer, built
height: 160
```

```recipes
type: minecraft:crafting
making: jsc:large_scale_printer_terminal
```

## Printing a book

1. Build the machine, and bring energy to its Power Entry ([](jsc:building_chain_machines)).
2. Run a [peripheral cable](jsc:peripheral_cables) from a computer to its Peripheral Port. It is then a printer of that computer.
3. Put paper into its feeder: by hand, or through its Item Inlet from a bus or a hopper. A book takes 3 paper and nothing else, and 2 seconds.
4. Scan the book you want to copy with a scanner of that computer. A book becomes a .book file, and an enchanted book a .ench file ([](jsc:scanners)).
5. Open the file in the Editor, press Print, and choose the Large Scale Printer and how many copies, up to 64 copies. The computer's help prints the books of the systems and of the languages on it the same way ([](jsc:help_on_a_computer)).

A written book comes out as a copy of the one scanned, and a book and quill as a book and quill. An enchanted book comes out with every enchantment at the level it was scanned with.

## The Queue tab

Its window has a tab of its own, Queue. It lists the jobs waiting, up to 16 jobs. PAUSE stops the printing and RESUME goes on, and CANCEL drops the job that is printing; the paper it already used is spent.

The switch under BOOKS TO sends what it prints into the network of the computer at its cable (NET), or into a chest beside its Item Outlet (CHEST). With neither, the books wait in the machine.

## If something goes wrong

> [!PROBLEM] No Large Scale Printer is linked to this computer.
> Run a peripheral cable from the computer to the machine's Peripheral Port, and form the machine.

> [!PROBLEM] This server does not let enchanted books be printed.
> The server's printing.enchanted_books setting is off: enchanted books are not printed.

> [!PROBLEM] The file is not an enchanted book a scanner of this world read.
> A .ench file prints only as it was scanned in this world; one that was changed, or comes from another world, does not.

> [!PROBLEM] Its feeder needs 3 sheets of paper for a book.
> Put paper in the feeder. A job that prints nothing for long also waits for energy, or for room for its books: the network or the chest beside its outlet.

> [!SEE] jsc:building_chain_machines, jsc:printers, jsc:scanners
