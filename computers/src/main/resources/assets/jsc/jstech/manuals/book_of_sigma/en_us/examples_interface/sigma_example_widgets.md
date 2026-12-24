---
section: examples_interface
order: 514
---
# Widgets

This example shows the rest of the widgets: text areas and number boxes, choices, tabs, tables, trees, menus, status bars, pictures, charts, logs, file dialogs, item slots, operations and components that a mod adds. It builds one window with four tabs, and every widget answers when you use it.

Widgets have events such as OnChange, OnSelect and OnPick. Each one names a method of yours, the handler, which is called when the player acts. Here the handlers say what happened in the status bar along the bottom.

## The program

```sgs Widgets.sgs
using System.*;
using System.IO.*;
using System.UI.*;
using System.Network.*;
using System.Operations.*;
namespace Corpus;
class WidgetsCorpus : IScript {
    Window window;
    MenuBar bar;
    StatusBar status;
    TextArea notes;
    NumberBox copies;
    Slider speed;
    RadioGroup radios;
    ComboBox combo;
    Table table;
    ContextMenu menu;
    TreeView tree;
    Chart chart;
    LogView log;
    ItemPicker picker;
    ItemSlot slot;
    OpenFileDialog opener;
    SaveFileDialog saver;

    public void OnInit() {
        window = new Window("Widgets", 360, 260);
        bar = new MenuBar();
        bar.Add("File", "Open");
        bar.Add("File", "Save");
        bar.OnPick += MenuPicked;
        status = new StatusBar("Ready");
        status.Add("12:30");

        TabView tabs = new TabView();
        tabs.Add("Controls", Controls());
        tabs.Add("Lists", Lists());
        tabs.Add("Pictures", Pictures());
        tabs.Add("Items", Items());
        tabs.Selected = 1;

        opener = new OpenFileDialog("Open");
        opener.Path = "/";
        opener.Filter = "*.txt";
        opener.OnChoose += Opened;
        opener.OnCancel += Cancelled;
        saver = new SaveFileDialog("Save");
        saver.Path = "/";
        saver.Filter = "*.txt";
        saver.Name = "a.txt";
        saver.OnChoose += Saved;
        saver.OnCancel += Cancelled;

        Column column = new Column();
        column.Add(bar);
        column.Add(tabs, 1);
        column.Add(status);
        window.Content = column;
        window.Show();
    }

    public void OnTick() {
    }

    public void OnDestroy() {
        window.Close();
    }

    Widget Controls() {
        copies = new NumberBox(1, 9);
        copies.Value = 3;
        copies.Step = 1;
        copies.OnChange += Changed;
        speed = new Slider(0, 100);
        speed.Value = 50;
        speed.Step = 5;
        speed.OnChange += Changed;
        radios = new RadioGroup();
        radios.Add("Fast");
        radios.Add("Slow");
        radios.Selected = 1;
        radios.Across = true;
        radios.OnSelect += Changed;
        combo = new ComboBox();
        combo.Add("Legacy");
        combo.Add("Standard");
        combo.Selected = 1;
        combo.OnSelect += Changed;
        notes = new TextArea("notes");
        GroupBox group = new GroupBox("Notes");
        group.Content = notes;
        Column page = new Column();
        page.Add(copies);
        page.Add(speed);
        page.Add(radios);
        page.Add(combo);
        page.Add(group, 1);
        return page;
    }

    Widget Lists() {
        table = new Table();
        table.AddColumn("Name");
        table.AddColumn("Count");
        table.AddRow("iron", "64");
        table.AddRow("coal", "12");
        table.OnSelect += RowPicked;
        menu = new ContextMenu(table);
        menu.Add("Rename");
        menu.OnPick += Renamed;
        tree = new TreeView();
        int top = tree.Add("This PC");
        int disk = tree.Add("C:", top);
        tree.Selected = disk;
        tree.OnSelect += NodePicked;
        Column page = new Column();
        page.Add(table, 1);
        page.Add(tree, 1);
        return page;
    }

    Widget Pictures() {
        Image photo = new Image("/photo.pix");
        chart = new Chart(0, 100);
        chart.Text = "Speed";
        log = new LogView();
        log.Add("10:14 INFO started");
        Column page = new Column();
        page.Add(photo);
        page.Add(chart, 1);
        page.Add(log, 1);
        ScrollView scroll = new ScrollView();
        scroll.Content = page;
        return scroll;
    }

    Widget Items() {
        slot = new ItemSlot("minecraft:diamond", 64);
        picker = new ItemPicker();
        picker.Add("minecraft:diamond");
        picker.Add("minecraft:iron_ingot");
        picker.OnSelect += ItemPicked;
        OperationView view = new OperationView();
        view.Text = "SELECT 64 diamond";
        view.State = "PROCESSING";
        view.Done = 3;
        view.Total = 5;
        if (Network.Online) {
            foreach (OperationInfo running in Operations.List()) {
                view.Show(running);
            }
        }
        GenericComponent dial = new GenericComponent("corpus:dial");
        dial.Data = 5;
        dial.OnAction(Acted);
        Column page = new Column();
        page.Add(slot);
        page.Add(picker, 1);
        page.Add(view);
        page.Add(dial);
        return page;
    }

    void MenuPicked() {
        status.Text = bar.PickedMenu + ", " + bar.Picked;
        if (bar.Picked == "Open") {
            opener.Show(window);
        } else {
            saver.Show(window);
        }
    }

    void Opened() {
        notes.Text = File.Read(opener.Path);
    }

    void Saved() {
        File.Write(saver.Path, notes.Text);
    }

    void Cancelled() {
        status.Text = "No file chosen";
    }

    void Changed() {
        chart.Add(speed.Value);
        status.Text = "" + copies.Value + ", " + speed.Value + ", " + radios.Selected + ", " + combo.Selected;
    }

    void RowPicked() {
        if (table.Selected > 0) {
            status.Text = table.Cell(table.Selected, 1);
        }
    }

    void Renamed() {
        log.Add("10:15 INFO " + menu.Picked);
    }

    void NodePicked() {
        if (tree.Selected > 0) {
            status.Text = tree.NodeText(tree.Selected);
        }
    }

    void ItemPicked() {
        slot.Item = picker.Picked;
        slot.Amount = 1;
    }

    void Acted(ComponentAction action) {
        status.Text = action.Name + ": " + action.Value;
    }
}
```

