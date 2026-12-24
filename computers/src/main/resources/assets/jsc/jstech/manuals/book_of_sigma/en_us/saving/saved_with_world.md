---
section: saving
order: 483
---
# Programs and the world's save

Your programs are kept when the world is saved. Leave the game with a script watching your iron, come back tomorrow, and it is still watching. The computer writes its running programs into its own save data, which is the part of the world's save that belongs to that computer. Its disks and its settings are saved there too.

Each program is written down in full, so that it can carry on. When the world comes back, a program carries on from where it stopped, in the middle of a loop if that is where it was. It does not start again from the beginning, and you do nothing for it: there is no call to save a program and none to load it. The same happens when you walk so far that the computer's piece of the world is put away: the programs wait there, and go on when it is loaded again.

Table: What a save keeps for each program

| Part | What it means |
| --- | --- |
| Memory | Every object the program holds, and the links between them. |
| Threads | Each thread, what it was doing, and the locks it held. |
| Console | The lines on the console, and the lines typed ahead. |
| Waiting calls | The calls that wait to run in the program. |
| Handlers | What it listens to: watches, messages and channels. |
| Open files | Where each file it opened is up to, and what it wrote that has not reached the disk. |
| Windows | The windows the program has open. |
| Listing | The program's listing itself, as it was when the program started. |
| Parent | The program that started it, if another program did. |

The listing is saved with the program, so the program goes on even if you edited or deleted its file meanwhile. A new version of your source changes nothing for a program that is already running: stop it and start it again.

The next free number is saved too, so no number is given out twice. Only a program you are debugging is not saved: it belongs to the debugger, and is gone when you leave ([](jsc:sigma_debugging)).

## Switching the computer off

Switching a computer off is different. Its programs are stopped, each with its goodbye, and they are not kept for when it comes back on. When you turn it on again, you start the programs again. A program you want back every time the computer starts is set up as a service, which the system starts by itself ([](jsc:services)).

What a program has to remember between one run and the next goes in a file, or in its settings ([](jsc:settings_library)), since its memory goes with it.

## Reading the save back

When the save is read back, the computer checks it. If the part of the save with the programs is in a form this version of the mod does not read, or a listing in it is damaged, which its checksum shows, the computer leaves out every program of that computer. The disks and everything else on the computer are not touched.

A program whose language is no longer installed is left out alone, as when the mod that brought the language was removed. So is a program that cannot be read back by itself. The other programs are not affected, and the server's log says which one was left out.

A program started from another computer keeps its link to the program that started it. After a reload, that parent is still told when the child ends.

> [!DEFINE] Checksum
> A number worked out from a text. The same text always gives the same number, and a changed text gives another one.

## If something goes wrong

> [!PROBLEM] The prompt says "the programs that were running could not be brought back from the save".
> The save came from another version of the mod, or that part of it was damaged. Start the programs again.

> [!PROBLEM] A program in a language that is no longer installed is gone after a reload.
> The mod that brought its language is not there, so the program is left out. Put the mod back, and start the program again.

> [!PROBLEM] A program is gone after the computer was switched off.
> It was stopped, not kept. Start it again, or make it a service.

> [!PROBLEM] You changed the source, and the program still does the old thing.
> The one running is the old one. Stop it with sigma stop, compile, and start it again.

> [!SEE] jsc:sigma_run, jsc:running_programs
