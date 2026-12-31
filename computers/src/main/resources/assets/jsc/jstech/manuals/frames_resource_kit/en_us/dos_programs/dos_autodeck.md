---
section: dos_programs
order: 209
---
# AutodeckCAD on MC-DOS

AutodeckCAD is Autodeck's drafting program: you draw a structure block by block, see what it takes, and send the drawing to a Structure Projector to build from. On MC-DOS it takes the whole screen, as the drafting programs of the time did. Its own page tells everything it does ([](jsc:autodeckcad)); this one is about the MC-DOS screen.

It does not come with the system. It ships on a floppy disk, found in the abandoned buildings of the Vintage era ([](jsc:abandoned_buildings)) or bought from a Programmer ([](jsc:computer_villagers)), and you install it with `install adk`. It asks for two processor cores, so on Vintage hardware it goes on a Workstation Computer with both its processors in ([](jsc:workstation_computers)).

Type `adk` and the drawing's name at the prompt; with no name it opens `drawing.adk`, a new drawing when it does not exist yet.

The drawing stands in green wireframe, its hidden lines removed. The status line along the top says the layer you work on. The screen menu runs down the right, and the command line along the foot, where you type everything.

1. Type `adk gatehouse.adk` and press [[Enter]].
2. Type `USE stone_bricks` to draw with stone bricks.
3. Lay a floor nine blocks by seven (type `FILL 0,0,0 8,0,6`), then a wall four blocks tall along its edge (type `WALL 0,0 8,0 4`).
4. Type `BOM` to see what the drawing takes and what the network is short of; answer `Y` to request what is short.
5. Type `SAVE`, then press [[Esc]] to give the terminal back.

The arrows turn the view, and [[Page Up]] and [[Page Down]] bring it closer or move it away. A click on the screen menu runs its item, as {{table}} shows.

Table: The screen menu

| Item | What it does |
| --- | --- |
| BLOCKS | Changes the block you draw with to the next one in your inventory. |
| BOM and PLOT | Say the bill of materials. |
| DISPLAY | Looks at the whole drawing. |
| DRAW | Starts a Fill, which asks for its two corners. |
| EDIT | Starts a Select, which asks for two corners. Once some blocks are picked, it starts a Move. |
| INQUIRY | Says how many blocks the drawing has, and its size. |
| LAYER... | Works on the next layer up, and goes back to the lowest after the top one. |
| PROJECT | Sends the drawing to the first Structure Projector on the cable. |
| SETTINGS | Shows the layers below the one you work on as ghosts. |
| UCS: | Turns the view back to how it opened. |
| UTILITY | Lists the commands. |
| SAVE: | Saves the drawing. |

```command
id: jsc:command/mc_dos/adk
```

## If something goes wrong

> [!PROBLEM] Esc does not leave, and the screen says "The drawing has changes: SAVE them, or press Esc again to leave".
> Type SAVE, or press Esc again to leave without saving.

> [!PROBLEM] The prompt says "Bad command or file name" to adk.
> Install AutodeckCAD on this computer first ([](jsc:programs)).

> [!PROBLEM] A command that moves, copies or turns blocks says "Nothing is picked: SELECT blocks first, or shift-click them".
> These work on picked blocks. Type `SELECT 0,0,0 8,3,6` to pick the blocks between two corners, `SELECT ALL` for the whole drawing, or `SELECT NONE` to let them go. Then type the command again.

> [!SEE] jsc:autodeckcad