It needs a desktop, and nothing else. It is a script, so its window stays until you close it. Move the slider, and its value shows in the status bar and joins the chart in the Pictures tab. Pick Save in the File menu, and a dialog asks where to write the notes. The picture shows only when there is a /photo.pix on the disk, a picture the system's paint program saved, and the Operation is a made-up one until the network has a real one running.

Some widgets draw pictures, charts, items or components. A machine with only its terminal cannot draw them, so making one there stops the program, and the message says so.

## The widgets

Table: Widgets and what they do

| Widget | What it does |
| --- | --- |
| `TextArea` | A box for several lines of text. OnChange runs when its text changes. |
| `NumberBox, Slider` | A whole number between a least and a most, moved a step at a time. |
| `RadioGroup` | A set of choices, one of which is picked. Selected is the picked choice, counted from 1, and 0 for none. |
| `ComboBox` | A box with a list of choices. Selected is the picked choice. |
| `GroupBox` | A box with a caption, and a widget inside it. |
| `TabView` | Tabs, each with a title and a widget. The first one added shows first. |
| `ScrollView` | Shows a widget that is taller than its room, and the player scrolls it. |
| `Table` | Rows and columns of text. Cell gives the text in one cell, both counted from 1. A table holds at most 8 columns. |
| `TreeView` | A tree of text. Add gives back the number of the new node, which the next Add takes to hang one under it. NodeText gives a node's text. |
| `MenuBar` | A bar of menus with entries. Picked and PickedMenu tell what the player picked. |
| `ContextMenu` | A menu that opens on its widget when the player clicks it with the other button. |
| `StatusBar` | A line of text, with a few sections at its right. |
| `Image` | A picture read from the machine's disk, as the paint program saves it. |
| `Chart` | A line drawn through the numbers added to it, between a least and a most. It keeps the newest 120 numbers. |
| `LogView` | Lines one under another, the newest at the bottom. A line with WARN or ERROR is picked out. |
| `OpenFileDialog, SaveFileDialog` | A dialog in which the player chooses a file. Show opens it over a window that is open, and Path holds the answer when OnChoose runs. |
| `ItemSlot` | One slot that holds an item, shown by its item id and how many. |
| `ItemPicker` | A grid of items with a search line above it. The player picks one, and Picked gives its id. |
| `OperationView` | Shows an Operation: its text, its state, how much is done, and its computer. |
| `GenericComponent` | A widget that a mod adds, named by an id such as corpus:dial. OnAction runs when it acts. Without that mod, a placeholder with the id shows in its place. |

> [!DEFINE] Event
> Something that happens, such as a click or a change, which a method can answer.

> [!DEFINE] Generic component
> A widget that a mod adds, identified by its own id, such as mod:name.

> [!DEFINE] Item id
> The name of an item in the game, such as minecraft:diamond.

## If something goes wrong

> [!PROBLEM] A picture, a chart, an item slot or a component is made on a machine with only its terminal, and the program stops.
> Run the program on a machine that draws its windows, not only its terminal.

> [!PROBLEM] A second dialog is shown while one is up, and the program stops with "this window already has a dialog open over it".
> Show a dialog from a handler, such as a button's or a menu's, and not two in a row.

> [!PROBLEM] A window holds more than 256 widgets, and the program stops with "a window holds at most 256 widgets, counting the ones inside rows and columns".
> Put fewer widgets in the window, and count the ones inside rows and columns.

> [!PROBLEM] A table gets more than 8 columns, and the program stops with "a table has at most 8 columns".
> Use at most 8 columns in a table.

> [!PROBLEM] A menu gets more than 64 entries, and the program stops with "a menu holds at most 64 entries".
> Keep each menu to 64 entries or fewer.

> [!PROBLEM] A list gets more than 1024 rows, and the program stops with "a list holds at most 1024 rows".
> Keep each list to 1024 rows or fewer.

> [!SEE] jsc:sigma_example_windows, jsc:operations, jsc:soundfoundry, jsc:sigma_library
