---
section: library_machine
order: 456
---
# AE2 and Refined Storage from a program

When an interface block joins your network to Applied Energistics 2's ME system or to a Refined Storage network, your program reaches that network too: what it holds, moving items between it and yours, and asking it to craft. The interface blocks, the ME Computational Interface and the Refined Computational Interface, are explained in [](jsc:ae2_and_refined_storage).

MeNetwork lives in the namespace External.AE2 and RsNetwork in External.RefinedStorage, so a file that uses them starts with `using External.AE2.*;` or `using External.RefinedStorage.*;`. In Sigma, the lines are use ae2; and use refined;. Both came in version 3. `MeNetwork.Present` and `RsNetwork.Present` say whether the mod is installed in this world. A program on a server in a rack reaches neither: run it on a computer.

```sgs Borrow.sgs
using System.*;
using System.IO.*;
using External.AE2.*;

namespace Garage;

class Borrow
{
    static void Main()
    {
        if (!MeNetwork.Present)
        {
            Console.PrintLine("Applied Energistics 2 is not here");
            return;
        }
        MeNetwork me = MeNetwork.Nearest();
        if (me == null)
        {
            Console.PrintLine("No interface joins an ME system to this network");
            return;
        }
        Console.PrintLine("Iron there: " + me.Count("iron_ingot"));
        int came = me.Extract("iron_ingot", 64);
        Console.PrintLine(came + " came to our network");
    }
}
```

The messages of a program call the interface block a Network Bridge. The ME Computational Interface and the Refined Computational Interface are both that Network Bridge: the first joins your network to AE2's, the second to Refined Storage's. `MeNetwork.Nearest()` and `RsNetwork.Nearest()` find the one nearest this machine.

To get something only the other mod makes, call `MeNetwork.Craft(item, count)` or `RsNetwork.Craft(item, count)`. The other mod makes it, and what it makes comes to your network, as it does for an order you place yourself. The CraftJob or RsCraftJob it gives back tells you how far the craft has come.

{{table}} shows the members of MeNetwork:

Table: MeNetwork members

| Member | What it does |
| --- | --- |
| `MeNetwork.Nearest()` | The ME system that the interface nearest this machine joins to its network, or null when none does. |
| `MeNetwork.Count(item)` | How many of the item it holds. |
| `MeNetwork.Items()` | Everything it holds, as a list of MeStack: each with its Item and its Amount. |
| `MeNetwork.Craft(item, count)` | Asks it to craft that many of the item. What it makes comes to your network. It gives back a CraftJob, or null when it could not ask. |
| `MeNetwork.Insert(item, count)` | Moves that many of the item from your network into it, and gives back how many went. |
| `MeNetwork.Extract(item, count)` | Moves that many of the item from it into your network, and gives back how many came. |
| `MeNetwork.Energy` | The energy it has stored, in AE2's unit. |
| `MeNetwork.CraftingCpus()` | Its crafting processors, as a list of MeCpu: each with its Name, whether it is Busy, and its Bytes. |
| `MeStack.Item`, `MeStack.Amount` | One kind of item the ME system holds, and how many. |
| `MeCpu.Name`, `MeCpu.Busy`, `MeCpu.Bytes` | A crafting processor's name, whether it is crafting now, and its storage in bytes. |

The CraftJob you get back follows the craft through these members:

Table: CraftJob members

| Member | What it does |
| --- | --- |
| `CraftJob.Id` | The number the machine follows the craft by. |
| `CraftJob.Item`, `CraftJob.Amount` | What was asked for, and how many. |
| `CraftJob.Done` | Whether the craft is over: everything made, refused or cancelled. |
| `CraftJob.Brought` | How many have come to your network so far. |
| `CraftJob.Failure` | Why the craft stopped short, or empty text while it goes on or after it finished. |

RsNetwork has the same members as MeNetwork, with RsStack and RsCraftJob, but no CraftingCpus: Refined Storage keeps no crafting processors apart ({{table}}).

Table: RsNetwork members

| Member | What it does |
| --- | --- |
| `RsNetwork.Nearest()` | The Refined Storage network that the interface nearest this machine joins to its network, or null. |
| `RsNetwork.Count(item)`, `RsNetwork.Items()` | How many of the item it holds, and everything it holds as a list of RsStack. |
| `RsNetwork.Craft(item, count)` | Asks it to craft that many of the item, giving back an RsCraftJob, or null. |
| `RsNetwork.Insert(item, count)`, `RsNetwork.Extract(item, count)` | Moves items into it from your network, and back. |
| `RsNetwork.Energy` | The energy it has stored, in Refined Storage's unit. |
| `RsStack.Item`, `RsStack.Amount` | One kind of item it holds, and how many. |
| `RsCraftJob.Id`, `RsCraftJob.Item`, `RsCraftJob.Amount` | The craft's number, what was asked for and how many. |
| `RsCraftJob.Done`, `RsCraftJob.Brought`, `RsCraftJob.Failure` | Whether it is over, how many came so far, and why it stopped short. |

An item is named by its id, such as iron_ingot or minecraft:iron_ingot. A machine follows up to 64 crafts at once; past that, the oldest is forgotten.

Craft, Insert and Extract cost 100 instructions. Reading the network costs 10 instructions, and reading a craft costs 5 instructions. Nothing calls your program when a craft is over, so look at Done now and then, in OnTick or after a Thread.Sleep.

## If something goes wrong

> [!PROBLEM] The program stops and says the mod is not installed in this world.
> Ask `MeNetwork.Present` or `RsNetwork.Present` first, and leave the network alone when it is false.

> [!PROBLEM] The program stops and says no Network Bridge joins this machine's network to the mod.
> Place the interface block against the other network's cable, with your network's cable at its back.

> [!PROBLEM] Insert or Extract gives fewer than you asked for.
> The network it takes from held no more, or the other one had no room. The number it gives is how many moved.

> [!PROBLEM] Craft gives null.
> The other mod has no pattern for that item, or cannot take the order now. Its own crafting screens say which.

> [!PROBLEM] The program stops and says the text names no item, fluid or chemical.
> Check the item's id, such as minecraft:torch.

> [!PROBLEM] The program stops and says the machine no longer follows that craft.
> The machine forgot it after 64 newer crafts, or the world was loaded again since. Ask for the craft again.

> [!SEE] jsc:ae2_and_refined_storage
