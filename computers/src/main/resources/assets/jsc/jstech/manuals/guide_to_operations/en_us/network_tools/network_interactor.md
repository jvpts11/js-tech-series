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
2. To get something back, click its cell twice, type how many you want and press Request. It arrives in the local storage of this computer.
3. On the Local tab, click it twice and press To Inventory. It is yours.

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

Press [[F]] on an item, or its star in the details, to star it. The status card on the Status tab shows the network's state. Its header says This network, and then Mainframe online or Mainframe offline. Below it, a STORAGE gauge shows the disk space in use and the items held. Then come the counts of item types, servers, craftable items and favourites, and the count of Operations running.

## The request dialog

One click on an item selects it, and two clicks open its dialog; [[Enter]] opens it too. Hold [[Ctrl]] or [[Shift]], or drag a box over the grid, to select several. On the Network tab, Request asks the network to put the items into the local storage of this computer. On the Local tab, To Inventory takes items out of local storage into your inventory, as far as your inventory has room. To Network sends items from local storage to the network, and anything the network does not take comes back to local storage.

The quantity buttons move the amount by 1, 10, 100 or 1,000, up or down, and Max takes the most allowed. You can also type digits, and [[Backspace]] deletes the last one. With several items chosen, each item is asked for the quantity, or what the network holds of it if that is less.

Under PRIORITY, the arrows move the [priority](jsc:priorities) of the request a level at a time: LOW, MED-, MED, MED+ and HIGH. It starts at MED, the default.

Fluids and chemicals cannot go into your inventory. A request of a fluid fills the empty containers kept in this computer's local storage first, an empty bucket becoming a full one, and you take those out as any item.

Adv opens an advanced panel, where you choose where the items come from and where they go. For one item, PULL FROM lists where it lies: each row a table of a database on a server, as master.items · srv-1, with how many lie there. Untick the rows you leave out, and the line under them says how many the rows picked hold and how many can come. An item a table of items holds is let go from that table as the request takes it ([](jsc:databases_items)). SEND TO chooses this computer or another of the network: the items then arrive in that computer's local storage.

## Searching, filtering and sorting

Press [[/]] on the grid to move to the search field. Type part of a name, and the list shows the items whose names match. [[Esc]] leaves the field. The Sort button cycles A-Z, MOST and LEAST: alphabetical, largest total first, or smallest total first. The Mod and Category buttons open menus that narrow the list to one mod, or one category of items.

The search and the filters apply to the tab you are on, not to the Status or the Operations tab ({{table}}).

Table: Keys on the grid

| Key | What it does |
| --- | --- |
| `Arrow keys` | Move the dotted cell. |
| `Shift` | With an arrow, extends the selection. |
| `Enter` | Opens the dialog for the selected items. |
| `C` | Opens the Craft dialog for the cell's item, if it can be crafted. |
| `F` | Stars or unstars the selection. If all are starred, all are unstarred. |
| `Ctrl+A` | Selects every item of the tab. |
| `/` | Moves to the search field. |

## Crafting

The Crafting tab lists the items the network can craft from its [patterns](jsc:pattern_encoders). A pattern is the recipe the network knows, and a [Crafting Computer](jsc:crafting_computers) loads them.

Press [[C]], or [[Enter]] on a craftable item, to open the Craft dialog. It shows a plan: the recipe it uses, the machines and stages, and what each input costs in stock. Craft makes the whole amount, Partial makes what can be made now, and [[Enter]] makes the whole amount too. The Prio button changes the priority. What is made goes to the network's storage, and you request it from there ([](jsc:asking_for_a_craft)).

When an item can be made in more than one way, up to three recipe cards sit side by side. [[Left]] and [[Right]] change the card, and the computer remembers the choice for each item. The estimate, marked EST, shows a time, or EST -- while the plan is still being worked out.

## Updating an item

The dialog of a single item also has an Update... button. It opens a window with three tabs: Enchant, Smelt and Repair. A tab is greyed out when this computer has no card for it, or when the item does not take it. The cards are the personal-use cards of the [Workshop](jsc:workshop). The window closes once the network has taken the update.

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

Request takes items from that network into the local storage of this computer, and Craft there has it craft something, which stays on that network. Drop a stack on its grid to send it there. The far network decides which of these it allows, in its own gateway's BorderLink, and each crosses the line as an Operation. On the Operations tab its row says which network it went to, and its details say where it has got to.

Orders also use federated networks on their own. When an order is short of items, the network fills the lack from the federated networks whose gateways let it fill orders there, has what none holds made on one that crafts for its orders, and keeps its overflow on one that lets it. These rows read FETCH and STORE on the Operations tab ([](jsc:wan_gateways)). A send to a network with no room takes out only what fits, and the row says why when it fails.

## If something goes wrong

> [!PROBLEM] The status card says Mainframe offline.
> This window cannot reach the network. Place the computer on a network whose Mainframe is running.

> [!PROBLEM] The Network tab says Nothing on the network.
> The network's disks hold nothing yet. Put items on the network first.

> [!PROBLEM] You pressed Request, and nothing is in your inventory.
> Requested items stop in the local storage of this computer. Open the Local tab, and take them out with To Inventory.

> [!PROBLEM] The Crafting tab says No patterns on the network.
> No Crafting Computer holds a pattern yet. Load .craft files on a Crafting Computer.

> [!PROBLEM] The Crafting tab lists fewer items than you expect.
> The tab shows only what the patterns allow. Load more patterns on a Crafting Computer.

> [!PROBLEM] The Craft dialog shows EST --.
> The plan is still being prepared, or no route exists yet. Wait a moment, then look again.

> [!PROBLEM] The Federated tab says the far network does not let this one see its items.
> Its own gateway decides that. Turn on See our items for this network's port, in that gateway's BorderLink.

> [!SEE] jsc:mc_net, jsc:what_a_network_is, jsc:states_and_queues, jsc:crafting_computers
