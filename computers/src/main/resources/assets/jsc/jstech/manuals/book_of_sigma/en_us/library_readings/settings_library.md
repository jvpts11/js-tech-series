---
section: library_readings
order: 459
---
# Settings: a program's own settings

A program can keep its own settings, each a name and a line of text, and read them back the next time it runs. Its system keeps them in a file the way the real one did, so you can read that file with the system's own tools. You reach them through Settings, a built-in type of System.Machine: write using System.Machine.\*; at the top of the file. Settings came with Sigma# 3 ([](jsc:sigma_version_three)).

Table: Settings members

| Member | What it does |
| --- | --- |
| `Settings.Get(name, fallback)` | The setting with that name, or the fallback when the program has none by that name. |
| `Settings.Set(name, value)` | Keeps the setting, in place of what it held. It gives false when the disk refuses the file. |
| `Settings.Remove(name)` | Takes the setting away. It gives false when the program had none by that name. |
| `Settings.Names()` | A List with the names of every setting the program keeps. |
| `Settings.Path` | Where the settings are kept, written as the system writes paths. |

A setting is always text. Keep a number as text with "" + number, and turn it back with Convert.ToInt ([](jsc:numbers_and_time)).

A program keeps its settings under the name of the class it was started from, without its namespace ({{table}}). So give that class a name of its own: two programs whose class is called Main would share their settings.

Table: Where each system keeps them

| System | Where |
| --- | --- |
| Frames | In its registry, the file C:\\Frames\\System32\\config\\SOFTWARE, under HKEY_LOCAL_MACHINE\\SOFTWARE and the program's name. |
| MC-DOS | In an INI file of its own at the top of C:. A name of more than eight letters is cut to five, a ~ and two marks of its own. |
| MC-NET | In a file of its own at the top of C:, its name in small letters and ending in .cfg. |
| Linux, the BSDs and UNIX | In ~/.config, a folder of the program's own holding a file called settings. A program that stays up as a service keeps them in /etc instead, in a file of its name ending in .conf. |
| Quince OS X and quinceOS | In ~/Library/Preferences, a property list of the program's name. |
| The classic Quince systems | In the System Folder's Preferences. |

A setting's name is letters, digits, dots, dashes and underscores, up to 64 of them. Its value is one line, up to 1024 characters. The file weighs on the disk like any other.

> [!DEFINE] Registry
> The one file Frames keeps every program's settings in, each under a key of its own.

These lines count how many times the program has run on this machine:

```sgs Settings.sgs
int runs = Convert.ToInt(Settings.Get("runs", "0")) + 1;
Settings.Set("runs", "" + runs);
Console.PrintLine("Run " + runs + ", kept in " + Settings.Path);
```

## If something goes wrong

> [!PROBLEM] The program stops and says that what you gave is not a setting's name.
> Use letters, digits, dots, dashes and underscores only, up to 64 of them.

> [!PROBLEM] The program stops and says a setting holds one line of up to 1024 characters.
> Take the line breaks out of the value, and keep it to 1024 characters.

> [!PROBLEM] Settings.Set gives false.
> The system disk is full or cannot be written. Free some room on it.

> [!PROBLEM] The settings are gone.
> The class you start the program from has another name now, or the program runs on another machine or another system. Each keeps settings of its own.

> [!SEE] jsc:file_tree, jsc:computer_info
