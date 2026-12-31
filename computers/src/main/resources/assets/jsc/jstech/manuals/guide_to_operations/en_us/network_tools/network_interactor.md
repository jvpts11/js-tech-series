---
section: network_tools
order: 86
icon: jsc:personal_computer
---
# The Network window

The Network window reaches the network's storage and its work from this computer: it is where you put your items on the network, ask for them back and have things crafted. Its desktop icon is called Network, and its window is titled Network Interactor. It comes with every desktop, so there is nothing to install, and it does what the MC-NET terminal does ([](jsc:mc_net)).

The computer has to be on a network whose Mainframe runs, and that network needs disks in its servers to keep the items on ([](jsc:first_network)).

```drawing jsc:desktop 97 The Network window on Frames 10: the storage of a network of two servers, in its grid.
{"system":"jsc:frames_10","windows":[{"program":"jsc:network","x":6,"y":6,"w":340,"h":210,"example":"storage"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

Items travel in two steps. What you ask of the network comes into the local storage of this computer first, which are its own disks, and from there into your inventory. So the computer needs a disk with some room on it ([](jsc:local_storage)).

> [!DEFINE] Local storage
> The disk storage of this computer, as opposed to the storage the network holds.

> [!DEFINE] Request
> To ask the network to put items into the local storage of this computer.

> [!DEFINE] Favourite
> An item you star, so that it stays in its own tab.

## Putting items in and taking them out

1. On the Network tab, pick up a stack from the inventory at the foot of the window and click the grid with it, or hold [[Shift]] and click the stack. It goes to the network, and shows in the grid. A right-click puts in one item instead of the whole stack.
2. To get something back, click its cell twice, type how many you want and press Take. It arrives in the local storage of this computer.
3. On the Local tab, click it twice, leave To inventory chosen and press Move. It is yours.

On the Local tab, a stack you drop on the grid stays on this computer's disks instead. An empty container works as in the world: hold an empty bucket and right-click a fluid on the grid to fill it.

## The window

Table: Parts of the Network window

| Part | What it does |
| --- | --- |
| Toolbar | The search field, and the buttons Sort, Mod, Category and Print. |
| Tabs | Six tabs, and the Favourites tab at the end. |
| Grid | The items of the tab, in a well of cells with a caption over it. |
| Details panel | The item you chose: where it lies, what makes it, what it is used in, and the buttons Request, Craft and Update.... |
| Inventory band | The slots of your inventory, at the foot of the window. |
| Grips | Two handles that reshape the window: one adds columns to the grid, and the other shows from 1 to 4 rows of your inventory. |
| Status bar | The Mainframe's state, the counts and a storage gauge. |

Drag a grip to change the size. The window remembers its size, and opens again on the tab you left it on. Print sends the list, as you see it, to a printer linked to the computer ([](jsc:printers)).

## The tabs

Table: Tabs of the Network window

| Tab | What it lists | When it is empty |
| --- | --- | --- |
| Status | The network card. | Never empty. |
| Local | Items on this computer's own disks. | Nothing on this computer's disks. |
| Network | Every item the network holds. | Nothing on the network. |
| Federated | The items of the networks federated with this one. | No network is federated with this one. |
| Crafting | Items the network can craft from its patterns. | No patterns on the network. |
| Operations | The network's Operations, running ones first. | No operations on the network. |
| Favourites | The items you have starred. | Nothing starred yet. |

Press [[Ctrl+Shift+F]] on an item, or its star in the details, to star it. The status card on the Status tab shows the network's state. Its header says This network, and then Mainframe online or Mainframe offline. Below it, a STORAGE gauge shows the disk space in use and the items held. Then come the counts of item types, servers, craftable items and favourites, and the count of Operations running.

## The request window

One click on an item selects it, and two clicks open its window; [[Enter]] opens it too. Hold [[Ctrl]] or [[Shift]], or drag a box over the grid, to select several. The window is the same for this network, for a federated one and for this computer's own disks. The buttons along its top choose what you want done.

Table: What the request window does

| On the tab | Button | What it does |
| --- | --- | --- |
| Network | Take | Brings items into a computer's local storage. |
| Network | Craft | Opens the Craft window, with the plan. |
| Network | Lock | Holds items by hand: nothing else on the network takes them until you let go. |
| Federated | Take | Brings items from the other network. |
| Federated | Craft there | Has the other network craft some. They stay there. |
| Federated | Send ours | Sends items of this network to the other one. |
| Local | To inventory | Takes items out of this computer's disks into your inventory. |
| Local | To network | Sends items from this computer's disks to the network. |

Type how many, or use the slider, or the buttons beside it, for one item, a stack, half of what there is or all of it. Beside the number it says how many stacks that is. With several items chosen, each is asked for the quantity, or what there is of it if that is less.

Under PULL FROM is every place the item lies in: a server, the table of a database it is in, and how many are there ([](jsc:databases_items)). The network picks the best by itself, and the column at the right shows how many each gives. Tick a place yourself to take from that one, and press The best way to leave it to the network again. A place you cannot take from is greyed out.

SEND TO chooses this computer or another of the network, and the items then arrive in that one's local storage. With this computer chosen, tick "And from there into my inventory" and they come on to you by themselves, as long as you are within 32 blocks of it; what does not fit in your inventory stays in the local storage. PRIORITY puts the request ahead of others or behind them: Low, Medium or High. The other levels are for programs and jobs ([](jsc:priorities)).

The box under them says when it all arrives, over which cable, and how busy that cable is. Also as IQL copies the statement that asks for the same, to put in a job or a program ([](jsc:what_operations_are)). More has the rest: Update... for one item, and Let go for what you locked.

Fluids and chemicals cannot go into your inventory. A request of a fluid fills the empty containers kept in this computer's local storage first, an empty bucket becoming a full one, and you take those out as any item. Whatever the network, or the other one, has no room for comes back to where it was.

## Searching, filtering and sorting

Press [[/]] on the grid to move to the search field. Type part of a name, and the list shows the items whose names match. [[Esc]] leaves the field. The Sort button cycles A-Z, MOST and LEAST: alphabetical, largest total first, or smallest total first. The Mod and Category buttons open menus that narrow the list to one mod, or one category of items.

The search and the filters apply to the tab you are on, not to the Status or the Operations tab ({{table}}).

Table: Keys on the grid

| Key | What it does |
| --- | --- |
| `Arrow keys` | Move the dotted cell. |
| `Shift` | With an arrow, extends the selection. |
| `Enter` | Opens the dialog for the selected items. In it, [[Enter]] asks for them, and [[Shift]]+[[Enter]] asks for them into your inventory. |
| `Ctrl+Shift+R` | Opens the request window for the selected items, from anywhere in the window. |
| `Ctrl+Shift+C` | Opens the Craft dialog for the cell's item, if it can be crafted. |
| `Ctrl+Shift+F` | Stars or unstars the selection. If all are starred, all are unstarred. |
| `Ctrl+A` | Selects every item of the tab. |
| `Ctrl+Tab` | Goes to the next tab, and with Shift to the one before. |
| `/`, or any letter | Moves to the search field. |

## Crafting

The Crafting tab lists the items the network can craft from its [patterns](jsc:pattern_encoders). A pattern is the recipe the network knows, and a [Crafting Computer](jsc:crafting_computers) loads them.

Press [[Ctrl+Shift+C]], or [[Enter]] on a craftable item, to open the Craft dialog. It shows a plan: the recipe it uses, the machines and stages, and what each input costs in stock. Craft makes the whole amount, Partial makes what can be made now, and [[Enter]] makes the whole amount too. The Prio button changes the priority. What is made goes to the network's storage, and you request it from there ([](jsc:asking_for_a_craft)).

When an item can be made in more than one way, up to three recipe cards sit side by side. [[Left]] and [[Right]] change the card, and the computer remembers the choice for each item. The estimate, marked EST, shows a time, or EST -- while the plan is still being worked out.

## Updating an item

For a single item, More in its request window has Update... It opens a window with three tabs: Enchant, Smelt and Repair. A tab is greyed out when this computer has no card for it, or when the item does not take it. The cards are the personal-use cards of the [Workshop](jsc:workshop). The window closes once the network has taken the update.

## Operations

The Operations tab lists the network's [Operations](jsc:what_operations_are). The running ones come first, then the recent log, which keeps the last 256 Operations. The tab's header counts both: the live ones and those in the log. A row shows its state in short form:

Table: States in the Operations tab

| Short | Full name |
| --- | --- |
| `done` | Completed |
| `part` | Completed (partial) |
| `fail` | Failed |
| `run` | Processing |
| `wait` | Waiting |
| `lock` | Resource locked |
| `pend` | Pending |
| `hold` | Paused |
| `drop` | Discarded |

Open a row to see the statement that set it going, under QUERY, where it took the items from and where they went, how much of the Operation has moved, and its parts: one sub-operation for each machine that works on it, or its sources. With a Supercomputer, the caption also shows how many parallel crafts run, out of the number the Supercomputer has.

The buttons there act on that Operation:

Table: Buttons of an Operation

| Button | What it does |
| --- | --- |
| Pause | Holds a craft: nothing new starts until you press Resume. Only a craft can be paused. |
| Cancel | Stops a running Operation. What it held goes back to the network. |
| Retry | Runs one that failed, or did not go through whole, again. |
| Copy query | Copies its statement, to paste it anywhere. |
| Open in the studio | Opens its statement in the IQL Server Management Studio. |

## Federated networks

When this network is federated with another through [WAN Gateway Computers](jsc:wan_gateways), the Federated tab shows that network's items in a view of their own, never mixed with this network's. Its card says over which port and line it is reached, what this network may do there, and what is on it. With several, a list on the toolbar chooses one of them, or All networks together, and the details of an item then say which network holds it.

Open an item there and the request window says whose it is, what the other network lets yours do, and the line it comes over, with how long it takes. Take, Craft there and Send ours each cross that line as an Operation. You may also drop a stack on its grid to send it. The far network decides which of these it allows, in its own gateway's BorderLink, and what it does not allow is crossed out in the window. What lies in one of its database tables can be seen, and not taken. On the Operations tab the row says which network it went to, and its details say where it has got to.

Orders also use federated networks on their own. When an order is short of items, the network fills the lack from the federated networks whose gateways let it fill orders there, has what none holds made on one that crafts for its orders, and keeps its overflow on one that lets it. These rows read FETCH and STORE on the Operations tab ([](jsc:wan_gateways)). A send to a network with no room takes out only what fits, and the row says why when it fails.

## If something goes wrong

> [!PROBLEM] The status card says Mainframe offline.
> This window cannot reach the network. Place the computer on a network whose Mainframe is running.

> [!PROBLEM] The Network tab says Nothing on the network.
> The network's disks hold nothing yet. Put items on the network first.

> [!PROBLEM] You pressed Take, and nothing is in your inventory.
> Requested items stop in the local storage of this computer. Open the Local tab, and take them out with To inventory.

> [!PROBLEM] The Crafting tab says No patterns on the network.
> No Crafting Computer holds a pattern yet. Load .craft files on a Crafting Computer.

> [!PROBLEM] The Crafting tab lists fewer items than you expect.
> The tab shows only what the patterns allow. Load more patterns on a Crafting Computer.

> [!PROBLEM] The Craft dialog shows EST --.
> The plan is still being prepared, or no route exists yet. Wait a moment, then look again.

> [!PROBLEM] The Federated tab says the far network does not let this one see its items.
> Its own gateway decides that. Turn on See our items for this network's port, in that gateway's BorderLink.

> [!PROBLEM] The blue button is greyed out.
> The line over it says why: the places you ticked hold less than you asked for, or the other network does not let yours do that.

> [!SEE] jsc:mc_net, jsc:what_a_network_is, jsc:states_and_queues, jsc:crafting_computers
