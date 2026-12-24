---
section: prompt_system
order: 243
---
# Printing from the prompt

print puts text files on paper, in the background, so the prompt is free while they print. It comes with MC-DOS and with every Frames. You need a printer joined to the computer, with paper in its tray ([](jsc:printers)).

1. Type print and the name of the file, such as print NOTES.TXT. You can name several, with a space between them.
2. The first time, it says "Resident part of PRINT installed". Then it lists the queue: the file being printed, and the files that wait.
3. Type print alone to see the queue again. When everything is on paper, it says "PRINT queue is empty".
4. Take the sheets out of the printer.

With more than one printer joined, print uses the first. To choose the printer, the copies or the paper, print from a program instead, such as the Editor ([](jsc:printers)).

```command
id: jsc:command/mc_dos/print
```

## If something goes wrong

> [!PROBLEM] print says "Errors on list device indicate that it may be off-line. Please check it."
> No printer is joined to the computer. Join one, then print again ([](jsc:printers)).

> [!PROBLEM] The queue does not move.
> The printer waits for paper or ink. Open its window to see which ([](jsc:printers)).

> [!PROBLEM] print says that the file is not found.
> The file is in another folder. Type its full path, or go to its folder first ([](jsc:paths_and_drives)).

> [!SEE] jsc:printers, jsc:working_with_files
