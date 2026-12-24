---
section: mc_net_terminal
order: 112
icon: jsc:monitor
---
# The Interactor

The Interactor is how you work the network from a computer without a desktop: you see what the network holds, take items out, put items in and ask for crafts. It has two forms. On MC-NET it is the screen itself, which you work with the mouse ([](jsc:mc_net)). And at the prompt of any system it is the interac command, which you work with the keyboard. A computer with a desktop has a window for the same work, the Network program ([](jsc:network_interactor)).

## The screen on MC-NET

A list of headings stands at the left, and a click on one opens it. Which headings there are depends on the machine.

Table: The headings of the screen

| Heading | What it shows |
| --- | --- |
| Local | This computer: its hardware, its power, and whether it is on a network. |
| Storage | The items in this computer's own storage, and a slider for each disk that says how much of it the network may use. |
| Network | All that the network holds, in a grid. |
| Federated | What the networks federated with yours hold ([](jsc:wan_gateways)). |
| Craft | What the network can craft, and the crafts that run. Only on a network with a Crafting Computer. |
| Patterns | The patterns this machine knows and those you can teach it. Only on a Crafting Computer with a Crafting Card. |
| Ops | The Operations, live and logged. Click one to see its parts ([](jsc:what_operations_are)). |
| Tasks | The state of the whole network. Only on the Mainframe. |
| Upkeep | The index and its care: ANALYZE, VACUUM, REINDEX, and DROP DATA... to destroy items. Only on the Mainframe. |
| Programs | The engine and the jobs of the Mainframe, which you stop and start here ([](jsc:automation_engine)). |
| Console | The prompt ([](jsc:mc_net_commands)). |

To take items out:

1. Click Network, and click the item in the grid. The panel beside the grid says where it is kept and how it is made.
2. Click Get, choose how many, and click REQUEST. The items come to this computer's own storage, so it needs a disk with room.
3. Click Storage, and click the item there to take it into your inventory.

To put items in, pick a stack up from your inventory and click the deposit bar between the grid and your inventory, or shift-click the stack.

## The interac command

Type interac at a prompt and press [[Enter]], and the network takes the whole terminal. Its headings are Network, Servers, Locked, Ops and Starred, and a list sits under them.

Arrows move through the list, and Page Up and Page Down move by a screen. Tab goes to the next heading, and typing looks for something. Along the foot of the screen are ten keys, labelled 1 to 10. Each key is the function key of the same number: press [[F1]] for key 1, up to [[F10]] for key 10.

Table: The keys of interac

| Key | What it does |
| --- | --- |
| `F1` | Help: says what each key does. |
| `F2` | Get: takes items from the network into your hands. It asks how many first. Enter does the same. |
| `F3` | Put: puts what is in your hand into the network. |
| `F4` | Craft: asks how many, then starts a craft of the item. |
| `F5` | Lock: asks how many of the item to hold back. It is then listed under Locked. |
| `F6` | Free: lets go of the selected item that was held back. |
| `F7` | Fav: stars the selected item, so that it is listed under Starred, or takes the star off. |
| `F8` | Stop: stops the selected Operation, under the Ops heading. |
| `F9` | Find: starts the search again. |
| `F10` | Quit: gives the terminal back. |

The same words work at the prompt, and they do the same things. Each one is shown here with what it does.

Table: Words at the prompt

| Words | What they do |
| --- | --- |
| `interac` | Opens the whole network on the whole screen. |
| `interac status` | Says in a few lines whose network it is and how much it holds. |
| `interac list stone` | Lists what has stone in its name, with the largest amount first. |
| `interac get 42 cobblestone` | Takes 42 cobblestone into your hands. |
| `interac put hand` | Puts what is in your hand into the network. |
| `interac craft 64 torch` | Asks the network to craft 64 torches. |
| `interac where diamond` | Says which servers hold diamond, and how much each has. |
| `interac ops` | Lists the Operations in flight, with their ids. |

The option --to local leaves what is taken in this computer, and not in your hands. The option --sort name orders a listing by name, and --sort count, which is how it comes, by how much there is. All the words and options are on the command's own page ([](jsc:mc_net_commands)).

You can name an item the way you would say it: cobblestone, minecraft:cobblestone, or "oak log". A name that fits more than one thing is answered with the things it fits, so that your next line can name the one you meant.

With words, the Interactor does the one thing you asked and gives the prompt back. An Operation that takes time prints its number, and its result appears before the next prompt.

## If something goes wrong

> [!PROBLEM] It says that nothing here is called by the name you typed.
> Check the spelling, or name the item another way, such as minecraft:cobblestone.

> [!PROBLEM] The network holds nothing.
> Put items in first, with put or with the deposit bar.

> [!PROBLEM] interac is not offered at the prompt.
> The machine has no network. interac, ssh and mirror are not offered on a machine with no network ([](jsc:network_members)).

> [!PROBLEM] The Stop key says "only an operation can be called off".
> Stop works on the Ops heading only. Select an Operation there first.

> [!PROBLEM] MC-NET shows no headings, only a prompt.
> The Interactor is not installed on it ([](jsc:mc_net)).
