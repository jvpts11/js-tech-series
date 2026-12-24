---
section: library_network
order: 452
---
# Supercomputers: the TOP500 list and the weather

Supercomputers tells your program two things that the server's supercomputers work out: the TOP500 list, which ranks the ones that ran LINPACK by their speed ([](jsc:top500)), and today's weather as your network's forecast sees it ([](jsc:weather_forecasts)). You need no supercomputer of your own to read them.

It is in System.Network, and only Sigma# has it.

```sgs Morning.sgs
using System.*;
using System.IO.*;
using System.Network.*;

namespace Garage;

class Morning
{
    static void Main()
    {
        Console.PrintLine("Today: " + Supercomputers.WeatherToday());
        foreach (Top500Entry entry in Supercomputers.Top500())
        {
            Console.PrintLine(entry.Rank + ". " + entry.System + ", " + entry.Owner + ": " + entry.Rmax);
        }
    }
}
```

Table: Supercomputers members

| Member | What it does |
| --- | --- |
| `Supercomputers.Top500()` | The list, first place first, as a list of Top500Entry. It costs 50 instructions, and one more for each line. |
| `Supercomputers.WeatherToday()` | Today's weather in words, in English, as the network's latest forecast says it; clear when there is none. It costs 10 instructions. |

The better your network's forecast is, the more WeatherToday knows. With no forecast of its own, it tells what this computer can foresee alone.

## What a Top500Entry holds

Table: Fields of Top500Entry

| Field | What it holds |
| --- | --- |
| `Top500Entry.Rank` | Its place on the list, from 1. |
| `Top500Entry.System` | The supercomputer's name. |
| `Top500Entry.Owner` | The player whose machine it is. |
| `Top500Entry.Network` | The network it stands on. |
| `Top500Entry.Nodes` | How many nodes ran LINPACK. |
| `Top500Entry.Era` | The era of its nodes. |
| `Top500Entry.Rmax` | The speed LINPACK measured, in petaflops, as the text 1.25 PF. |
| `Top500Entry.Power` | What it drew while it ran, in kilowatts, as the text 48 kW. |

Rmax and Power are texts, made to be shown. To sort a list of your own, use Rank.

## If something goes wrong

> [!PROBLEM] Supercomputers.Top500() gives an empty list.
> No supercomputer on the server has run LINPACK yet. Send one with sbatch hpl ([](jsc:top500)).

> [!SEE] jsc:top500, jsc:weather_forecasts
