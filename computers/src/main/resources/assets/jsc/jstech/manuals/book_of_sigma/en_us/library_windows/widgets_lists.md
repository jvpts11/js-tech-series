---
section: library_windows
order: 472
---
# Lists, choices, tables, trees and menus

These widgets hold many entries, and the player picks one. You add the entries one by one, and Selected tells your program which one is picked. Selected counts from 1 on all of them, so the first entry is number 1, and the number 0 means nothing is picked. The OnSelect event runs when the player picks another.

> [!DEFINE] Node
> An entry in a tree. A node can be the child of another node.

> [!DEFINE] Section
> A part of a status bar, with its own text.

{{table}} shows the lists and the choices.

Table: Lists and choices

| Widget | Makes | Members |
| --- | --- | --- |
| `ListBox` | `ListBox.new()` | `ListBox.Add(text), ListBox.Add(text, right text), ListBox.Clear, ListBox.Count, ListBox.Selected, ListBox.OnSelect` |
| `RadioGroup` | `RadioGroup.new()` | `RadioGroup.Add, RadioGroup.Clear, RadioGroup.Count, RadioGroup.Selected, RadioGroup.Across, RadioGroup.OnSelect` |
| `ComboBox` | `ComboBox.new()` | `ComboBox.Add, ComboBox.Clear, ComboBox.Count, ComboBox.Selected, ComboBox.OnSelect` |
| `TabView` | `TabView.new()` | `TabView.Add(title, page), TabView.Clear, TabView.Count, TabView.Selected, TabView.OnSelect` |

A ListBox is a list of rows, each with an optional second text at its right. A RadioGroup shows every choice at once, side by side; set RadioGroup.Across to false to stack them. A ComboBox is a drop-down, and shows only the picked one until the player opens it. A TabView holds a page for each tab, and a page is a widget: a row, a column or any other. The first page you add is the one shown first, and one is always shown. RadioGroup, ComboBox and TabView are version 2.

{{table}} shows the tables and the trees.

Table: Tables and trees

| Widget | Makes | Members |
| --- | --- | --- |
| `Table` | `Table.new()` | `Table.AddColumn, Table.AddRow, Table.AddItemRow, Table.Clear, Table.ClearColumns, Table.Cell, Table.Count, Table.Selected, Table.OnSelect` |
| `TreeView` | `TreeView.new()` | `TreeView.Add, TreeView.Clear, TreeView.NodeText, TreeView.Count, TreeView.Selected, TreeView.OnSelect` |

In a Table, Table.AddColumn(header) adds a column, and Table.AddRow takes one to four texts, or a list of texts for a longer row. Table.AddItemRow takes an item's id and then one to three texts, and shows the item's icon in the row's first cell, beside its first text; it is version 3. Table.Cell(row, column) gives the text in that place, both counted from 1. Table.Clear() takes the rows out and keeps the columns. Table.ClearColumns(), of version 3, takes both out, for a table that shows another answer with other columns.

In a TreeView, TreeView.Add(text) gives the number of the node it made, and TreeView.Add(text, parent) puts the new node under the node of that number. TreeView.NodeText gives the text of a node by its number. Table and TreeView are version 2.

These lines show what the network holds in a table, and the item the player picks under it:

