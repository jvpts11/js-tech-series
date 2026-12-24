---
section: library_machine
order: 451
---
# Crafting interfaces and routers from a program

A Crafting Interface is the part on the crafting cable that holds a machine's patterns and feeds the machine ([](jsc:crafting_interfaces)). A Crafting Input Router, on that interface's own cable, carries to one face of the machine the inputs its filter takes ([](jsc:input_routers_and_receiving_buses)). A program sets both as their windows do: it can pause a machine while you repair it, or have one take several jobs at once.

CraftInterface and CraftRouter came in version 2, and both Sigma and Sigma# have them. In Sigma# they are in System.Network. A program finds either by the name its window gives it, on the crafting cables of the Crafting Computers of your computer's network. The old names do the same: craftInterface("Kiln A") and craftRouter("North").

```sgs Kiln.sgs
using System.*;
using System.IO.*;
using System.Network.*;

namespace Garage;

class Kiln
{
    static void Main()
    {
        CraftInterface kiln = CraftInterface.Named("Kiln A");
        if (kiln == null)
        {
            Console.PrintLine("No interface is called Kiln A");
            return;
        }
        kiln.Exclusive(false).MaxJobs(4).Resume();
        Console.PrintLine(kiln.Name + " takes up to 4 jobs");
    }
}
```

{{table}} shows the members of CraftInterface:

Table: CraftInterface members

| Member | What it does |
| --- | --- |
| `CraftInterface.Named(name)` | The interface with that name, or null when there is none. |
| `CraftInterface.Name` | The name of the interface. |
| `CraftInterface.Exclusive(yes or no)` | One recipe at a time (yes), or several at once (no). |
| `CraftInterface.MaxJobs(number)` | The most jobs the interface takes on at once, up to 64. 0 is as many as the machine takes. |
| `CraftInterface.Pause()` | The interface takes no new job. |
| `CraftInterface.Resume()` | The interface takes jobs again. |
| `CraftInterface.Route(pattern, input, router)` | Sends one input of a pattern through one router of the interface's own cable. A null router routes that input by the routers' filters. |

Route names the pattern as the interface's window shows it, and the input by its item's id, as in kiln.Route("Coarse dirt", "gravel", craftRouter("North")).

A CraftRouter is read and set through these members:

Table: CraftRouter members

| Member | What it does |
| --- | --- |
| `CraftRouter.Named(name)` | The router with that name, or null when there is none. |
| `CraftRouter.Name` | The name of the router. |
| `CraftRouter.Only(items)` | The router takes only the items listed. |
| `CraftRouter.AllBut(items)` | The router takes every item except the ones listed. |
| `CraftRouter.Tag(tags)` | Sets item tags in its filter, as a bus takes them. The router refuses it: it has no tags. |
| `CraftRouter.Any()` | Clears the filter, so the router takes anything. |
| `CraftRouter.Fuzzy(yes or no)` | Whether an item matches whatever its damage, as on a bus. The router refuses it: it has no loose match. |

Finding a part costs 10 instructions, and so does each setting. Each setting gives the part back, so settings can follow one another. A refused setting stops the program and says why. In the part's window, each setting shows the program that made it: the name of the class the program starts from, or Sigma when it has none.

To ask the network for a craft, use Operations.Craft instead ([](jsc:operations_library)).

## If something goes wrong

> [!PROBLEM] CraftInterface.Named or CraftRouter.Named gives null.
> Give the part a name in its window, and check that its crafting cable leads to a Crafting Computer of your network.

> [!PROBLEM] The program stops and says there is no Crafting Interface with that name on this network.
> The interface is gone, or has another name now. Check the name in its window.

> [!PROBLEM] The program stops and says there is no Crafting Input Router with that name on this network.
> The router is gone, or has another name now. Check the name in its window.

> [!PROBLEM] The program stops and says the interface holds no pattern with that name.
> Check the pattern's name in the interface's window.

> [!PROBLEM] The program stops and says the input is not an input of the pattern.
> Use the id of one of the pattern's inputs, such as gravel, with its mod in front when it is another mod's.

> [!PROBLEM] The program stops and says there is no router with that name on the cable of the interface.
> Use a router on the same cable as the interface.

> [!PROBLEM] The program stops and says the router cannot be set so.
> Tags and the loose match are settings of the newest buses, and the router has neither. List the items by name with Only or AllBut.

> [!SEE] jsc:crafting_interfaces, jsc:input_routers_and_receiving_buses, jsc:pattern_encoders, jsc:asking_for_a_craft
