---
section: library_windows
order: 473
---
# Canvas, images, charts, logs, items and components

Some widgets show pictures, numbers and records. A Canvas is an area you draw on, an Image shows a picture from the disk, a Chart plots numbers, and a LogView lists lines as they come. Others show the game's own things: items, and the network's Operations.

> [!DEFINE] Stroke
> One drawing command on a canvas.

> [!DEFINE] Component
> A part that a mod adds to a window, with a kind name. It holds values, not handlers.

{{table}} shows the pictures, the charts and the logs.

Table: Pictures, charts and logs

| Widget | Makes | Members |
| --- | --- | --- |
| `Canvas` | `Canvas.new(), Canvas.new(width, height)` | `Canvas.Clear(colour), Canvas.FillRect, Canvas.DrawLine, Canvas.DrawText, Canvas.SetPixel, Canvas.Present, Canvas.Monospaced, Canvas.ClickX, Canvas.ClickY, Canvas.OnClick` |
| `TextGrid` | `TextGrid.new(columns, rows)` | `TextGrid.Put, TextGrid.Fill, TextGrid.Clear(colour), TextGrid.Scroll(rows), TextGrid.Present, TextGrid.Columns, TextGrid.Rows, TextGrid.ClickX, TextGrid.ClickY, TextGrid.OnClick` |
| `Image` | `Image.new(), Image.new(path)` | `Image.Path` |
| `Chart` | `Chart.new(), Chart.new(least, most)` | `Chart.Text, Chart.Least, Chart.Most, Chart.Add(number), Chart.Clear, Chart.Count` |
| `LogView` | `LogView.new()` | `LogView.Add(text), LogView.Clear, LogView.Count, LogView.Monospaced` |

An Image shows a .pix picture, as Paint saves them, from the machine's own disk. A Chart draws a line through the numbers you add, the newest at the right, between Least and Most, 0 and 100 unless you say otherwise. It holds 120 points, and when it is full the oldest point goes. A LogView shows its lines one under another, the newest at the bottom; a line that starts with WARN or ERROR stands out. It holds 256 lines, and the oldest line goes first. Image, Chart, LogView and the widgets below are version 2.

## Drawing on a canvas

What you draw stays on the canvas until you clear it, so draw once, and again only when something changes. Places are counted in pixels from the canvas's top left corner, and {{table}} shows the calls that draw.

Table: The calls that draw

| Call | What it draws |
| --- | --- |
| `Canvas.Clear(colour)` | Takes away every stroke, and fills the canvas with the colour. |
| `Canvas.FillRect(x, y, width, height, colour)` | A filled rectangle. |
| `Canvas.DrawLine(x, y, toX, toY, colour)` | A line from one place to another. |
| `Canvas.DrawText(text, x, y, colour)` | A text that starts there. |
| `Canvas.SetPixel(x, y, colour)` | One pixel. |

A colour is a number from 0 to 15:

Table: The colours of a canvas

| Number | Colour | Number | Colour |
| --- | --- | --- | --- |
| `0` | White | `8` | Light grey |
| `1` | Orange | `9` | Cyan |
| `2` | Magenta | `10` | Purple |
| `3` | Light blue | `11` | Blue |
| `4` | Yellow | `12` | Brown |
| `5` | Lime | `13` | Green |
| `6` | Pink | `14` | Red |
| `7` | Dark grey | `15` | Black |

When the player clicks the canvas, Canvas.OnClick runs, and Canvas.ClickX and Canvas.ClickY say where. This program puts a red square wherever the player clicks:

```sgs Dots.sgs
using System.*;
using System.UI.*;

namespace Drawing;

class Dots : IScript {
    Canvas paper = new Canvas(200, 120);

    public void OnInit() {
        paper.Clear(0);
        paper.DrawText("Click me", 4, 4, 15);
        paper.OnClick += Dot;
        Window window = new Window("Dots", 220, 150);
        window.Content = paper;
        window.Show();
    }

    void Dot() {
        paper.FillRect(paper.ClickX - 2, paper.ClickY - 2, 5, 5, 14);
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

## Showing only whole pictures

A program that draws a lot takes more than one tick for it, and the player would see the picture half done. From version 3, call Canvas.Present() when the picture is whole. From the first time you call it, the window goes on showing the last whole picture while you draw the next one, for up to five seconds.

> [!NOTE]
> Set Canvas.Monospaced to true to draw text in letters of one width, as a terminal's, so that columns line up. A Label, a TextArea and a LogView have the same member.

## A sheet of letters

A TextGrid is a sheet of letters of one width, each with a colour and a colour behind it: a map, a table, a game drawn in letters. It is up to 106 columns by 35 rows, and it costs much less than a canvas full of DrawText, because only the rows you change travel to the screen. It needs version 3.

Table: The calls of a TextGrid

| Call | What it does |
| --- | --- |
| `TextGrid.Put(column, row, text, colour)` | Writes the text from that place on, and leaves the colour behind it as it was. |
| `TextGrid.Put(column, row, text, colour, behind)` | The same, with the colour behind the letters. |
| `TextGrid.Fill(column, row, width, height, colour)` | Empties a block of places and gives it a colour. |
| `TextGrid.Clear(colour)` | Empties the whole sheet and gives it a colour. |
| `TextGrid.Scroll(rows)` | Moves every row up by that many. The new ones at the foot are empty. |
| `TextGrid.Present()` | Shows only whole sheets from then on, as a canvas's does. |
| `TextGrid.ClickX, TextGrid.ClickY` | The column and the row of the last click, for OnClick. |

Columns and rows are counted from 0, at the top left, and the colours are those of a canvas. What falls outside the sheet is not drawn.

```sgs Sheet.sgs
using System.*;
using System.UI.*;

