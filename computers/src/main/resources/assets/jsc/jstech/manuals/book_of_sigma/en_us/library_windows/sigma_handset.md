---
section: library_windows
order: 476
---
# Under a phone app: Handset

The phone library ([](jsc:sigma_phone_apps)) is written in Sigma# itself. What it cannot do in Sigma#, it asks of the portable, and `Handset` is where it asks. You need it only to write pages and screens of your own instead of the library's: for every other app, use the library, which asks these calls for you. Handset comes with using Phone.\*;, since Sigma# 3.

> [!DEFINE] Handset
> The portable an app runs on, as a program reaches it: its place, its camera, its alerts and what it keeps for the app.

{{table}} shows what you read of the portable.

Table: What Handset says

| Member | What it says |
| --- | --- |
| `Handset.X`, `Handset.Y`, `Handset.Z` | The block the portable is at, or 0 while the player keeps it to themselves. |
| `Handset.Dimension`, `Handset.Biome` | The ids of the dimension and the biome it is in, such as minecraft:overworld, or empty text while the player keeps its place to themselves. |
| `Handset.Model`, `Handset.System`, `Handset.Owner` | Its model, its system and whose it is. |
| `Handset.Battery` | How full it is, from 0 to 100. |
| `Handset.Width`, `Handset.Height` | The size of its screen, in the pixels a window counts. |
| `Handset.Dark`, `Handset.Online` | Whether it is in dark mode, and whether it is on a network. |
| `Handset.Shown`, `Handset.CameraOpen` | Whether your app is on the screen, and whether the camera it opened still is. |

{{table}} shows what you ask it to do.

Table: What Handset does

| Call | What it does |
| --- | --- |
| `Handset.Screen(window)` | Makes a System.UI window the app's screen. |
| `Handset.Close()` | Closes the app. |
| `Handset.Ask(what)` | Asks the player for "location", "camera" or "notifications". It gives 0 while nobody has answered, 1 for yes and 2 for no, so call it again until it is not 0. |
| `Handset.Veins(range)` | The veins within that many blocks. Each is a VeinInfo: `VeinInfo.Ore`, `VeinInfo.Distance`, `VeinInfo.Direction` and `VeinInfo.Strength`. |
| `Handset.OpenCamera()`, `Handset.Photo()` | Opens the camera, and gives the picture taken with it once Handset.CameraOpen is false. It is a PhotoInfo: `PhotoInfo.Number`, `PhotoInfo.Width` and `PhotoInfo.Height`, or null when none was taken. |
| `Handset.Notify(title, text)` | Puts an alert among the portable's own. It gives false when the player has not let the app. |
| `Handset.Keep(key, value)`, `Handset.Kept(key)` | Keeps a text by name, and gives it back, or null. Keep gives false when there is no more room. |
| `Handset.KeptKeys()`, `Handset.Forget(key)` | The names of what is kept, and lets one go. |
| `Handset.Background(on)` | Whether the app has anything to do while it is closed. |

A small app with no library of pages looks like this. It has no `Page`, so it needs a script of its own to start at, and it hands its window to the portable with Handset.Screen before it shows it.

```sgs Bare.sgs
using System.*;
using System.UI.*;
using Phone.*;

namespace Bare;

class Bare : IScript {
    Label said = new Label("");

    public void OnInit() {
        Window window = new Window("Bare", 240, 360);
        window.Content = said;
        Handset.Screen(window);
        window.Show();
    }

    public void OnTick() { said.Text = "Battery " + Handset.Battery + "%"; }

    public void OnDestroy() { }
}
```

You try it as any other app, in Virtual Studio's emulator or on your own portable ([](jsc:phone_apps_made)).

## If something goes wrong

> [!PROBLEM] Every number of the place is 0.
> The player has not said yes. Call `Handset.Ask("location")` until it gives a yes.

> [!PROBLEM] `Handset.Ask` gives 2, and the player was never asked.
> They said no before, or the portable cannot do it: it has no camera, or its location is off in its settings.

> [!SEE] jsc:sigma_phone_apps, jsc:sigma_reference_phone
