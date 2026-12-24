---
section: examples_interface
order: 513
---
# Windows

A window is a box on the desktop, with a title. This example opens one, puts a row and a column of widgets in it, and answers what you do there. A widget is a piece of a window, such as a label, a button or a box to type in. You make a window with a title, a width and a height.

The machine's own system draws the widgets, so the same program looks like the system it runs under. The program is a script, so it stays up and answers your clicks. A program with a Main would end at once, and its window with it ([](jsc:windows_and_layout)).

## The program

```sgs Ui.sgs
using System.*;
using System.IO.*;
using System.UI.*;
namespace Corpus;
class UiCorpus : IScript {
    Window window;
    Label said;
    TextBox box;
    CheckBox check;
    ProgressBar bar;
    ListBox lines;
    Canvas canvas;

    public void OnInit() {
        window = new Window("Corpus", 300, 260);
        said = new Label("name");
        Button more = new Button("Add");
        more.OnClick += Added;
        Button none = new Button("Clear");
        none.Width = 40;
        none.OnClick += Cleared;
        Row row = new Row();
        row.Spacing = 2;
        row.Add(said, 1);
        row.Add(more);
        row.Add(none);

        box = new TextBox("iron");
        box.OnChange += Typed;
        box.OnSubmit += Added;

        check = new CheckBox("say it", true);
        check.OnToggle += Ticked;

        bar = new ProgressBar(0, 10);

        lines = new ListBox();
        lines.Add("one");
        lines.Add("two", "second");
        lines.Selected = 1;
        lines.OnSelect += Picked;
        bar.Value = lines.Count;

        canvas = new Canvas(100, 50);
        canvas.Clear(0);
        canvas.FillRect(0, 0, 10, 10, 1);
        canvas.DrawLine(0, 0, 10, 10, 2);
        canvas.DrawText("hi", 20, 10, 15);
        canvas.SetPixel(50, 25, 4);
        canvas.OnClick += Drawn;

        Column column = new Column();
        column.Spacing = 2;
        column.Add(row);
        column.Add(box);
        column.Add(check);
        column.Add(bar);
        column.Add(lines, 1);
        column.Add(canvas);
        window.Content = column;
        window.OnClose += Closed;
        window.Show();
        MessageBox.Show("Corpus", "The window is open.");
    }

    public void OnTick() {
    }

    public void OnDestroy() {
        window.Close();
    }

    void Typed() {
        said.Text = box.Text;
    }

    void Added() {
        lines.Add(box.Text);
        bar.Value = lines.Count;
        if (check.Checked) {
            Console.PrintLine("added " + box.Text);
        }
    }

    void Cleared() {
        lines.Clear();
        bar.Value = 0;
    }

    void Ticked() {
        said.Enabled = check.Checked;
    }

    void Picked() {
        said.Text = "line " + lines.Selected;
    }

    void Drawn() {
        canvas.SetPixel(canvas.ClickX, canvas.ClickY, 15);
    }

    void Closed() {
        Console.PrintLine("closed");
    }
}
```

It needs a desktop, and nothing else. Run it, and a window called Corpus opens, with a message box over it. Type in the box, and the label beside the buttons follows you. Press Add, and your text joins the list while the bar grows. Click on the canvas, and a dot appears where you clicked. Closing the last of its windows ends the program.

## What the lines do

Table: Lines of the program

| Line | What it does |
| --- | --- |
| `class UiCorpus : IScript` | Makes the program a script: OnInit runs once, OnTick every tick, and OnDestroy when it is stopped. |
| `Window window; Label said;` | Keep the window and the widgets in fields, so the handlers can reach them later. |
| `new Window("Corpus", 300, 260)` | Makes a window with the title Corpus, a width of 300 and a height of 260. |
| `new Row(), new Column(), Spacing` | A row lines its widgets up across, and a column lines them up down. Spacing sets the room between them. |
| `new Label("name"), said.Text` | A label shows a text. Writing its Text changes what it shows. |
| `new Button("Add"), OnClick` | A button with a text on it. OnClick names the method called when the player clicks it. |
| `none.Width = 40;` | Sets how wide the widget is. Width and Height work on any widget. |
| `new TextBox("iron"), OnChange, OnSubmit` | A box to type in. OnChange runs when its text changes, and OnSubmit when the player presses Enter in it. |
| `new CheckBox("say it", true), Checked` | A tick box with a text. Checked says whether it is ticked, and OnToggle runs when that changes. |
| `new ProgressBar(0, 10), Value` | A bar that shows a value between a least and a most. |
| `ListBox: Add, Selected, OnSelect` | A list of lines, each with a second text at its right if you give one. Selected is the chosen line, counted from 1, and OnSelect runs when one is picked. |
| `new Canvas(100, 50), Clear, FillRect, DrawLine` | An area to draw on, 100 wide and 50 high. Each drawing call paints one shape or text in a colour from 0 to 15. |
| `DrawText, SetPixel, ClickX, ClickY` | Draw a text or one point. ClickX and ClickY give where the player last clicked. |
| `row.Add(said, 1)` | Adds the label with a weight of 1, which takes a share of the room left over. The buttons keep their own size. |
| `window.Content = column;` | Makes the column the main content of the window. |
| `window.OnClose` | Names the method called when the window closes. |
| `window.Show()` | Opens the window on the desktop and its taskbar. |
| `MessageBox.Show(...)` | Shows a small box with a title and a line of text. |
| `window.Close()` | Closes the window, here when the program is stopped. |
| `said.Enabled = check.Checked;` | Greys the label out, or brings it back. Enabled and Visible work on any widget. |

One thing is not in the program: window.Add(widget, x, y, width, height) places a widget at an exact place, in place of the rows and columns.

> [!DEFINE] Window
> A box on the desktop, with a title and widgets inside it.

> [!DEFINE] Row
> A box that lines up its widgets across, one after another.

> [!DEFINE] Column
> A box that lines up its widgets down, one under another.

> [!DEFINE] Weight
> A number that gives a widget a share of the room left over. Only widgets with a weight share that room.

> [!DEFINE] Canvas
> A blank area that a program draws on, with shapes, lines and text.

> [!DEFINE] Handler
> A method that the program names, and that is called when something happens.

## If something goes wrong

> [!PROBLEM] The program stops with "this computer has no desktop to open a window on", or says there is no Canvas on a screen of letters.
> Run it on a computer whose system has a desktop.

> [!PROBLEM] A window holds more than 256 widgets, counting the ones inside rows and columns, and the program stops with "a window holds at most 256 widgets, counting the ones inside rows and columns".
> Put fewer widgets in the window. Widgets inside rows and columns count too, so remove some of those as well.

> [!PROBLEM] A row or a column holds more than 256 widgets, and the program stops with "a row or a column holds at most 256 widgets".
> Split the widgets between two rows or two columns.

> [!PROBLEM] A widget is put inside itself, and the program stops with "a widget cannot hold itself or a widget it is inside".
> Put each widget in one place only, and never inside itself.

> [!PROBLEM] A canvas gets more than 4,096 strokes, and the program stops with "a canvas holds at most 4096 strokes".
> Clear the canvas before you draw it again: the strokes under the new ones still count.

> [!SEE] jsc:sigma_example_widgets, jsc:sigma_library
