---
section: library_windows
order: 470
---
# Windows, rows and columns

A window is a box on the desktop, with a title and one widget inside it. A program makes a Window, puts a widget in it, and shows it. The computer's own system draws it, so the same program looks like a Frames program on Frames and like a Linux one on Linux. The taskbar lists the open windows. The screens that show them are explained in [](jsc:monitors) and [](jsc:desktops).

Windows and widgets are in System.UI: write using System.UI.\*; at the top of the file. They are Sigma# only.

> [!DEFINE] Widget
> One part of a window, such as a button, a label or a list.

> [!DEFINE] Weight
> A row's or column's rule for sharing spare room among its widgets.

This program opens a window with a line of text and a button, and counts the clicks:

```sgs Counter.sgs
using System.*;
using System.UI.*;

namespace Counting;

class Counter : IScript {
    Window window;
    Label said;
    int clicks = 0;

    public void OnInit() {
        said = new Label("Not pressed yet");
        Button press = new Button("Press me");
        press.OnClick += Pressed;
        Row row = new Row();
        row.Add(said, 1);
        row.Add(press);
        window = new Window("Counter", 240, 100);
        window.Content = row;
        window.Show();
    }

    void Pressed() {
        clicks = clicks + 1;
        said.Text = "Pressed " + clicks + " times";
    }

    public void OnTick() { }

    public void OnDestroy() {
        window.Close();
    }
}
```

It is a script, a class that implements IScript, because a window needs its program running to answer a click ([](jsc:sigma_entry_points)). A program with a Main ends when its Main returns, and its windows go with it. A script goes on until the player closes its last window, or until you stop it.

{{table}} shows the members of Window.

Table: Window members

| Member | What it does |
| --- | --- |
| `Window.new(title, width, height)` | Makes a window with that title and size, written new Window("Counter", 240, 100). |
| `Window.Title` | The title on the window. |
| `Window.Content` | The widget the window holds. |
| `Window.Open` | True while the window is shown. |
| `Window.Show()` | Shows the window on the desktop and in the taskbar. |
| `Window.Close()` | Closes the window. |
| `Window.Add(widget, x, y, width, height)` | Places a widget at an exact place in the window. |
| `Window.OnClose` | The event that runs when the window closes. |
| `Window.RoomWidth, Window.RoomHeight` | How much room there is inside the window as it stands now. Version 3. |
| `Window.OnResize` | The event that runs when the player pulls the window to another size. Version 3. |
| `Window.OnKey(method)` | Runs the method with each key pressed in the window, by its number. Version 3. |
| `Window.IsDown(key)` | Yes or no: is that key held down now? Version 3. |

An event runs a method of yours when something happens. You add the method with +=, as press.OnClick += Pressed; does ([](jsc:sigma_delegates_events)).

## Keys in a window

OnKey hands your method the number of each key: a letter's own code, or one of the names in Keys, such as Keys.Left ([](jsc:system_screen_library)). It takes the method in brackets, not with +=.

```listing
window.OnKey(Pressed);

void Pressed(int key) {
    if (key == Keys.Left) { x = x - 1; }
}
```

For a game, where a key held down should go on working, ask Window.IsDown at every tick instead. A box of text that has the keyboard keeps the keys for itself. [[Esc]] and the keys pressed with [[Ctrl]] or [[Alt]] stay with the desktop, and never reach the program.

## A window and its room

A screen may have less room than you asked for: a desktop is about 512 by 280 at its usual size, and a player can make a window smaller. A window that is taller than the desktop opens as tall as it can, and scrolls. A program that would rather fit in reads Window.RoomWidth and Window.RoomHeight, and does it again at OnResize.

When an error stops a program, its window stays open and says so, with the error, in the words of the computer's own system. The button on it closes the window.

## Rows and columns

A window holds one widget, so to show more than one you put them in a row or a column, and give that to the window. A row puts its widgets side by side, and a column stacks them. A row or a column can hold others, which is how you lay out a whole window.

{{table}} shows the members of Row and Column.

Table: Row and Column members

| Member | What it does |
| --- | --- |
| `Row.new()` | Makes an empty row. Column.new() makes an empty column. |
| `Row.Add(widget)` | Adds a widget at its own size. |
| `Row.Add(widget, weight)` | Adds a widget that shares the room left over, by its weight (1 or more). |
| `Row.Spacing` | The gap between the widgets, 4 by default. |
| `Row.Clear()` | Removes the widgets from the row. |
| `Column.Add` | The same as Row.Add, for a column. |
| `Column.Spacing` | The same as Row.Spacing, for a column. |
| `Column.Clear()` | Removes the widgets from the column. |

In the program above the text has a weight of 1 and the button has none, so the button keeps its own size and the text takes the rest of the row.

MessageBox.Show(title, text) opens a window the machine makes for a title and one line of text.

## Widgets in general

Every widget has Widget.Visible and Widget.Enabled, which are true or false, and Widget.Width and Widget.Height, which are whole numbers. A width or height of 0 takes what the widget needs. Any other value stays between 8 and the most the window allows.

{{table}} shows how much a program can open and hold:

Table: Limits of windows and widgets

| Thing | Most |
| --- | --- |
| Open windows for one program | 8 |
| Widgets in a window, counting those in rows and columns | 256 |
| Widgets in one row or column | 256 |
| Window width | 60 to 640, 240 by default |
| Window height | 60 to 360, 160 by default |

## On a computer with no desktop

A computer that starts in its terminal alone, such as one with MC-DOS, draws a program's windows there in letters: the window in a double frame, its menu bar along the top. You press [[Tab]] to go from widget to widget, the arrows to move inside one, [[Enter]] or [[Space]] to press it, [[F10]] for the menu bar and [[Esc]] to close what is open. Pictures, charts, items and canvases cannot be drawn in letters, so a program that makes one there stops and says so.

## If something goes wrong

> [!PROBLEM] The window flashes and is gone, or never seems to open.
> The program has a Main, and it ended. Write it as a script, as the program above.

> [!PROBLEM] The program stops and says this computer has no desktop to open a window on.
> The program runs on a server in a rack, or the computer has no system yet. Run it on a computer with a desktop.

> [!PROBLEM] The program stops and says a program may have 8 windows open at once.
> Close a window you no longer need with Window.Close(), before you show another.

> [!PROBLEM] The program stops and says a window holds at most 256 widgets.
> Use fewer widgets. Widgets inside rows and columns count too.

> [!PROBLEM] The program stops and says a row or a column cannot hold itself.
> Do not put a row or a column inside itself, or inside a row or column that it holds.

> [!PROBLEM] The program stops and says a widget cannot hold itself.
> Give each widget one place in the window, and never put it inside itself.

> [!PROBLEM] The program stops and says a dialog opens over a window that is open.
> Show the window first, then open the dialog over it.

> [!PROBLEM] The program stops and says this window already has a dialog open over it.
> Close the open dialog first, then open the next one.

> [!PROBLEM] The program stops and says a value is not a program's to write.
> Some values only tell you something, such as Window.Open, a list's Count and a menu's Picked. Read them, and change the widget with its other members.

> [!PROBLEM] The program stops and says "a <kind> component does not take that value".
> Check the kind of widget. Each kind takes only its own values.

> [!SEE] jsc:monitors, jsc:desktops, jsc:widgets_basic
