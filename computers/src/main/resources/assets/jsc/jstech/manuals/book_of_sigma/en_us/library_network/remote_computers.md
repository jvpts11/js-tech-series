---
section: library_network
order: 448
---
# Other computers on the network

A program can work on the other computers of its network: start a program there, type a line at their prompt, and ask what they run. So one computer can look after all of yours. Each of them is a RemoteComputer, and you get one from Network.Computer(name), or all of them from Network.Computers().

RemoteComputer is in System.Network, and only Sigma# has it. The other computer must be on the same network, switched on, and let the others in. It does, unless somebody typed config remote off on it ([](jsc:remote_access)).

```sgs Rounds.sgs
using System.*;
using System.IO.*;
using System.Network.*;

namespace Garage;

class Rounds
{
    static void Main()
    {
        foreach (RemoteComputer one in Network.Computers())
        {
            Console.PrintLine(one.Host + ": " + one.Type + ", " + one.Os + ", on: " + one.Online);
        }
        RemoteComputer lab = Network.Computer("lab");
        if (lab == null || !lab.Online)
        {
            Console.PrintLine("lab is not there");
            return;
        }
        foreach (string line in lab.Shell("sigma ps"))
        {
            Console.PrintLine(line);
        }
    }
}
```

This program lists every other computer of the network, and then shows the programs running on the one called lab.

> [!DEFINE] Host name
> The name a machine answers to on the network. Typing config hostname and a name at its prompt changes it.

> [!DEFINE] Node id
> The machine's own identifier. Use it in place of a name that several machines share.

{{table}} shows the fields of RemoteComputer:

Table: Fields of RemoteComputer

| Field | What it holds |
| --- | --- |
| `RemoteComputer.Host` | The host name. |
| `RemoteComputer.Name` | The name its owner gave it, or the host name when it has none. |
| `RemoteComputer.Type` | Mainframe, Computer, Crafting Computer, Personal Computer, Mining Computer, WAN Gateway Computer or Cluster Management Computer. |
| `RemoteComputer.Os` | The system the computer runs. |
| `RemoteComputer.Online` | Yes when the computer is on. |

The fields are a picture taken when you asked. Ask Network.Computer again to see whether the computer is still on.

Once your program has a RemoteComputer, it acts on that computer through these calls:

Table: Calls on a RemoteComputer

| Call | What it does |
| --- | --- |
| `RemoteComputer.Start(path)` | Starts a program on that computer, as Program.Start does, and gives a Process; Start also takes (path, args) or (path, args, priority). |
| `RemoteComputer.Shell(line)` | Runs a line at that computer's prompt, and gives back the lines it printed. |
| `RemoteComputer.Send(id, text)` | Sends a message to a process on that computer. Gives false when it cannot. |
| `RemoteComputer.Processes()` | The processes on that computer, as a list of Process. |

A path is one of the other computer's own disks, and the program runs there, with that computer's processor and memory. The Process you get works as one of your own: Wait, Running, ExitCode, Output and Kill all ask the other computer ([](jsc:programs_and_processes)). Start and Shell cost 200 instructions, Send costs 10 instructions, and Processes costs 50 instructions and one more for each row.

When the other computer will not do what you ask, your program stops with one of these messages:

Table: Refusals from another computer

| Message | What it means |
| --- | --- |
| <name> cannot run programs | That machine does not run programs. |
| <name> does not take programs from other computers | Its remote setting is off, so it refuses every other computer. |
| <name> is powered off | That machine is off. |
| <name>: no such computer on this network | No machine of that name is on this network, or several share it. |

## If something goes wrong

> [!PROBLEM] The program stops and says the computer is powered off.
> Turn the computer on, then call it again. Check its Online before you call it.

> [!PROBLEM] The program stops and says the computer cannot run programs.
> Choose another computer on the network for the program.

> [!PROBLEM] The program stops and says the computer does not take programs from other computers.
> Type config remote on at that computer, or run the program there yourself.

> [!PROBLEM] The program stops because the program's file is not found.
> The path is read on the other computer's disks, not on yours. Copy the file there first, through a shared folder ([](jsc:shared_folders)).

> [!PROBLEM] Network.Computer gives null.
> No computer of that name is on the network, or the name is the one of the computer your program runs on. Look at the names in Network.Computers.

> [!PROBLEM] Two computers have the same name.
> Give one of them another host name: at its prompt, type config hostname and the new name.

> [!SEE] jsc:remote_access, jsc:program_messages, jsc:what_a_network_is
