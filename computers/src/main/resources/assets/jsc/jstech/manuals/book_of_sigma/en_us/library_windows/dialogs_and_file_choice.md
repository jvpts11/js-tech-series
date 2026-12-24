---
section: library_windows
order: 474
---
# Dialogs: picking a file to open or save

A dialog is a small window that asks the player something. It opens over another window, its owner window, and it closes when the player answers it.

These two are the system's own dialogs, the ones its programs open files with. Your program makes the dialog, shows it over a window that is open, and goes on. When the player picks a file, OnChoose runs, and there you read the path from the dialog. The dialog only picks the file: you read it or write it yourself ([](jsc:files_and_file_handles)).

> [!DEFINE] Dialog
> A small window that asks the player something, and opens over another window.

> [!DEFINE] Owner window
> The window a dialog sits over.

{{table}} shows the members of the dialogs.

Table: Dialog members

| Member | What it does |
| --- | --- |
| `OpenFileDialog.new(), OpenFileDialog.new(title)` | Makes a dialog that asks the player to open a file. Version 2. |
| `SaveFileDialog.new(), SaveFileDialog.new(title)` | Makes a dialog that asks the player where to save a file. Version 2. |
| `OpenFileDialog.Title, SaveFileDialog.Title` | The title of the dialog. |
| `OpenFileDialog.Path, SaveFileDialog.Path` | The path the player picked. Set it before you show the dialog, to say where it starts. |
| `OpenFileDialog.Filter, SaveFileDialog.Filter` | The kinds of file it lists, such as "\*.txt;\*.log". Every file, when you leave it empty. |
| `OpenFileDialog.Show(owner), SaveFileDialog.Show(owner)` | Shows the dialog over the owner window. |
| `SaveFileDialog.Name` | The file name the dialog suggests. |
| `OpenFileDialog.OnChoose, SaveFileDialog.OnChoose` | The event that runs when the player chooses a file. |
| `OpenFileDialog.OnCancel, SaveFileDialog.OnCancel` | The event that runs when the player cancels. |
| `MessageBox.Show(title, text)` | A window with a title and one line of text. It asks nothing, so it needs no owner. |

A window holds one dialog at a time.

This program opens a text file the player picks, and shows how long it is:

```sgs Opener.sgs
using System.*;
using System.IO.*;
using System.UI.*;

namespace Opening;

class Opener : IScript {
    Window window = new Window("Opener", 240, 90);
    OpenFileDialog dialog = new OpenFileDialog("Pick a text");
    Label said = new Label("No file yet");

    public void OnInit() {
        Button open = new Button("Open...");
        open.OnClick += Ask;
        dialog.Filter = "*.txt";
        dialog.OnChoose += Read;
        Row row = new Row();
        row.Add(said, 1);
        row.Add(open);
        window.Content = row;
        window.Show();
    }

    void Ask() { dialog.Show(window); }

    void Read() {
        string text;
        said.Text = File.TryRead(dialog.Path, out text) ? dialog.Path + ": " + text.Length : "Cannot read it";
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

## If something goes wrong

> [!PROBLEM] The program stops and says "a dialog opens over a window that is open", because the owner window is not open.
> Show the owner window first, then open the dialog over it.

> [!PROBLEM] The program stops and says this window already has a dialog open over it.
> Close the open dialog first, then open the next one.

> [!PROBLEM] Path is empty right after Show.
> Show does not wait for the answer. Read Path in the method you gave to OnChoose.

> [!SEE] jsc:monitors, jsc:windows_and_layout
