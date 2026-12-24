---
section: autocrafting
order: 143
---
# The Pattern Studio

The Pattern Studio is the desktop program in which you write patterns, the recipes the network crafts by ([](jsc:patterns)). It writes all three kinds, one in each of its tabs: "Bench", "Machine" and "Multi-stage". Each tab keeps a draft on the computer. A draft is not a recipe until it is complete, so you can leave one half written and come back to it.

The Studio is Autodeck's, and it does not come with any system. Its CD turns up in the abandoned buildings of the Legacy era, above all in a software house's office ([](jsc:abandoned_buildings)), and a Programmer may sell it from the second level on ([](jsc:computer_villagers)). If your network's Mirror holds it, you install it by name instead. It needs a system with windows: Frames XP or newer, one of Quince's, or a Linux, BSD or UNIX desktop ([](jsc:programs)).

It runs on any computer, but only a Crafting Computer can load a pattern straight from it. From another computer you burn the pattern onto a medium and carry it ([](jsc:pattern_encoders)).

{{table}} shows the tabs of the Studio.

Table: The tabs of the Studio

| Tab | What it writes |
| --- | --- |
| Bench | A bench pattern: a 3x3 grid and its result. |
| Machine | A machine pattern: its inputs, its outputs and its timeout. |
| Multi-stage | A pipeline of stages, from your drafts or from files on a medium. |

Nothing is used up in the Studio. A click on a cell of the editor records a copy of what your cursor holds, and your inventory sits in a band under the editor. Click a filled cell with an empty cursor to empty it. The Clear button of the Bench tab and of the Machine tab empties that whole draft.

On the right, the rail has two tabs, "Files" and "Encoder". Files lists the .craft files on the drives of the computer and in the crafts folder of its own disk. On the Bench and Machine tabs, a click on a file opens it, and the Studio turns to the tab of its kind. On the Multi-stage tab, a click adds the file as a stage.

## The buttons

Table: The buttons of the Studio

| Button | What it does |
| --- | --- |
| \+ Bench | On the Multi-stage tab, adds the bench draft as a stage. The Studio answers "Bench stage added". |
| \+ Machine | On the Multi-stage tab, adds the machine draft as a stage. The Studio answers "Machine stage added". |
| Burn | Writes the draft onto the medium of the linked Pattern Encoder ([](jsc:pattern_encoders)). |
| Save to disk | Writes the draft to the system disk of the computer. The Studio answers "Saved" and the file's name. |
| Load | Loads the draft into this Crafting Computer: a bench pattern into the ROM of a card, where bench recipes are kept ([](jsc:crafting_cards)), and a machine or multi-stage pattern into the interface chosen in Into. |

On a disk with folders, Save to disk writes into the crafts folder. On a Crafting Computer, the Crafting Manager reads that disk too, so you can load a pattern saved there without burning it onto a medium ([](jsc:crafting_manager)).

## Writing a bench pattern

1. Open the Bench tab.
2. Hold an item on your cursor, and click a cell of the grid to record a copy of it.
3. Fill the grid until it makes a result, which shows beside it.
4. Type a name in the Name field, or leave it empty.
5. Press Load on a Crafting Computer, or Save to disk or Burn on any other.

To let a cell take any item of a kind, such as any planks, right-click it. Each right-click steps it through the tags of its item, in name order, and then back to the exact item. Hover over the cell to read the tag, after "Any #", and what the network would use for it now, after "Network would use:" and "In stock:".

The Name and Note fields name the pattern, up to 64 and 256 characters.

## Writing a machine pattern

1. Open the Machine tab.
2. Hold an item on your cursor, and click an input or an output cell to record it. A bucket or a tank item records the fluid it holds.
3. Shift-click a cell to type its amount per run. On an output, type under it, in "Chance, in percent", how likely it comes, from 1 to 100.
4. Set in Timeout how many ticks the craft waits while nothing moves, at least 1 tick. The 200 ticks it starts with are 10 seconds.
5. Type a name, pick the interface in Into, and press Load, or Burn or Save to disk.

