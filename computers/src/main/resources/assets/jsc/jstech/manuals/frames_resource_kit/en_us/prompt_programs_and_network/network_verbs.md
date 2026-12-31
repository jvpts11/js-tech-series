---
section: prompt_programs_and_network
order: 245
---
# Network verbs: net, iql, interac and ssh

A network is the computers joined by data cables, with one Mainframe that coordinates them ([](jsc:what_a_network_is)). Four verbs work with it from the prompt. net describes it, iql asks it questions, interac works with its items, and ssh opens a shell on another computer of it.

They need the computer to be on a network. Off one, net says "not on a network", and the prompt does not know the other three at all.

> [!DEFINE] Mainframe
> The computer that coordinates a network. Each network has one.

Table: Verbs of the network

| Verb | Words after it, and what it does |
| --- | --- |
| `net (network)` | No words. Summarises the network: its id, its name, whether a Mainframe is there, and how many servers, computers and subframes it has. |
| `iql (operation, op, sql)` | A statement. Runs one IQL statement on the network and prints the answer. |
| `interac` | Optional words. Works with the network's items: finds, fetches, puts back and crafts them. |
| `ssh` | A computer's name. Opens a shell on another computer of the network. |

## net

net prints the rows network, mainframe, servers, computers, subframes and indexed types. The mainframe row reads present, or MISSING when there is no Mainframe.

net name shows the network's name. On the Mainframe, net name "Home" gives it one, which other networks see when the two are joined.

net view lists the computers of the network that are on, each written with two backslashes before its name. Put one of those names after it, as in net view \\srv-web, and it lists the folders that computer shares.

```command
id: jsc:command/mc_dos/net
```

## iql

IQL is the language of the network: a sentence says what you want, and the network does it. iql runs one statement. Type iql, a space and the statement, such as iql QUERY items ORDER BY qty DESC. A QUERY prints each thing it finds as a row, 64 rows at most, and changes nothing. When nothing matches, it says no rows. A SELECT takes the items out and brings them to you, so iql SELECT 64 Cobblestone is for when you want the cobblestone. A change, such as INSERT, prints the engine's words in green.

A statement that defines a view, a procedure or a job is answered as in the IQL Server Management Studio ([](jsc:studio_overview)). A whole book teaches the language, starting at [](jsc:iql).

```command
id: jsc:command/mc_dos/iql
```

## interac

interac is the quickest way to the network's items from a prompt. It finds what the network holds, fetches an item into your hands, puts items back and crafts them, with no IQL to write. Alone, interac takes the whole screen, and [[F10]] gives the terminal back. With words it does one thing:

Table: What to type after interac

| Words | What it does |
| --- | --- |
| `list stone` | Lists what the network holds whose name has stone in it. |
| `get 42 cobblestone` | Puts 42 cobblestone in your hands, through this computer. |
| `put hand` | Sends what you are holding into the network. |
| `craft 16 chest` | Asks the network to craft 16 chests. |
| `where iron_ingot` | Says which servers hold it, and how much each has. |
| `info iron_ingot` | Shows how much there is, what it is made from and what it is used in. |
| `ops` | Lists the work in flight. cancel and an id calls one off. |

Two switches change what it does:

Table: Options of interac

| Option | What it does |
| --- | --- |
| `/LOCAL` | Leaves what interac takes in this computer, not in your hands. |
| `/S:COUNT` | Orders a listing by how much there is. --sort name orders it by name. |

An item name can be short, such as cobblestone, or full, such as minecraft:cobblestone. When a name fits more than one thing, interac lists them and asks you to say which one. The Operations behind interac's work are described in [](jsc:operations_catalogue).

```command
id: jsc:command/mc_dos/interac
```

## ssh

ssh, the secure shell, opens a shell on another computer of this network, so that you can type commands there without walking to it.

1. Type ssh alone. It lists the computers of the network, each with its address and its node number, and (offline) beside one that is off.
2. Type ssh and one of them, by its name, its address or its number.
3. Work there as at its own prompt. The prompt names the computer you are on.
4. Type exit to come back ([](jsc:shell_verbs)).

The other computer may run another system, and then it takes that system's commands. It lets you in unless its remote setting is off ([](jsc:machine_verbs)).

For a single command you need not go in at all. Write it after the name, as in ssh srv-web dir: it runs there, its answer is printed here, and you stay where you are. Put the command in quotes when it has a > or a | that the other computer should read.

```command
id: jsc:command/mc_dos/ssh
```

## scp

scp copies files to and from a computer that ssh reaches. Write the other computer's file as its name, a colon and the path there. scp SHOP.ASM srv-web: puts the file in the home folder of srv-web, and scp srv-web:day.log . brings one here. -r takes a whole folder. A file already there is written over.

```command
id: jsc:command/mc_dos/scp
```

## If something goes wrong

> [!PROBLEM] net says "not on a network", or the prompt does not know iql, interac or ssh.
> The computer must be on a data network: a data cable to a router, or to the Mainframe ([](jsc:data_cables)), or a Wi-Fi card on its Wi-Fi ([](jsc:wireless)).

> [!PROBLEM] iql says syntax: and then the parser's words.
> The message names the word where the parser stopped. Fix that word. The grammar is in [](jsc:iql).

> [!PROBLEM] iql SELECT says no rows.
> Nothing matches the name. Use interac list with part of the name to check its spelling.

> [!PROBLEM] ssh: no other computers reachable on this network
> This computer is alone on its network. Join another one to it.

> [!PROBLEM] ssh: connect to host NAME: machine is powered off
> Switch that computer on first.

> [!PROBLEM] ssh: connect to host NAME port 22: Connection refused
> That computer does not take remote shells. At its own prompt, type config remote on.

> [!PROBLEM] ssh: connect to host NAME port 22: Connection timed out
> A firewall on the way drops the connection. Let port 22 in ([](jsc:firewalls)).

> [!SEE] jsc:what_a_network_is, jsc:first_network, jsc:iql, jsc:network_interactor
