---
section: examples_network
order: 504
---
# Crafting

Crafting is the network's work of making items from patterns. A Crafting Interface holds a machine's patterns and feeds the machine, and a Crafting Input Router sends an input to one face of it. This example sets two interfaces and two routers, as their windows do, and then asks the network to smelt raw iron.

The network's own language, IQL, can do all of this too ([](jsc:iql)). You do not need it here: this program uses only the library's calls.

Patterns and jobs are explained in [](jsc:how_autocrafting_works), the interfaces in [](jsc:crafting_interfaces), and the routers in [](jsc:input_routers_and_receiving_buses).

## The program

```sgs Crafting.sgs
using System.*;
using System.IO.*;
using System.Network.*;
using System.Operations.*;
namespace Corpus;
class CraftingCorpus {
    static void Main() {
        CraftInterface kiln = craftInterface("Kiln");
        if (kiln != null) {
            kiln.Pause();
            kiln.Exclusive(true).MaxJobs(4);
            kiln.Resume();
            Console.PrintLine(kiln.Name + " is set");
        }
        CraftRouter north = craftRouter("North");
        if (north != null) {
            north.Only("gravel, sand");
            Console.PrintLine(north.Name + " takes gravel and sand");
        }
        CraftInterface mixer = CraftInterface.Named("Mixer");
        CraftRouter west = CraftRouter.Named("West");
        if (mixer != null && west != null) {
            west.Any();
            mixer.Route("Coarse dirt", "gravel", west);
            mixer.Route("Coarse dirt", "dirt", null);
            Console.PrintLine(mixer.Name + " sends its gravel to " + west.Name);
        }
        AskResult smelted = Operations.Update("minecraft:raw_iron", "SMELT", 8);
        Console.PrintLine(smelted.Message);
    }
}
```

It skips the parts it does not find. To see it work, name a Crafting Interface Kiln in its window, on the crafting cable of a Crafting Computer of your network, and run the program: the interface's window shows one recipe at a time, and 4 jobs at most. The part with the Mixer needs a pattern called Coarse dirt in that interface, and the router West on the interface's own cable.

The last two lines smelt raw iron that lies in the network's storage. For that, the computer has to be a Personal Computer with a Furnace Card, and you have to be there ([](jsc:workshop)). On any other, the line it prints says why it did not happen.

## What the lines do

Table: Lines of the program

| Line | What it does |
| --- | --- |
| `craftInterface("Kiln")` | Finds the crafting interface by the name its window gives it, or gives null when none has that name. |
| `Pause()` | The interface takes no new job. |
| `Exclusive(true), MaxJobs(4)` | The interface works on one recipe at a time, and takes four jobs at most. With MaxJobs(0) it takes as many as come. |
| `Resume()` | Lets the interface take jobs again. |
| `craftRouter("North")` | Finds a router by its name, in the same way. |
| `north.Only("gravel, sand")` | The router takes only the listed items. AllBut takes everything but the ones listed. |
| `CraftInterface.Named, CraftRouter.Named` | Find the interface Mixer and the router West by their names. |
| `west.Any()` | Empties the router's filter, so it takes anything. |
| `Route("Coarse dirt", "gravel", west)` | Sends the gravel input of the Coarse dirt pattern through the router West. |
| `Route("Coarse dirt", "dirt", null)` | Routes the dirt input by the routers' own filters, since no router is given. |
| `Operations.Update(...)` | Asks for eight raw iron of the network's storage to be smelted, and gives back an answer with Ok and Message. |
| `Console.PrintLine(...)` | Prints the message of that answer. |

> [!DEFINE] Pattern
> A stored description of an item the network can make, and of the items it takes to make it.

> [!DEFINE] Job
> One crafting task that the network carries out, such as making one item.

> [!DEFINE] Router
> A part with a filter that sends an input of a pattern to one face of a machine.

## If something goes wrong

> [!PROBLEM] A name gives nothing: no interface or router has that name, so the value is null.
> Use the name the part's window shows, check that its crafting cable reaches a Crafting Computer, and test for null before you use it.

> [!PROBLEM] Operations.Update runs on a computer with no network, and the program stops with "this computer is not on a network".
> Run the program on a computer that is on a network.

> [!PROBLEM] The program stops at a Route.
> The interface has no pattern of that name, the pattern has no such input, or the router is not on the interface's own cable. The message says which.

> [!PROBLEM] A setting is refused, and the program stops with the message of the interface or the router.
> The part does not have that setting. A router has no tags and no fuzzy match, for one, so Tag and Fuzzy are refused there.

> [!SEE] jsc:iql, jsc:how_autocrafting_works, jsc:sigma_library
