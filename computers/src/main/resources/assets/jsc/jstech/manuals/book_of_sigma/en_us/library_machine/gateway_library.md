---
section: library_machine
order: 454
---
# Gateways: talking to ComputerCraft computers

A Network Gateway joins one of your computers to the wired network of ComputerCraft's computers ([](jsc:network_gateway)). Through it, a program can list those computers and their peripherals, call a method of a peripheral, switch a computer on, off or reboot it, and send it a message. So your program can write on a ComputerCraft monitor, or have a turtle's computer start its work.

You need the mod CC: Tweaked, and a Gateway linked to the computer the program runs on. A server in a rack has none. Gateway and its records are in External.ComputerCraft, so a file that uses them starts with `using External.ComputerCraft.*;`. `ComputerCraft.Present` says whether ComputerCraft is installed in this world. In Sigma, the line is use cc;.

```sgs Neighbours.sgs
using System.*;
using System.IO.*;
using External.ComputerCraft.*;

namespace Garage;

class Neighbours
{
    static void Main()
    {
        if (!Gateway.Online)
        {
            Console.PrintLine("This computer has no Gateway");
            return;
        }
        foreach (CcPeripheral device in Gateway.Peripherals())
        {
            Console.PrintLine(device.Name + ": " + device.Type);
        }
        foreach (CcComputer computer in Gateway.Computers())
        {
            Console.PrintLine(computer.Id + ": " + computer.Label);
            Gateway.Send(computer.Id, "hello from " + Gateway.Current);
        }
    }
}
```

This program lists what is on the ComputerCraft wire, and says hello to each computer there.

{{table}} shows the members of Gateway:

Table: Gateway members

| Member | What it does |
| --- | --- |
| `Gateway.Online` | Yes when this machine has a Gateway that is online. |
| `Gateway.Current` | The name of the Gateway the program chose. |
| `Gateway.Names()` | The names of the Gateways, as a list of text. |
| `Gateway.Select(name)` | Chooses the Gateway that later calls use, by name, in any case. |
| `Gateway.Computers()` | The ComputerCraft computers, as a list of CcComputer. |
| `Gateway.Peripherals()` | The peripherals, as a list of CcPeripheral. |
| `Gateway.Call(peripheral, method, args)` | Asks a peripheral to run a method, with up to three arguments after the two names, and gives back what it returns. |
| `Gateway.TurnOn(id)` | Switches on the computer with that number. |
| `Gateway.Shutdown(id)` | Switches off the computer with that number. |
| `Gateway.Reboot(id)` | Reboots the computer with that number. |
| `Gateway.Send(id, text)` | Sends a message to that computer. |
| `Gateway.OnMessage(handler)` | Sets the handler that runs for each message from a ComputerCraft computer. |

TurnOn, Shutdown, Reboot and Send give true when it went through. Call gives an object: join it to a text to print it, as "" + answer.

What the Gateway gives back comes in these records:

Table: Records of the Gateway

| Record | Fields | What each field holds |
| --- | --- | --- |
| `CcComputer` | `CcComputer.Id, CcComputer.Name, CcComputer.Label, CcComputer.Online` | The number, name and label of the computer, and whether it is on. |
| `CcPeripheral` | `CcPeripheral.Name, CcPeripheral.Type, CcPeripheral.Methods` | The name and type of the peripheral, and the names of its methods. |
| `GatewayMessage` | `GatewayMessage.From, GatewayMessage.Text, GatewayMessage.Tick` | The number of the sender, the text, and the tick it arrived. |

The Gateway a call uses is the one the program chose with Select. If the program chose none, the first Gateway the machine lists is used.

Send gives your message the event name jsc_message on the ComputerCraft side, where a program waits for it with os.pullEvent("jsc_message") ([](jsc:computercraft_side)). To hear the answers, listen with OnMessage in a resident program ([](jsc:sigma_entry_points)).

A call across a Gateway costs more than most things a program does: Call costs 100 instructions and 5 instructions more for each argument, Send and the power switches cost 20 instructions, and the two lists cost 30 instructions and one more for each row. The rest cost 5 instructions, and listening costs nothing.

Every call of a method is written in the Gateway's log: called when it went through, and the refusal text when it did not. The permissions you set on a Gateway are for the ComputerCraft side, and do not hold your own programs back ([](jsc:gateway_permissions)).

## If something goes wrong

> [!PROBLEM] The program stops and says this computer has no Gateway.
> Link a Network Gateway to the computer the program runs on, or run the program on the one that has it.

> [!PROBLEM] The program stops and says this computer has no Gateway with that name.
> Check the name with Gateway.Names.

> [!PROBLEM] The program stops and says the Gateway has no ComputerCraft side, and asks whether ComputerCraft is installed.
> Install CC: Tweaked, then start the game again.

> [!PROBLEM] Gateway.Call stops the program with an error text.
> There is no such peripheral on the wire, it has no such method, or the method itself refused. Check the names and the methods in Gateway.Peripherals.

> [!PROBLEM] The compiler says 'Gateway' is in External.ComputerCraft.
> The file is an older one, from when Gateway was in System. Add using External.ComputerCraft.\*; at the top.

> [!SEE] jsc:network_gateway, jsc:computercraft_side, jsc:computercraft_peripheral
