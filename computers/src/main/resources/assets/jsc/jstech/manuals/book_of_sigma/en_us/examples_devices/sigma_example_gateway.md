---
section: examples_devices
order: 508
---
# Gateway

A Network Gateway links one of your computers to ComputerCraft: the computers and peripherals of another mod, on the wires they use ([](jsc:network_gateway)). This example reads the Gateway, writes on a ComputerCraft monitor, switches a computer on and off, and sends it a message.

You need the mod CC: Tweaked, and a Gateway linked to the computer the program runs on. The permissions you set on a Gateway are for the other side: they limit what ComputerCraft's programs may ask of your network, and do not hold back a program of yours ([](jsc:gateway_permissions)).

## The program

```sgs Gateway.sgs
using System.*;
using System.IO.*;
using System.Collections.*;
using External.ComputerCraft.*;
namespace Corpus;
class GatewayCorpus {
    static void Main() {
        if (!Gateway.Online) {
            Console.PrintLine("no Gateway here");
            return;
        }
        List<string> names = Gateway.Names();
        bool chosen = Gateway.Select(names[0]);
        Console.PrintLine(Gateway.Current + names.Count + chosen);
        foreach (CcComputer computer in Gateway.Computers()) {
            Console.PrintLine("" + computer.Id + computer.Name + computer.Label + computer.Online);
        }
        string monitor = null;
        foreach (CcPeripheral device in Gateway.Peripherals()) {
            Console.PrintLine(device.Name + device.Type + device.Methods.Count);
            if (device.Type == "monitor") {
                monitor = device.Name;
            }
        }

        if (monitor != null) {
            object colour = Gateway.Call(monitor, "isColour");
            Gateway.Call(monitor, "clear");
            Gateway.Call(monitor, "setCursorPos", 1, 1);
            Gateway.Call(monitor, "write", "hello ");
            Gateway.Call(monitor, "blit", "Sigma", "55555", "fffff");
            Console.PrintLine("" + colour);
        }
        bool powered = Gateway.TurnOn(1) && Gateway.Reboot(1) && Gateway.Shutdown(1);
        bool sent = Gateway.Send(1, "hello");
        Gateway.OnMessage(Heard);
        Console.PrintLine("" + powered + sent);
    }

    static void Heard(GatewayMessage message) {
        Console.PrintLine("" + message.From + message.Text + message.Tick);
    }
}
```

To see all of it work, put a ComputerCraft monitor, two blocks wide or more, and a computer on the Gateway's wire, each by its wired modem, switched on. The monitor then reads hello Sigma, the second word in lime green. In the program, the computer is number 1: change it to a number the list prints. With no Gateway, the program says so and ends.

## What the lines do

Table: Lines of the program

| Line | What it does |
| --- | --- |
| `Gateway.Online` | Tells whether the computer has a Gateway that works. The program ends here when it has none, since most of the other calls would stop it. |
| `Gateway.Names()` | The names of the Gateways linked to the computer. |
| `Gateway.Select(names[0])` | Selects the first of them, and answers true. With no Select, the calls use the first Gateway anyway. |
| `Gateway.Current` | The name of the Gateway that is selected. |
| `Gateway.Computers()` | Lists the ComputerCraft computers, each with its number, name, label and whether it is online. |
| `Gateway.Peripherals()` | Lists the peripherals, each with its name, its type and its methods. The program keeps the name of a monitor when it finds one. |
| `Gateway.Call(monitor, "isColour")` | Calls a method of the peripheral with no argument, and keeps what it answered. |
| `Gateway.Call(monitor, "write", "hello ")` | Calls a method with one argument, which writes on the monitor. |
| `Gateway.Call(monitor, "setCursorPos", 1, 1)` | Calls a method with two arguments. |
| `Gateway.Call(monitor, "blit", ...)` | Calls a method with three arguments, the most there are: the text, and the colours of its letters and of what is behind them. |
| `Gateway.TurnOn(1), Reboot(1), Shutdown(1)` | Turn on, restart and shut down the ComputerCraft computer with number 1, and answer true or false. |
| `Gateway.Send(1, "hello")` | Sends the text hello to the computer with number 1. |
| `Gateway.OnMessage(Heard)` | Sets Heard as the method called with each message that arrives. |
| `Heard(GatewayMessage message)` | Prints the sender's number, the text and the tick it arrived on. |

The methods a peripheral has are its own, and its mod's documentation lists them. Hearing is another matter: this program ends with Main, so its Heard is never called. A program that listens has to stay up, so it is a script ([](jsc:sigma_entry_points)).

> [!DEFINE] ComputerCraft
> Another mod with computers and peripherals of its own, which a Gateway reaches.

> [!DEFINE] Peripheral
> A device on a computer that the computer controls through its methods.

> [!DEFINE] Priority ceiling
> The highest priority a ComputerCraft program may give the work it asks of your network through a Gateway.

## If something goes wrong

> [!PROBLEM] The program prints "no Gateway here".
> Link a Network Gateway to this computer with a Peripheral Cable, or stand it right against the computer.

> [!PROBLEM] The name given to Select is not a Gateway, and the program stops with "this computer has no Gateway called east".
> Use a name from the list that Names gives.

> [!PROBLEM] A Call stops the program with a message.
> There is no such peripheral on the wire, it has no such method, or the method refused what you gave it. Check the names and the methods that Peripherals gives.

> [!PROBLEM] ComputerCraft is not installed, so the Gateway has no side for it, and the program stops.
> Install CC: Tweaked, because the Gateway works only with it.

> [!SEE] jsc:network_gateway, jsc:gateway_permissions, jsc:sigma_library