Right-click an output to step its chance through 100, 75, 50, 25 and 10. To set any other chance, such as the 5 of a rare byproduct, Shift-click the output and type it. Give each byproduct the chance its recipe shows: the network plans with that chance, and a byproduct written as sure makes it plan too few runs ([](jsc:patterns)).

Put first the output you want the pattern for: that is the item you then ask the network for.

## Taking a recipe from the recipe viewer

You need not copy a recipe by hand. With Just Enough Items (JEI) or EMI installed, the button on a recipe sends it into the open Studio. A crafting table recipe goes to the bench draft, its cells already taking any planks where the recipe does, and any other recipe goes to the machine draft. A byproduct keeps the chance the recipe shows for it ([](jsc:jei_and_emi)).

The Studio answers "Recipe placed on the bench" or "Recipe placed in the machine draft". If the Studio is not open, the message is "Open the Pattern Studio to transfer recipes".

## Writing a multi-stage pattern

1. Open the Multi-stage tab. Until you add a stage, it reads "No stages yet".
2. Press + Bench or + Machine to add the draft of that tab as the next stage, or click a .craft file in the rail.
3. To take a stage out, select it and press Remove.
4. Type a name, pick the interface in Into, and press Load, or Burn or Save to disk.

Each stage shows its number, its kind in brackets, "[bench]" or "[machine]", and its name.

Into shows only on a Crafting Computer. It lists the interfaces the computer drives, each with how full it is. Leave it on "the first with room", and Load puts the pattern into the first interface that has room for it. With several machines, choose the interface yourself, so that the recipe reaches the machine that can work it.

## The Encoder tab

The Encoder tab of the rail shows the Pattern Encoder linked to the computer: its era, what its bay holds, and how many burns wait in its queue. Cancel drops every waiting burn and stops the one running. Eject gives you back the medium, or opens the tray of an encoder that burns discs. With no encoder linked, the tab reads "No encoder linked" and tells you to run a peripheral cable to a Pattern Encoder ([](jsc:pattern_encoders)).

## If something goes wrong

> [!PROBLEM] The screen says "The bench draft is not a recipe".
> The grid makes no result. Fill it so that one exists.

> [!PROBLEM] The screen says "The machine draft needs an input and an output".
> Add at least one input and one output.

> [!PROBLEM] The Studio says "Not a recipe file", "Not a machine recipe" or "Not a pipeline".
> The file is damaged, or it names an item that is not in the game any more, as when its mod was taken out. Write the pattern again.

> [!PROBLEM] The Studio says "The draft is not complete".
> Finish the draft of that tab before you burn or save it.

> [!PROBLEM] The Studio says "No system disk to save to".
> The computer has no system disk with a file system on it. Install a system on its disk first ([](jsc:installing)).

> [!PROBLEM] The Studio says "No Pattern Encoder is linked to this computer".
> Join a Pattern Encoder to the computer with a Peripheral Cable ([](jsc:pattern_encoders)).

> [!PROBLEM] The Studio says "The encoder's queue is full".
> Wait for the burns to finish, or press Cancel in the Encoder tab.

> [!PROBLEM] The Studio says "Only a Crafting Computer loads recipes".
> Load works on a Crafting Computer alone. Burn the pattern onto a medium, and take it to one ([](jsc:crafting_computers)).

> [!PROBLEM] The Studio says "No Crafting Interface this computer drives has room for it, or every one holds it already".
> Give the computer another Crafting Card so it drives more interfaces, put another interface on its crafting cable, or remove a recipe in the Crafting Manager ([](jsc:crafting_manager)).

> [!PROBLEM] The Studio says "Not loaded", then that the interface has no room for it, or holds it already.
> The interface chosen in Into is full, or keeps this recipe. Pick another one.

> [!PROBLEM] The Studio says "Not loaded: that interface is no longer on this computer's crafting cable; choose another".
> Pick another interface in Into, or leave it on "the first with room".

> [!SEE] jsc:patterns, jsc:pattern_encoders, jsc:crafting_manager, jsc:crafting_cards
