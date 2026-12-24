---
section: library_network
order: 447
---
# Mainframe: what the orchestrator has done

The Mainframe keeps count of the work its network has done: how many Operations of each kind it ran, how long they waited and ran, and how much they moved. A program that reads these counts can tell you when the network is falling behind, before you feel it.

The type Mainframe is in System.Network, and only Sigma# has it. If you want to know whether a Mainframe runs on the network, ask Mainframe.Online, which answers anywhere. The other members stop the program on a machine that is on no network.

```sgs Load.sgs
using System.*;
using System.IO.*;
using System.Network.*;

namespace Garage;

class Load
{
    static void Main()
    {
        if (!Mainframe.Online)
        {
            Console.PrintLine("No Mainframe runs here");
            return;
        }
        Console.PrintLine("At most " + Mainframe.PeakToday + " at once today");
        foreach (WorkStat work in Mainframe.Work())
        {
            Console.PrintLine(work.Type + ": " + work.Count + ", waited " + work.AverageWait + " ticks");
        }
    }
}
```

Table: Mainframe members

| Member | What it does |
| --- | --- |
| `Mainframe.Online` | Yes when a Mainframe runs on the network. |
| `Mainframe.PeakToday` | The most Operations running at once since the game day began. Zero when there is no Mainframe, or nothing ran. |
| `Mainframe.Stats(kind)` | The work of one kind in the last hour, as a WorkStat. |
| `Mainframe.Work()` | The work of every kind in the last hour, as a list of WorkStat. |

An hour here is an hour of the game: 1,000 ticks, which is 50 seconds of yours. A kind is the verb of an Operation, such as "select", "insert" or "craft", in any case ([](jsc:operations_catalogue)). A kind the network has not done in that hour reads as zeros; Work lists only the ones it has done.

Online and PeakToday cost 10 instructions. Stats costs 50 instructions, and Work costs the same and one more for each row.

## What a WorkStat holds

Table: Fields of WorkStat

| Field | What it holds |
| --- | --- |
| `WorkStat.Type` | The kind of work, in lower case. |
| `WorkStat.Count` | How many Operations of that kind settled. |
| `WorkStat.AverageWait` | How many ticks one waited before it ran, on average. |
| `WorkStat.AverageRun` | How many ticks one ran, on average. |
| `WorkStat.ShortfallPercent` | How many of every hundred moved less than was asked. |
| `WorkStat.Moved` | How many items they moved together, as a long whole number. |

A long AverageWait means that Operations stand in line: the Mainframe needs more queues, which graphics cards give it ([](jsc:states_and_queues)). A high ShortfallPercent means that the network often does not have what it is asked for.

## If something goes wrong

> [!PROBLEM] The program stops and says this computer is not on a network.
> Check Network.Online first.

> [!PROBLEM] Mainframe.PeakToday is 0.
> No Mainframe runs on the network, or it has done nothing since the day began. Check Mainframe.Online.

> [!PROBLEM] Stats gives zeros for a kind of work.
> The network has not done that kind in the last hour, or the kind is written wrong. Use Mainframe.Work to see the kinds it has done.

> [!SEE] jsc:mainframes, jsc:operations_catalogue, jsc:states_and_queues
