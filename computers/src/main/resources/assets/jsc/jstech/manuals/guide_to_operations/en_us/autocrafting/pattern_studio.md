---
section: autocrafting
order: 143
---
# The Pattern Studio

The Pattern Studio is the desktop program in which you write patterns. It keeps three drafts on the computer, one for each tab: "Bench", "Machine" and "Multi-stage". A draft is not a recipe until it is complete, so you can leave one half written and come back to it.

The Studio does not come with any system. Install it from its CD, or on a Linux desktop from the Mirror, on a system with windows: Frames XP or newer, or a Linux, FreeBSD or UNIX desktop ([](jsc:programs)).

Nothing is used up in the Studio. A click on a cell of the editor records a copy of what your cursor holds, and your inventory sits in a band under the editor.

Click a filled cell with an empty cursor to empty it. The Clear button of the Bench tab and of the Machine tab empties that whole draft. On the Bench tab, right-click a filled cell to step it through the tags of its item, in name order, and then back to the exact item.

The Load button works only on a Crafting Computer, because only that computer loads recipes ([](jsc:crafting_computers)).

{{table}} shows the tabs of the Studio.

Table: The tabs of the Studio

| Tab | What it writes |
| --- | --- |
| Bench | A bench pattern: a 3x3 grid and its result. |
| Machine | A machine pattern: its inputs, its outputs and its timeout. |
| Multi-stage | A pipeline of stages, from your drafts or from files on a medium. |

On the right, the rail lists the files on the drives of the computer and the linked Pattern Encoder, under the tabs "Files" and "Encoder". The hints of the rail read "Click adds a stage" and "Click opens the file". On the Bench and Machine tabs, a click on a file opens it into that tab's draft. On the Multi-stage tab, it adds the file as a stage.

## The buttons

Table: The buttons of the Studio

| Button | What it does |
| --- | --- |
| \+ Bench | Adds the bench draft as a stage of the multi-stage tab. The Studio answers "Bench stage added". |
| \+ Machine | Adds the machine draft as a stage. The Studio answers "Machine stage added". |
| Burn | Writes the draft onto the medium of the linked Pattern Encoder ([](jsc:pattern_encoders)). |
| Save to disk | Writes the draft to the system disk of the computer. The Studio answers "Saved" and the file's name. |
| Load | Loads the draft into this Crafting Computer: a bench pattern into the ROM of a card, where bench recipes are kept ([](jsc:crafting_cards)), and a machine or multi-stage pattern into the interface chosen in Into. |

On a disk with folders, Save to disk writes into the crafts folder. On a Crafting Computer, the Crafting Manager reads that disk too, so you can load a pattern saved there without burning it onto a medium ([](jsc:crafting_manager)).

## Writing a bench pattern

1. Open the Bench tab.
2. Hold an item on your cursor, and click a cell of the grid to record a copy of it.
3. Fill the grid until it makes a result. The preview shows what the network would use.
4. Type a name in the Name field.
5. Press Load, or Save to disk, to keep the draft.

The Name and Note fields name the pattern, up to 64 and 256 characters. The Timeout field sets how many ticks a machine pattern waits, and it is at least 1 tick.

The preview shows what the network would use for the draft. Its lines read "Network would use:" and "In stock:". A cell that takes a tag shows "Any #" and the tag.

Until you add a stage, the multi-stage tab reads "No stages yet". Each stage then shows its number, its kind in brackets, "[bench]" or "[machine]", and its name.

## Writing a machine pattern

1. Open the Machine tab.
2. Hold an item on your cursor, and click an input or an output cell to record it.
3. Shift-click a cell to type its amount per run. On an output, type under it, in "Chance, in percent", how likely it comes, from 1 to 100.
4. Type a name, pick the interface in Into, and press Load, or Burn or Save to disk.

Right-click an output to step its chance through 100, 75, 50, 25 and 10. To set any other chance, such as the 5 of a rare byproduct, Shift-click the output and type it. Give each byproduct the chance its recipe shows: the network plans with that chance, and a byproduct written as sure makes it plan too few runs ([](jsc:patterns)).

If Just Enough Items (JEI), the recipe viewer, is installed, the transfer button of a recipe sends it into the open Studio. A bench recipe goes to the bench draft, and any recipe with inputs and outputs goes to the machine draft. A byproduct keeps the chance the recipe shows for it.

The Studio answers "Recipe placed on the bench" or "Recipe placed in the machine draft". If the Studio is not open, the message is "Open the Pattern Studio to transfer recipes".

## Writing a multi-stage pattern

1. Open the Multi-stage tab.
2. Press + Bench or + Machine to add the draft of that tab as the next stage, or click a .craft file in the rail.
3. To take a stage out, select it and press Remove.
4. Type a name, pick the interface in Into, and press Load, or Burn or Save to disk.

Into shows only on a Crafting Computer. It lists the interfaces the computer drives, each with how full it is. Leave it on "the first with room", and Load puts the pattern into the first interface that has room for it.

## The Encoder tab

The Encoder tab of the rail shows the Pattern Encoder linked to the computer: its era, what its bay holds, and how many burns wait in its queue. Cancel drops every waiting burn and stops the one running. Eject gives you back the medium, or opens the tray of an encoder that burns discs. With no encoder linked, the tab reads "No encoder linked" and tells you to run a peripheral cable to a Pattern Encoder ([](jsc:pattern_encoders)).

## If something goes wrong

> [!PROBLEM] The screen says "The bench draft is not a recipe".
> The grid makes no result. Fill it so that one exists.

> [!PROBLEM] The screen says "The machine draft needs an input and an output".
> Add at least one input and one output.

> [!PROBLEM] The Studio says "Not a machine recipe" or "Not a pipeline".
> The file is of the wrong kind for this tab. Open a file of the kind the tab takes.

> [!PROBLEM] The Studio says "The draft is not complete".
> Finish the draft of that tab before you burn or save it.

> [!PROBLEM] The Studio says "No system disk to save to".
> The computer has no system disk with a file system on it. Install a system on its disk first ([](jsc:installing)).

> [!PROBLEM] The Studio says "No Pattern Encoder is linked to this computer".
> Join a Pattern Encoder to the computer with a Peripheral Cable ([](jsc:pattern_encoders)).

> [!PROBLEM] The Studio says "The encoder's queue is full".
> Wait for the burns to finish, or press Cancel in the Encoder tab.

> [!PROBLEM] The Studio says "No Crafting Interface this computer drives has room for it, or every one holds it already".
> Give the computer another Crafting Card so it drives more interfaces, put another interface on its crafting cable, or remove a recipe in the Crafting Manager ([](jsc:crafting_manager)).

> [!PROBLEM] The Studio says "Not loaded: that interface is no longer on this computer's crafting cable; choose another".
> Pick another interface in Into, or leave it on "the first with room".

> [!SEE] jsc:patterns, jsc:pattern_encoders, jsc:crafting_manager, jsc:crafting_cards
