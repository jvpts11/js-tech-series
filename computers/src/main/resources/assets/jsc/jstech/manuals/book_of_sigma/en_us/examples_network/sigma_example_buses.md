---
section: examples_network
order: 503
---
# Buses

A bus is a thin part on a data cable that moves items between the network and the chest or machine it touches ([](jsc:buses)). Each bus can have a name, given in its window. This example finds four buses by their names and sets them, as you would by hand in their windows.

Each setting gives back the same bus, so the calls chain: one setting is followed by the next on the same line. The bus keeps what it was set to, so a program like this runs once, not every tick.

## The program

```sgs Buses.sgs
using System.*;
using System.IO.*;
using System.Network.*;
namespace Corpus;
class BusCorpus {
    static void Main() {
        Bus ore = bus("Ore in");
        if (ore != null) {
            ore.On().Continuous().Only("iron_ore, coal").Keep(16).Max(64).Priority(5);
            ore.WhenStock("iron_ore", 512).Between(18, 6);
            Console.PrintLine(ore.Name + " is set");
        }
        Bus spare = bus("Spare in");
        if (spare != null) {
            spare.AllBut("dirt").Tag("c:ores").Fuzzy(true).WhenStockTag("c:ores", 4096);
            if (ore != null) {
                spare.After(ore);
            }
            spare.OnDemand().Off();
            Console.PrintLine(spare.Name + " is set");
        }
        Bus coal = Bus.Named("Coal in");
        if (coal != null) {
            BusItem lump = coal.Only("coal, charcoal").Item("coal").Keep(16).Max(64);
            Console.PrintLine(lump.Bus + " keeps " + lump.Item);
        }
        Bus wall = Bus.Named("Chest wall");
        if (wall != null) {
            wall.ReadOnly();
            Console.PrintLine(wall.Name + " is read only");
        }
    }
}
```

It skips every bus it does not find, so one is enough to see it work: name an Import Bus Ore in, run the program, and open the bus's window. The settings are there, marked with the name of the program.

What a bus can be set to depends on its era, and a setting it does not have stops the program ([](jsc:buses_by_era)). {{table}} says which bus each part is written for.

Table: The buses of the example

| Name | What it has to be |
| --- | --- |
| `Ore in` | A Standard Import Bus or Export Bus, or a newer one: older ones have no hours and no stock condition. |
| `Spare in` | An Advanced or an Exa one: only they have tags and the fuzzy match. |
| `Coal in` | A Transition one: only it sets a keep and a max for each item. |
| `Chest wall` | An External Storage Bus of the Legacy era or later. |

## What the lines do

Table: Lines of the program

| Line | What it does |
| --- | --- |
| `bus("Ore in")` | Finds the bus called Ore in, or gives null when no bus of this network has that name. |
| `if (ore != null)` | Checks that the bus was found before any setting is used. |
| `On(), Continuous(), Only(...)` | Turns the bus on, keeps it moving all the time, and lets only the listed items through. |
| `Keep(16), Max(64), Priority(5)` | Sets how many of an item stay in the chest the bus touches, the most one move takes, and which bus goes first: the higher number before the lower. |
| `WhenStock("iron_ore", 512)` | The bus moves only while the network holds less than 512 of the item. |
| `Between(18, 6)` | It moves only between these two hours of the day, here from six in the evening to six in the morning. |
| `AllBut(...), Tag(...), Fuzzy(true)` | Lets everything through but the listed items, adds an item tag to the filter, and matches an item whatever its damage. |
| `WhenStockTag("c:ores", 4096)` | The same as WhenStock, with every item of the tag added up. |
| `After(ore)` | This bus waits until the other one has been idle a while. |
| `OnDemand(), Off()` | The bus moves only while its cable has a redstone signal, and then it is turned off: On turns it on again. |
| `coal.Only(...).Item("coal")` | Lists two items, and takes one of them, so Keep and Max can be set for that item alone. |
| `lump.Bus, lump.Item` | The name of the bus and of the item those settings belong to. |
| `wall.ReadOnly()` | The network may only take from that inventory. WriteOnly lets it only put items in, and ReadWrite both. |

## If something goes wrong

> [!PROBLEM] The program prints nothing.
> No bus of this network has one of these names, so each value is null. Name a bus in its window, spelled the same way.

> [!PROBLEM] Between gets an hour outside 0 to 23, and the program stops with a message such as "25 is not an hour of the day".
> Give hours from 0 to 23 only.

> [!PROBLEM] A bus cannot take some settings, and the program stops on that line with the bus's message.
> The bus is of an era without that setting. Remove that line, or use a bus that takes the setting.

> [!SEE] jsc:buses, jsc:sigma_library
