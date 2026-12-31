---
section: desktop_apps
order: 82
icon: jsc:monitor
---
# Calculator, Paint and Exceed

Three programs of the desktop work with numbers and pictures: a Calculator for expressions, Paint for pictures, and Exceed for a sheet of cells that can ask the network what it holds.

The Calculator comes with every desktop. The other two you install ([](jsc:programs)). Look for their discs in the abandoned buildings of their era ([](jsc:abandoned_buildings)), buy them from a Programmer ([](jsc:computer_villagers)), or install them by name when your network's Mirror holds them.

Table: Where the three come from

| Program | Made by | Comes on | Its name | Needs |
| --- | --- | --- | --- | --- |
| Calculator | The maker of your system | The desktop itself | `calc` | Nothing more |
| Paint | Bellwether Labs | A CD of the Legacy era | `paint` | 48 megabytes (MB) of disk space |
| Exceed | Midsoft | A DVD of the Standard era | `exceed` | 64 MB of disk space; on Frames, XP or newer |

## The Calculator

The Calculator works out the expression you type, with brackets, powers, roots, logarithms and the trigonometric functions. Type with the keys or the keyboard, and press = or [[Enter]] to get the answer. The expression holds at most 256 characters.

An operator typed after an answer goes on from it, and a number starts a new expression.

Table: Calculator keys

| Key | What it does |
| --- | --- |
| `DEG` | Switches sin, cos and tan between degrees and radians. |
| `C` | Clears the expression. |
| `<-` | Deletes one character. Backspace does the same. |
| `=` | Works out the answer. Enter does the same. |
| `sin, cos, tan` | The trigonometric functions. |
| `^` | Raises a number to a power. |
| `sqrt` | The square root. |
| `ln` | The natural logarithm. |
| `log` | The logarithm to base 10. |
| `!` | The factorial of the number before it. |
| `pi, e` | The constants pi and e. |

## If something goes wrong

> [!PROBLEM] The display shows Error.
> Check the brackets, the signs and the function names, then type the expression again.

## Paint

Paint draws a picture on one layer, in a palette of 256 colours. A new picture is 64 by 48 pixels; one you open can be up to 128 by 128 pixels. A saved picture is a .pix file of about a kilobyte.

The tools stand in a column at the side, each a button with its letter, and the colours in a strip along the foot. Turn the mouse wheel to see the rest of the colours.

Table: Paint tools

| Tool | Letter | What it does |
| --- | --- | --- |
| Pencil | P | Draws with the chosen colour. |
| Eraser | E | Erases part of the picture. |
| Fill | F | Fills an area with the chosen colour. |
| Dropper | D | Takes a colour from the picture. |
| Line, Rectangle, Ellipse | L, R, O | Draws a shape of that kind. |

The right mouse button erases with whichever tool draws. The buttons along the top are New, Open, Save, Undo, the zoom, Print and Wallpaper. Undo goes back through up to 24 steps. Wallpaper makes the picture the desktop background, once you have saved it. Print sends the picture to a printer, one picture to a page ([](jsc:printers)).

Paint opens three kinds of file: its own .pix, a .map a scanner read ([](jsc:scanners)), and a .png, the photo a phone took. It saves all of them as a .pix.

You can take a picture of the screen too. [[Print Screen]] copies the whole desktop, and [[Alt]]+[[Print Screen]] only the window in front. Open Paint and press [[Ctrl]]+[[V]]: the picture opens there, made small enough for Paint to keep.

Table: Keys of Paint

| Key | What it does |
| --- | --- |
| `Ctrl+N, Ctrl+O, Ctrl+S, Ctrl+P` | New, Open, Save and Print. |
| `Ctrl+Z, Ctrl+Y` | Undo, and do again what you undid. |
| `Ctrl+A` | Chooses the whole picture, with a line of dashes round it. [[Esc]] lets it go. |
| `Ctrl+C, Ctrl+X` | Copies the whole picture, or takes it away. |
| `Ctrl+V` | Pastes the picture copied last. |
| `Delete` | Wipes the picture, once it is chosen. |

