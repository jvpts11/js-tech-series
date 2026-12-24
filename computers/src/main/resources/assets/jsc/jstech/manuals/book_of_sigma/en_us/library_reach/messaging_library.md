---
section: library_reach
order: 467
---
# EventLog and Channel: speaking to other programs

Your program can write to the network's event log, where you read what happened, and it can send values to programs on other computers without knowing which ones they are. You do both through EventLog and Channel, in System.Network. Both came with version 3 of Sigma#, and both need the machine to be on a network: on a machine that is on none, a call stops the program with a NetworkException, which you can catch ([](jsc:sigma_exceptions)).

A channel is a name that programs agree on. One sends a value on the channel door, and every program that listens to door on the other computers hears it, whoever they are. To talk to a single program on a known computer, use a port instead ([](jsc:ports_library)), and between programs of the same computer, messages ([](jsc:programs_and_processes)).

These three lines listen to a channel, send on it, and write an entry in the log:

```sgs Door.sgs
Channel.Listen("door", message =>
        Console.PrintLine(message.From + " says " + message.Value));
Channel.Send("door", "open");
EventLog.Write("warn", "The north door is open");
```

A program that listens has to stay up, so write the first line in the OnInit of a resident program ([](jsc:sigma_entry_points)). Run it on two computers of the network, and each hears what the other sends. A program never hears what its own computer sends.

{{table}} shows the members of EventLog and Channel:

Table: EventLog and Channel members

| Member | What it does |
| --- | --- |
| `EventLog.Write(level, text)` | Writes an entry to the network's event log, from this machine, at the level info, warn or error. The entry is one line of up to 256 characters. Every program listening through Network.OnEvent hears it. |
| `Channel.Listen(name, handler)` | Calls the handler with a ChannelMessage each time a value is sent on the channel of that name. A later call for the same channel takes the place of the one before. |
| `Channel.Close(name)` | Stops hearing the channel. |
| `Channel.Send(name, value)` | Sends a copy of the value on the channel to the programs of the other machines that hear it: on this network, and on the networks federated with it that let it send there. |

The event log is the one the Network Manager shows ([](jsc:network_manager)). A message read from a channel comes in this record:

Table: Records of Channel

| Record | Fields | What each field holds |
| --- | --- | --- |
| `ChannelMessage` | `ChannelMessage.Channel, ChannelMessage.From, ChannelMessage.Value, ChannelMessage.Tick` | The channel it came on, the machine that sent it, the copy of the value, and the tick it arrived on. |

A channel's name is up to 64 characters, capitals and all: Door and door are two channels. A value travels as a copy: text, numbers, yes and no, and lists, maps and records of them, up to 32 KB in all. When you change your copy, nothing changes at the sender. A handler, a file, a window or a thread cannot be sent.

A value takes a tick to cross its network, one more when the computer that sends it is on Wi-Fi, and one for each border between federated networks it crosses. Nobody keeps it: a program that starts to listen later never hears it, and nothing tells the sender whether anybody did. Sending costs 200 instructions, as asking for an Operation does; an entry in the log costs 100 instructions, as a write to a file does. Listening costs nothing, the handler runs on your program's credits, and what your program hears is kept when the world is saved.

## If something goes wrong

> [!PROBLEM] The program stops and says this computer is not on a network.
> EventLog and Channel need a network. Check Network.Online first ([](jsc:network_watches)).

> [!PROBLEM] The program stops and says that a word is not a level of the event log.
> Write info, warn or error, in any case.

> [!PROBLEM] The program stops and says that an entry of the event log is one line of up to 256 characters.
> Shorten the text, and take the line breaks out of it.

> [!PROBLEM] The program stops and says that this is not a channel's name.
> A name has from 1 to 64 characters, on one line.

> [!PROBLEM] A program never hears what you send.
> It hears only a channel it listens to, by the same name, and only from another machine. It must be a resident program, and up when you send. Across a federation, check that it lets the sender's network send to the listener's ([](jsc:wan_gateways)).

> [!SEE] jsc:network_watches, jsc:ports_library, jsc:wan_gateways
