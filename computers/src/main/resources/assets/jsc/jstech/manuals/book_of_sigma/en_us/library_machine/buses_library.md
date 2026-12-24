---
section: library_machine
order: 450
---
# Buses from a program

A bus is a part on the face of a data cable that moves items between the network and the chest or machine it touches ([](jsc:buses)). Its settings say which items it handles, how many it keeps and moves, and when it works. Everything you can set in its window, a program can set too, so a program can open a mine's bus only at night, or change a filter when an order is done.

Bus.Named finds a bus by the name you gave it in its window ([](jsc:bus_window)), on the network your computer is on. It gives null when no bus of that name is there. The old name bus does the same: bus("Ore in"). Bus came in version 2, and both Sigma and Sigma# have it. In Sigma# it is in System.Network.

```sgs OreIn.sgs
using System.*;
using System.IO.*;
using System.Network.*;

namespace Garage;

class OreIn
{
    static void Main()
    {
        Bus ore = Bus.Named("Ore in");
        if (ore == null)
        {
            Console.PrintLine("No bus is called Ore in");
            return;
        }
        ore.Only("iron_ore, coal").Keep(16).Max(64).Between(18, 6);
        Console.PrintLine(ore.Name + " is set");
    }
}
```

This program has the bus carry iron ore and coal alone, leave 16 of each where it takes them from, move 64 at most at a time, and work only from six in the evening to six in the morning. The bus has to be a Standard one or newer, since older ones have no hours.

Table: Bus members

| Member | What it does |
| --- | --- |
| `Bus.Named(name)` | The bus with that name, or null when there is none. |
| `Bus.Name` | The name of the bus. |
| `Bus.On()` | Turns the bus on. |
| `Bus.Off()` | Turns the bus off. |
| `Bus.Continuous()` | The bus works all the time. |
| `Bus.OnDemand()` | The bus works only while its cable gets a redstone signal. |
| `Bus.ReadWrite()` | The network may take items from an External Storage Bus's inventory, and put them there. |
| `Bus.ReadOnly()` | The network may only take items out of it. |
| `Bus.WriteOnly()` | The network may only put items in it. |
| `Bus.Only(items)` | The bus handles only the items listed. |
| `Bus.AllBut(items)` | The bus handles every item except the ones listed. |
| `Bus.Tag(tag)` | Adds an item tag, such as c:ores, to the filter. |
| `Bus.Keep(number)` | How many of an item stay in the inventory the bus touches. |
| `Bus.Max(number)` | The most of an item the bus moves at once. |
| `Bus.Priority(number)` | Which bus goes first: the higher number before the lower. |
| `Bus.Fuzzy(yes or no)` | Whether an item matches the filter whatever its damage and its components. |
| `Bus.WhenStock(item, number)` | The bus works only while the network holds less than that many of the item ([](jsc:bus_conditions)). |
| `Bus.WhenStockTag(tag, number)` | The same, for all the items of a tag together. |
| `Bus.Between(from, to)` | The hours of the day the bus works, from 0 to 23. Between(18, 6) goes past midnight. |
| `Bus.After(bus)` | The bus waits until the other one has been idle for a while. |
| `Bus.Item(name)` | One item of the filter, as a BusItem, with a Keep and a Max of its own. |

Each setting gives the bus back, so settings can follow one another. For example, bus("Ore in").Keep(16).Max(64) keeps 16 of the item and moves at most 64 at once. Finding a bus costs 10 instructions, and so does each setting. A bus keeps its settings, so make them once, not on every tick.

Only and AllBut take up to 5 items, separated by commas, and blank ones are dropped. An item is written as in the game's commands: iron_ore, or mymod:tin_ore for another mod's.

What a bus can be set to depends on its era and its kind ([](jsc:buses_by_era)). The external storage settings are for an External Storage Bus alone, which has no On and Off ([](jsc:external_storage_bus)). When the bus cannot take a setting, the program stops and says why. In the bus's window, each setting shows the program that made it: the name of the class the program starts from, or Sigma when it has none.

A program adds stock and waiting conditions but cannot take one away. Use the bus's window for that, or give Between new hours.

## A BusItem

A BusItem is one item of a bus. Its fields are BusItem.Bus and BusItem.Item, the names of the bus and the item. Its settings are BusItem.Keep and BusItem.Max, and they work as the same settings on the bus do, for that item alone: ore.Item("coal").Keep(32). The item must be in the filter already, and only a Transition bus has such settings.

## If something goes wrong

> [!PROBLEM] Bus.Named gives null.
> Check the name in the bus's window, and that the bus is on the same network as your computer. A bus in a part of the world that is not loaded is not found either.

> [!PROBLEM] The program stops and says there is no bus with that name on this network.
> The bus was there when your program found it, and is gone now, or has another name. Find it again with Bus.Named.

> [!PROBLEM] The program stops and says the bus cannot be set so.
> The bus's era or its kind has no such setting. Choose another setting, or use another bus. A sixth item in a filter and a fifth condition are refused in the same words.

> [!PROBLEM] The program stops and says the item is not in the filter of the bus.
> List the item with Only first, and then set its own Keep or Max.

> [!PROBLEM] The program stops and says there is no item, fluid or gas with that name.
> Check the name of the item. Another mod's item needs its mod in front.

> [!PROBLEM] The program stops and says the number is not an hour of the day.
> Use hours from 0 to 23.

> [!SEE] jsc:buses, jsc:programming_buses, jsc:bus_conditions, jsc:bus_filters_and_tags