## If something goes wrong

> [!PROBLEM] Paint says "Save it first" when you press Wallpaper.
> The background is read from a file, so the picture needs one. Press Save, give it a name, then press Wallpaper again.

> [!PROBLEM] Paint says "Picture too large to save".
> Make the picture smaller, then save it again.

> [!PROBLEM] Paint says "That picture is too large to open here".
> Open a smaller picture.

> [!PROBLEM] Paint refuses a file and says it is not a picture.
> Open a file that ends in .pix, .map or .png.

## Exceed

Exceed is a sheet of cells, as a spreadsheet is. It has 26 columns, from A to Z, and 99 rows. Each cell has a name made of its column letter and its row number, such as B7. Its files are plain comma-separated text (.csv).

> [!DEFINE] Cell
> One box of a sheet, named by its column letter and its row number.

> [!DEFINE] Formula
> The text of a cell that starts with an equals sign, and works out a value from other cells.

> [!DEFINE] Live cell
> A cell whose number comes from the network, and so shows in its own colour.

Click a cell and type: what you type goes in the bar over the sheet. [[Enter]] takes it and goes down a cell, [[Tab]] goes to the right. For example, this keeps an eye on your iron:

1. Click A1 and type `Iron`.
2. Click B1, type `=QTY("iron_ingot")` and press [[Enter]].
3. B1 shows how many iron ingots the network holds, and goes on showing it as you store and take them.

A formula uses the four arithmetic signs, brackets, the power sign, the names of other cells, and the functions below. A live cell is one that uses QTY, FREE or SERVERS. Exceed asks the network again every 3 seconds while the sheet has a live cell, and Refresh asks at once.

{{table}} shows the functions of Exceed:

Table: Exceed functions

| Function | What it gives |
| --- | --- |
| `SUM` | The total of a range of cells, as in =SUM(A1:A9). |
| `MIN` | The smallest value of a range. |
| `MAX` | The largest value of a range. |
| `AVG` | The average of a range. |
| `COUNT` | How many values a range holds. |
| `QTY("item_id")` | How many of an item the network holds, given by the item's id in quotes. An id with no mod's name before it is one of Minecraft's own. |
| `FREE()` | How many more items the servers of the network have room for. |
| `SERVERS()` | How many servers are on the network. |

A cell that cannot be worked out shows one of these errors:

Table: Errors in a cell

| Shown | What it means |
| --- | --- |
| `#ERR` | The formula cannot be worked out: bad syntax, a bad reference or an unknown function. |
| `#LOOP` | The cell refers to itself, directly or through other cells. |
| `#NONE` | The cell asks the network for something the machine has not reported yet. |

The buttons of Exceed are Open, Save, Save As, Print and Refresh. [[Ctrl]] and [[S]] saves, and [[Ctrl]] and [[P]] prints the cells in use as a table.

## If something goes wrong

> [!PROBLEM] Exceed says "Sheet too large to save".
> Remove the cells you do not need, then save again.

> [!PROBLEM] Exceed asks whether to open another sheet and lose your changes.
> Answer no, and save the sheet first.

> [!PROBLEM] A cell shows #ERR.
> Check the formula's brackets, the function names and the cell names.

> [!PROBLEM] A cell shows #LOOP.
> Remove the reference that leads back to the cell.

> [!PROBLEM] A cell shows #NONE.
> The computer is on no network, or its answer has not come yet. Wait a few seconds, then check its network cable ([](jsc:first_network)).

> [!PROBLEM] A cell with QTY shows "0", and you know the network holds the item.
> The id is wrong, and an id nobody knows counts as none held. Check how it is spelt, and write the mod's name before an item of a mod, as in `jsc:cd_rom`.

> [!SEE] jsc:programs, jsc:help_on_a_computer