namespace Drawing;

class Sheet : IScript {
    TextGrid sheet;
    int ticks = 0;

    public void OnInit() {
        sheet = new TextGrid(30, 8);
        sheet.Clear(15);
        sheet.Put(1, 1, "Bars in the store", 4);
        Window window = new Window("Sheet", 220, 110);
        window.Content = sheet;
        window.Show();
    }

    public void OnTick() {
        ticks = ticks + 1;
        if (ticks % 20 == 0) {
            sheet.Fill(1, 3, ticks / 20 % 28, 1, 13);
        }
    }

    public void OnDestroy() { }
}
```

This one draws a green bar that grows by one place a second.

## Items, Operations and components

{{table}} shows the items and the components.

Table: Items and components

| Widget | Makes | Members |
| --- | --- | --- |
| `ItemSlot` | `ItemSlot.new(), ItemSlot.new(item), ItemSlot.new(item, amount)` | `ItemSlot.Item, ItemSlot.Amount, ItemSlot.OnClick` |
| `ItemPicker` | `ItemPicker.new()` | `ItemPicker.Add(item), ItemPicker.Clear, ItemPicker.Count, ItemPicker.Selected, ItemPicker.Picked, ItemPicker.OnSelect` |
| `OperationView` | `OperationView.new()` | `OperationView.Show(OperationInfo), OperationView.Text, OperationView.State, OperationView.Done, OperationView.Total, OperationView.Computer` |
| `GenericComponent` | `GenericComponent.new(kind)` | `GenericComponent.Kind, GenericComponent.Data, GenericComponent.OnAction` |

An ItemSlot shows an item the way the game shows it, by its id, such as minecraft:iron_ingot. An ItemPicker shows a grid of the items you add, with a search line above it; ItemPicker.Picked is the id of the one the player picked. An OperationView shows one Operation as it stands, with its text, state, done and total amounts, and computer: hand it what Operations.Get gives ([](jsc:operations_library)), and hand it again to show how far it has gone.

A GenericComponent is a kind a mod adds, named by its id, as new GenericComponent("somemod:dial"). The mod draws it, and says what value it takes. Its Data is a copy of the value you give it, and OnAction gives you a ComponentAction, with its ComponentAction.Name and ComponentAction.Value. A component's value weighs at most 32 kilobytes (KB), nests at most 16 levels deep, and has at most 4,096 parts. In a game without that mod, a placeholder with the kind's name shows in its place.

## If something goes wrong

> [!PROBLEM] The program stops and says a canvas holds at most 4096 strokes.
> Everything you drew since the last Clear is still there. Clear the canvas before you draw the whole picture again.

> [!PROBLEM] The program stops and says there is no Canvas, or another of these widgets, on a screen of letters.
> The computer has no desktop and draws windows in text. Run the program on one with a desktop ([](jsc:windows_and_layout)).

> [!PROBLEM] An Image shows nothing.
> Check the path: the picture has to be a .pix file on the machine the program runs on.

> [!PROBLEM] The program stops and says a component holds values, not handlers.
> Give the component a value, and listen for its actions with OnAction.

> [!PROBLEM] The program stops and says the component's value weighs too much.
> Keep the value under 32 kilobytes (KB), or split it into several components.

> [!PROBLEM] The program stops and says a value that holds itself cannot be handed to a component.
> Build a value that does not contain itself.

> [!PROBLEM] The program stops and says this server keeps components that reach outside the game off.
> The kind shows something outside the game, such as a web address. Whoever runs the server turns such kinds on with outside_components, under [programs] in jscomputers-server.toml, and each player in their own game's settings.

> [!SEE] jsc:monitors, jsc:operations_catalogue
