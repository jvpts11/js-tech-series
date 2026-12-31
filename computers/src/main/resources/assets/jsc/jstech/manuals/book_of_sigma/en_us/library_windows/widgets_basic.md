---
section: library_windows
order: 471
---
# Labels, buttons, boxes and bars

A widget is one part of a window. The simplest ones show text, and the others take what the player types or clicks. You make one with new, as in new Button("Start"), set its values, and put it in a row, a column or a window ([](jsc:windows_and_layout)). Making a widget costs nothing. Changing a value that the player sees costs credits, see [](jsc:call_costs).

{{table}} shows the basic widgets.

Table: Basic widgets

| Widget | Makes | Values | Events |
| --- | --- | --- | --- |
| `Label` | `Label.new(), Label.new(text)` | `Label.Text, Label.Monospaced` | none |
| `Button` | `Button.new(), Button.new(text)` | `Button.Text` | `Button.OnClick` |
| `TextBox` | `TextBox.new(), TextBox.new(text)` | `TextBox.Text` | `TextBox.OnChange, TextBox.OnSubmit, TextBox.OnFocus` |
| `CheckBox` | `CheckBox.new(), CheckBox.new(text), CheckBox.new(text, checked)` | `CheckBox.Text, CheckBox.Checked` | `CheckBox.OnToggle` |
| `ProgressBar` | `ProgressBar.new(), ProgressBar.new(least, most)` | `ProgressBar.Value, ProgressBar.Least, ProgressBar.Most` | none |

A Label is a line of text, and a TextBox a line the player types in. TextBox.OnFocus, of version 3, runs when the player clicks or tabs into the box, so a window can say what it is for; a TextArea has it too. A CheckBox is a box to tick, and Checked is true while it is ticked. A ProgressBar fills from Least to Most as its Value grows, from 0 to 100 unless you say otherwise.

An event tells your program that something happened, and it comes with no argument: your method reads the widget to know what changed. OnChange runs as the player types, at most once a tick, and OnSubmit when the player presses [[Enter]] in the box.

These are the parts of a script that asks for a name and greets the player:

```sgs Greeter.sgs
using System.*;
using System.UI.*;

namespace Greeting;

class Greeter : IScript {
    TextBox name = new TextBox();
    CheckBox loud = new CheckBox("Out loud");
    Label said = new Label("Type your name and press Enter");

    public void OnInit() {
        name.OnSubmit += Greet;
        Column page = new Column();
        page.Add(name);
        page.Add(loud);
        page.Add(said);
        Window window = new Window("Greeter", 240, 120);
        window.Content = page;
        window.Show();
    }

    void Greet() {
        said.Text = "Hello, " + name.Text + (loud.Checked ? "!" : "");
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

A text box keeps at most 256 characters of text.

## If something goes wrong

> [!PROBLEM] The text box stops taking characters.
> It holds 256 of them. Shorten the text, or use a TextArea, which holds more ([](jsc:widgets_lists)).

> [!PROBLEM] The program does not react when the player presses Enter.
> Listen for OnSubmit, which runs when the player presses Enter in the box.

> [!PROBLEM] A click runs nothing.
> The event has no method yet. Add yours with +=, as in press.OnClick += Pressed;.

> [!SEE] jsc:windows_and_layout, jsc:widgets_lists
