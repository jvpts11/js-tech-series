---
section: iql_verbs
order: 368
---
# INSERT, DELETE, MOVE and DROP

These four verbs move items or destroy them. INSERT brings items into the network. DELETE sends them out of the network. MOVE carries them from one place to another. DROP destroys them. Where you type a quantity, it is a number, ALL, or nothing, and nothing means all of it.

A bus is a block that moves items between the network and a chest or machine beside it. That chest or machine is the bus's external inventory ([](jsc:buses)). You call it by the name you gave it in its window.

{{table}} shows the four item verbs.

Table: The four item verbs

| Verb | Form and what it does |
| --- | --- |
| `INSERT` | INSERT [quantity] item [FROM bus] or [FROM INVENTORY]. Brings the items this computer holds into the network, imports them from a bus, or takes them from what you carry. |
| `DELETE` | DELETE [quantity] item TO bus. Sends the items the network holds out to a bus. |
| `MOVE` | MOVE [quantity] item FROM source TO destination, or MOVE [quantity] item TO INVENTORY. Carries items between two servers, to and from a bus, or from this computer to you. |
| `DROP` | DROP [quantity] item. Destroys the items the network holds. |

A star in place of the item means every kind of item, up to 256 kinds in one statement. It works with all four, but an INSERT takes it only with a FROM.

## INSERT

Without FROM, INSERT pushes one item this computer holds into the network. With FROM and the name of a bus, it imports from that bus instead. Whatever the network cannot keep goes back to the bus.

When no bus has the name you typed, INSERT is refused and nothing moves. This computer's own name also stands after FROM, and means the items it holds, as no FROM does. So does LOCAL. INSERT * FROM LOCAL puts back into the network everything this computer holds, and a WHERE keeps only the kinds it matches.

Table: The replies of INSERT

| Reply | What it means |
| --- | --- |
| `INSERT queued: <quantity> <item> -> network` | The items are on their way into the network. |
| `INSERT queued: <n> items of <n> kinds from this computer -> network` | Everything this computer holds is on its way into the network. |
| `nothing to push` | There is nothing for INSERT to push. |
| `this computer holds no <item>` | This computer has none of the item. Put it into this computer first. |
| `MOVE queued: import from <bus>` | The import has started. The reply says MOVE, although you typed INSERT: that is the network's own wording. |
| `nothing to import from <bus>` | The bus holds nothing to import. |
| `the bus '<bus>' touches no inventory` | The bus has no chest or machine beside it to take from. |
| `no bus named '<bus>'` | No bus has that name on the network. Check the name in the bus's window. |

### From your inventory

With FROM INVENTORY, INSERT takes the items from what you carry and puts them into the network. It works on every system with a prompt and a data cable, the Vintage ones included, and only for you, typing it at the prompt: a script, a job or a service has nobody's inventory to take from.

```iql inventory.iql
INSERT 32 "Piston" FROM INVENTORY
INSERT * FROM INVENTORY
INSERT * FROM INVENTORY WHERE item CONTAINS "ore"
QUERY inventory
```

- Name the item by its id, such as piston or minecraft:piston, or by the name the game shows, in quotes, such as "Oak Log".
- A named item is taken from wherever you carry it, the hotbar included.
- With *, INSERT takes everything except the hotbar, your armour and your off hand, so the tools at hand stay with you.
- A WHERE keeps only the stacks it matches, by the same columns as QUERY items: item, qty, tag, enchant and name.
- QUERY inventory lists what you carry, one row a stack, with the slot it is in. Slots 0 to 8 are the hotbar.
- A bus named inventory is written in quotes, FROM "inventory", and stays a bus.

{{table}} shows the replies of INSERT FROM INVENTORY.

Table: The replies of INSERT FROM INVENTORY

| Reply | What it means |
| --- | --- |
| `INSERT queued: <quantity> <item> -> network` | The items of one kind are on their way into the network. |
| `INSERT queued: <n> items of <n> kinds from your inventory -> network` | Items of several kinds are on their way. |
| `you carry no <item>` | You carry none of the item you named. |
| `nothing in your inventory to put in; * leaves out the hotbar, the armour and the off hand` | INSERT * found nothing outside the hotbar. |
| `nobody is at this machine to take anything from` | Nobody is typing at this prompt. |
| `only the player typing at a prompt has an inventory to take from or hand to; a script or a job has none` | A script, a job or a studio ran the statement, not a player at a prompt. |
| `Only INSERT takes FROM INVENTORY: what you carry goes into the network` | Another verb was given FROM INVENTORY. |

## DELETE

DELETE sends items out of the network. It needs TO and the name of a bus, and a server name is not valid there. Only items the network holds are sent, so a second DELETE does nothing once the stock runs out. DELETE accepts FROM but ignores it.

Table: The replies of DELETE

| Reply | What it means |
| --- | --- |
| `DELETE queued: <quantity> <item>` | The items are on their way out to the bus. |
| `nothing to delete` | The network holds none of the item. |
| `no bus named '<bus>'` | No bus has that name on the network. Check the name in the bus's window. |

