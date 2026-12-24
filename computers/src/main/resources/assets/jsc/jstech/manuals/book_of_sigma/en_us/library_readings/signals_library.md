---
section: library_readings
order: 461
---
# Signals: radios and the frequencies heard

J's Core sends redstone without wire, by frequency: a transmitter sends a value from 0 to 15, and every receiver on its frequency gives it out. Through Signals, a program sends a value of its own, reads a radio, and lists the frequencies heard where its machine stands. Signals is a built-in type of System.Machine: write using System.Machine.\*; at the top of the file. It came with Sigma# 3 ([](jsc:sigma_version_three)).

The radios themselves, transmitters, receivers and relays, come with mods built on J's Core. Neither J's Core nor this mod has one of its own, so without such a mod there is nothing to send with and nothing to hear.

A program reaches a radio the way it reaches a sensor: through a Redstone Interface linked to its machine, with the lens toward the radio ([](jsc:redstone_interfaces)). You name the interface in its window, and give that name to the calls below.

{{table}} shows the members of Signals:

Table: Signals members

| Member | What it does |
| --- | --- |
| `Signals.Radio(name)` | The radio in front of the interface with that name, as a RadioInfo record, or null when no interface has that name or it faces no radio. |
| `Signals.Send(name, value)` | Sends the value, from 0 to 15, through the transmitter in front of the interface with that name, by setting the interface to emit it. It gives false when the interface faces no transmitter, or its computer has disabled it. |
| `Signals.Heard()` | Every frequency heard where the machine stands, as a List of HeardSignal records, as a Signal Probe there would show them. |

A radio, and each signal it hears, come in these records:

Table: Records of Signals

| Record | Fields | What each field holds |
| --- | --- | --- |
| `RadioInfo` | `RadioInfo.Role, RadioInfo.Band, RadioInfo.Frequency, RadioInfo.Value, RadioInfo.Clash` | Role: transmitter, receiver or relay. Band: whose frequencies it is on, private (its owner's), team or pair. Frequency: its number. Value: what a transmitter sends, or what a receiver hears. Clash: true when two transmitters of one owner send on its frequency. |
| `HeardSignal` | `HeardSignal.Band, HeardSignal.Frequency, HeardSignal.Bars, HeardSignal.Value, HeardSignal.Clash, HeardSignal.Relayed` | Band and Frequency: which frequency it is. Bars: how well it arrives, from 1 at the edge of its reach to 4 close by. Value: what it carries. Clash: true when it carries nothing for a clash. Relayed: true when it arrives through a relay. |

Send is the same as Redstone.Out on that interface: the transmitter sends what the lens gives it. The last setting wins, whichever call made it.

These lines send 15 through the transmitter in front of the interface Gate, then print each frequency heard:

```sgs Gate.sgs
if (!Signals.Send("Gate", 15)) {
    Console.PrintLine("Gate faces no transmitter");
}
foreach (HeardSignal heard in Signals.Heard()) {
    Console.PrintLine(heard.Band + " " + heard.Frequency + ": " + heard.Value);
}
```

> [!DEFINE] Frequency
> A numbered line a transmitter sends one value on, from 1 to 9999. A pair, a transmitter with receivers of its own, has none, and there RadioInfo.Frequency is 0.

> [!DEFINE] Clash
> Two transmitters of one owner on the same frequency. Its receivers give out nothing until one of them is taken off.

## If something goes wrong

> [!PROBLEM] The program stops and says no Redstone Interface with that name is linked to this machine.
> Link the interface to the machine with cable, and check its name in its window.

> [!PROBLEM] The program stops and says the number is not a redstone strength.
> Give Signals.Send a whole number from 0 to 15.

> [!PROBLEM] Signals.Send gives false.
> The interface's lens does not face a transmitter, or the computer has disabled the interface.

> [!SEE] jsc:redstone_interfaces, jsc:redstone_library, jscore:signal_probe
