---
section: autocrafting
order: 147
---
# The Crafting Manager

The Crafting Manager is the program that loads recipes into the cards and the interfaces of a Crafting Computer, and that shows what its crafting parts are doing. You open it on the Crafting Computer itself: it runs on no other kind, and only a Crafting Computer loads recipes ([](jsc:crafting_computers)).

It is Autodeck's, and it does not come with any system. Its CD turns up in the abandoned buildings of the Legacy era, above all in a software house's office ([](jsc:abandoned_buildings)), and a Programmer may sell it from the second level on ([](jsc:computer_villagers)). If your network's Mirror holds it, you install it by name instead. It needs a system with windows: Frames XP or newer, one of Quince's, or a Linux, BSD or UNIX desktop ([](jsc:programs)). The computer also needs a Crafting Card, because without one there is nowhere to put a recipe ([](jsc:crafting_cards)).

The Crafting Manager has two tabs, "Recipes" and "Interfaces".

## The Recipes tab

The left pane lists the folders and the .craft files of one disk. Press the button beside From to choose that disk: the computer's own disk, or a writable medium in a linked drive ([](jsc:drives)). A pattern you saved with Save to disk in the Pattern Studio is on the computer's own disk, in its crafts folder when the disk has folders ([](jsc:pattern_studio)). Double-click a folder to open it, and double-click ".." to go back up. With no disk to read, the button reads "no disc" and the pane reads "Insert a disc into a linked drive". A folder with no pattern files reads "No .craft files".

Click a file to pick it. Shift+click picks a run of files, Ctrl+click adds or drops one, and Ctrl+A picks them all.

The right pane lists the places where the computer keeps recipes: each card's ROM, and each interface with its machine recipes. Bench recipes go into a card's ROM, and machine and pipeline recipes go into an interface. Type in the Search recipes box to narrow that list to the recipes whose name, or whose place's name, holds what you typed.

Table: The buttons of the Recipes tab

| Button | What it does |
| --- | --- |
| Load | Puts the selected files into the place chosen in "into", or each into the first place with room. |
| Load all | Loads every recipe of the folder shown that the computer does not keep yet. |
| Download | Writes the recipes selected on the right as .craft files into the folder shown on the left. |
| Remove | Removes the recipes selected on the right. |
| Move to | Moves the selected recipe to another place. |

## Loading a recipe from a disc

1. Insert the disc with the .craft files into a linked drive.
2. Press the button beside From, and choose that disc.
3. Select the recipe in the left pane.
4. Choose the place in "into", or leave it on the first place with room.
5. Press Load. The recipe appears in the right pane, under the place it went into.

An interface feeds the machine it stands against with whatever recipe it holds, so with several machines choose the interface of the right one in step 4.

To have two machines share the work of one recipe, load it into both interfaces: choose the second interface in "into", and press Load again ([](jsc:crafting_interfaces)).

## The Interfaces tab

The Interfaces tab has one row for each Crafting Interface that this computer drives. The summary line above the rows gives the interfaces that the cards drive, out of the interfaces on the cable, and the number of Crafting Cards.

Table: The columns of the Interfaces tab

| Column | What it shows |
| --- | --- |
| INTERFACE | The name you gave the interface, or else the name of the machine it feeds. |
| PATTERNS | The recipes it holds, as two numbers: the recipes held, and the capacity. |
| MODE | "Exclusive" or "Not exclusive", as its modes ([](jsc:crafting_interfaces)). |
| STATE | "Idle", "Paused", "Draining" while it waits for the outputs still owed, "Touches no machine" when nothing it can feed is in front of it, or what it is making while it works. |
| JOBS | "Auto" when the limit is 0, otherwise the limit. |

Click the mode to switch it, and click the jobs to raise them by one. The jobs go up to 16 jobs, then wrap back to Auto, and a right-click lowers them. The interface's own screen allows up to 64 jobs. The Pause and Resume buttons pause and restart an interface.

Each card is listed with the interfaces it drives and how full its ROM is. A line reads "N more on the crafting cable wait, driven by none, until another card goes in" when some interfaces have no card to drive them ([](jsc:crafting_cards)).

## If something goes wrong

> [!PROBLEM] The screen says "A Crafting Card is required to manage recipes."
> Put a Crafting Card in the Crafting Computer.

> [!PROBLEM] The screen says "No Crafting Interface on this computer's crafting cable."
> Put a Crafting Interface on the crafting cable of this computer.

> [!PROBLEM] The screen says "No cards and no interfaces".
> Give the computer a Crafting Card, and put interfaces on its cable.

> [!PROBLEM] The pane says "Insert a disc into a linked drive".
> The Crafting Manager has no disk to read. Insert a writable disc into a drive joined to the computer, or save your pattern to the computer's own disk from the Pattern Studio.

> [!PROBLEM] The screen says "No .craft files".
> The folder holds no pattern. Open the folder that has them, burn the pattern again, or insert the right medium.

> [!PROBLEM] The screen says it loaded fewer recipes than you picked, and "no room left where they go".
> The cards or the interfaces are full. Remove a recipe you do not use, put in another card for bench recipes, or another interface for machine recipes.

> [!PROBLEM] The screen says "Already loaded".
> The computer keeps that recipe. To put it into a second interface, choose that interface in "into" first.

> [!PROBLEM] The screen says "Nothing to load".
> The files hold no recipe the game knows. A bench pattern has to make something at a crafting table: write it again in the Pattern Studio.

> [!PROBLEM] The screen says "Not moved", then the name of a place.
> That place is full, holds the recipe already, or takes the other kind of recipe: a card takes bench recipes, an interface machine and pipeline recipes.

> [!PROBLEM] The screen says the cable runs past a number of blocks, and "machines beyond it are out of reach".
> Your crafting cable runs on past what the computer follows. Shorten the run: bring the machines closer to the Crafting Computer ([](jsc:how_autocrafting_works)).

> [!SEE] jsc:crafting_computers, jsc:crafting_interfaces, jsc:crafting_cards, jsc:drives, jsc:pattern_encoders, jsc:input_routers_and_receiving_buses