```sgs Stock.sgs
using System.*;
using System.UI.*;
using System.Network.*;

namespace Stocking;

class Stock : IScript {
    Table items = new Table();
    Label picked = new Label("Pick an item");

    public void OnInit() {
        items.AddColumn("Item");
        items.AddColumn("Amount");
        foreach (StockInfo one in Network.Stock()) {
            if (items.Count == 1024) break;
            items.AddRow(one.Item, "" + one.Amount);
        }
        items.OnSelect += Show;
        Column page = new Column();
        page.Add(items, 1);
        page.Add(picked);
        Window window = new Window("Stock", 300, 200);
        window.Content = page;
        window.Show();
    }

    void Show() {
        if (items.Selected > 0) {
            picked.Text = items.Cell(items.Selected, 1);
        }
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

{{table}} shows the menus and the bars.

Table: Menus and bars

| Widget | Makes | Members |
| --- | --- | --- |
| `MenuBar` | `MenuBar.new()` | `MenuBar.Add(menu, entry), MenuBar.Clear, MenuBar.Picked, MenuBar.PickedMenu, MenuBar.OnPick` |
| `ContextMenu` | `ContextMenu.new(owner)` | `ContextMenu.Add, ContextMenu.Clear, ContextMenu.Picked, ContextMenu.OnPick` |
| `StatusBar` | `StatusBar.new(), StatusBar.new(text)` | `StatusBar.Text, StatusBar.Add, StatusBar.Clear` |
| `ToolBar` | `ToolBar.new()` | `ToolBar.Add(picture, word), ToolBar.Clear, ToolBar.Picked, ToolBar.OnPick` |

A MenuBar is the row of menus along the top of a window: MenuBar.Add("File", "Open") adds the entry Open to the menu File, and makes the menu if there is none. When the player picks an entry, OnPick runs, MenuBar.Picked is its text, and MenuBar.PickedMenu the menu it was in. A ContextMenu is made for a widget, and opens with the other mouse button on it, so you do not add it to a row or a column. A StatusBar is a line of text along the bottom, with a few sections at its right that StatusBar.Add puts there.

A ToolBar is a row of buttons, each with a picture and a word; you read the word of the one picked last in ToolBar.Picked, and ToolBar.OnPick is told when one is picked. The pictures are refresh, export, new, open, save, delete, cut, copy, paste, search and settings. ToolBar is version 3, and the other three version 2.

{{table}} shows the other widgets.

Table: Other widgets

| Widget | Makes | Members |
| --- | --- | --- |
| `TextArea` | `TextArea.new(), TextArea.new(text)` | `TextArea.Text, TextArea.Monospaced, TextArea.OnChange, TextArea.OnFocus` |
| `NumberBox` | `NumberBox.new(), NumberBox.new(least, most)` | `NumberBox.Value, NumberBox.Least, NumberBox.Most, NumberBox.Step, NumberBox.OnChange` |
| `Slider` | `Slider.new(), Slider.new(least, most)` | `Slider.Value, Slider.Least, Slider.Most, Slider.Step, Slider.OnChange` |
| `GroupBox` | `GroupBox.new(), GroupBox.new(text)` | `GroupBox.Text, GroupBox.Content` |
| `ScrollView` | `ScrollView.new()` | `ScrollView.Content` |

A TextArea is a box of several lines to type in. A NumberBox and a Slider hold a whole number between Least and Most, 0 and 100 unless you say otherwise, moved by Step at a time. A GroupBox is a frame with a caption around its Content, and a ScrollView holds a Content taller than its room, which the player scrolls. All five are version 2.

Each of them holds only so much. {{table}} shows how much.

Table: How much each widget holds

| Widget | Most |
| --- | --- |
| A list, a table, a tree or an item picker | 1,024 rows |
| A table | 8 columns |
| A menu | 64 entries |
| A tab view | 64 pages |
| A status bar | 4 sections |
| A TextArea | 4,096 characters |

## If something goes wrong

> [!PROBLEM] The program stops and says a list holds at most 1024 rows.
> Clear the list, or show fewer rows.

> [!PROBLEM] The program stops and says a menu holds at most 64 entries.
> Use fewer entries, or split them between two menus.

> [!PROBLEM] The program stops and says a tab view holds at most 64 pages.
> Show fewer pages, or put some of them in another window.

> [!PROBLEM] The program stops and says a table has at most 8 columns.
> Use 8 columns or fewer.

> [!PROBLEM] The program stops and says a status bar shows at most 4 sections.
> Use 4 sections or fewer.

> [!PROBLEM] The program stops and says there is no node with that number in this tree.
> Use a number that TreeView.Add gave you.

> [!PROBLEM] The program stops and says there is no row and column with those numbers in this table.
> Rows and columns count from 1, and Table.Count is the last row. Check Table.Selected against 0 first: it is 0 while nothing is picked.

> [!PROBLEM] The program stops and says a ContextMenu is not put in a window: it opens over one.
> Do not add the menu to a row, a column or a window. Making it for its widget is enough.

> [!SEE] jsc:widgets_basic, jsc:windows_and_layout
