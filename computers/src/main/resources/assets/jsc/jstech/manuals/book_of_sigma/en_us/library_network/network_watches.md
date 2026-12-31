---
section: library_network
order: 445
---
# The network: what it holds, and being told when it changes

The network is every computer and device joined by data cable to one Mainframe, the machine that runs the network's operations ([](jsc:what_a_network_is)). A program on a machine that is on the network can ask what the network holds, and it can ask to be told when that changes. That is how a program keeps an eye on your storage for you.

Network is in System.Network, and only Sigma# has it. A Sigma program reads what the network holds with bus_items instead ([](jsc:sigma_c_text_memory)). A machine that is on no network cannot ask any of this: only Network.Online and Network.Current answer there, and every other call stops the program.

```sgs IronWatch.sgs
using System.*;
using System.IO.*;
using System.Network.*;
using System.Execution.*;

namespace Garage;

class IronWatch : IScript
{
    Subscription low;

    public void OnInit()
    {
        if (!Network.Online)
        {
            Console.PrintLine("This computer is on no network");
            Program.Exit(1);
            return;
        }
        Console.PrintLine("Iron now: " + Network.Total("iron_ingot"));
        low = Network.WatchBelow("iron_ingot", 512, Low);
    }

    void Low(StockEvent told)
    {
        Console.PrintLine("Iron is down to " + told.Total);
    }

    public void OnTick() { }

    public void OnDestroy() { }
}
```

This program prints how much iron the network has, and then stays up, spending nothing, until the iron falls to 512 or below. It is a resident program ([](jsc:sigma_entry_points)), since a handler runs only while the program is up and free to run it.

An item is written as in the game's commands: iron_ingot for Minecraft's own, and with its mod in front for any other, as mymod:steel_ingot. A name that is no item has a total of 0 items.

{{table}} shows the members of Network.

Table: Network members

| Member | What it does |
| --- | --- |
| `Network.Online` | Yes when the machine is on a network. |
| `Network.Current` | The short id of the network the machine is on, or null when it is on none. |
| `Network.Capacity` | How many items the network's storage can hold, as a long whole number. |
| `Network.Used` | How many items the network's storage holds, as a long whole number. |
| `Network.Total(item)` | How many of that item the whole network holds. |
| `Network.Types()` | The names of the items the network holds, as a list: in English, as the game shows them, such as Iron Ingot. |
| `Network.Stock()` | Everything the network holds, as a list of StockInfo: each with its `StockInfo.Item`, named as Types names it, its `StockInfo.Amount`, and its `StockInfo.Id`, such as minecraft:oak_log, which a picture of the item takes. In Sigma, `bus_items` writes it into an array of your own struct. |
| `Network.Find(item)` | A list of HoldingInfo, one for each server that holds the item. |
| `Network.Servers()` | A list of ServerInfo, one for each server. |
| `Network.Watch(item, handler)` | Calls the handler when the network total of the item changes. Gives a Subscription. |
| `Network.WatchBelow(item, threshold, handler)` | Calls the handler when the total falls to the threshold or below it. Gives a Subscription. |
| `Network.WatchAbove(item, threshold, handler)` | Calls the handler when the total rises to the threshold or above it. Gives a Subscription. |
| `Network.Computers()` | A list of the other computers on the network, as RemoteComputer values ([](jsc:remote_computers)). |
| `Network.Computer(name)` | The computer with that name, or null when there is none. |
| `Network.OnEvent(handler)` | Calls the handler with a NetworkEvent each time an entry is written to the network's event log. Added in version 3. |

Two more, Network.SendTo and Network.SendAllTo, send items to a federated network ([](jsc:operations_library)). Online, Current and Computer cost 10 instructions, and every other read costs 50 instructions, with one more for each row of a list. Setting a watch or listening to events costs nothing, so a watch is far cheaper than asking Total on every tick.

## What the records hold

Table: Records of Network

| Record | Fields | What each field holds |
| --- | --- | --- |
| `HoldingInfo` | `HoldingInfo.Server, HoldingInfo.Quantity` | The name of a server, and how much of the item it holds. |
| `ServerInfo` | `ServerInfo.Name, ServerInfo.Stored, ServerInfo.Capacity` | The name of a server, how many items it holds, and how many it can hold. |
| `StockEvent` | `StockEvent.Item, StockEvent.Total, StockEvent.Previous` | The item, its new total, and its total before the change. |
| `Subscription` | `Subscription.Id, Subscription.Item` | The number of the watch, and the item it watches. |
| `NetworkEvent` | `NetworkEvent.Level, NetworkEvent.Machine, NetworkEvent.Text, NetworkEvent.Tick` | How serious the entry is (info, warn or error), the machine it is about, what it says, and the tick it was written on. |

## Watches

A watch is kept by your program, not by the machine. Once each tick the machine is asked for the totals of everything being watched, and the watches that fire run in the order you set them. A program watches at most 64 things at once, files counted ([](jsc:folders_library)).

A watch does not fire on its first reading. A program that starts with a low total is not told that it fell. WatchBelow fires once when the total goes to the threshold or below, after it was above. A total that stands at the threshold, from the first reading or come up to it, is not past it yet: WatchBelow of 8 on a network holding 8 fires when one is taken out. It rearms when the total goes back above, or back up to the threshold, so it can fire again. WatchAbove works the other way round.

To stop a watch, dispose of the Subscription it gave you, as dispose low; ([](jsc:sigma_dispose)). Keep it in a field of your class, so you still have it then. Watches are kept when the world is saved and loaded again.

## The network's events

Network.OnEvent tells your program of each entry written to the network's event log, as it is written: a UPS gone on battery, a power supply that degraded, a conflict between Mainframes. One handler hears every entry, so a later call to it takes the place of the one before. Listening costs nothing, the handler runs on your program's credits, and it is kept when the world is saved, as a watch is. Your program can write entries of its own, too ([](jsc:messaging_library)).

> [!DEFINE] Network total
> The sum of an item over every server on the network.

> [!DEFINE] Threshold
> The number a watch is set at. Below and above fire on crossing it, not while the total stays there.

> [!DEFINE] Rearm
> A watch is ready to fire again once the total has gone back to the other side of the threshold.

## If something goes wrong

> [!PROBLEM] The program stops and says this computer is not on a network.
> Check Network.Online first, and call the other members only when it says yes.

> [!PROBLEM] Network.Current gives null.
> The machine is on no network. Lead a data cable from it to the network, or join it by Wi-Fi ([](jsc:first_network)).

> [!PROBLEM] Network.Total gives 0 for an item the network holds.
> Write the item's id, as iron_ingot, not the name the game shows. Another mod's item needs its mod in front, as mymod:steel_ingot.

> [!PROBLEM] Network.Computer gives null.
> No computer on the network has that name. Look at the names in Network.Computers.

> [!PROBLEM] A watch does not fire after you set it.
> A watch fires on a change after its first reading, so wait for the total to change. In a console program it never fires while Main runs: write a resident program instead.

> [!PROBLEM] The program stops and says that a program watches at most 64 things at once.
> Dispose of the watches you no longer need, or set one watch for each item outside OnTick, not on every tick.

> [!SEE] jsc:operations_library, jsc:what_a_network_is, jsc:first_network, jsc:network_identity
