---
section: library_windows
order: 475
---
# Phone apps

An app for a portable is a Sigma# program that brings the phone library in, with using Phone.\*; at the top of the file. You write pages, and each page says what its screen shows. The portable draws it in the look of its own system. You write and try the app on a computer, in Virtual Studio, and [](jsc:phone_apps_made) takes you from the new project to the store. This page is about the code. Phone apps came with Sigma# 3.

> [!DEFINE] Page
> One screen of an app: a class that stands on `Page`. The app opens on the page called `MainPage`.

```sgs MainPage.sgs
using System.Collections.*;
using Phone.*;

namespace OreFinder;

public class MainPage : Page {
    List<Vein> found = new List<Vein>();

    public override void Build(Screen s) {
        s.Title("Ore Finder");
        s.Button("Look around", Look);
        foreach (Vein vein in found) s.Row(vein.Ore, vein.Distance + " m " + vein.Direction);
    }

    void Look() {
        found = Veins.Around(Location.Ask(), 48);
        Rebuild();
    }
}
```

## Pages

Build says what the page shows, part under part from the top. {{table}} shows what a page has:

Table: What a page has

| Member | What it does |
| --- | --- |
| `Build(Screen s)` | Yours to write: says what the page shows. |
| `OnOpen()`, `OnClose()`, `OnTick()` | Yours to write if you need them: run once as the page opens, once as it closes, and on every tick while it is the one on the screen. |
| `Rebuild()` | Runs Build again, once what the page shows has changed. |
| `Open(page)` | Puts another page over this one. Open(new Details()) opens a page of yours called Details. |
| `Back()` | Takes this page away; the portable's own Back does the same. On the last page it closes the app. |

## The parts of a screen

{{table}} shows the parts a Screen takes. Where a part is handed a method of yours, such as pressed or changed, the method runs when the player touches it; a changed method is given the new value.

Table: The parts of a Screen

| Call | What it shows |
| --- | --- |
| `Title(text)` | The page's name, over it. |
| `Text(text)` | A paragraph. |
| `Section(heading)` | What follows goes under this heading. |
| `Row(name)`, `Row(name, value)`, `Row(name, tapped)`, `Row(name, value, tapped)` | A row of a list. Rows one after another make one list. |
| `Button(label, pressed)` | A button. |
| `Field(label, value, changed)` | A line to type in. |
| `Toggle(label, on, changed)`, `Slider(label, least, most, value, changed)`, `Choice(options, picked, changed)` | A switch, a slider, and one of several, counted from 0. |
| `Meter(value, most)`, `Chart(points)` | A bar that fills, and a line of values. |
| `Image(file)`, `Photo(photo)`, `Item(id, amount)` | A picture of the project, a .pix file, by its name; a picture of the camera; and an item. |
| `Canvas(width, height)`, `Canvas(width, height, touched)` | A place to draw on freely, for a game. It gives a Canvas, the same one each time the page is built. |

A Canvas draws with these calls, in the 16 colours of any canvas ([](jsc:widgets_pictures_and_data)). The touched method is given a Touch, whose X and Y are where the finger was.

Table: The calls of a Canvas

| Call | What it draws |
| --- | --- |
| `Clear(colour)` | The whole canvas in one colour. |
| `Rect(x, y, width, height, colour)`, `Line(x, y, toX, toY, colour)` | A filled rectangle, and a line. |
| `Text(text, x, y, colour)`, `Dot(x, y, colour)` | A text, and one pixel. |

## What the portable gives

{{table}} shows what the portable gives an app.

Table: What the portable gives

| Call | What it gives |
| --- | --- |
| `Location.Ask()` | A Place, with X, Y, Z, Dimension, Biome and DistanceTo(place): where the portable is, or null when it may not say. |
| `Veins.Around(place, range)` | The veins within that many blocks, 64 at most, the nearest first. Each is a Vein with its Ore, its Distance in blocks, its Direction, such as NE, and its Strength, from 1 to 5. |
| `Camera.Take()` | Opens the camera and waits for a Photo, with its Number, Width and Height. It gives null when none was taken. |
| `Notifications.Send(title, text)` | An alert among the portable's own. |
| `Storage.Get(key, otherwise)`, `Storage.Set(key, value)` | A text the app keeps by name until it is uninstalled. GetInt and SetInt do the same with a whole number, Remove lets one go, and Keys lists the names. |
| `Device.Model()`, `Device.System()`, `Device.Owner()`, `Device.Battery()`, `Device.Width()`, `Device.Height()`, `Device.Dark()`, `Device.Online()` | The portable it is on: its model, its system, whose it is, how full it is from 0 to 100, its screen's size, and whether it is in dark mode and on a network. |
| `App.Every(ticks, what)`, `App.InBackground(what)` | Something done over and over while the app is open, every so many ticks, and now and then while it is closed. |

The camera, the location and the notifications ask the player the first time, with the reason your `app.manifest` gives, and the call waits for the answer. After that the portable remembers it, until the player changes it in the settings.

An app keeps at most 256 texts, of 65,536 characters in all. Its memory is an eighth of the portable's, from 4 to 32 megabytes (MB). In the background it runs for a moment every ten seconds, for up to 20 minutes after it was last on the screen.

## If something goes wrong

> [!PROBLEM] The page does not change after a button is pressed.
> Call `Rebuild()` once what it shows has changed.

> [!PROBLEM] `Location.Ask()` gives null.
> The player said no, or their portable's location is off. Say so on the page instead of going on.

> [!PROBLEM] The app is not found when it is built.
> No class stands on `Page`. Write one, called `MainPage` if the project has several.

> [!PROBLEM] `Camera.Take()` always gives null.
> The portable has no camera, the player said no, or closed the camera without taking a picture.

> [!SEE] jsc:sigma_handset, jsc:phone_apps_made, jsc:sigma_reference_phone
