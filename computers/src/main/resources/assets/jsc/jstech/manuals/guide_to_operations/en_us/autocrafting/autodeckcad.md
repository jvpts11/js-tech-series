---
section: autocrafting
order: 152
---
# AutodeckCAD

AutodeckCAD is Autodeck's drafting program. You draw a structure block by block in a 3D view, see what it takes against the network's stock, ask the network for what is short, and send the drawing to a Structure Projector, which shows it in the world as the guide you build from ([](jscore:structure_projector)).

It is a professional program: it asks for two processor cores. In the older eras a processor has only one, so you install it on a Workstation Computer, which takes two processors ([](jsc:workstation_computers)). A later era's ordinary computer catches up with it, as a real one does. It runs on MC-DOS and on every Frames, and on no other family of systems.

It is a program of the Vintage era, so it comes on a floppy disk. The disk turns up in the abandoned buildings of that era ([](jsc:abandoned_buildings)), and a Programmer may sell it from the first level on ([](jsc:computer_villagers)). It saves its drawings as `.adk` files.

## Its face in each era

AutodeckCAD changes with its time, as its real counterpart did.

| Era | System | What it looks like |
| --- | --- | --- |
| Vintage | MC-DOS | The whole screen in green, the drawing in wireframe, the screen menu down the right ([](jsc:dos_autodeck)) |
| Legacy | Frames 95 and XP | AutodeckCAD 2002: menus, toolbars, a black drawing area, the tool palette on the right |
| Transition | Frames 7 | AutodeckCAD 2010: the light ribbon |
| Standard | Frames 10 | The dark ribbon |
| Advanced | Frames 11 | Flat and blue-grey, the command line floating over the drawing |
| Exa | Frames 12 | A rail of tools round a glass volume, and Assist |

## Your first drawing

1. Put the blocks you want to build with in your inventory, and open AutodeckCAD.
2. Click a block in the list on the left, to draw with it.
3. Choose Fill, and click two corners of the floor. The box between them fills with your block.
4. Choose Wall, and click where a wall starts and where it ends.
5. Read the bill of materials on the right, and press Request what is short.
6. Press Send to projector, and build where the ghosts stand.

## Drawing

The left of the window lists the blocks in your inventory. Click one to draw with it. A click on the drawing draws a copy: nothing leaves your inventory.

- **Block** draws one block where you click: on the floor of the layer you work on, or against the face of a block you click.
- **Fill** asks for two corners and fills the box between them. Type `FILL` and then `H` at the first corner for a hollow box.
- **Wall** asks for two points and builds a wall between them on the layer you work on.
- Shift-click blocks to pick them. **Move**, **Copy**, **Mirror**, **Rotate** and **Erase** work on the picked blocks.
- A right click erases the block under the pointer.
- Drag to turn the view, drag with the right or middle button to pan it, and use the wheel to bring it closer. A double click puts the view back.

The **Layers** group says which layer you work on. **Hide above** hides the layers over it, and **Ghost below** shows the ones under it pale.

## The command line

Everything can be typed at the command line, as on a drafting program of the time. A point is `x,y,z`, or `x,z` on the layer you work on. A command typed without its points asks for them, and a click on the drawing answers. `HELP` lists the commands.

| Command | What it does |
| --- | --- |
| `BLOCK x,y,z` | One block |
| `FILL x,y,z x,y,z [HOLLOW]` | A box, full or hollow |
| `WALL x,z x,z [height]` | A wall on the layer you work on |
| `ERASE x,y,z x,y,z`, `ERASE PICKED` | Empties a box, or the picked blocks |
| `SELECT x,y,z x,y,z`, `SELECT ALL`, `SELECT NONE` | Picks the blocks of a box, every block, or none |
| `MOVE dx,dy,dz`, `COPY dx,dy,dz` | Moves or copies the picked blocks |
| `MIRROR X`, `MIRROR Z` | Mirrors the picked blocks |
| `ROTATE 90` | Turns the picked blocks, by 90, 180 or 270 |
| `LAYER n` | Works on another layer |
| `USE stone_bricks` | Draws with a block, by its id or its name |
| `UNDO` | Takes back the last action |
| `BOM`, `REQUEST` | The bill of materials, and Request what is short |
| `PROJECT`, `SAVE`, `EXPORT`, `ZOOM` | Send to projector, save, export, look at the whole drawing |

## The bill of materials

The right of the window lists what the drawing takes against the network's stock: green where the stock covers it, red where it is short. **Request what is short** sends an Operation for each block that is short. The network crafts it, or fetches it from a federated network that crafts for its orders, into its storage. For the network to craft a block, it needs the pattern of it ([](jsc:patterns)).

## Send to projector

Lay a peripheral cable from the computer to either side of a Structure Projector. **Send to projector** lists the projectors on the cable and where each stands. Choose how it shows the drawing: its turn, mirrored or not, every layer or layer by layer, and only what is missing. The projector shows the drawing until another is sent or it is switched off, with the drawing's name and AutodeckCAD's over it.

## Saving and exporting

**Save** writes the drawing to a `.adk` file, with its view as you left it. Opening the file in the Files window opens AutodeckCAD.

The **Output** tab has **Plot**, which writes the bill of materials to a text file, and **Export**:

- **Drawing (.adk)**, for another AutodeckCAD.
- **Create Schematic, printed**: with Create installed, the network's printer prints a Schematic on an Empty Schematic from its tray, ready for a Schematicannon.
- **Create Schematic, saved**: with Create installed, the schematic goes into your own schematics folder, for a Schematic Table to upload.

A Schematicannon against a Logistics Uplink's item face takes its blocks straight from the network's storage, as a Packager does ([](jsc:create)). Request what is short first.

## Assist, in the Exa

On Frames 12, with a neural processor strong enough for Autopilot, AutodeckCAD has **Assist**. Tell it what to draft at the command line, as "a gatehouse, nine by seven, battlements, a spruce floor, the stone I have in storage". It drafts three variants, each in another stone, and says what each is short of in the network's stock. Pick one and press **Use this draft**, then send it to the projector.

## If something goes wrong

> [!PROBLEM] AutodeckCAD will not install.
> It asks for two processor cores. Install it on a Workstation Computer with both processors in, or on a computer of a later era, whose processor has several cores.

> [!PROBLEM] The bill of materials has no stock to compare with.
> The computer is on no network. Join it to one ([](jsc:first_network)).

> [!PROBLEM] It says "The network can neither craft nor fetch what is short".
> The network has no pattern for those blocks. Give it the patterns, or put the blocks into storage yourself.

> [!PROBLEM] Send to projector lists no projector.
> Lay a peripheral cable from this computer to a side of the Structure Projector, not its front or its back.

> [!PROBLEM] The Create formats are greyed out.
> They need Create installed.

> [!PROBLEM] Assist says it does not run here.
> It runs on Frames 12 with a neural processor of 40 TOPS or more.
