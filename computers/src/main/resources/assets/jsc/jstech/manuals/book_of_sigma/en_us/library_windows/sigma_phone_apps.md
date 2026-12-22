---
section: library_windows
order: 475
---
# Phone apps

An app for a portable is a Sigma# program that brings the phone library in. You write pages, and each page says what its screen shows. The portable draws it in the look of its own system.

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

`Build` runs again each time you call `Rebuild()`. `Open(page)` puts another page over this one and `Back()` takes it away; the portable's own Back does the same.

{{table}} shows the parts a Screen takes.

Table: The parts of a Screen

| Call | What it shows |
| --- | --- |
| `Title(text)` | The page's name, over it. |
| `Text(text)` | A paragraph. |
| `Section(heading)` | What follows goes under this heading. |
| `Row(name)`, `Row(name, value)`, `Row(name, value, tapped)` | A row of a list. Rows one after another make one list. |
| `Button(label, pressed)` | A button. |
| `Field(label, value, changed)` | A line to type in. |
| `Toggle(label, on, changed)`, `Slider(label, least, most, value, changed)`, `Choice(options, picked, changed)` | A switch, a slider, and one of several. |
| `Meter(value, most)`, `Chart(points)` | A bar that fills, and a line of values. |
| `Image(file)`, `Photo(photo)`, `Item(id, amount)` | A picture of the project, a picture of the camera, and an item. |
| `Canvas(width, height, touched)` | A place to draw on freely, for a game, in the sixteen colours of any canvas. |

{{table}} shows what the portable gives an app.

Table: What the portable gives

| Call | What it gives |
| --- | --- |
| `Location.Ask()` | Where the portable is, or null when it may not say. |
| `Veins.Around(place, range)` | The veins near it: which ore, how far, which way and how strong. |
| `Camera.Take()` | Opens the camera and waits for a photo. |
| `Notifications.Send(title, text)` | An alert among the portable's own. |
| `Storage.Get(key, otherwise)`, `Storage.Set(key, value)` | What the app keeps by name until it is uninstalled. |
| `Device.Model()`, `Device.Battery()`, `Device.Dark()`, `Device.Online()` | The portable it is on. |
| `App.Every(ticks, what)`, `App.InBackground(what)` | Something done over and over while it is open, and now and then while it is closed. |

The camera, the location and the notifications ask the player the first time, with the reason your `app.manifest` gives.

## If something goes wrong

> [!PROBLEM] The page does not change after a button is pressed.
> Call `Rebuild()` once what it shows has changed.

> [!PROBLEM] `Location.Ask()` gives null.
> The player said no, or their portable's location is off. Say so on the page instead of going on.

> [!PROBLEM] The app is not found when it is built.
> No class stands on `Page`. Write one, called `MainPage` if the project has several.

> [!SEE] jsc:sigma_handset, jsc:phone_apps_made, jsc:sigma_reference_phone