## MOVE

MOVE needs both FROM and TO. Between two servers, it moves items inside the network. A bus after TO sends items out, and a bus after FROM brings them in, with the replies INSERT gives. With a bus on both sides, the items come in through the first and go out through the second.

Beside a bus, write items for the network as a whole, as in MOVE 64 coal FROM items TO oven. With a server's name after FROM, only what lies on that server goes out. A WHERE, an ORDER BY and a LIMIT choose among what the source holds, whichever it is: MOVE * FROM chest TO items WHERE qty > 64 brings in only the kinds the chest has more than 64 of.

Table: The replies of MOVE

| Reply | What it means |
| --- | --- |
| `MOVE queued: <quantity> <item> <server> -> <server>` | The items are on their way from one server to the other. |
| `MOVE queued: <quantity> <item> -> <bus>` | The items are on their way to that bus. |
| `nothing to move` | The source holds none of the item. |
| `nothing to move to <bus>` | The source holds nothing to send to that bus. |
| `no server or bus named '<name>'` | Neither a server nor a bus has that name. |
| `the destination server is unavailable` | The destination cannot take items now. |
| `could not start the MOVE` | The network did not start the move. |

MOVE also reaches the tables of items of your databases ([](jsc:databases_items)), and other networks with TO NETWORK, as SEND does ([](jsc:send_receive)).

### To your inventory

A SELECT brings items from the network to this computer's own storage. MOVE with TO INVENTORY and no FROM hands what this computer holds to you, so the two together take things out of the network and into your hands. It works on every system with a prompt and a data cable, the Vintage ones included, and only for you, typing it at the prompt.

```iql to_inventory.iql
SELECT 32 oak_planks
MOVE 32 "Oak Planks" TO INVENTORY
MOVE * TO INVENTORY
MOVE * TO INVENTORY WHERE qty > 100
```

- Name the item by its id or by the name the game shows, in quotes, as with INSERT FROM INVENTORY.
- With *, MOVE hands you everything this computer holds.
- A WHERE keeps only the kinds it matches, by the columns of QUERY items.
- Only as much as your inventory has room for leaves the computer. The rest stays in the computer, so nothing is dropped.
- It is done at once, as the terminal's window does it. The network is not asked, so it does not wait in the Mainframe's queues.
- The network's items never go straight to you: MOVE ... FROM a server TO INVENTORY is refused. SELECT them first.
- Fluids stay in the computer, because an inventory holds stacks.
- A bus named inventory is written in quotes, TO "inventory", and stays a bus.

{{table}} shows the replies of MOVE TO INVENTORY.

Table: The replies of MOVE TO INVENTORY

| Reply | What it means |
| --- | --- |
| `MOVE: <quantity> <item> from this computer -> your inventory` | The items are in your inventory. |
| `MOVE: <n> items of <n> kinds from this computer -> your inventory` | Items of several kinds are in your inventory. |
| `...; the rest stays here, for want of room` | Your inventory filled up before all of it came out. |
| `your inventory has no room: it stays in this computer` | Your inventory had no room for any of it. |
| `this computer holds no <item>` | This computer has none of the item you named. SELECT it first. |
| `this computer holds nothing to hand you; a SELECT brings things here from the network` | MOVE * found nothing in this computer. |
| `nobody is at this machine to hand anything to` | Nobody is typing at this prompt. |
| `Only MOVE takes TO INVENTORY: what this computer holds comes to you` | Another verb was given TO INVENTORY. |
| `MOVE ... TO INVENTORY takes from this computer, with no FROM: a SELECT brings things here first` | The MOVE named a FROM. |

## DROP

> [!WARNING] A DROP destroys the items for good. They leave the network and are not kept.

DROP takes no TO. It destroys only the items the network holds, so you cannot drop what you do not have on the network. It runs as you type it, with no question, as on a real database, and DROP * destroys every kind the network holds. The Management Studio asks only before a DELETE with ALL.

Table: The replies of DROP

| Reply | What it means |
| --- | --- |
| `DROP queued: <quantity> <item>` | The items are being destroyed. |
| `nothing to drop` | The network holds none of the item. |

## If something goes wrong

> [!PROBLEM] DELETE exports out of the network and needs a TO destination
> Add TO and the name of a bus.

> [!PROBLEM] MOVE is internal and needs both FROM and TO
> Name the place to take from after FROM, and the place to put the items in after TO.

> [!PROBLEM] DROP has no TO destination
> Remove the TO. DROP only destroys items.

> [!PROBLEM] unknown item: \*
> INSERT takes a star only with a FROM. Name the item, or write INSERT * FROM LOCAL, FROM INVENTORY or FROM a bus.

> [!PROBLEM] unexpected token: <word>
> Put a name of two words in quotes, as in FROM 'Main Storage'.

> [!SEE] jsc:buses, jsc:set_bus, jsc:query_and_select
