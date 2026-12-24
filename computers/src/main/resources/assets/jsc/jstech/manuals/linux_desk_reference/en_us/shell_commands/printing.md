---
section: shell_commands
order: 257
---
# Printing from the terminal

You print a file from the terminal with lp, and see what waits at the printers with lpstat. Both come with every Unix system. You need a printer linked to the computer, with paper in its tray ([](jsc:printers)).

1. Type lpstat -p to see the printers and the name of each.
2. Type lp and the file, such as lp notes.txt. The answer gives your request a number: request id is laserjot-1 (1 file).
3. Take the sheet from the printer. While it waits, lpstat shows the request.

> [!DEFINE] Destination
> The printer that a print job goes to.

> [!DEFINE] Copies
> How many prints of each file one job makes.

With several printers, name the destination with -d, as in lp -d deskjot notes.txt; without it, the computer's default printer does the work. The number of copies comes with -n, from 1 to 99. The name of a printer is its model's: epsilon, deskjot, fotosmart, laserjot or ecotonk.

```command
id: jsc:command/linux/lp
```

```command
id: jsc:command/linux/lpstat
```

## If something goes wrong

> [!PROBLEM] The lp command says there is no default destination.
> No printer is linked to this computer. Join one with a peripheral cable, or place it against the computer ([](jsc:printers)).

> [!PROBLEM] The lp command says the destination is non-existent.
> Type the name exactly as lpstat -p shows it.

> [!PROBLEM] The lp command says there are no files to print.
> Give at least one file name after the command.

> [!PROBLEM] The request is accepted, and nothing comes out.
> The tray is empty, or the finished sheets have filled the printer. Right-click it with paper, and take the sheets from its window.

> [!SEE] jsc:printers, jsc:file_commands
