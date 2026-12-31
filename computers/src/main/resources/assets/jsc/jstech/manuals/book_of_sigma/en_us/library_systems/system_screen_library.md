---
section: library_systems
order: 476
---
# Boot, Panic, Screen and Input

With these you draw your system's pages: the page it shows while it comes up, the page it shows when it goes down, and its own text screen. They are types of System.OS, for a system you wrote ([](jsc:system_os_library)): write using System.OS.\*; at the top of the file. Only the system itself, process 1, draws its boot and panic pages; its services may write on the screen too.

{{table}} shows the members of Boot:

Table: Boot members

| Member | What it does |
| --- | --- |
| `Boot.Logo(path)` | Shows a picture from the disk in the middle of the boot page, a .pix file as Paint saves it. |
| `Boot.Line(text)` | Writes the line under the progress bar. |
| `Boot.Progress(percent)` | Fills the progress bar, from 0 to 100 percent (%). |
| `Boot.Done()` | Says the system is up, which ends the boot page. A system that never calls it stays on that page. |

The page your system shows when it goes down is drawn with these members:

Table: Panic members

| Member | What it does |
| --- | --- |
| `Panic.Halt(message)` | Brings the machine down on the panic page, with that message at the top. |
| `Panic.Page(kind)` | The look of the panic page: blue, red, console or own. |
| `Panic.Colours(background, text)` | The colours of your own panic page, each written #RRGGBB or by one of the 16 names. The boot page wears them too. |
| `Panic.RebootAfter(seconds)` | Restarts the machine that many seconds after it goes down. With none, the page stays until you restart the machine. |

An error your code does not catch brings the system down on the same page, with the error and its line. So choose the page's look in OnBoot, before anything can go wrong.

Your system writes on its own text screen with these members:

Table: Screen members

| Member | What it does |
| --- | --- |
| `Screen.Write(text), Screen.WriteLine(text)` | Writes on the system's text screen, the second one ending the line. |
| `Screen.Clear()` | Clears the screen, and puts the cursor in its top left corner. |
| `Screen.Cursor(column, row)` | Moves the cursor. Columns and rows count from 0. |
| `Screen.Colours(text, background)` | The colours of what is written next: one of the 16 named colours, or #RRGGBB. |
| `Screen.Columns, Screen.Rows` | The size of the screen: 80 columns by 25 rows. |

The named colours are black, blue, green, cyan, red, magenta, brown, lightgray, darkgray, lightblue, lightgreen, lightcyan, lightred, lightmagenta, yellow and white.

What is typed, and where the mouse goes, come to your system's OnInput in an InputEvent. These members read it, and hand the keyboard to a program:

Table: Input members

| Member | What it does |
| --- | --- |
| `Input.Focus(process)` | Hands what is typed to that program, a line at a time. Hand it back with Processes.Current. |
| `InputEvent.Kind` | key, char, move or click. |
| `InputEvent.Key, InputEvent.Char` | The key pressed, as its code, for a key; and the letter typed, for a char. Compare the code with the names in Keys. |
| `InputEvent.X, InputEvent.Y, InputEvent.Button` | Where the mouse is, in columns and rows, and the button clicked: 0 for the left one, 1 for the right one. |

The text screen is shown when the system's shell is its own and it starts no desktop. A system with no text driver has no screen, so what it writes goes nowhere.

These lines, in a system's OnInput, write what is typed on the screen:

```sgs Echo.sgs
if (e.Kind == "char") {
    Screen.Colours("lightgreen", "black");
    Screen.Write(e.Char);
}
```

A key that writes a letter sends two events: a key, with its code, and a char, with the letter. Enter, Backspace and the arrows write nothing, so they send only the key. Keys names their codes, from version 3 of Sigma#:

Table: The keys and their codes

| Name | Code |
| --- | --- |
| `Keys.Space, Keys.Escape` | 32 and 256. |
| `Keys.Enter, Keys.Tab, Keys.Backspace` | 257, 258 and 259. |
| `Keys.Insert, Keys.Delete` | 260 and 261. |
| `Keys.Right, Keys.Left, Keys.Down, Keys.Up` | 262 to 265, in that order. |
| `Keys.PageUp, Keys.PageDown, Keys.Home, Keys.End` | 266 to 269, in that order. |
| `Keys.F1, Keys.F2, Keys.F3, Keys.F4, Keys.F5, Keys.F6` | 290 to 295, in that order. |
| `Keys.F7, Keys.F8, Keys.F9, Keys.F10, Keys.F11, Keys.F12` | 296 to 301, in that order. |

With them a system reads a whole line. This one keeps what is typed on the last row of the screen, takes the last letter back at Backspace, and answers at Enter:

```sgs Prompt.sgs
string line = "";

public void OnInput(InputEvent e) {
    if (e.Kind == "char") {
        line = line + e.Char;
    } else if (e.Kind == "key" && e.Key == Keys.Backspace && line.Length > 0) {
        line = line.Substring(0, line.Length - 1);
    } else if (e.Kind == "key" && e.Key == Keys.Enter) {
        Screen.Cursor(0, 0);
        Screen.WriteLine("You wrote " + line + ".");
        line = "";
    }
    Show();
}

void Show() {
    Screen.Cursor(0, Screen.Rows - 1);
    Screen.Write("> " + line + " ");
    Screen.Cursor(line.Length + 2, Screen.Rows - 1);
}
```

## If something goes wrong

> [!PROBLEM] The program stops and says Boot.Line answers only to the system itself.
> Call Boot, Panic and Desktop.Start from the system's own class, not from a service.

> [!PROBLEM] The program stops and says one of two words is not a colour.
> Write one of the sixteen names, or a colour as #RRGGBB, such as "#1B2230".

> [!PROBLEM] What the system writes on its screen never shows.
> Its shell is not own, a desktop is up, or its kernel has no text driver. Choose Shell("own"), and name text in Drivers.

> [!SEE] jsc:system_os_library, jsc:system_processes_library
