---
section: shell_commands
order: 258
---
# The network from the prompt

These commands use the data network of your computer: the cables, the computers and the storage they join ([](jsc:what_a_network_is)). With them you see what the network holds, take items out, order a craft, or work on another computer, all from a terminal and with no desktop. They come with every system that has a prompt.

The computer has to be on a network with its Mainframe on. net says whether it is, and what the network has: its servers, its computers and how many kinds of item it holds. The other three commands of this page exist only while the computer is on a network; without one, the shell does not find them.

```command
id: jsc:command/linux/net
```

## Items, with interac

The interac command works the network's items, as the Network window does on a desktop ([](jsc:network_interactor)). Alone, it takes the whole terminal and shows the network in five tabs: Network, Servers, Locked, Ops and Starred. The arrows move, [[Tab]] goes to the next tab, typing looks for an item, and [[F10]] gives the terminal back. With words, it does one thing and gives the prompt back.

{{table}} shows the words you will use most.

Table: What interac does

| Type | What happens |
| --- | --- |
| `interac list oak` | Lists what the network holds whose name has oak in it. |
| `interac get 42 cobblestone` | Puts 42 cobblestone in your hands. |
| `interac put hand` | Stores what you are holding. |
| `interac craft 8 chest` | Asks the network to craft 8 chests ([](jsc:asking_for_a_craft)). |
| `interac where diamond` | Says which servers hold it, and how many each has. |
| `interac ops` | Lists the work in progress. interac cancel and its number stops one. |

Name an item the way you say it: cobblestone, minecraft:cobblestone or "oak log" in quotes. When a name fits several things, interac lists them and asks which one you mean.

Two options go at the end of the line:

Table: Options of interac

| Option | What it does |
| --- | --- |
| `--to local` | Leaves what you take in this computer, not in your hands. |
| `--sort name` | Sorts the lines by name instead of by amount, which is the default. |

```command
id: jsc:command/linux/interac
```

## Questions, with iql

The network answers queries in IQL, its own query language ([](jsc:iql)). The iql command runs the statement you type after it and prints the answer, up to 64 rows. iql SELECT 64 Cobblestone, for example, brings 64 cobblestone to this computer.

```command
id: jsc:command/linux/iql
```

## Another computer, with ssh

The ssh command opens a shell on another computer of the network: what you type then runs there. Typed with no name, ssh lists the computers it can reach. While you are in, the prompt starts with that computer's name in brackets, and exit closes the shell and returns you to this one ([](jsc:remote_access)).

For a single command, write it after the name: ssh srv-web df -h runs it there, prints the answer here and leaves you where you are. Quotes around the command keep a > or a | for the other computer to read.

```command
id: jsc:command/linux/ssh
```

```command
id: jsc:command/linux/exit
```

## Files to and from another computer, with scp

The scp command copies files over the same way ssh goes. Write the other computer's file as its name, a colon and the path there: scp shop.asm srv-web: puts the file in the home folder of srv-web, and scp srv-web:/var/log/syslog . brings one here. -r takes a whole folder. A file already there is written over. It reaches a computer of a federated network too, by its full name, when that network lets yours in.

```command
id: jsc:command/linux/scp
```

## If something goes wrong

> [!PROBLEM] The net command says not on a network.
> Join the computer to the network with a data cable ([](jsc:data_cables)) or by Wi-Fi ([](jsc:wireless)).

> [!PROBLEM] The shell does not find interac, iql or ssh.
> The computer is on no network. Type net to be sure, and check its cable.

> [!PROBLEM] The iql command says syntax, followed by a message.
> The message says what is wrong with the statement. Check it against the IQL pages ([](jsc:iql)).

> [!PROBLEM] interac says nothing here is called by the name you typed.
> The network has nothing of that name. Type interac list and a part of the name.

> [!PROBLEM] The ssh command says no other computers are reachable on this network.
> Turn on the other computer, and check that it is on the same network.

> [!SEE] jsc:internet_commands, jsc:wifi_commands, jsc:remote_access
