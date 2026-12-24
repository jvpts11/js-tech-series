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
| `Canvas` | `Canvas.new(), Canvas.new(width, height)` | `Canvas.Clear(colour), Canvas.FillRect, Canvas.DrawLine, Canvas.DrawText, Canvas.SetPixel, Canvas.ClickX, Canvas.ClickY, Canvas.OnClick` |
| `Image` | `Image.new(), Image.new(path)` | `Image.Path` |
| `Chart` | `Chart.new(), Chart.new(least, most)` | `Chart.Text, Chart.Least, Chart.Most, Chart.Add(number), Chart.Clear, Chart.Count` |
| `LogView` | `LogView.new()` | `LogView.Add(text), LogView.Clear, LogView.Count` |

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
