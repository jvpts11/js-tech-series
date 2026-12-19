---
section: dos_programs
order: 209
---
# AutodeckCAD on MC-DOS

On MC-DOS, AutodeckCAD takes the whole screen, as the drafting programs of the time did ([](jsc:autodeckcad)). Type `adk` and the drawing's name at the prompt; with no name it opens `drawing.adk`, a new drawing when it does not exist yet.

The drawing stands in green wireframe, its hidden lines removed. The status line along the top says the layer you work on. The screen menu runs down the right, and the command line along the foot, where you type everything.

1. Type `adk gatehouse.adk` and press [[Enter]].
2. Type `USE stone_bricks` to draw with stone bricks.
3. Lay a floor nine blocks by seven (type `FILL 0,0,0 8,0,6`), then a wall four blocks tall along its edge (type `WALL 0,0 8,0 4`).
4. Type `BOM` to see what the drawing takes and what the network is short of; answer `Y` to request what is short.
5. Type `SAVE`, then press [[Esc]] to give the terminal back.

The arrows turn the view, and [[Page Up]] and [[Page Down]] bring it closer. A click on the screen menu runs its item: BLOCKS changes the block you draw with, BOM says the bill of materials, DISPLAY looks at the whole drawing, DRAW starts a Fill, EDIT a Move, INQUIRY says the drawing's size, LAYER... works on the next layer, PROJECT sends the drawing to the first projector on the cable, SETTINGS shows the layers below as ghosts, UCS: turns the view back, UTILITY lists the commands and SAVE: saves.

```command
id: jsc:command/mc_dos/adk
```

## If something goes wrong

> [!PROBLEM] Esc does not leave.
> The drawing has changes. Type SAVE, or press Esc again to leave without saving.

> [!PROBLEM] adk is an unknown command.
> Install AutodeckCAD on this computer first.

> [!SEE] jsc:autodeckcad
