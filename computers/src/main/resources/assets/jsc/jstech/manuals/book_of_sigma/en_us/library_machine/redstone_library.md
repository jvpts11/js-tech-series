---
section: library_machine
order: 452
---
# Redstone Interfaces from a program

A Redstone Interface is the block that joins your programs to Minecraft's redstone: through its lens, it reads the signal that arrives there or emits one ([](jsc:redstone_interfaces)). With one, a program opens a door, starts a machine, or notices that somebody pulled a lever. Your program reads and sets it through Redstone.

Redstone came in version 2, and both Sigma and Sigma# have it. In Sigma# it is in System.Machine. The interface must be linked by peripheral cable to the computer the program runs on, not just to another one of its network: a program finds only its own machine's. A server in a rack has none.

```sgs Door.sgs
using System.*;
using System.IO.*;
using System.Machine.*;
using System.Utils.*;
using System.Execution.*;

namespace Garage;

class Door : IScript
{
    Redstone gate;
    bool open = false;

    public void OnInit()
    {
        gate = Redstone.Named("Gate");
        if (gate == null)
        {
            Console.PrintLine("No interface is called Gate");
            Program.Exit(1);
        }
    }

    public void OnTick()
    {
        bool day = Time.DayTime < 12000;
        if (day != open)
        {
            open = day;
            gate.Out(day ? 15 : 0);
        }
    }

    public void OnDestroy() { }
}
```

This program opens a door in front of the interface called Gate at sunrise, and closes it at sunset. The interface keeps what it was set to, so the program remembers in open what it set last, and sets it only when that has to change.

> [!DEFINE] Redstone signal
> A strength from 0 to 15: strength 0 is off, and strength 15 is the strongest.

> [!DEFINE] Live
> Powered and linked to the machine. A live interface shows its strength; one that is not live shows strength 0.

{{table}} shows the members of Redstone.

Table: Redstone members

| Member | What it does |
| --- | --- |
| `Redstone.Named(name)` | The interface with that name, or null when no interface linked to this machine answers to it, ignoring capitals. The old name redstone does the same. |
| `Redstone.Name` | The name of the interface. |
| `Redstone.In()` | Sets the interface to read the signal. It stops emitting. |
| `Redstone.Out(strength)` | Sets the interface to emit that strength, from 0 to 15. |
| `Redstone.Level()` | The strength the interface shows now. |

Each of them costs 5 instructions. In and Out give the interface back, so you can write redstone("Gate").Out(15); in one line.

In sets the interface to read, and Out sets it to emit. The last one you call wins, whichever program calls it, and a player can change it by hand too. Each setting is marked in the interface's window with the program that made it: the name of the class it starts from, or Sigma when it has none.

Level shows the strength that is emitted while the interface is live, or the strength it reads when it does not emit. It gives 0 when the interface is not live.

An interface with no name of its own answers to Redstone Interface. A name is up to 32 characters long, and two interfaces of one machine cannot share a name.

Nothing calls your program when a signal changes, so a program that waits for a lever looks at Level in OnTick and compares it with what it was the tick before.

When a sensor or a radio of this series stands before the lens, version 3 reads what it measures too ([](jsc:sensors_library), [](jsc:signals_library)).

## If something goes wrong

> [!PROBLEM] The program stops and says the number is not a redstone strength.
> Give Out a whole number from 0 to 15.

> [!PROBLEM] The program stops and says no Redstone Interface with that name is linked to this machine.
> Link the interface to the machine with cable, and check its name in its window. It was there when Named found it, so somebody broke the cable, renamed it or disabled it.

> [!PROBLEM] The program stops and says there is nothing here to reach.
> Redstone.Named gave null, and the program used it all the same. Check for null first, as the program above does.

> [!PROBLEM] Redstone.Named gives null.
> No enabled interface linked to this machine has that name. Check the name in its window.

> [!PROBLEM] Redstone.Level gives 0.
> No signal arrives at the lens, or the interface is not live. Check that it is powered and linked to this machine, and that its lens faces the signal.

> [!PROBLEM] The program stops and says this machine cannot reach Redstone.
> The program runs on a server in a rack, which has no Redstone Interfaces. Run it on a computer.

> [!SEE] jsc:redstone_interfaces, jsc:disable_device, jsc:redstone_programs
